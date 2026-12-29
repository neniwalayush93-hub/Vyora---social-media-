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

function nowPast(ms = 1000) {
  return new Date(Date.now() - ms);
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("posts").where("visibility", "==", "public").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("stories").where("visibility", "==", "public").get());
  await assertFails(unauth.collection("conversations").where("participantUids", "array-contains", ALICE_UID).get());
});

test("User profile create, update, shadow-field denial, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = nowPast(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Victoria Sen",
      handle: "victoria_sen",
      bio: "Creator & photographer",
      location: "Barcelona, Spain",
      avatarKey: "studio",
      passions: ["Music", "Design", "Tech"],
      visibility: "public",
      followersCount: 10,
      followingCount: 5,
      likesCount: 25,
      postsCount: 2,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Updated bio",
      updatedAt: nowPast(1000),
    })
  );

  // Shadow/ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: nowPast(1000),
    })
  );

  // Bob cannot edit Alice's bio
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      bio: "Hijacked",
      updatedAt: nowPast(1000),
    })
  );

  // Bob can increment followersCount by +1
  await assertSucceeds(
    bobDb.collection("users").doc(ALICE_UID).update({
      followersCount: 11,
      updatedAt: nowPast(1000),
    })
  );

  // Bob cannot jump followersCount by +100
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      followersCount: 111,
      updatedAt: nowPast(500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Bad clock",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Filtered public list succeeds; unfiltered fails
  await assertSucceeds(aliceDb.collection("users").where("visibility", "==", "public").get());
  await assertFails(aliceDb.collection("users").get());
});

test("User private subcollections (saved, liked, following, notifications) are strictly isolated", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved").doc("post_1").set({
      postId: "post_1",
      createdAt: nowPast(2000),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("saved").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saved").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("saved").doc("post_2").set({
      postId: "post_2",
      createdAt: nowPast(2000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("following").doc("creator_1").set({
      targetUserId: "creator_1",
      targetName: "Eleanor Rosie",
      targetHandle: "eleanor_rosie",
      targetAvatarKey: "studio",
      createdAt: nowPast(2000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("following").get());
});

test("Posts & Comments: create, query alignment, like increment, and delete isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = nowPast(10000);

  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").set({
      userId: ALICE_UID,
      authorName: "Victoria Sen",
      authorHandle: "victoria_sen",
      authorAvatarKey: "studio",
      caption: "Golden hour in the city",
      location: "Barcelona",
      mediaType: "photo",
      mediaKey: "city_night",
      tags: ["Travel", "Night"],
      visibility: "public",
      likesCount: 0,
      commentsCount: 0,
      viewsCount: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // @DocumentId `id` rejected inside body
  await assertFails(
    aliceDb.collection("posts").doc("post_bad").set({
      id: "post_bad",
      userId: ALICE_UID,
      authorName: "Victoria Sen",
      authorHandle: "victoria_sen",
      caption: "Bad post",
      mediaType: "photo",
      visibility: "public",
      likesCount: 0,
      commentsCount: 0,
      viewsCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Aligned list succeeds; unfiltered fails
  await assertSucceeds(aliceDb.collection("posts").where("visibility", "==", "public").get());
  await assertFails(aliceDb.collection("posts").get());

  // Bob likes Alice's post (+1)
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").update({
      likesCount: 1,
      updatedAt: nowPast(1000),
    })
  );

  // Bob cannot delete Alice's post
  await assertFails(bobDb.collection("posts").doc("post_1").delete());

  // Bob comments on Alice's post
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").collection("comments").doc("c_1").set({
      postId: "post_1",
      userId: BOB_UID,
      authorName: "Bob",
      authorHandle: "bob_photo",
      text: "Amazing shot!",
      createdAt: nowPast(1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").collection("comments").where("postId", "==", "post_1").get()
  );
});

test("Stories create, aligned query, and delete ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = nowPast(5000);

  await assertSucceeds(
    aliceDb.collection("stories").doc("story_1").set({
      userId: ALICE_UID,
      authorName: "Victoria Sen",
      authorHandle: "victoria_sen",
      mediaKey: "campfire",
      caption: "Evening vibes",
      visibility: "public",
      likesCount: 0,
      viewsCount: 1,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(aliceDb.collection("stories").where("visibility", "==", "public").get());
  await assertFails(bobDb.collection("stories").doc("story_1").delete());
});

test("Conversations and Messages isolate participants strictly", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_789").firestore();
  const created = nowPast(5000);

  await assertSucceeds(
    aliceDb.collection("conversations").doc("conv_ab").set({
      participantUids: [ALICE_UID, BOB_UID],
      peerId: BOB_UID,
      peerName: "Bob",
      peerHandle: "bob_photo",
      lastMessage: "Hey!",
      lastSenderId: ALICE_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("conversations").doc("conv_ab").collection("messages").doc("msg_1").set({
      conversationId: "conv_ab",
      participantUids: [ALICE_UID, BOB_UID],
      senderId: ALICE_UID,
      senderName: "Alice",
      text: "Hey Bob!",
      createdAt: nowPast(2000),
    })
  );

  await assertSucceeds(
    bobDb.collection("conversations").where("participantUids", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("conversations").doc("conv_ab").collection("messages")
      .where("participantUids", "array-contains", BOB_UID).get()
  );

  // Charlie cannot read Alice & Bob's conversation or messages
  await assertFails(charlieDb.collection("conversations").doc("conv_ab").get());
  await assertFails(charlieDb.collection("conversations").doc("conv_ab").collection("messages").doc("msg_1").get());
  await assertFails(charlieDb.collection("conversations").doc("conv_ab").collection("messages").get());
  await assertFails(
    charlieDb.collection("conversations").doc("conv_ab").collection("messages")
      .where("participantUids", "array-contains", ALICE_UID).get()
  );
});
