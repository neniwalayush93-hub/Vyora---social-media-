package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CreatorInfo
import com.example.data.FeedItemUi
import com.example.data.StoryItemUi
import com.example.data.UserProfile
import com.example.data.VyoraCatalog
import com.example.data.VyoraComment
import com.example.data.VyoraConversation
import com.example.data.VyoraMessage
import com.example.data.VyoraNotification
import com.example.data.VyoraPost
import com.example.data.VyoraRepository
import com.example.data.VyoraStory
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class VyoraViewModel(
    private val repository: VyoraRepository,
    val currentUserId: String,
    initialDisplayName: String,
    initialHandle: String
) : ViewModel() {

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _seenStoryIds = MutableStateFlow<Set<String>>(emptySet())
    val seenStoryIds: StateFlow<Set<String>> = _seenStoryIds.asStateFlow()

    private val _localReadNotifIds = MutableStateFlow<Set<String>>(emptySet())
    private val _activeCommentsPostId = MutableStateFlow<String?>(null)
    private val _activeChatPeer = MutableStateFlow<CreatorInfo?>(null)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchFilter = MutableStateFlow("All") // All, Photo, Video, Reel, or Passion tag
    val searchFilter: StateFlow<String> = _searchFilter.asStateFlow()

    private val _isPublishing = MutableStateFlow(false)
    val isPublishing: StateFlow<Boolean> = _isPublishing.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(
                displayName = initialDisplayName,
                handle = initialHandle
            )
        }
    }

    val userProfile: StateFlow<UserProfile> = repository.observeUserProfile(currentUserId)
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(null)
        }
        .combine(flowOf(Unit)) { profile, _ ->
            profile ?: UserProfile(
                userId = currentUserId,
                displayName = initialDisplayName.ifBlank { "Vyora Creator" },
                handle = initialHandle.ifBlank { "vyora_${currentUserId.take(6).lowercase()}" },
                bio = "Content creator on Vyora. Connect. Create. Share.",
                location = "Global",
                avatarKey = "studio",
                passions = listOf("Music", "Design", "Travel", "Tech"),
                followersCount = 124L,
                followingCount = 38L,
                likesCount = 1280L,
                postsCount = 0L
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UserProfile(
                userId = currentUserId,
                displayName = initialDisplayName.ifBlank { "Vyora Creator" },
                handle = initialHandle.ifBlank { "vyora_user" },
                bio = "Content creator on Vyora. Connect. Create. Share.",
                location = "Global",
                avatarKey = "studio",
                passions = listOf("Music", "Design", "Travel", "Tech")
            )
        )

    private val remotePosts: StateFlow<List<VyoraPost>> = repository.observePublicPosts()
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    private val remoteStories: StateFlow<List<VyoraStory>> = repository.observeStories()
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    private val publicUsers: StateFlow<List<UserProfile>> = repository.observePublicUsers()
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val likedPostIds: StateFlow<Set<String>> = repository.observeLikedPostIds(currentUserId)
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptySet())

    val savedPostIds: StateFlow<Set<String>> = repository.observeSavedPostIds(currentUserId)
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptySet())

    val followingIds: StateFlow<Set<String>> = repository.observeFollowingIds(currentUserId)
        .catch { error ->
            unwrapFirestoreOrRethrow(error)
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptySet())

    val feedPosts: StateFlow<List<FeedItemUi>> = combine(
        remotePosts,
        likedPostIds,
        savedPostIds
    ) { remote, liked, saved ->
        val remoteItems = remote.map { post ->
            FeedItemUi(
                id = post.id,
                userId = post.userId,
                authorName = post.authorName,
                authorHandle = post.authorHandle,
                authorAvatarKey = post.authorAvatarKey,
                caption = post.caption,
                location = post.location,
                mediaType = post.mediaType,
                mediaKey = post.mediaKey,
                mediaData = post.mediaData,
                tags = post.tags,
                likesCount = post.likesCount,
                commentsCount = post.commentsCount,
                viewsCount = post.viewsCount,
                createdAtMillis = post.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                isRemote = true,
                isLiked = post.id in liked,
                isSaved = post.id in saved
            )
        }
        val curatedItems = VyoraCatalog.curatedPosts.map { post ->
            val bonusLike = if (post.id in liked) 1L else 0L
            post.copy(
                likesCount = post.likesCount + bonusLike,
                isLiked = post.id in liked,
                isSaved = post.id in saved
            )
        }
        remoteItems + curatedItems
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = VyoraCatalog.curatedPosts
    )

    val stories: StateFlow<List<StoryItemUi>> = combine(
        remoteStories,
        _seenStoryIds
    ) { remote, seen ->
        val mappedRemote = remote.map { st ->
            StoryItemUi(
                id = st.id,
                userId = st.userId,
                authorName = st.authorName,
                authorHandle = st.authorHandle,
                authorAvatarKey = st.authorAvatarKey,
                mediaKey = st.mediaKey,
                mediaData = st.mediaData,
                caption = st.caption,
                likesCount = st.likesCount,
                viewsCount = st.viewsCount,
                isSeen = st.id in seen,
                isRemote = true
            )
        }
        val curated = VyoraCatalog.curatedStories.map { st ->
            st.copy(isSeen = st.id in seen)
        }
        mappedRemote + curated
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = VyoraCatalog.curatedStories
    )

    val allCreators: StateFlow<List<CreatorInfo>> = publicUsers
        .combine(followingIds) { users, following ->
            val remoteCreators = users
                .filter { it.userId != currentUserId }
                .map { u ->
                    CreatorInfo(
                        id = u.userId,
                        displayName = u.displayName,
                        handle = u.handle,
                        bio = u.bio,
                        location = u.location,
                        avatarKey = u.avatarKey,
                        followersCount = u.followersCount,
                        followingCount = u.followingCount,
                        likesCount = u.likesCount,
                        isLive = false,
                        isCurated = false,
                        passions = u.passions
                    )
                }
            val curated = VyoraCatalog.curatedCreators.map { c ->
                val bonusFollower = if (c.id in following) 1L else 0L
                c.copy(followersCount = c.followersCount + bonusFollower)
            }
            remoteCreators + curated
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = VyoraCatalog.curatedCreators
        )

    val notifications: StateFlow<List<VyoraNotification>> = combine(
        repository.observeNotifications(currentUserId)
            .catch { error ->
                unwrapFirestoreOrRethrow(error)
                emit(emptyList())
            },
        _localReadNotifIds
    ) { remote, localRead ->
        val merged = remote + VyoraCatalog.seedNotifications(currentUserId)
        merged.map { n ->
            if (n.id in localRead) n.copy(read = true) else n
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = VyoraCatalog.seedNotifications(currentUserId)
    )

    val unreadNotificationCount: StateFlow<Int> = notifications
        .combine(flowOf(Unit)) { list, _ -> list.count { !it.read } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), 2)

    val conversations: StateFlow<List<VyoraConversation>> =
        repository.observeConversations(currentUserId)
            .catch { error ->
                unwrapFirestoreOrRethrow(error)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val activeComments: StateFlow<List<VyoraComment>> = _activeCommentsPostId
        .flatMapLatest { postId ->
            if (postId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                val curated = VyoraCatalog.curatedComments[postId].orEmpty()
                repository.observeComments(postId)
                    .catch { error ->
                        unwrapFirestoreOrRethrow(error)
                        emit(emptyList())
                    }
                    .combine(flowOf(curated)) { remote, seed -> seed + remote }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val activeMessages: StateFlow<List<VyoraMessage>> = _activeChatPeer
        .flatMapLatest { peer ->
            if (peer == null) {
                flowOf(emptyList())
            } else {
                val convId = repository.deterministicConvId(currentUserId, peer.id)
                repository.observeMessages(convId, currentUserId)
                    .catch { error ->
                        unwrapFirestoreOrRethrow(error)
                        emit(emptyList())
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    // ---- Actions ----
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSearchFilter(filter: String) {
        _searchFilter.value = filter
    }

    fun openComments(postId: String?) {
        _activeCommentsPostId.value = postId
    }

    fun openChatWith(peer: CreatorInfo?) {
        _activeChatPeer.value = peer
    }

    fun markStorySeen(storyId: String) {
        _seenStoryIds.value = _seenStoryIds.value + storyId
    }

    fun toggleLike(post: FeedItemUi) {
        viewModelScope.launch {
            val res = repository.toggleLike(post, post.isLiked)
            if (res.isFailure) {
                emitToast("Couldn't update like right now")
            }
        }
    }

    fun toggleSave(post: FeedItemUi) {
        viewModelScope.launch {
            val res = repository.toggleSave(post.id, post.isSaved)
            if (res.isSuccess) {
                emitToast(if (post.isSaved) "Removed from Saved" else "Saved to your collection")
            } else {
                emitToast("Couldn't update bookmark")
            }
        }
    }

    fun toggleFollow(creator: CreatorInfo) {
        val isFollowing = creator.id in followingIds.value
        viewModelScope.launch {
            val res = repository.toggleFollow(creator, isFollowing)
            if (res.isSuccess) {
                emitToast(if (isFollowing) "Unfollowed ${creator.displayName}" else "Following ${creator.displayName}")
            } else {
                emitToast("Couldn't update follow status")
            }
        }
    }

    fun publishPost(
        caption: String,
        location: String,
        mediaType: String,
        mediaKey: String,
        mediaData: String,
        tags: List<String>,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isPublishing.value = true
            val res = repository.createPost(
                author = userProfile.value,
                caption = caption,
                location = location,
                mediaType = mediaType,
                mediaKey = mediaKey,
                mediaData = mediaData,
                tags = tags
            )
            _isPublishing.value = false
            if (res.isSuccess) {
                emitToast("Published to Vyora!")
                onDone()
            } else {
                emitToast("Failed to publish post. Try again.")
            }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            val res = repository.deletePost(postId)
            if (res.isSuccess) emitToast("Post deleted")
            else emitToast("Couldn't delete post")
        }
    }

    fun publishStory(
        mediaKey: String,
        mediaData: String,
        caption: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isPublishing.value = true
            val res = repository.createStory(
                author = userProfile.value,
                mediaKey = mediaKey,
                mediaData = mediaData,
                caption = caption
            )
            _isPublishing.value = false
            if (res.isSuccess) {
                emitToast("Story shared!")
                onDone()
            } else {
                emitToast("Failed to share story.")
            }
        }
    }

    fun addComment(post: FeedItemUi, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val res = repository.addComment(
                postId = post.id,
                isRemotePost = post.isRemote,
                author = userProfile.value,
                text = text
            )
            if (res.isFailure) {
                emitToast("Couldn't post comment")
            }
        }
    }

    fun sendMessage(peer: CreatorInfo, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val res = repository.sendMessage(
                peer = peer,
                senderName = userProfile.value.displayName,
                text = text
            )
            if (res.isFailure) {
                emitToast("Couldn't send message")
            }
        }
    }

    fun saveProfile(
        displayName: String,
        handle: String,
        bio: String,
        location: String,
        avatarKey: String,
        avatarData: String?,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.updateProfile(
                displayName = displayName,
                handle = handle,
                bio = bio,
                location = location,
                avatarKey = avatarKey,
                avatarData = avatarData
            )
            if (res.isSuccess) {
                emitToast("Profile updated")
                onDone()
            } else {
                emitToast("Couldn't save profile")
            }
        }
    }

    fun togglePassion(passion: String) {
        val current = userProfile.value.passions
        val updated = if (passion in current) {
            current - passion
        } else {
            (current + passion).take(20)
        }
        viewModelScope.launch {
            val res = repository.updatePassions(updated)
            if (res.isFailure) {
                emitToast("Couldn't update passions")
            }
        }
    }

    fun markAllNotificationsRead() {
        val list = notifications.value
        _localReadNotifIds.value = _localReadNotifIds.value + list.map { it.id }
        viewModelScope.launch {
            list.filter { !it.read && !it.id.startsWith("notif_seed_") }.forEach { notif ->
                repository.markNotificationRead(notif.id)
            }
        }
    }

    fun findCreatorById(userId: String): CreatorInfo {
        return allCreators.value.firstOrNull { it.id == userId }
            ?: VyoraCatalog.curatedCreators.firstOrNull { it.id == userId }
            ?: CreatorInfo(
                id = userId,
                displayName = userProfile.value.displayName,
                handle = userProfile.value.handle,
                bio = userProfile.value.bio,
                location = userProfile.value.location,
                avatarKey = userProfile.value.avatarKey,
                followersCount = userProfile.value.followersCount,
                followingCount = userProfile.value.followingCount,
                likesCount = userProfile.value.likesCount,
                isCurated = false,
                passions = userProfile.value.passions
            )
    }

    fun emitToast(msg: String) {
        _toastMessage.tryEmit(msg)
    }

    private fun unwrapFirestoreOrRethrow(error: Throwable) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
