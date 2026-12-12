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

function clubPayload(uid) {
  const ts = new Date(Date.now() - 5000);
  return {
    userId: uid,
    clubName: "سترايك إف سي",
    managerName: "يوسف",
    coins: 150000,
    gems: 1200,
    formation: "4-3-3",
    clubMatchesPlayed: 0,
    clubWins: 0,
    createdAt: ts,
    updatedAt: ts,
  };
}

function squadPlayerPayload(uid) {
  const ts = new Date(Date.now() - 5000);
  return {
    userId: uid,
    name: "محمد صلاح",
    position: "RW",
    nation: "مصر",
    club: "ليفربول",
    ovr: 91,
    pot: 91,
    pac: 90,
    sho: 89,
    pas: 85,
    dri: 90,
    def: 45,
    phy: 78,
    rarity: "TOTW",
    marketValueEur: 65000000,
    starter: true,
    slotIndex: 10,
    createdAt: ts,
    updatedAt: ts,
  };
}

function careerPayload(uid) {
  const ts = new Date(Date.now() - 5000);
  return {
    userId: uid,
    playerName: "يوسف النجم",
    playerPosition: "ST",
    playerNumber: 10,
    playerClub: "سترايك إف سي",
    playerOvr: 74,
    playerMarketValueEur: 8500000,
    maverickPoints: 120,
    virtuosoPoints: 100,
    heartbeatPoints: 110,
    playerMatches: 0,
    playerGoals: 0,
    playerAssists: 0,
    managedClub: "سترايك إف سي",
    transferBudgetEur: 85000000,
    wageBudgetEur: 1200000,
    currentMonth: 7,
    seasonYear: 2026,
    leagueWins: 0,
    leagueDraws: 0,
    leagueLosses: 0,
    goalsFor: 0,
    goalsAgainst: 0,
    leaguePoints: 0,
    createdAt: ts,
    updatedAt: ts,
  };
}

function youthPayload(uid) {
  const ts = new Date(Date.now() - 5000);
  return {
    userId: uid,
    name: "كريم السيد",
    age: 16,
    position: "CAM",
    nation: "مصر",
    scoutRegion: "مصر وشمال أفريقيا",
    ovr: 63,
    potMin: 80,
    potMax: 92,
    marketValueEur: 1400000,
    promoted: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user cannot read or write any club data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(clubPayload(ALICE_UID)));
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("squadPlayers").get()
  );
});

test("Owner can create & update ClubProfile, SquadPlayer, CareerState, YouthProspect", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(clubPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      formation: "4-4-2",
      coins: 165000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("squadPlayers").doc("p1").set(squadPlayerPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("squadPlayers").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("careerState").doc("main").set(careerPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("careerState").doc("main").update({
      maverickPoints: 160,
      currentMonth: 8,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("youthProspects").doc("y1").set(youthPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("youthProspects").doc("y1").update({
      ovr: 65,
      promoted: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Rejects @DocumentId id injection, immutable createdAt mutation, future timestamps, and ghost fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(clubPayload(ALICE_UID)));

  // Reject ghost field on create
  const badSquad = squadPlayerPayload(ALICE_UID);
  badSquad.id = "p_bad";
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("squadPlayers").doc("p_bad").set(badSquad)
  );

  // Reject immutable createdAt update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 999,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation: Bob cannot read or write Alice's collections", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set(clubPayload(ALICE_UID));
    await ctx.firestore().collection("users").doc(ALICE_UID).collection("careerState").doc("main").set(careerPayload(ALICE_UID));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ coins: 0, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("careerState").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("youthProspects").doc("y2").set(youthPayload(ALICE_UID)));

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const retiredDoc = {
    userId: ALICE_UID,
    name: "فيرجيل فان دايك",
    position: "CB",
    nation: "هولندا",
    ageAtRetirement: 36,
    finalOvr: 84,
    retiredYear: 2029,
    legacyNote: "اعتزل بعد مسيرة أسطورية مع النادي",
    createdAt: new Date(Date.now() - 2000),
    updatedAt: new Date(Date.now() - 2000),
  };
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("retiredPlayers").doc("r1").set(retiredDoc));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("retiredPlayers").get());
});
