const assert = require("node:assert/strict");
const { readFileSync } = require("node:fs");
const { join } = require("node:path");
const {
  after,
  before,
  beforeEach,
  describe,
  it,
} = require("mocha");
const {
  assertFails,
  assertSucceeds,
  initializeTestEnvironment,
} = require("@firebase/rules-unit-testing");
const {
  collection,
  deleteDoc,
  doc,
  getDoc,
  runTransaction,
  serverTimestamp,
  setDoc,
  updateDoc,
} = require("firebase/firestore");

const projectId = "fitsync-rules-test";
const ownerUid = "owner-uid";
const ownerEmail = "owner@example.com";
const rules = readFileSync(join(__dirname, "firestore.rules"), "utf8");

let testEnvironment;

function profileData(email = ownerEmail, target = 120) {
  return {
    email,
    displayName: "FitSync Owner",
    dailyProteinTargetGrams: target,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
}

function validWeeklySchedule() {
  const schedule = Object.fromEntries(
    ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"]
      .map((dayOfWeek) => [dayOfWeek, {
        dayOfWeek,
        status: "UNSCHEDULED",
        muscleGroup: null,
        exercises: {},
      }]),
  );
  schedule.MONDAY = {
    dayOfWeek: "MONDAY",
    status: "WORKOUT",
    muscleGroup: "CHEST",
    exercises: {
      "push-up": {
        nameSnapshot: "Push-up",
        targetSets: 3,
        targetReps: 10,
        targetWeightKg: null,
      },
    },
  };
  return schedule;
}

function fullWorkoutWeek() {
  const schedule = validWeeklySchedule();
  const workouts = [
    ["MONDAY", "CHEST", [
      ["push-up", "Push-up"],
      ["dumbbell-bench-press", "Dumbbell bench press"],
    ]],
    ["TUESDAY", "BACK", [
      ["cable-row", "Seated cable row"],
      ["lat-pulldown", "Lat pulldown"],
    ]],
    ["WEDNESDAY", "SHOULDERS", [
      ["shoulder-press", "Seated dumbbell shoulder press"],
      ["lateral-raise", "Lateral raise"],
    ]],
    ["THURSDAY", "ARMS", [
      ["biceps-curl", "Dumbbell biceps curl"],
      ["triceps-pressdown", "Triceps cable pressdown"],
    ]],
    ["FRIDAY", "LEGS", [
      ["goblet-squat", "Goblet squat"],
      ["romanian-deadlift", "Romanian deadlift"],
    ]],
    ["SATURDAY", "CORE", [
      ["plank", "Forearm plank"],
      ["dead-bug", "Dead bug"],
    ]],
  ];

  for (const [dayOfWeek, muscleGroup, exercises] of workouts) {
    schedule[dayOfWeek] = {
      dayOfWeek,
      status: "WORKOUT",
      muscleGroup,
      exercises: Object.fromEntries(exercises.map(([exerciseId, nameSnapshot]) => [
        exerciseId,
        {
          nameSnapshot,
          targetSets: 3,
          targetReps: 10,
          targetWeightKg: 20.5,
        },
      ])),
    };
  }
  schedule.SUNDAY = {
    dayOfWeek: "SUNDAY",
    status: "REST",
    muscleGroup: null,
    exercises: {},
  };
  return schedule;
}

function workoutPlanData(version, weeklySchedule = validWeeklySchedule()) {
  return {
    version,
    weeklySchedule,
    createdAt: serverTimestamp(),
  };
}

function savePlan(ownerDb, profileRef, planRef, planData) {
  return runTransaction(ownerDb, async (transaction) => {
    transaction.set(planRef, planData);
    transaction.update(profileRef, {
      activeWorkoutPlanId: `v${planData.version}`,
      workoutPlanStatus: "ACTIVE",
      updatedAt: serverTimestamp(),
    });
  });
}

describe("Firestore owner profile rules", function () {
  this.timeout(30_000);

  before(async function () {
    testEnvironment = await initializeTestEnvironment({
      projectId,
      firestore: { rules },
    });
  });

  after(async function () {
    if (testEnvironment) {
      await testEnvironment.cleanup();
    }
  });

  beforeEach(async function () {
    await testEnvironment.clearFirestore();
  });

  it("allows an owner to create, read, and update their profile", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const profileRef = doc(ownerDb, "users", ownerUid);

    await assertSucceeds(setDoc(profileRef, profileData()));
    const original = await assertSucceeds(getDoc(profileRef));
    const originalCreatedAt = original.data().createdAt;

    await assertSucceeds(updateDoc(profileRef, {
      displayName: "Updated Owner",
      dailyProteinTargetGrams: 150,
      updatedAt: serverTimestamp(),
    }));

    const updated = await assertSucceeds(getDoc(profileRef));
    assert.equal(updated.data().displayName, "Updated Owner");
    assert.equal(updated.data().dailyProteinTargetGrams, 150);
    assert.ok(originalCreatedAt.isEqual(updated.data().createdAt));
  });

  it("denies another signed-in user from reading or changing the profile", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const ownerProfile = doc(ownerDb, "users", ownerUid);
    await assertSucceeds(setDoc(ownerProfile, profileData()));

    const otherDb = testEnvironment
      .authenticatedContext("other-uid", { email: "other@example.com" })
      .firestore();
    await assertFails(getDoc(doc(otherDb, "users", ownerUid)));
    await assertFails(updateDoc(doc(otherDb, "users", ownerUid), {
      displayName: "Unauthorized",
      updatedAt: serverTimestamp(),
    }));
  });

  it("denies unauthenticated profile access and profile deletion", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    await assertSucceeds(setDoc(doc(ownerDb, "users", ownerUid), profileData()));

    const unauthenticatedDb = testEnvironment.unauthenticatedContext().firestore();
    await assertFails(getDoc(doc(unauthenticatedDb, "users", ownerUid)));
    await assertFails(deleteDoc(doc(ownerDb, "users", ownerUid)));
  });

  it("rejects invalid profile values and arbitrary extra fields", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();

    await assertFails(setDoc(
      doc(ownerDb, "users", ownerUid),
      profileData(ownerEmail, 0),
    ));
    await assertFails(setDoc(
      doc(ownerDb, "users", ownerUid),
      { ...profileData(), email: "different@example.com" },
    ));
    await assertFails(setDoc(
      doc(ownerDb, "users", ownerUid),
      { ...profileData(), isAdmin: true },
    ));
  });

  it("denies reads and writes to nested user documents by default", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const nestedDoc = doc(collection(ownerDb, "users", ownerUid, "private"), "record");

    await assertFails(getDoc(nestedDoc));
    await assertFails(setDoc(nestedDoc, { secret: "not allowed" }));
  });

  it("allows new versions but denies plan edits, deletion, and pointer rollback", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const profileRef = doc(ownerDb, "users", ownerUid);
    const firstPlanRef = doc(ownerDb, "users", ownerUid, "workoutPlans", "v1");

    await assertSucceeds(setDoc(profileRef, profileData()));
    await assertSucceeds(savePlan(
      ownerDb,
      profileRef,
      firstPlanRef,
      workoutPlanData(1),
    ));
    await assertSucceeds(getDoc(firstPlanRef));
    const secondPlanRef = doc(ownerDb, "users", ownerUid, "workoutPlans", "v2");
    await assertSucceeds(savePlan(
      ownerDb,
      profileRef,
      secondPlanRef,
      workoutPlanData(2, fullWorkoutWeek()),
    ));
    await assertSucceeds(updateDoc(profileRef, {
      workoutPlanStatus: "PAUSED",
      updatedAt: serverTimestamp(),
    }));
    await assertFails(updateDoc(firstPlanRef, { version: 2 }));
    await assertFails(deleteDoc(firstPlanRef));
    await assertFails(updateDoc(profileRef, {
      activeWorkoutPlanId: "v1",
      workoutPlanStatus: "ACTIVE",
      updatedAt: serverTimestamp(),
    }));
  });

  it("denies another user from reading or creating a plan under the owner's path", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const ownerProfile = doc(ownerDb, "users", ownerUid);
    const ownerPlan = doc(ownerDb, "users", ownerUid, "workoutPlans", "v1");

    await assertSucceeds(setDoc(ownerProfile, profileData()));
    await assertSucceeds(savePlan(
      ownerDb,
      ownerProfile,
      ownerPlan,
      workoutPlanData(1),
    ));

    const otherDb = testEnvironment
      .authenticatedContext("other-uid", { email: "other@example.com" })
      .firestore();
    await assertFails(getDoc(doc(otherDb, "users", ownerUid, "workoutPlans", "v1")));
    await assertFails(setDoc(
      doc(otherDb, "users", ownerUid, "workoutPlans", "v2"),
      workoutPlanData(2),
    ));
  });

  it("rejects unlinked plans and invalid workout assignments", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const profileRef = doc(ownerDb, "users", ownerUid);
    const planRef = doc(ownerDb, "users", ownerUid, "workoutPlans", "v1");

    await assertSucceeds(setDoc(profileRef, profileData()));
    await assertFails(setDoc(planRef, workoutPlanData(1)));

    const invalidSchedule = validWeeklySchedule();
    invalidSchedule.MONDAY = {
      ...invalidSchedule.MONDAY,
      muscleGroup: "REST",
    };
    await assertFails(savePlan(
      ownerDb,
      profileRef,
      planRef,
      workoutPlanData(1, invalidSchedule),
    ));

    const mismatchedSchedule = validWeeklySchedule();
    mismatchedSchedule.MONDAY = {
      ...mismatchedSchedule.MONDAY,
      muscleGroup: "BACK",
    };
    await assertFails(savePlan(
      ownerDb,
      profileRef,
      planRef,
      workoutPlanData(1, mismatchedSchedule),
    ));
  });
});
