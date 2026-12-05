const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_buyer_1";
const BOB_UID = "bob_seller_2";
const ADMIN_UID = "admin_owner_9";
const ADMIN_EMAIL = "asissamrat25@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    fullName: "Ramesh Kumar",
    phone: "9876543210",
    email: "ramesh@example.com",
    district: "पटना",
    userRole: "BOTH",
    address: "Saguna More, Danapur",
    about: "Looking for 2 kattha plot",
    createdAt: now,
    updatedAt: now,
  };
}

function validProperty(sellerId, status = "PENDING", now = new Date(Date.now() - 2000)) {
  return {
    sellerId,
    title: "Saguna More Main Road Plot",
    propertyType: "आवासीय प्लॉट",
    facing: "पूरब मुखी",
    district: "पटना",
    subdivision: "दानापुर",
    block: "दानापुर",
    mauja: "सगुना",
    khata: "118",
    khesra: "452",
    areaText: "2 कट्ठा",
    priceText: "₹45,00,000",
    priceNumeric: 4500000,
    negotiable: true,
    roadDistance: "200 मीटर",
    roadType: "पक्की सड़क",
    roadWidth: "20 फीट",
    pathAccess: "पक्का रास्ता",
    landmark: "Saguna More 1 km",
    amenities: ["बिजली कनेक्शन", "पानी / बोरिंग"],
    boundaryNorth: "Road",
    boundarySouth: "Plot",
    boundaryEast: "House",
    boundaryWest: "Lane",
    notes: "Clear Jamabandi updated",
    mapLink: "https://maps.google.com/?q=25.61,85.05",
    sellerName: "Bob Seller",
    sellerPhone: "9876543210",
    status,
    rejectReason: "",
    verifiedChecksCount: 0,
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("properties").where("status", "==", "VERIFIED").get());
  await assertFails(unauthDb.collection("properties").doc("prop_1").set(validProperty(BOB_UID)));
  await assertFails(unauthDb.collection("leads").where("buyerId", "==", ALICE_UID).get());
});

test("UserProfile: owner can create/read/update own profile; cross-user PII access denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update allowed fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      userRole: "BUYER",
      about: "Updated buyer budget",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field & immutable field blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user PII read/list denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
});

test("SavedProperties subcollection: isolated strictly to owning user", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("savedProperties")
      .doc("prop_101")
      .set({
        propertyId: "prop_101",
        propertyTitle: "Saguna Plot",
        district: "पटना",
        priceText: "₹45,00,000",
        areaText: "2 कट्ठा",
        savedAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedProperties").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("savedProperties").get()
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("savedProperties")
      .doc("prop_101")
      .delete()
  );
});

test("Properties: seller creates PENDING listing, cannot self-verify; verified admin approves; buyer lists VERIFIED", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const realAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  // Seller cannot self-verify on create
  await assertFails(
    bobDb.collection("properties").doc("prop_bad").set(validProperty(BOB_UID, "VERIFIED"))
  );

  // Seller creates PENDING listing
  await assertSucceeds(
    bobDb.collection("properties").doc("prop_1").set(validProperty(BOB_UID, "PENDING"))
  );

  // Seller can query own listings
  await assertSucceeds(
    bobDb.collection("properties").where("sellerId", "==", BOB_UID).get()
  );

  // Buyer cannot read PENDING property or do unfiltered list
  await assertFails(aliceDb.collection("properties").doc("prop_1").get());
  await assertFails(aliceDb.collection("properties").get());

  // Seller cannot self-approve via update
  await assertFails(
    bobDb.collection("properties").doc("prop_1").update({
      status: "VERIFIED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Unverified email spoofing admin fails
  await assertFails(
    spoofAdminDb.collection("properties").doc("prop_1").update({
      status: "VERIFIED",
      verifiedChecksCount: 6,
      rejectReason: "",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Verified admin approves
  await assertSucceeds(
    realAdminDb.collection("properties").doc("prop_1").update({
      status: "VERIFIED",
      verifiedChecksCount: 6,
      rejectReason: "",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Buyer can now query VERIFIED listings & read prop_1
  await assertSucceeds(
    aliceDb.collection("properties").where("status", "==", "VERIFIED").get()
  );
  await assertSucceeds(aliceDb.collection("properties").doc("prop_1").get());

  // Seller can mark VERIFIED listing as SOLD (terminal), then cannot edit
  await assertSucceeds(
    bobDb.collection("properties").doc("prop_1").update({
      status: "SOLD",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("properties").doc("prop_1").update({
      title: "Edit after SOLD",
      updatedAt: new Date(Date.now() - 400),
    })
  );
});

test("BuyerLeads: buyer creates inquiry on existing property; scoped to buyer, seller, and admin", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const realAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("properties").doc("prop_live").set(validProperty(BOB_UID, "VERIFIED"));
  });

  const now = new Date(Date.now() - 1000);

  // Valid lead succeeds
  await assertSucceeds(
    aliceDb.collection("leads").doc("lead_1").set({
      buyerId: ALICE_UID,
      sellerId: BOB_UID,
      propertyId: "prop_live",
      propertyTitle: "Saguna More Main Road Plot",
      buyerName: "Alice Buyer",
      buyerPhone: "9123456789",
      message: "Interested in site visit this Sunday",
      status: "NEW",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Orphaned propertyId fails
  await assertFails(
    aliceDb.collection("leads").doc("lead_orphan").set({
      buyerId: ALICE_UID,
      sellerId: BOB_UID,
      propertyId: "nonexistent_prop",
      propertyTitle: "Ghost",
      buyerName: "Alice Buyer",
      buyerPhone: "9123456789",
      message: "Hi",
      status: "NEW",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Buyer queries own sent leads; Seller queries received leads; Admin queries all leads
  await assertSucceeds(aliceDb.collection("leads").where("buyerId", "==", ALICE_UID).get());
  await assertSucceeds(bobDb.collection("leads").where("sellerId", "==", BOB_UID).get());
  await assertSucceeds(realAdminDb.collection("leads").get());

  // Seller updates lead status to CONTACTED
  await assertSucceeds(
    bobDb.collection("leads").doc("lead_1").update({
      status: "CONTACTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Unfiltered lead query by regular user fails
  await assertFails(aliceDb.collection("leads").get());
});
