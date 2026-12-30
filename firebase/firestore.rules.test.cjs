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
  Timestamp,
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

function fullPairedWorkoutWeek() {
  const schedule = fullWorkoutWeek();
  const additionalExercises = [
    ["MONDAY", "ARMS", "biceps-curl", "Dumbbell biceps curl"],
    ["TUESDAY", "SHOULDERS", "lateral-raise", "Lateral raise"],
    ["WEDNESDAY", "CORE", "plank", "Forearm plank"],
    ["THURSDAY", "LEGS", "goblet-squat", "Goblet squat"],
    ["FRIDAY", "CHEST", "push-up", "Push-up"],
    ["SATURDAY", "BACK", "cable-row", "Seated cable row"],
  ];

  for (const [dayOfWeek, muscleGroup, exerciseId, nameSnapshot] of additionalExercises) {
    schedule[dayOfWeek] = {
      ...schedule[dayOfWeek],
      additionalMuscleGroups: [muscleGroup],
      exercises: {
        ...schedule[dayOfWeek].exercises,
        [exerciseId]: {
          nameSnapshot,
          targetSets: 3,
          targetReps: 10,
          targetWeightKg: 20,
        },
      },
    };
  }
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

function workoutSessionData(planData = workoutPlanData(1)) {
  return {
    scheduledDate: "2026-12-21",
    planId: "v1",
    planVersion: 1,
    planSnapshot: planData.weeklySchedule.MONDAY,
    status: "IN_PROGRESS",
    startedAt: Timestamp.fromDate(new Date("2026-12-21T09:00:00.000Z")),
    completedAt: null,
    exerciseResults: [{
      exerciseId: "push-up",
      sets: [
        {
          setNumber: 1,
          repetitions: 10,
          weightKg: 20,
          isCompleted: true,
        },
      ],
    }],
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
}

function foodLogData(overrides = {}) {
  return {
    consumedDate: "2026-12-29",
    foodNameSnapshot: "Greek yogurt",
    quantity: 1.5,
    servingUnitSnapshot: "cups",
    proteinPerServingGramsSnapshot: 10,
    proteinGramsSnapshot: 15,
    sourceFavouriteId: null,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
    ...overrides,
  };
}

function favouriteFoodData(overrides = {}) {
  return {
    name: "Greek yogurt",
    defaultQuantity: 1,
    servingUnit: "cup",
    proteinPerServingGrams: 10,
    servingPresets: [
      { id: "preset-2", label: "2", quantity: 2 },
    ],
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
    ...overrides,
  };
}

async function createOwnerAndPlan(ownerDb) {
  const profileRef = doc(ownerDb, "users", ownerUid);
  const planRef = doc(ownerDb, "users", ownerUid, "workoutPlans", "v1");
  const planData = workoutPlanData(1);
  await assertSucceeds(setDoc(profileRef, profileData()));
  await assertSucceeds(savePlan(ownerDb, profileRef, planRef, planData));
  return planData;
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

  it("rejects profile pointers to missing plan versions", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const profileRef = doc(ownerDb, "users", ownerUid);

    await assertSucceeds(setDoc(profileRef, profileData()));
    await assertFails(updateDoc(profileRef, {
      activeWorkoutPlanId: "v1",
      workoutPlanStatus: "ACTIVE",
      updatedAt: serverTimestamp(),
    }));
  });

  it("rejects unsupported primary muscle groups", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const profileRef = doc(ownerDb, "users", ownerUid);
    const planRef = doc(ownerDb, "users", ownerUid, "workoutPlans", "v1");
    await assertSucceeds(setDoc(profileRef, profileData()));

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
  });

  it("rejects weekday values that do not match the schedule key", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const profileRef = doc(ownerDb, "users", ownerUid);
    const planRef = doc(ownerDb, "users", ownerUid, "workoutPlans", "v1");
    await assertSucceeds(setDoc(profileRef, profileData()));

    const invalidWeekdaySchedule = validWeeklySchedule();
    invalidWeekdaySchedule.MONDAY = {
      ...invalidWeekdaySchedule.MONDAY,
      dayOfWeek: "TUESDAY",
    };
    await assertFails(savePlan(
      ownerDb,
      profileRef,
      planRef,
      workoutPlanData(1, invalidWeekdaySchedule),
    ));
  });

  it("allows paired groups and rejects a third group", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const profileRef = doc(ownerDb, "users", ownerUid);
    const pairedSchedule = validWeeklySchedule();
    pairedSchedule.MONDAY = {
      ...pairedSchedule.MONDAY,
      additionalMuscleGroups: ["ARMS"],
      exercises: {
        ...pairedSchedule.MONDAY.exercises,
        "biceps-curl": {
          nameSnapshot: "Dumbbell biceps curl",
          targetSets: 3,
          targetReps: 10,
          targetWeightKg: 10,
        },
      },
    };
    pairedSchedule.TUESDAY = {
      dayOfWeek: "TUESDAY",
      status: "WORKOUT",
      muscleGroup: "BACK",
      additionalMuscleGroups: ["SHOULDERS"],
      exercises: {
        "cable-row": {
          nameSnapshot: "Seated cable row",
          targetSets: 3,
          targetReps: 10,
          targetWeightKg: 20,
        },
        "lateral-raise": {
          nameSnapshot: "Lateral raise",
          targetSets: 3,
          targetReps: 12,
          targetWeightKg: 5,
        },
      },
    };

    await assertSucceeds(setDoc(profileRef, profileData()));
    const pairedPlan = workoutPlanData(1, pairedSchedule);
    await assertSucceeds(savePlan(
      ownerDb,
      profileRef,
      doc(ownerDb, "users", ownerUid, "workoutPlans", "v1"),
      pairedPlan,
    ));
    await assertSucceeds(setDoc(
      doc(ownerDb, "users", ownerUid, "workoutSessions", "session-2026-12-21"),
      workoutSessionData(pairedPlan),
    ));

    const mismatchedSchedule = {
      ...pairedSchedule,
      MONDAY: {
        ...pairedSchedule.MONDAY,
        exercises: {
          ...pairedSchedule.MONDAY.exercises,
        },
      },
    };
    mismatchedSchedule.MONDAY.additionalMuscleGroups = ["ARMS", "BACK"];
    await assertFails(savePlan(
      ownerDb,
      profileRef,
      doc(ownerDb, "users", ownerUid, "workoutPlans", "v2"),
      workoutPlanData(2, mismatchedSchedule),
    ));
  });

  it("allows two muscle groups across every scheduled workout day", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const profileRef = doc(ownerDb, "users", ownerUid);

    await assertSucceeds(setDoc(profileRef, profileData()));
    await assertSucceeds(savePlan(
      ownerDb,
      profileRef,
      doc(ownerDb, "users", ownerUid, "workoutPlans", "v1"),
      workoutPlanData(1, fullPairedWorkoutWeek()),
    ));
  });

  it("allows owners to create, read, edit, and delete their food logs", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const foodLogRef = doc(ownerDb, "users", ownerUid, "foodLogs", "food-log-1");

    await assertSucceeds(setDoc(foodLogRef, foodLogData()));
    const created = await assertSucceeds(getDoc(foodLogRef));
    const originalCreatedAt = created.data().createdAt;
    assert.equal(created.data().proteinGramsSnapshot, 15);

    await assertSucceeds(setDoc(foodLogRef, {
      quantity: 2,
      proteinGramsSnapshot: 20,
      updatedAt: serverTimestamp(),
    }, { merge: true }));
    const updated = await assertSucceeds(getDoc(foodLogRef));
    assert.ok(originalCreatedAt.isEqual(updated.data().createdAt));
    assert.equal(updated.data().proteinGramsSnapshot, 20);
    await assertFails(setDoc(foodLogRef, foodLogData({
      createdAt: Timestamp.fromDate(new Date("2000-01-01T00:00:00.000Z")),
    }), { merge: true }));

    await assertSucceeds(deleteDoc(foodLogRef));
  });

  it("denies cross-user food-log access and invalid food-log data", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const foodLogRef = doc(ownerDb, "users", ownerUid, "foodLogs", "food-log-1");
    await assertSucceeds(setDoc(foodLogRef, foodLogData()));

    const otherDb = testEnvironment
      .authenticatedContext("other-uid", { email: "other@example.com" })
      .firestore();
    const otherFoodLogRef = doc(otherDb, "users", ownerUid, "foodLogs", "food-log-1");
    await assertFails(getDoc(otherFoodLogRef));
    await assertFails(updateDoc(otherFoodLogRef, {
      foodNameSnapshot: "Forged",
      updatedAt: serverTimestamp(),
    }));
    await assertFails(setDoc(
      doc(otherDb, "users", ownerUid, "foodLogs", "forged-log"),
      foodLogData(),
    ));
    await assertFails(deleteDoc(otherFoodLogRef));

    await assertFails(setDoc(
      doc(ownerDb, "users", ownerUid, "foodLogs", "invalid-quantity"),
      foodLogData({ quantity: -1 }),
    ));
    await assertFails(setDoc(
      doc(ownerDb, "users", ownerUid, "foodLogs", "invalid-date"),
      foodLogData({ consumedDate: "not-a-date" }),
    ));
    await assertFails(setDoc(
      doc(ownerDb, "users", ownerUid, "foodLogs", "extra-field"),
      foodLogData({ privateNote: "unexpected" }),
    ));
  });

  it("allows owners to manage favourite foods without changing saved food-log snapshots", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const favouriteRef = doc(
      ownerDb,
      "users",
      ownerUid,
      "favouriteFoods",
      "favourite-yogurt",
    );
    const foodLogRef = doc(ownerDb, "users", ownerUid, "foodLogs", "food-log-from-favourite");

    await assertSucceeds(setDoc(favouriteRef, favouriteFoodData()));
    const savedFavourite = await assertSucceeds(getDoc(favouriteRef));
    const originalCreatedAt = savedFavourite.data().createdAt;
    await assertSucceeds(setDoc(foodLogRef, foodLogData({
      foodNameSnapshot: savedFavourite.data().name,
      proteinPerServingGramsSnapshot: savedFavourite.data().proteinPerServingGrams,
      proteinGramsSnapshot: 10,
      sourceFavouriteId: favouriteRef.id,
    })));

    await assertSucceeds(updateDoc(favouriteRef, {
      name: "Vanilla yogurt",
      defaultQuantity: 1.5,
      servingUnit: "cup",
      proteinPerServingGrams: 12,
      servingPresets: [{ id: "preset-1", label: "1.5", quantity: 1.5 }],
      updatedAt: serverTimestamp(),
    }));
    const updatedFavourite = await assertSucceeds(getDoc(favouriteRef));
    assert.ok(originalCreatedAt.isEqual(updatedFavourite.data().createdAt));
    assert.equal(updatedFavourite.data().name, "Vanilla yogurt");
    const savedLog = await assertSucceeds(getDoc(foodLogRef));
    assert.equal(savedLog.data().foodNameSnapshot, "Greek yogurt");
    assert.equal(savedLog.data().proteinPerServingGramsSnapshot, 10);
    assert.equal(savedLog.data().proteinGramsSnapshot, 10);
    assert.equal(savedLog.data().sourceFavouriteId, favouriteRef.id);

    await assertSucceeds(deleteDoc(favouriteRef));
    assert.equal((await assertSucceeds(getDoc(foodLogRef))).exists(), true);
  });

  it("denies cross-user favourite access and invalid favourite data", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const favouriteRef = doc(
      ownerDb,
      "users",
      ownerUid,
      "favouriteFoods",
      "favourite-yogurt",
    );
    await assertSucceeds(setDoc(favouriteRef, favouriteFoodData()));

    const otherDb = testEnvironment
      .authenticatedContext("other-uid", { email: "other@example.com" })
      .firestore();
    const otherFavouriteRef = doc(
      otherDb,
      "users",
      ownerUid,
      "favouriteFoods",
      "favourite-yogurt",
    );
    await assertFails(getDoc(otherFavouriteRef));
    await assertFails(updateDoc(otherFavouriteRef, {
      name: "Forged",
      updatedAt: serverTimestamp(),
    }));
    await assertFails(setDoc(
      doc(otherDb, "users", ownerUid, "favouriteFoods", "forged-favourite"),
      favouriteFoodData(),
    ));
    await assertFails(deleteDoc(otherFavouriteRef));

    await assertFails(setDoc(
      doc(ownerDb, "users", ownerUid, "favouriteFoods", "invalid-quantity"),
      favouriteFoodData({ defaultQuantity: -1 }),
    ));
    await assertFails(setDoc(
      doc(ownerDb, "users", ownerUid, "favouriteFoods", "invalid-preset"),
      favouriteFoodData({ servingPresets: [{ id: "bad", label: "", quantity: -1 }] }),
    ));
    await assertFails(setDoc(
      doc(ownerDb, "users", ownerUid, "favouriteFoods", "extra-field"),
      favouriteFoodData({ privateNote: "unexpected" }),
    ));
  });

  it("allows owners to create and update session results without changing the plan snapshot", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const planData = await createOwnerAndPlan(ownerDb);
    const sessionRef = doc(ownerDb, "users", ownerUid, "workoutSessions", "session-2026-12-21");
    const session = workoutSessionData(planData);

    await assertSucceeds(setDoc(sessionRef, session));
    const original = await assertSucceeds(getDoc(sessionRef));
    assert.deepEqual(original.data().planSnapshot, planData.weeklySchedule.MONDAY);

    await assertSucceeds(updateDoc(sessionRef, {
      status: "COMPLETED",
      completedAt: Timestamp.fromDate(new Date("2026-12-21T10:00:00.000Z")),
      exerciseResults: [{
        exerciseId: "push-up",
        sets: [
          { setNumber: 1, repetitions: 10, weightKg: 20, isCompleted: true },
          { setNumber: 2, repetitions: 8, weightKg: 20, isCompleted: true },
        ],
      }],
      updatedAt: serverTimestamp(),
    }));
    const updated = await assertSucceeds(getDoc(sessionRef));
    assert.deepEqual(updated.data().planSnapshot, planData.weeklySchedule.MONDAY);
    assert.equal(updated.data().status, "COMPLETED");
    assert.equal(updated.data().exerciseResults[0].sets.length, 2);
    await assertFails(updateDoc(sessionRef, {
      status: "IN_PROGRESS",
      completedAt: null,
      updatedAt: serverTimestamp(),
    }));
  });

  it("denies cross-user session reads and writes and prevents history deletion", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const planData = await createOwnerAndPlan(ownerDb);
    const sessionRef = doc(ownerDb, "users", ownerUid, "workoutSessions", "session-2026-12-21");
    await assertSucceeds(setDoc(sessionRef, workoutSessionData(planData)));

    const otherDb = testEnvironment
      .authenticatedContext("other-uid", { email: "other@example.com" })
      .firestore();
    await assertFails(getDoc(
      doc(otherDb, "users", ownerUid, "workoutSessions", "session-2026-12-21"),
    ));
    await assertFails(setDoc(
      doc(otherDb, "users", ownerUid, "workoutSessions", "forged-session"),
      workoutSessionData(planData),
    ));
    await assertFails(deleteDoc(sessionRef));
  });

  it("rejects forged plan snapshots and attempts to alter historical plan fields", async function () {
    const ownerDb = testEnvironment
      .authenticatedContext(ownerUid, { email: ownerEmail })
      .firestore();
    const planData = await createOwnerAndPlan(ownerDb);
    const sessionRef = doc(ownerDb, "users", ownerUid, "workoutSessions", "session-2026-12-21");
    const forgedSession = workoutSessionData(planData);
    await assertFails(setDoc(sessionRef, {
      ...forgedSession,
      status: "COMPLETED",
    }));
    forgedSession.planSnapshot = {
      ...forgedSession.planSnapshot,
      exercises: {},
    };
    await assertFails(setDoc(sessionRef, forgedSession));

    await assertSucceeds(setDoc(sessionRef, workoutSessionData(planData)));
    await assertFails(updateDoc(sessionRef, {
      planVersion: 2,
      updatedAt: serverTimestamp(),
    }));
    await assertFails(updateDoc(sessionRef, {
      planSnapshot: { ...planData.weeklySchedule.MONDAY, muscleGroup: "BACK" },
      updatedAt: serverTimestamp(),
    }));
  });
});
