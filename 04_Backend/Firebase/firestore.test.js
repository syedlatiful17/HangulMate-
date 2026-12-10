const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_UID = "admin_789";
const BOOTSTRAP_ADMIN_EMAIL = "latifulakhter@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function baseUserPayload(uid, email, displayName, now, overrides = {}) {
  return {
    userId: uid,
    email,
    displayName,
    role: "USER",
    accountStatus: "ACTIVE",
    nativeLanguage: "BN",
    xpPoints: 0,
    dailyStreak: 1,
    dailyGoalXp: 100,
    lastStudyDayKst: "2026-11-29",
    dnaScore: 100,
    biometricEnabled: false,
    reminderEnabled: true,
    completedMissionsCount: 0,
    masteredFlashcardsCount: 0,
    quizzesCompletedCount: 0,
    registrationDate: now,
    lastLoginAt: now,
    lastActivityAt: now,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write profiles, admins, or subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(unauthDb.collection("admins").doc(ADMIN_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(
      baseUserPayload(ALICE_UID, "alice@example.com", "Alice", now)
    )
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("mistakes").get());
});

test("Regular user cannot escalate privilege, fake admin email, or read other users", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  // Regular user cannot self-register as ADMIN or DEACTIVATED
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(
      baseUserPayload(ALICE_UID, "alice@example.com", "Alice", now, { role: "ADMIN" })
    )
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(
      baseUserPayload(ALICE_UID, "alice@example.com", "Alice", now, { accountStatus: "DEACTIVATED" })
    )
  );

  // Spoofed unverified bootstrap email must be rejected
  const spoofedDb = testEnv.authenticatedContext("spoof_uid", {
    email: BOOTSTRAP_ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(
    spoofedDb.collection("admins").doc("spoof_uid").set({
      userId: "spoof_uid",
      email: BOOTSTRAP_ADMIN_EMAIL,
      displayName: "Spoof",
      role: "ADMIN",
      grantedBy: "SELF",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(spoofedDb.collection("users").get());

  // Regular user cannot create their own /admins record
  await assertFails(
    aliceDb.collection("admins").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      role: "ADMIN",
      grantedBy: "SELF",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Owner can create/update own active profile and subcollections, but not change role or status", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(
      baseUserPayload(ALICE_UID, "alice@example.com", "Akhter", created)
    )
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xpPoints: 50,
      dailyStreak: 2,
      lastActivityAt: updated,
      updatedAt: updated,
    })
  );

  // Regular user cannot list all users or alter role / accountStatus / registrationDate
  await assertFails(aliceDb.collection("users").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: updated,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      accountStatus: "DEACTIVATED",
      updatedAt: updated,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      registrationDate: updated,
      updatedAt: updated,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: updated,
      updatedAt: updated,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: updated,
    })
  );

  // Subcollections work for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcard_progress").doc("phrase_gs25_1").set({
      userId: ALICE_UID,
      phraseId: "phrase_gs25_1",
      repetitions: 1,
      intervalDays: 1,
      easeFactor: 2.5,
      lastRating: "GOOD",
      nextReviewEpochMs: Date.now() + 86400000,
      mastered: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("missions").doc("mission_gs25").set({
      userId: ALICE_UID,
      missionId: "mission_gs25",
      completedSteps: 4,
      totalSteps: 4,
      completed: true,
      xpEarned: 50,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_results").doc("quiz_1").set({
      userId: ALICE_UID,
      quizType: "DAILY_ARENA",
      scorePercent: 90,
      correctCount: 9,
      totalQuestions: 10,
      xpEarned: 50,
      createdAt: created,
    })
  );
});

test("Authorized Admin can list users, inspect progress, update/deactivate users, and deactivated users are blocked from updates", async () => {
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("admins").doc(ADMIN_UID).set({
      userId: ADMIN_UID,
      email: "chief.admin@example.com",
      displayName: "Chief Admin",
      role: "ADMIN",
      grantedBy: "CONSOLE",
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(BOB_UID).set(
      baseUserPayload(BOB_UID, "bob@example.com", "Bob Learner", created, { xpPoints: 120 })
    );
    await db.collection("users").doc(BOB_UID).collection("missions").doc("mission_gs25").set({
      userId: BOB_UID,
      missionId: "mission_gs25",
      completedSteps: 2,
      totalSteps: 4,
      completed: false,
      xpEarned: 10,
      createdAt: created,
      updatedAt: created,
    });
  });

  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "chief.admin@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  // Admin can list all users & read subcollections
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(adminDb.collection("users").doc(BOB_UID).collection("missions").get());

  // Admin can update Bob's displayName and deactivate Bob
  await assertSucceeds(
    adminDb.collection("users").doc(BOB_UID).update({
      displayName: "Bob Updated",
      accountStatus: "DEACTIVATED",
      updatedAt: updated,
    })
  );

  // Admin cannot bypass validation rules with invalid accountStatus
  await assertFails(
    adminDb.collection("users").doc(BOB_UID).update({
      accountStatus: "BANNED",
      updatedAt: updated,
    })
  );

  // Deactivated Bob can no longer update his profile (cannot self-reactivate or mutate XP)
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).update({
      accountStatus: "ACTIVE",
      updatedAt: updated,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).update({
      xpPoints: 999,
      updatedAt: updated,
    })
  );

  // Admin can reactivate Bob & promote Alice to ADMIN
  await assertSucceeds(
    adminDb.collection("users").doc(BOB_UID).update({
      accountStatus: "ACTIVE",
      updatedAt: updated,
    })
  );
  await assertSucceeds(
    adminDb.collection("admins").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      role: "ADMIN",
      grantedBy: ADMIN_UID,
      createdAt: updated,
      updatedAt: updated,
    })
  );

  // Admin cannot delete own admin record
  await assertFails(adminDb.collection("admins").doc(ADMIN_UID).delete());
});

test("Verified bootstrap admin email can bootstrap admin registry and access dashboard", async () => {
  const now = new Date(Date.now() - 1000);
  const bootUid = "boot_admin_uid";
  const bootDb = testEnv.authenticatedContext(bootUid, {
    email: BOOTSTRAP_ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    bootDb.collection("admins").doc(bootUid).set({
      userId: bootUid,
      email: BOOTSTRAP_ADMIN_EMAIL,
      displayName: "Latiful Akhter",
      role: "ADMIN",
      grantedBy: "VERIFIED_BOOTSTRAP",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bootDb.collection("users").doc(bootUid).set(
      baseUserPayload(bootUid, BOOTSTRAP_ADMIN_EMAIL, "Latiful Akhter", now, { role: "ADMIN" })
    )
  );
  await assertSucceeds(bootDb.collection("users").get());
});
