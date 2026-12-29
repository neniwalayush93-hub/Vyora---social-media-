package com.example.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.CreatorInfo
import com.example.data.FeedItemUi
import com.example.data.LiveHighlight
import com.example.data.StoryItemUi
import com.example.data.VyoraRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.components.VyoraBackground
import com.example.ui.components.VyoraBottomNavBar
import com.example.ui.components.VyoraTab
import com.example.ui.screens.ChatThreadScreen
import com.example.ui.screens.CommentsBottomSheet
import com.example.ui.screens.CreateContentSheet
import com.example.ui.screens.CreatorProfileScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.EditProfileSheet
import com.example.ui.screens.FilterSheet
import com.example.ui.screens.LiveViewerSheet
import com.example.ui.screens.MenuSheet
import com.example.ui.screens.MessagesInboxScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OwnProfileScreen
import com.example.ui.screens.ReelsViewerScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.StoryViewerOverlay
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.collectLatest

@Composable
fun VyoraApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            val viewModel: VyoraViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        VyoraViewModel(
                            repository = VyoraRepository(db),
                            currentUserId = user.uid,
                            initialDisplayName = user.displayName ?: "Vyora Creator",
                            initialHandle = (user.email?.substringBefore("@") ?: "vyora_user")
                                .replace(Regex("[^a-zA-Z0-9_.]"), "_")
                        )
                    }
                }
            )
            VyoraMainShell(viewModel = viewModel)
        }
    }
}

private sealed interface VyoraOverlayRoute {
    data object Notifications : VyoraOverlayRoute
    data class CreatorProfile(val userId: String) : VyoraOverlayRoute
    data class Chat(val peer: CreatorInfo) : VyoraOverlayRoute
    data class Reels(val initialPostId: String?) : VyoraOverlayRoute
    data class StoryViewer(val storyId: String) : VyoraOverlayRoute
}

