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

function validCampaignPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 5000);
  return {
    userId: uid,
    saveName: "Sovereign Republic Slot 1",
    leaderName: "Aarav Deshmukh",
    partyName: "Janata Vikas Dal",
    partyAbbr: "JVD",
    currentOffice: "PRIME_MINISTER",
    homeStateCode: "MH",
    difficulty: "COALITION",
    historicalMode: false,
    turnNumber: 1,
    currentYear: 2026,
    currentMonth: 4,
    publicApproval: 54.5,
    nationalGdpGrowth: 6.8,
    lokSabhaSeats: 278,
    stateAssemblySeats: 152,
    stateSnapshot: {
      treasuryCrores: 4820000,
      inflationPct: 4.7,
      unemploymentPct: 6.9,
      activeSession: "BUDGET"
    },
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

test("Unauthenticated user cannot read or write profiles or campaigns", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("campaigns")
      .doc("slot_1")
      .set(validCampaignPayload(ALICE_UID))
  );
});

test("Owner can create, list, partially update, and delete campaign save", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const campaignsRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("campaigns");

  await assertSucceeds(campaignsRef.doc("slot_1").set(validCampaignPayload(ALICE_UID)));
  await assertSucceeds(campaignsRef.get());

  await assertSucceeds(
    campaignsRef.doc("slot_1").update({
      turnNumber: 4,
      publicApproval: 61.2,
      lokSabhaSeats: 284,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    campaignsRef.doc("slot_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    campaignsRef.doc("slot_2").set({
      ...validCampaignPayload(ALICE_UID),
      id: "slot_2",
    })
  );

  await assertSucceeds(campaignsRef.doc("slot_1").delete());
});

test("Cross-user access and invalid bounds are rejected", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("campaigns")
      .doc("bob_slot")
      .set(validCampaignPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("campaigns")
      .doc("bob_slot")
      .get()
  );

  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("campaigns")
      .doc("invalid_seats")
      .set(validCampaignPayload(ALICE_UID, { lokSabhaSeats: 600 }))
  );

  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("campaigns")
      .doc("future_ts")
      .set(
        validCampaignPayload(ALICE_UID, {
          updatedAt: new Date(Date.now() + 60000),
        })
      )
  );
});
