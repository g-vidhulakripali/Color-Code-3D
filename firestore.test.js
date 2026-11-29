const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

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

test("Unauthenticated user cannot read or write any user progress", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      unlockedLevel: 1,
      totalStars: 0,
      levelStars: {},
      selectedTheme: "NEON_ARCADE",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner can create and partially update valid UserProgress", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      unlockedLevel: 1,
      totalStars: 0,
      levelStars: {},
      selectedTheme: "NEON_ARCADE",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update on win & theme switch (preserves createdAt & userId)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      unlockedLevel: 8,
      totalStars: 18,
      levelStars: { "1": 3, "7": 3 },
      selectedTheme: "CYBER_LAB",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Collection-wide list is forbidden to prevent user enumeration
  await assertFails(aliceDb.collection("users").get());
});

test("Rejects cross-user reads/writes and ownership spoofing", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      unlockedLevel: 12,
      totalStars: 30,
      levelStars: { "1": 3 },
      selectedTheme: "SUNSET_LOUNGE",
      createdAt: new Date(Date.now() - 10000),
      updatedAt: new Date(Date.now() - 10000),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      unlockedLevel: 999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: BOB_UID,
      unlockedLevel: 1,
      totalStars: 0,
      levelStars: {},
      selectedTheme: "NEON_ARCADE",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Rejects invalid fields, shadow fields, immutable mutations, and future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Invalid unlockedLevel out of 1..1000
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      unlockedLevel: 1001,
      totalStars: 0,
      levelStars: {},
      selectedTheme: "NEON_ARCADE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Shadow ghost field (`isAdmin` / `id`) rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      id: ALICE_UID,
      userId: ALICE_UID,
      unlockedLevel: 1,
      totalStars: 0,
      levelStars: {},
      selectedTheme: "NEON_ARCADE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Invalid theme rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      unlockedLevel: 1,
      totalStars: 0,
      levelStars: {},
      selectedTheme: "UNKNOWN_THEME",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      unlockedLevel: 1,
      totalStars: 0,
      levelStars: {},
      selectedTheme: "NEON_ARCADE",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Create valid doc, then verify createdAt immutability on update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      unlockedLevel: 1,
      totalStars: 0,
      levelStars: {},
      selectedTheme: "NEON_ARCADE",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid hearts update succeeds; invalid hearts (> 5 or < 0) rejected
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      hearts: 3,
      nextHeartAtMillis: Date.now() + 300000,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      hearts: 6,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      hearts: -1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Split Number + Color campaign fields & Light Mode theme: valid updates succeed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      numberUnlockedLevel: 787,
      numberLevelStars: { "1": 3, "7": 3 },
      activeMode: "NUMBERS",
      selectedTheme: "DAYLIGHT_STUDIO",
      totalStars: 5400,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      numberUnlockedLevel: 1001,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activeMode: "INVALID_MODE",
      updatedAt: new Date(Date.now() - 400),
    })
  );
});