@Composable
private fun VyoraMainShell(viewModel: VyoraViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val posts by viewModel.feedPosts.collectAsStateWithLifecycle()
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    val creators by viewModel.allCreators.collectAsStateWithLifecycle()
    val followingIds by viewModel.followingIds.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchFilter by viewModel.searchFilter.collectAsStateWithLifecycle()
    val activeComments by viewModel.activeComments.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val isPublishing by viewModel.isPublishing.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(VyoraTab.Discover) }
    var overlayRoute by remember { mutableStateOf<VyoraOverlayRoute?>(null) }

    var showCreateSheet by remember { mutableStateOf<String?>(null) } // "Post", "Reel", "Story"
    var commentsPost by remember { mutableStateOf<FeedItemUi?>(null) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var showMenuSheet by remember { mutableStateOf(false) }
    var liveSheetItem by remember { mutableStateOf<LiveHighlight?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.toastMessage.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back handler for secondary overlay screens
    if (overlayRoute != null) {
        BackHandler {
            if (overlayRoute is VyoraOverlayRoute.Chat) viewModel.openChatWith(null)
            overlayRoute = null
        }
    }

    fun sharePost(post: FeedItemUi) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Check out @${post.authorHandle} on Vyora: \"${post.caption}\""
            )
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share via"))
    }

    fun openCreator(userId: String) {
        if (userId == viewModel.currentUserId) {
            overlayRoute = null
            currentTab = VyoraTab.Profile
        } else {
            overlayRoute = VyoraOverlayRoute.CreatorProfile(userId)
        }
    }

    fun openChat(peer: CreatorInfo) {
        viewModel.openChatWith(peer)
        overlayRoute = VyoraOverlayRoute.Chat(peer)
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp)
            )
        }
    ) { _ ->
        VyoraBackground {
            val activeRoute = overlayRoute
            when (activeRoute) {
                is VyoraOverlayRoute.Notifications -> {
                    NotificationsScreen(
                        notifications = notifications,
                        onBack = { overlayRoute = null },
                        onMarkAllRead = { viewModel.markAllNotificationsRead() },
                        onOpenCreator = { openCreator(it) }
                    )
                }

                is VyoraOverlayRoute.CreatorProfile -> {
                    val creator = viewModel.findCreatorById(activeRoute.userId)
                    CreatorProfileScreen(
                        creator = creator,
                        isFollowing = creator.id in followingIds,
                        creatorPosts = posts.filter { it.userId == creator.id },
                        onBack = { overlayRoute = null },
                        onFollowClick = { viewModel.toggleFollow(creator) },
                        onMessageClick = { openChat(creator) },
                        onCopyHandle = { msg -> viewModel.emitToast(msg) },
                        onPostClick = { post ->
                            overlayRoute = VyoraOverlayRoute.Reels(post.id)
                        }
                    )
                }

                is VyoraOverlayRoute.Chat -> {
                    ChatThreadScreen(
                        peer = activeRoute.peer,
                        currentUserId = viewModel.currentUserId,
                        messages = activeMessages,
                        onBack = {
                            viewModel.openChatWith(null)
                            overlayRoute = null
                        },
                        onSendMessage = { msg -> viewModel.sendMessage(activeRoute.peer, msg) },
                        onOpenProfile = { openCreator(activeRoute.peer.id) }
                    )
                }

                is VyoraOverlayRoute.Reels -> {
                    ReelsViewerScreen(
                        reels = posts,
                        initialPostId = activeRoute.initialPostId,
                        followingIds = followingIds,
                        onBack = { overlayRoute = null },
                        onLikeClick = { viewModel.toggleLike(it) },
                        onCommentClick = {
                            commentsPost = it
                            viewModel.openComments(it.id)
                        },
                        onShareClick = { sharePost(it) },
                        onSaveClick = { viewModel.toggleSave(it) },
                        onFollowClick = { uid -> viewModel.toggleFollow(viewModel.findCreatorById(uid)) },
                        onCreatorClick = { openCreator(it) }
                    )
                }

                is VyoraOverlayRoute.StoryViewer -> {
                    StoryViewerOverlay(
                        stories = stories,
                        initialStoryId = activeRoute.storyId,
                        onDismiss = { overlayRoute = null },
                        onStorySeen = { viewModel.markStorySeen(it) },
                        onReplyStory = { story: StoryItemUi, text: String ->
                            val peer = viewModel.findCreatorById(story.userId)
                            viewModel.sendMessage(peer, "Replied to story: $text")
                            viewModel.emitToast("Reply sent to ${story.authorName}")
                        }
                    )
                }

                null -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        when (currentTab) {
                            VyoraTab.Discover -> DiscoverScreen(
                                stories = stories,
                                posts = posts,
                                unreadNotifications = unreadCount,
                                onMenuClick = { showMenuSheet = true },
                                onNotificationsClick = { overlayRoute = VyoraOverlayRoute.Notifications },
                                onAddStoryClick = { showCreateSheet = "Story" },
                                onStoryClick = { story -> overlayRoute = VyoraOverlayRoute.StoryViewer(story.id) },
                                onLikeClick = { viewModel.toggleLike(it) },
                                onCommentClick = {
                                    commentsPost = it
                                    viewModel.openComments(it.id)
                                },
                                onShareClick = { sharePost(it) },
                                onSaveClick = { viewModel.toggleSave(it) },
                                onCreatorClick = { openCreator(it) },
                                onOpenReels = { post -> overlayRoute = VyoraOverlayRoute.Reels(post.id) }
                            )

                            VyoraTab.Search -> SearchScreen(
                                searchQuery = searchQuery,
                                activeFilter = searchFilter,
                                posts = posts,
                                unreadNotifications = unreadCount,
                                onQueryChange = { viewModel.updateSearchQuery(it) },
                                onFilterClick = { showFilterSheet = true },
                                onMenuClick = { showMenuSheet = true },
                                onNotificationsClick = { overlayRoute = VyoraOverlayRoute.Notifications },
                                onLiveClick = { liveSheetItem = it },
                                onLikeClick = { viewModel.toggleLike(it) },
                                onCommentClick = {
                                    commentsPost = it
                                    viewModel.openComments(it.id)
                                },
                                onShareClick = { sharePost(it) },
                                onSaveClick = { viewModel.toggleSave(it) },
                                onCreatorClick = { openCreator(it) },
                                onOpenReels = { post -> overlayRoute = VyoraOverlayRoute.Reels(post.id) }
                            )

                            VyoraTab.Messages -> MessagesInboxScreen(
                                creators = creators,
                                conversations = conversations,
                                onMenuClick = { showMenuSheet = true },
                                onOpenChat = { openChat(it) }
                            )

                            VyoraTab.Profile -> OwnProfileScreen(
                                profile = profile,
                                allPosts = posts,
                                followingCount = followingIds.size,
                                onMenuClick = { showMenuSheet = true },
                                onEditProfileClick = { showEditProfile = true },
                                onTogglePassion = { viewModel.togglePassion(it) },
                                onPostClick = { post -> overlayRoute = VyoraOverlayRoute.Reels(post.id) },
                                onCreateClick = { showCreateSheet = "Post" }
                            )
                        }

                        // Floating Translucent Pill Bottom Navigation Bar
                        VyoraBottomNavBar(
                            currentTab = currentTab,
                            onSelectTab = { currentTab = it },
                            onCreateClick = { showCreateSheet = "Post" },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }

    // ---- Modal Sheets ----
    val postForComments = commentsPost
    if (postForComments != null) {
        CommentsBottomSheet(
            post = postForComments,
            comments = activeComments,
            onDismiss = {
                commentsPost = null
                viewModel.openComments(null)
            },
            onAddComment = { text -> viewModel.addComment(postForComments, text) }
        )
    }

    val createMode = showCreateSheet
    if (createMode != null) {
        CreateContentSheet(
            initialMode = createMode,
            isPublishing = isPublishing,
            onDismiss = { showCreateSheet = null },
            onPublishPost = { caption, location, mediaType, mediaKey, mediaData, tags ->
                viewModel.publishPost(caption, location, mediaType, mediaKey, mediaData, tags) {
                    showCreateSheet = null
                    currentTab = VyoraTab.Discover
                }
            },
            onPublishStory = { mediaKey, mediaData, caption ->
                viewModel.publishStory(mediaKey, mediaData, caption) {
                    showCreateSheet = null
                    currentTab = VyoraTab.Discover
                }
            }
        )
    }

    if (showEditProfile) {
        EditProfileSheet(
            profile = profile,
            onDismiss = { showEditProfile = false },
            onSave = { name, handle, bio, location, avatarKey, avatarData ->
                viewModel.saveProfile(name, handle, bio, location, avatarKey, avatarData) {
                    showEditProfile = false
                }
            }
        )
    }

    if (showFilterSheet) {
        FilterSheet(
            activeFilter = searchFilter,
            onSelectFilter = { viewModel.updateSearchFilter(it) },
            onDismiss = { showFilterSheet = false }
        )
    }

    val activeLive = liveSheetItem
    if (activeLive != null) {
        LiveViewerSheet(
            highlight = activeLive,
            onDismiss = { liveSheetItem = null },
            onOpenCreator = { openCreator(activeLive.creator.id) }
        )
    }

    if (showMenuSheet) {
        MenuSheet(
            profile = profile,
            onDismiss = { showMenuSheet = false },
            onOpenReels = { overlayRoute = VyoraOverlayRoute.Reels(null) },
            onOpenNotifications = { overlayRoute = VyoraOverlayRoute.Notifications },
            onOpenSaved = { currentTab = VyoraTab.Profile },
            onEditProfile = { showEditProfile = true },
            onSignOut = {
                signOutUser(credentialManager, scope)
            }
        )
    }
}
