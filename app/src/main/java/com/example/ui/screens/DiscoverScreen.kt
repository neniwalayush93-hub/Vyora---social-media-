package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FeedItemUi
import com.example.data.StoryItemUi
import com.example.ui.components.AvatarRing
import com.example.ui.components.GlassCircleButton
import com.example.ui.components.VyoraMediaImage
import com.example.ui.components.formatCompactCount
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.VyoraAccentGradient
import com.example.ui.theme.VyoraCardBorder
import com.example.ui.theme.VyoraHotPink
import com.example.ui.theme.VyoraMediaScrimBottom
import com.example.ui.theme.VyoraMediaScrimTop
import com.example.ui.theme.VyoraTextPrimary
import com.example.ui.theme.VyoraTextSecondary
import kotlinx.coroutines.delay

@Composable
fun DiscoverScreen(
    stories: List<StoryItemUi>,
    posts: List<FeedItemUi>,
    unreadNotifications: Int,
    onMenuClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onAddStoryClick: () -> Unit,
    onStoryClick: (StoryItemUi) -> Unit,
    onLikeClick: (FeedItemUi) -> Unit,
    onCommentClick: (FeedItemUi) -> Unit,
    onShareClick: (FeedItemUi) -> Unit,
    onSaveClick: (FeedItemUi) -> Unit,
    onCreatorClick: (String) -> Unit,
    onOpenReels: (FeedItemUi) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("discover_feed_list"),
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top Header: Menu | Discover | Bell (matches mockup 1 Screen 1)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCircleButton(
                    icon = Icons.Rounded.Menu,
                    contentDescription = "Open menu",
                    onClick = onMenuClick,
                    tag = "discover_menu_button"
                )
                Text(
                    text = "Discover",
                    style = MaterialTheme.typography.headlineSmall,
                    color = VyoraTextPrimary
                )
                GlassCircleButton(
                    icon = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    showBadge = unreadNotifications > 0,
                    onClick = onNotificationsClick,
                    tag = "discover_notifications_button"
                )
            }
        }

        // Stories Strip: + Add Story + gradient story rings
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(68.dp)
                            .clickable(onClick = onAddStoryClick)
                            .testTag("add_story_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(1.5.dp, VyoraCardBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add Story",
                                tint = VyoraTextPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Add Story",
                            style = MaterialTheme.typography.labelSmall,
                            color = VyoraTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                items(stories, key = { it.id }) { story ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(68.dp)
                            .clickable { onStoryClick(story) }
                            .testTag("story_item_${story.id}")
                    ) {
                        AvatarRing(
                            avatarKey = story.authorAvatarKey,
                            avatarData = story.mediaData,
                            contentDescription = "${story.authorName}'s story",
                            size = 60.dp,
                            hasUnseenStory = !story.isSeen
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = story.authorName.substringBefore(" "),
                            style = MaterialTheme.typography.labelSmall,
                            color = VyoraTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Feed Cards matching Discover mockup
        items(posts, key = { it.id }) { post ->
            VyoraFeedCard(
                post = post,
                onLikeClick = { onLikeClick(post) },
                onCommentClick = { onCommentClick(post) },
                onShareClick = { onShareClick(post) },
                onSaveClick = { onSaveClick(post) },
                onCreatorClick = { onCreatorClick(post.userId) },
                onMediaTap = {
                    if (post.mediaType == "reel" || post.mediaType == "video") {
                        onOpenReels(post)
                    }
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
fun VyoraFeedCard(
    post: FeedItemUi,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit,
    onCreatorClick: () -> Unit,
    onMediaTap: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showHeartBurst by remember { mutableStateOf(false) }
    val heartScale by animateFloatAsState(
        targetValue = if (showHeartBurst) 1.25f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "heartBurst"
    )
    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(650L)
            showHeartBurst = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.82f)
            .clip(RoundedCornerShape(26.dp))
            .border(1.dp, VyoraCardBorder.copy(alpha = 0.25f), RoundedCornerShape(26.dp))
            .pointerInput(post.id, post.isLiked) {
                detectTapGestures(
                    onDoubleTap = {
                        showHeartBurst = true
                        if (!post.isLiked) onLikeClick()
                    },
                    onTap = { onMediaTap() }
                )
            }
            .testTag("feed_card_${post.id}")
    ) {
        VyoraMediaImage(
            mediaKey = post.mediaKey,
            mediaData = post.mediaData,
            contentDescription = post.caption,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle top & rich bottom scrim for crisp overlaid readability
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .align(Alignment.TopCenter)
                .background(VyoraMediaScrimTop)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .align(Alignment.BottomCenter)
                .background(VyoraMediaScrimBottom)
        )

        // Media badge for Reels / Videos
        if (post.mediaType == "reel" || post.mediaType == "video") {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .border(1.dp, VyoraCardBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = if (post.mediaType == "reel") "Reel" else "Video",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
            }
        }

        // Double-tap heart burst
        if (heartScale > 0.05f) {
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = VyoraHotPink,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(96.dp)
                    .scale(heartScale)
            )
        }

        // Overlaid Bottom-Left Creator Info & Caption
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.76f)
                .padding(start = 16.dp, bottom = 18.dp, end = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onCreatorClick)
                    .padding(vertical = 4.dp, horizontal = 2.dp)
            ) {
                AvatarRing(
                    avatarKey = post.authorAvatarKey,
                    contentDescription = post.authorName,
                    size = 40.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = post.authorName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "@${post.authorHandle} · ${formatRelativeTime(post.createdAtMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = post.caption,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (post.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = post.tags.joinToString(" ") { "#$it" },
                    style = MaterialTheme.typography.labelSmall,
                    color = VyoraHotPink.copy(alpha = 0.95f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Overlaid Bottom-Right Vertical Action Rail (matches Discover mockup)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 8.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            RailAction(
                icon = if (post.isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                tint = if (post.isLiked) VyoraHotPink else Color.White,
                count = formatCompactCount(post.likesCount),
                contentDesc = if (post.isLiked) "Unlike post" else "Like post",
                tag = "like_button_${post.id}",
                onClick = onLikeClick
            )
            RailAction(
                icon = Icons.Rounded.Share,
                tint = Color.White,
                count = formatCompactCount(maxOf(12L, post.viewsCount / 140L)),
                contentDesc = "Share post",
                tag = "share_button_${post.id}",
                onClick = onShareClick
            )
            RailAction(
                icon = Icons.Outlined.ChatBubbleOutline,
                tint = Color.White,
                count = formatCompactCount(post.commentsCount),
                contentDesc = "Comments",
                tag = "comment_button_${post.id}",
                onClick = onCommentClick
            )
            IconButton(
                onClick = onSaveClick,
                modifier = Modifier.testTag("save_button_${post.id}")
            ) {
                Icon(
                    imageVector = if (post.isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (post.isSaved) "Unsave post" else "Save post",
                    tint = if (post.isSaved) Color.White else Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun RailAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    count: String,
    contentDesc: String,
    tag: String,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.testTag(tag)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDesc,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = count,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            modifier = Modifier.padding(bottom = 2.dp)
        )
    }
}
