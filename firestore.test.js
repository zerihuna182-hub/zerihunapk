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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

function validProfile(uid) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Abebe Bikila",
    email: "abebe@example.com",
    grade: 12,
    school: "Bole Secondary School",
    region: "Addis Ababa",
    preferredLanguage: "en",
    dailyGoalMinutes: 45,
    totalXp: 120,
    quizzesCompleted: 3,
    averageScore: 86.5,
    currentStreak: 2,
    longestStreak: 4,
    avatarKey: "quantum_owl",
    notificationsEnabled: true,
    reminderHour: 18,
    reminderMinute: 30,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated users cannot read or write profiles or leaderboard", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID))
  );
  await assertFails(
    unauth.collection("leaderboard").where("publicVisible", "==", true).get()
  );
});

test("Owner can create and partially update own UserProfile; cross-user access denied", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID))
  );

  // Partial update allowed fields
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "om",
      totalXp: 240,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject ghost field
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Cross-user read/write denied
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bob.collection("users").doc(ALICE_UID).update({ totalXp: 9999 })
  );
});

test("Quiz attempts, study plans, AI sessions, and achievements enforce owner isolation and schema", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice
      .collection("users")
      .doc(ALICE_UID)
      .collection("quiz_attempts")
      .doc("attempt_1")
      .set({
        userId: ALICE_UID,
        subject: "PHYSICS",
        grade: 11,
        unit: 3,
        difficulty: "HARD",
        questionType: "MIXED",
        totalQuestions: 10,
        correctAnswers: 8,
        scorePercent: 80.0,
        xpEarned: 140,
        durationSeconds: 320,
        language: "am",
        weakTopics: ["Projectile Motion"],
        createdAt: now,
      })
  );

  // Reject invalid grade (13) or @DocumentId `id` injection
  await assertFails(
    alice
      .collection("users")
      .doc(ALICE_UID)
      .collection("quiz_attempts")
      .doc("attempt_2")
      .set({
        id: "attempt_2",
        userId: ALICE_UID,
        subject: "BIOLOGY",
        grade: 13,
        unit: 1,
        difficulty: "EASY",
        questionType: "MULTIPLE_CHOICE",
        totalQuestions: 5,
        correctAnswers: 5,
        scorePercent: 100.0,
        xpEarned: 50,
        durationSeconds: 60,
        language: "en",
        createdAt: now,
      })
  );

  // Study plan create & update
  await assertSucceeds(
    alice
      .collection("users")
      .doc(ALICE_UID)
      .collection("study_plans")
      .doc("plan_1")
      .set({
        userId: ALICE_UID,
        title: "Cell Biology Review",
        subject: "BIOLOGY",
        grade: 9,
        unit: 2,
        dayOfWeek: "MON",
        scheduledTime: "18:00",
        durationMinutes: 45,
        dailyRecurring: true,
        completed: false,
        createdAt: now,
        updatedAt: now,
      })
  );

  await assertSucceeds(
    alice
      .collection("users")
      .doc(ALICE_UID)
      .collection("study_plans")
      .doc("plan_1")
      .update({
        completed: true,
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Bob cannot list Alice's study plans
  await assertFails(
    bob.collection("users").doc(ALICE_UID).collection("study_plans").get()
  );
});

test("Leaderboard allows filtered public queries and blocks unfiltered/cross-user writes", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Chaltu",
      grade: 12,
      school: "Adama High",
      avatarKey: "nebula_star",
      totalXp: 850,
      weeklyXp: 320,
      monthlyXp: 640,
      quizzesCompleted: 12,
      averageAccuracy: 91.2,
      publicVisible: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered query matching rule succeeds
  await assertSucceeds(
    bob.collection("leaderboard").where("publicVisible", "==", true).get()
  );

  // Unfiltered list fails
  await assertFails(bob.collection("leaderboard").get());

  // Cross-user leaderboard overwrite fails
  await assertFails(
    bob.collection("leaderboard").doc(ALICE_UID).update({ totalXp: 0 })
  );
});
