const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "parent_yusuf_001";
const BOB_UID = "other_parent_999";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    childNameEnglish: "Yusuf Dawan",
    childNameBangla: "ইউসুফ দেওয়ান",
    totalStars: 15,
    streakDays: 2,
    lastActiveDate: "2026-12-05",
    iqLevel: 1,
    selectedSkinId: "classic_red",
    unlockedSkins: ["classic_red"],
    voiceLanguage: "bn",
    englishMastered: 3,
    banglaMastered: 2,
    arabicMastered: 2,
    numbersMastered: 5,
    colorsMastered: 4,
    quizzesCompleted: 1,
    gamesPlayed: 2,
    contentVersion: "1.0.0",
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user cannot read or write profile, sessions, or AI plans", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("sessions").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("ai_plans").get()
  );
});

test("Authenticated owner can create and partially update learner profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalStars: 45,
      englishMastered: 6,
      unlockedSkins: ["classic_red", "stealth_night"],
      selectedSkinId: "stealth_night",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field (shadow update)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp tampering
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalStars: 50,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Authenticated user cannot access another user's profile or subcollections", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfile(BOB_UID, created));
    await db.collection("users").doc(BOB_UID).collection("sessions").doc("sess_1").set({
      userId: BOB_UID,
      module: "ENGLISH",
      score: 90,
      starsEarned: 20,
      durationSeconds: 120,
      summary: "Mastered A-E",
      createdAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      totalStars: 999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("sessions").get()
  );
});

test("Owner can create and list sessions and AI lesson plans with valid Kotlin payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sessions")
      .doc("sess_01")
      .set({
        userId: ALICE_UID,
        module: "BANGLA",
        score: 100,
        starsEarned: 25,
        durationSeconds: 180,
        summary: "Yusuf practiced Bangla vowels",
        createdAt: now,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sessions")
      .orderBy("createdAt", "desc")
      .limit(30)
      .get()
  );

  // Reject invalid module enum or out-of-bounds score
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sessions")
      .doc("sess_bad")
      .set({
        userId: ALICE_UID,
        module: "INVALID_MOD",
        score: 150,
        starsEarned: 10,
        durationSeconds: 60,
        summary: "Bad payload",
        createdAt: now,
      })
  );

  // Valid AI adaptive plan
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("ai_plans")
      .doc("plan_01")
      .set({
        userId: ALICE_UID,
        title: "Yusuf's Gentle Bangla & Colors Adventure",
        focusModule: "BANGLA",
        summaryBangla: "ইউসুফ খুব ভালো করছে! আজ অ-আ-ই এবং রং শিখবো।",
        summaryEnglish: "Yusuf is progressing smoothly. Focus on Bangla vowels and color names today.",
        recommendedSteps: ["Review অ আ ই", "Play Web-Racer Colors", "Try 1 IQ pattern puzzle"],
        paceLevel: "STEADY",
        createdAt: now,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("ai_plans")
      .orderBy("createdAt", "desc")
      .limit(10)
      .get()
  );

  // Reject @DocumentId 'id' leakage on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("ai_plans")
      .doc("plan_bad")
      .set({
        id: "plan_bad",
        userId: ALICE_UID,
        title: "Invalid with id",
        focusModule: "ENGLISH",
        summaryBangla: "টেস্ট",
        summaryEnglish: "Test",
        recommendedSteps: ["Step 1"],
        paceLevel: "BEGINNER",
        createdAt: now,
      })
  );
});

test("Owner can create, list, and complete evolved AI lessons with terminal lock & user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("evolved_lessons")
      .doc("evo_1")
      .set({
        userId: ALICE_UID,
        evolutionGeneration: 1,
        techniqueName: "Phonics Rhythm Echo",
        targetModule: "BANGLA",
        lessonTitle: "Spidey's Mango Adventure",
        spokenScriptBangla: "ইউসুফ, আ-তে আম! মিষ্টি আম!",
        spokenScriptEnglish: "Yusuf, Aa is for Aam (Mango)!",
        interactivePrompt: "Tap the sweet Mango!",
        options: ["🥭 আম", "🍎 Apple", "🚗 Car"],
        correctIndex: 0,
        agentCoachTip: "Pair fruit shapes with rhythm claps.",
        completed: false,
        createdAt: now,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("evolved_lessons")
      .orderBy("createdAt", "desc")
      .limit(15)
      .get()
  );

  // Mark completed succeeds once
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("evolved_lessons")
      .doc("evo_1")
      .update({ completed: true })
  );

  // Terminal state lock: cannot modify after completed == true
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("evolved_lessons")
      .doc("evo_1")
      .update({ completed: false })
  );

  // Cross-user access denied
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("evolved_lessons")
      .get()
  );
});
