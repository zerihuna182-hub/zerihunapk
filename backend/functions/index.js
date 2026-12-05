/**
 * ETHIOGENIUS – AI Smart Learning Cloud Functions Reference
 * Developer: Zerihun Alemayehu
 *
 * Provides optional server-side FCM study reminders and periodic leaderboard resets.
 * Gemini AI calls are handled securely on-device through Firebase AI Logic + App Check
 * without embedding any Gemini API keys in the APK.
 */

const { onSchedule } = require("firebase-functions/v2/scheduler");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");

initializeApp();

const DATABASE_ID = "ai-studio-android-ethiogen-fb496086-8b8e-44bc-a2a9-d411c4cc25d3";

/**
 * Sends daily push reminders to the student broadcast topic at 18:00 EAT (UTC+3).
 */
exports.sendDailyStudyReminders = onSchedule(
  { schedule: "0 15 * * *", timeZone: "UTC" },
  async () => {
    await getMessaging().send({
      topic: "ethiogenius_students",
      notification: {
        title: "ETHIOGENIUS Study Time",
        body: "Keep your Grades 9-12 streak going! Take an AI quiz or review your daily study plan.",
      },
    });
  }
);

/**
 * Resets weeklyXp every Monday at 00:00 EAT.
 */
exports.resetWeeklyLeaderboard = onSchedule(
  { schedule: "0 21 * * 0", timeZone: "UTC" },
  async () => {
    const db = getFirestore(DATABASE_ID);
    const snapshot = await db.collection("leaderboard").get();
    const batch = db.batch();
    snapshot.docs.forEach((doc) => {
      batch.update(doc.ref, { weeklyXp: 0 });
    });
    await batch.commit();
  }
);
