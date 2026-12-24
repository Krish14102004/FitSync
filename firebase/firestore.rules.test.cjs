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

describe("Firestore owner profile rules", function () {
  before(async function () {
    testEnvironment = await initializeTestEnvironment({
      projectId,
      firestore: { rules },
    });
  });

  after(async function () {
    await testEnvironment.cleanup();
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
});
