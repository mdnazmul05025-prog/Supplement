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
const ADMIN_EMAIL = "mdnazmul05025@gmail.com";
const NORM_KEY_1 = "a".repeat(64);
const NORM_KEY_2 = "b".repeat(64);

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

function buildMedicineCreatePayload(uid, name, key = NORM_KEY_1, now = new Date(Date.now() - 2000)) {
  return {
    medicineName: name,
    genericName: "Paracetamol",
    strength: "500 mg",
    companyName: "Square Pharmaceuticals",
    category: "Tablet",
    piecesPerBox: 10,
    boxPrice: 120.0,
    pricePerPiece: 12.0,
    description: "Fever and pain relief",
    normalizedKey: key,
    visibility: "community",
    addedByUid: uid,
    addedByName: "Alice",
    updatedByUid: uid,
    updatedByName: "Alice",
    editCount: 0,
    viewCount: 0,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("medicines").where("visibility", "==", "community").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("medicines").doc("med_1").set(buildMedicineCreatePayload(ALICE_UID, "Napa"))
  );
});

test("UserProfile: owner can create, read, update; cross-user PII access denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Dr. Alice",
      roleTitle: "Pharmacist",
      preferredLanguage: "en",
      contributionsCount: 0,
      editsCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "bn",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user profile read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked" }));

  // Immutable createdAt mutation denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Medicine creation: atomic batch with key lock & initial history succeeds; orphan without key lock fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Creating medicine WITHOUT medicine_keys lock in same atomic commit must fail
  await assertFails(
    aliceDb.collection("medicines").doc("med_orphan").set(buildMedicineCreatePayload(ALICE_UID, "Napa"))
  );

  // Atomic batch creating medicine + medicine_keys lock + history entry succeeds
  const batch = aliceDb.batch();
  const medRef = aliceDb.collection("medicines").doc("med_1");
  const keyRef = aliceDb.collection("medicine_keys").doc(NORM_KEY_1);
  const histRef = medRef.collection("history").doc("hist_1");

  batch.set(medRef, buildMedicineCreatePayload(ALICE_UID, "Napa", NORM_KEY_1, now));
  batch.set(keyRef, {
    medicineId: "med_1",
    createdByUid: ALICE_UID,
    createdAt: now,
  });
  batch.set(histRef, {
    medicineId: "med_1",
    action: "CREATED",
    editorUid: ALICE_UID,
    editorName: "Alice",
    changeSummary: "Initial medicine record added",
    newBoxPrice: 120.0,
    newPiecesPerBox: 10,
    newPricePerPiece: 12.0,
    visibility: "community",
    editedAt: now,
  });
  await assertSucceeds(batch.commit());

  // Duplicate normalized key creation by Bob must fail
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const dupBatch = bobDb.batch();
  dupBatch.set(bobDb.collection("medicines").doc("med_dup"), buildMedicineCreatePayload(BOB_UID, "Napa", NORM_KEY_1, now));
  dupBatch.set(bobDb.collection("medicine_keys").doc(NORM_KEY_1), {
    medicineId: "med_dup",
    createdByUid: BOB_UID,
    createdAt: now,
  });
  await assertFails(dupBatch.commit());
});

test("Medicine queries: filtered community query succeeds; unfiltered query fails", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("medicines").doc("med_1").set(
      buildMedicineCreatePayload(ALICE_UID, "Seclo")
    );
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(
    bobDb.collection("medicines").where("visibility", "==", "community").get()
  );
  await assertFails(bobDb.collection("medicines").get());
});

test("Medicine edit & delete: creator and verified admin allowed; unauthorized user denied; viewCount increment allowed", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("medicines").doc("med_1").set(
      buildMedicineCreatePayload(ALICE_UID, "Napa", NORM_KEY_1, created)
    );
    await db.collection("medicine_keys").doc(NORM_KEY_1).set({
      medicineId: "med_1",
      createdByUid: ALICE_UID,
      createdAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Bob cannot overwrite or delete Alice's medicine
  await assertFails(
    bobDb.collection("medicines").doc("med_1").update({
      boxPrice: 999.0,
      updatedByUid: BOB_UID,
      updatedByName: "Bob",
      editCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("medicines").doc("med_1").delete());

  // Bob CAN increment viewCount by 1
  await assertSucceeds(
    bobDb.collection("medicines").doc("med_1").update({
      viewCount: 1,
    })
  );

  // Alice CAN update her own medicine + append audit history atomically
  const editBatch = aliceDb.batch();
  const editNow = new Date(Date.now() - 1000);
  editBatch.update(aliceDb.collection("medicines").doc("med_1"), {
    boxPrice: 150.0,
    pricePerPiece: 15.0,
    updatedByUid: ALICE_UID,
    updatedByName: "Alice",
    editCount: 1,
    updatedAt: editNow,
  });
  editBatch.set(aliceDb.collection("medicines").doc("med_1").collection("history").doc("hist_2"), {
    medicineId: "med_1",
    action: "UPDATED",
    editorUid: ALICE_UID,
    editorName: "Alice",
    changeSummary: "Updated box price from 120 to 150 BDT",
    previousBoxPrice: 120.0,
    newBoxPrice: 150.0,
    previousPiecesPerBox: 10,
    newPiecesPerBox: 10,
    previousPricePerPiece: 12.0,
    newPricePerPiece: 15.0,
    visibility: "community",
    editedAt: editNow,
  });
  await assertSucceeds(editBatch.commit());

  // Unverified admin email spoof must fail
  const spoofAdminDb = testEnv.authenticatedContext(BOB_UID, { email: ADMIN_EMAIL, email_verified: false }).firestore();
  await assertFails(spoofAdminDb.collection("medicines").doc("med_1").delete());

  // Verified admin email can update/delete
  const realAdminDb = testEnv.authenticatedContext(BOB_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  await assertSucceeds(realAdminDb.collection("medicines").doc("med_1").delete());
});

test("Suggestions & Bookmarks: community suggestion creation and owner resolution; personal bookmarks", async () => {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("medicines").doc("med_1").set(
      buildMedicineCreatePayload(ALICE_UID, "Napa", NORM_KEY_1, now)
    );
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Bob submits suggestion for Alice's medicine
  await assertSucceeds(
    bobDb.collection("medicines").doc("med_1").collection("suggestions").doc("sug_1").set({
      medicineId: "med_1",
      medicineOwnerUid: ALICE_UID,
      authorUid: BOB_UID,
      authorName: "Bob",
      proposedBoxPrice: 140.0,
      proposedPiecesPerBox: 10,
      proposedPricePerPiece: 14.0,
      note: "Updated MRP on latest pharmacy pack",
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice (owner) can apply/dismiss suggestion; Bob cannot mark his own suggestion APPLIED
  await assertFails(
    bobDb.collection("medicines").doc("med_1").collection("suggestions").doc("sug_1").update({
      status: "APPLIED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("medicines").doc("med_1").collection("suggestions").doc("sug_1").update({
      status: "APPLIED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob's private bookmarks
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("bookmarks").doc("med_1").set({
      medicineId: "med_1",
      medicineName: "Napa",
      genericName: "Paracetamol",
      strength: "500 mg",
      category: "Tablet",
      createdAt: now,
    })
  );
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).collection("bookmarks").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("bookmarks").get());
});
