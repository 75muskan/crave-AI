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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

test("Unauthenticated user cannot read or write user profile or orders", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@gmail.com",
      dietaryFilter: "VEG",
      languageCode: "HINGLISH",
      favoriteDishIds: [],
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("orders").get());
});

test("Authenticated owner can create and partially update UserProfile, rejects ghost fields and immutable createdAt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Muskan",
      email: "muskann18x@gmail.com",
      dietaryFilter: "VEG",
      languageCode: "INDORI",
      favoriteDishIds: ["mp_poha_jalebi"],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dietaryFilter: "BOTH",
      favoriteDishIds: ["mp_poha_jalebi", "jp_ramen"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid dietary enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dietaryFilter: "CARNIVORE",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Authenticated user can create and list own MoodOrders, rejects @DocumentId id injection and future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("order_1").set({
      userId: ALICE_UID,
      dishId: "tn_masala_dosa",
      dishName: "Masala Dosa",
      dishVariety: "Mysore Masala",
      priceInr: 140,
      pureVeg: true,
      moodTag: "Rainy / Monsoon",
      region: "Tamil Nadu",
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").get()
  );

  // Reject extra @DocumentId 'id' field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("order_2").set({
      id: "order_2",
      userId: ALICE_UID,
      dishId: "mp_poha_jalebi",
      dishName: "Poha-Jalebi",
      priceInr: 60,
      pureVeg: true,
      moodTag: "Happy",
      region: "Madhya Pradesh",
      createdAt: now,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("order_3").set({
      userId: ALICE_UID,
      dishId: "mp_poha_jalebi",
      dishName: "Poha-Jalebi",
      priceInr: 60,
      pureVeg: true,
      moodTag: "Happy",
      region: "Madhya Pradesh",
      createdAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation blocks Bob from reading or writing Alice's profile or orders", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Muskan",
      email: "muskann18x@gmail.com",
      dietaryFilter: "VEG",
      languageCode: "HINGLISH",
      favoriteDishIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("orders").doc("hijack_1").set({
      userId: ALICE_UID,
      dishId: "jp_ramen",
      dishName: "Ramen",
      priceInr: 380,
      pureVeg: false,
      moodTag: "Sad / Low",
      region: "Japan",
      createdAt: now,
    })
  );
});
