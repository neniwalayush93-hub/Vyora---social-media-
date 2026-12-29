package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class VyoraRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    // ---- Profile ----
    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else {
                    null
                }
            }
            .catch { error ->
                rethrowIfCancelled(error, OperationType.GET, "users/$userId")
                throw error
            }

    fun observePublicUsers(): Flow<List<UserProfile>> =
        db.collection("users")
            .whereEqualTo("visibility", "public")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                rethrowIfCancelled(error, OperationType.LIST, "users")
                throw error
            }

    suspend fun ensureUserProfile(
        displayName: String,
        handle: String
    ): Result<Unit> = runSafe(OperationType.CREATE, "users") {
        val uid = requireUserId()
        val ref = db.collection("users").document(uid)
        val snap = ref.get().await()
        if (!snap.exists()) {
            val safeName = displayName.trim().ifBlank { "Vyora Creator" }.take(60)
            val safeHandle = handle.trim()
                .lowercase()
                .replace(Regex("[^a-z0-9_.]"), "_")
                .ifBlank { "vyora_${uid.take(6).lowercase()}" }
                .take(40)
            val payload = mapOf(
                "userId" to uid,
                "displayName" to safeName,
                "handle" to safeHandle,
                "bio" to "Content creator on Vyora. Connect. Create. Share.",
                "location" to "Global",
                "avatarKey" to "studio",
                "passions" to listOf("Music", "Design", "Travel", "Tech"),
                "visibility" to "public",
                "followersCount" to 124L,
                "followingCount" to 38L,
                "likesCount" to 1280L,
                "postsCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
        }
    }

    suspend fun updateProfile(
        displayName: String,
        handle: String,
        bio: String,
        location: String,
        avatarKey: String,
        avatarData: String? = null
    ): Result<Unit> = runSafe(OperationType.UPDATE, "users") {
        val uid = requireUserId()
        val ref = db.collection("users").document(uid)
        val map = mutableMapOf<String, Any>(
            "displayName" to displayName.trim().ifBlank { "Vyora Creator" }.take(60),
            "handle" to handle.trim().lowercase().replace(" ", "_").ifBlank { "vyora_user" }.take(40),
            "bio" to bio.trim().take(240),
            "location" to location.trim().take(80),
            "avatarKey" to avatarKey.take(80),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (!avatarData.isNullOrBlank() && avatarData.length <= 350_000) {
            map["avatarData"] = avatarData
        }
        ref.update(map).await()
    }

    suspend fun updatePassions(passions: List<String>): Result<Unit> =
        runSafe(OperationType.UPDATE, "users") {
            val uid = requireUserId()
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "passions" to passions.take(20),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
        }

    // ---- Posts ----
    fun observePublicPosts(): Flow<List<VyoraPost>> =
        db.collection("posts")
            .whereEqualTo("visibility", "public")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(VyoraPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { error ->
                rethrowIfCancelled(error, OperationType.LIST, "posts")
                throw error
            }

    suspend fun createPost(
        author: UserProfile,
        caption: String,
        location: String,
        mediaType: String,
        mediaKey: String,
        mediaData: String,
        tags: List<String>
    ): Result<String> {
        var path = "posts"
        return try {
            val uid = requireUserId()
            val ref = db.collection("posts").document()
            path = ref.path
            val safeType = if (mediaType in listOf("photo", "video", "reel")) mediaType else "photo"
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "authorName" to author.displayName.ifBlank { "Vyora Creator" }.take(60),
                "authorHandle" to author.handle.ifBlank { "vyora_user" }.take(40),
                "authorAvatarKey" to author.avatarKey.ifBlank { "studio" }.take(80),
                "caption" to caption.trim().take(500),
                "location" to location.trim().take(80),
                "mediaType" to safeType,
                "mediaKey" to mediaKey.ifBlank { "studio" }.take(80),
                "tags" to tags.take(10),
                "visibility" to "public",
                "likesCount" to 0L,
                "commentsCount" to 0L,
                "viewsCount" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (mediaData.isNotBlank() && mediaData.length <= 350_000) {
                payload["mediaData"] = mediaData
            }
            ref.set(payload).await()
            // Best-effort increment author's postsCount
            try {
                db.collection("users").document(uid)
                    .update(
                        mapOf(
                            "postsCount" to FieldValue.increment(1),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            } catch (_: Exception) {
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> =
        runSafe(OperationType.DELETE, "posts/$postId") {
            val uid = requireUserId()
            db.collection("posts").document(postId).delete().await()
            try {
                db.collection("users").document(uid)
                    .update(
                        mapOf(
                            "postsCount" to FieldValue.increment(-1),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            } catch (_: Exception) {
            }
        }

    // ---- Likes / Saves / Follows (user-scoped private state works for ALL posts & creators) ----
    fun observeLikedPostIds(userId: String): Flow<Set<String>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        emitAll(
            db.collection("users").document(uid).collection("liked")
                .snapshots()
                .map { snap -> snap.documents.map { it.id }.toSet() }
                .catch { error ->
                    rethrowIfCancelled(error, OperationType.LIST, "users/$uid/liked")
                    throw error
                }
        )
    }

    fun observeSavedPostIds(userId: String): Flow<Set<String>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        emitAll(
            db.collection("users").document(uid).collection("saved")
                .snapshots()
                .map { snap -> snap.documents.map { it.id }.toSet() }
                .catch { error ->
                    rethrowIfCancelled(error, OperationType.LIST, "users/$uid/saved")
                    throw error
                }
        )
    }

    fun observeFollowingIds(userId: String): Flow<Set<String>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        emitAll(
            db.collection("users").document(uid).collection("following")
                .snapshots()
                .map { snap -> snap.documents.map { it.id }.toSet() }
                .catch { error ->
                    rethrowIfCancelled(error, OperationType.LIST, "users/$uid/following")
                    throw error
                }
        )
    }

    suspend fun toggleLike(post: FeedItemUi, currentlyLiked: Boolean): Result<Unit> =
        runSafe(OperationType.WRITE, "users/liked/${post.id}") {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("liked").document(post.id)
            if (currentlyLiked) {
                ref.delete().await()
                if (post.isRemote && post.likesCount > 0L) {
                    db.collection("posts").document(post.id)
                        .update(
                            mapOf(
                                "likesCount" to FieldValue.increment(-1),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                }
            } else {
                ref.set(
                    mapOf(
                        "postId" to post.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                if (post.isRemote) {
                    db.collection("posts").document(post.id)
                        .update(
                            mapOf(
                                "likesCount" to FieldValue.increment(1),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                }
            }
        }

    suspend fun toggleSave(postId: String, currentlySaved: Boolean): Result<Unit> =
        runSafe(OperationType.WRITE, "users/saved/$postId") {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("saved").document(postId)
            if (currentlySaved) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "postId" to postId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }

    suspend fun toggleFollow(
        target: CreatorInfo,
        currentlyFollowing: Boolean
    ): Result<Unit> = runSafe(OperationType.WRITE, "users/following/${target.id}") {
        val uid = requireUserId()
        val ref = db.collection("users").document(uid).collection("following").document(target.id)
        if (currentlyFollowing) {
            ref.delete().await()
            if (!target.isCurated) {
                db.collection("users").document(target.id)
                    .update(
                        mapOf(
                            "followersCount" to FieldValue.increment(-1),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            }
            try {
                db.collection("users").document(uid)
                    .update(
                        mapOf(
                            "followingCount" to FieldValue.increment(-1),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            } catch (_: Exception) {
            }
        } else {
            ref.set(
                mapOf(
                    "targetUserId" to target.id,
                    "targetName" to target.displayName.take(60),
                    "targetHandle" to target.handle.take(40),
                    "targetAvatarKey" to target.avatarKey.take(80),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (!target.isCurated) {
                db.collection("users").document(target.id)
                    .update(
                        mapOf(
                            "followersCount" to FieldValue.increment(1),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            }
            try {
                db.collection("users").document(uid)
                    .update(
                        mapOf(
                            "followingCount" to FieldValue.increment(1),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            } catch (_: Exception) {
            }
        }
    }

    // ---- Comments ----
    fun observeComments(postId: String): Flow<List<VyoraComment>> =
        db.collection("posts").document(postId).collection("comments")
            .whereEqualTo("postId", postId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(VyoraComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { error ->
                rethrowIfCancelled(error, OperationType.LIST, "posts/$postId/comments")
                throw error
            }

    suspend fun addComment(
        postId: String,
        isRemotePost: Boolean,
        author: UserProfile,
        text: String
    ): Result<Unit> = runSafe(OperationType.CREATE, "posts/$postId/comments") {
        val uid = requireUserId()
        val trimmed = text.trim()
        require(trimmed.isNotEmpty() && trimmed.length <= 400) { "Comment must be 1..400 characters" }
        val ref = db.collection("posts").document(postId).collection("comments").document()
        ref.set(
            mapOf(
                "postId" to postId,
                "userId" to uid,
                "authorName" to author.displayName.ifBlank { "Vyora Creator" }.take(60),
                "authorHandle" to author.handle.ifBlank { "vyora_user" }.take(40),
                "authorAvatarKey" to author.avatarKey.ifBlank { "studio" }.take(80),
                "text" to trimmed,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        if (isRemotePost) {
            try {
                db.collection("posts").document(postId)
                    .update(
                        mapOf(
                            "commentsCount" to FieldValue.increment(1),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            } catch (_: Exception) {
            }
        }
    }

    // ---- Stories ----
    fun observeStories(): Flow<List<VyoraStory>> =
        db.collection("stories")
            .whereEqualTo("visibility", "public")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(VyoraStory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .catch { error ->
                rethrowIfCancelled(error, OperationType.LIST, "stories")
                throw error
            }

    suspend fun createStory(
        author: UserProfile,
        mediaKey: String,
        mediaData: String,
        caption: String
    ): Result<Unit> = runSafe(OperationType.CREATE, "stories") {
        val uid = requireUserId()
        val ref = db.collection("stories").document()
        val payload = mutableMapOf<String, Any>(
            "userId" to uid,
            "authorName" to author.displayName.ifBlank { "Vyora Creator" }.take(60),
            "authorHandle" to author.handle.ifBlank { "vyora_user" }.take(40),
            "authorAvatarKey" to author.avatarKey.ifBlank { "studio" }.take(80),
            "mediaKey" to mediaKey.ifBlank { "campfire" }.take(80),
            "caption" to caption.trim().take(200),
            "visibility" to "public",
            "likesCount" to 0L,
            "viewsCount" to 1L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (mediaData.isNotBlank() && mediaData.length <= 350_000) {
            payload["mediaData"] = mediaData
        }
        ref.set(payload).await()
    }

    // ---- Notifications ----
    fun observeNotifications(userId: String): Flow<List<VyoraNotification>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VyoraNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    rethrowIfCancelled(error, OperationType.LIST, "users/$uid/notifications")
                    throw error
                }
        )
    }

    suspend fun markNotificationRead(notifId: String): Result<Unit> =
        runSafe(OperationType.UPDATE, "users/notifications/$notifId") {
            val uid = requireUserId()
            db.collection("users").document(uid).collection("notifications")
                .document(notifId)
                .update(mapOf("read" to true))
                .await()
        }

    // ---- Direct Messages ----
    fun observeConversations(userId: String): Flow<List<VyoraConversation>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        emitAll(
            db.collection("conversations")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(VyoraConversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    rethrowIfCancelled(error, OperationType.LIST, "conversations")
                    throw error
                }
        )
    }

    fun observeMessages(convId: String, userId: String): Flow<List<VyoraMessage>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        emitAll(
            db.collection("conversations").document(convId).collection("messages")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(VyoraMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    rethrowIfCancelled(error, OperationType.LIST, "conversations/$convId/messages")
                    throw error
                }
        )
    }

    suspend fun sendMessage(
        peer: CreatorInfo,
        senderName: String,
        text: String
    ): Result<String> {
        var path = "conversations"
        return try {
            val uid = requireUserId()
            val trimmed = text.trim()
            require(trimmed.isNotEmpty() && trimmed.length <= 1000) { "Message must be 1..1000 characters" }
            val convId = deterministicConvId(uid, peer.id)
            val participants = if (peer.isCurated) listOf(uid) else listOf(uid, peer.id).sorted()
            val convRef = db.collection("conversations").document(convId)
            path = convRef.path
            val convSnap = convRef.get().await()
            if (!convSnap.exists()) {
                convRef.set(
                    mapOf(
                        "participantUids" to participants,
                        "peerId" to peer.id,
                        "peerName" to peer.displayName.take(60),
                        "peerHandle" to peer.handle.take(40),
                        "peerAvatarKey" to peer.avatarKey.take(80),
                        "lastMessage" to trimmed.take(500),
                        "lastSenderId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                convRef.update(
                    mapOf(
                        "lastMessage" to trimmed.take(500),
                        "lastSenderId" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            val msgRef = convRef.collection("messages").document()
            msgRef.set(
                mapOf(
                    "conversationId" to convId,
                    "participantUids" to participants,
                    "senderId" to uid,
                    "senderName" to senderName.ifBlank { "You" }.take(60),
                    "text" to trimmed,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(convId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun deterministicConvId(uidA: String, uidB: String): String {
        val sorted = listOf(uidA, uidB).sorted()
        return "${sorted[0]}__${sorted[1]}"
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .take(120)
    }

    private fun rethrowIfCancelled(error: Throwable, op: OperationType, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val toLog = firestoreError ?: (error as? Exception)
        if (toLog != null && auth.currentUser != null) {
            handleFirestoreError(toLog, op, path)
        }
    }

    private suspend fun runSafe(
        op: OperationType,
        path: String,
        block: suspend () -> Unit
    ): Result<Unit> = try {
        block()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, op, path)
        Result.failure(e)
    }
}
