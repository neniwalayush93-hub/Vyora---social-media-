package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CreatorInfo
import com.example.data.FeedItemUi
import com.example.data.LiveHighlight
import com.example.data.VyoraCatalog
import com.example.ui.components.GlassCircleButton
import com.example.ui.components.VyoraMediaImage
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.VyoraAccentGradient
import com.example.ui.theme.VyoraCardBorder
import com.example.ui.theme.VyoraMediaScrimBottom
import com.example.ui.theme.VyoraTextMuted
import com.example.ui.theme.VyoraTextPrimary
import com.example.ui.theme.VyoraTextSecondary

@Composable
fun SearchScreen(
    searchQuery: String,
    activeFilter: String,
    posts: List<FeedItemUi>,
    unreadNotifications: Int,
    onQueryChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    onMenuClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onLiveClick: (LiveHighlight) -> Unit,
    onLikeClick: (FeedItemUi) -> Unit,
    onCommentClick: (FeedItemUi) -> Unit,
    onShareClick: (FeedItemUi) -> Unit,
    onSaveClick: (FeedItemUi) -> Unit,
    onCreatorClick: (String) -> Unit,
    onOpenReels: (FeedItemUi) -> Unit
) {
    val filteredPosts = remember(posts, searchQuery, activeFilter) {
        posts.filter { post ->
            val matchesQuery = searchQuery.isBlank() ||
                post.caption.contains(searchQuery, ignoreCase = true) ||
                post.authorName.contains(searchQuery, ignoreCase = true) ||
                post.authorHandle.contains(searchQuery, ignoreCase = true) ||
                post.tags.any { it.contains(searchQuery, ignoreCase = true) }
            val matchesFilter = when (activeFilter) {
                "All" -> true
                "Photos" -> post.mediaType == "photo"
                "Videos" -> post.mediaType == "video"
                "Reels" -> post.mediaType == "reel"
                else -> post.tags.any { it.equals(activeFilter, ignoreCase = true) }
            }
            matchesQuery && matchesFilter
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("search_screen_list"),
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header: Menu | Search | Bell (matches mockup 1 Screen 2)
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
                    tag = "search_menu_button"
                )
                Text(
                    text = "Search",
                    style = MaterialTheme.typography.headlineSmall,
                    color = VyoraTextPrimary
                )
                GlassCircleButton(
                    icon = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    showBadge = unreadNotifications > 0,
                    onClick = onNotificationsClick,
                    tag = "search_notifications_button"
                )
            }
        }

        // Rounded Glass Search Pill + Filter Button
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(52.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(1.dp, VyoraCardBorder, RoundedCornerShape(28.dp))
                    .padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = VyoraTextSecondary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search creators, tags, reels...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VyoraTextMuted
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = VyoraTextPrimary),
                        cursorBrush = SolidColor(VyoraTextPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_input")
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = VyoraTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onFilterClick,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (activeFilter != "All") VyoraAccentGradient
                            else androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = 0.12f))
                            )
                        )
                        .testTag("search_filter_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Filter results",
                        tint = VyoraTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Live & Premier Horizontal Highlights (matches mockup 1 Screen 2)
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(VyoraCatalog.liveHighlights, key = { it.id }) { highlight ->
                    LiveHighlightCard(
                        highlight = highlight,
                        onClick = { onLiveClick(highlight) }
                    )
                }
            }
        }

        // Trending Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (activeFilter == "All") "Trending" else "Trending · $activeFilter",
                    style = MaterialTheme.typography.titleLarge,
                    color = VyoraTextPrimary
                )
                Text(
                    text = "${filteredPosts.size} posts",
                    style = MaterialTheme.typography.labelMedium,
                    color = VyoraTextSecondary
                )
            }
        }

        if (filteredPosts.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = VyoraTextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No matching posts found",
                        style = MaterialTheme.typography.titleMedium,
                        color = VyoraTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Try another creator name, tag, or clear the active filter.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VyoraTextSecondary
                    )
                }
            }
        } else {
            items(filteredPosts, key = { it.id }) { post ->
                VyoraFeedCard(
                    post = post,
                    onLikeClick = { onLikeClick(post) },
                    onCommentClick = { onCommentClick(post) },
                    onShareClick = { onShareClick(post) },
                    onSaveClick = { onSaveClick(post) },
                    onCreatorClick = { onCreatorClick(post.userId) },
                    onMediaTap = { onOpenReels(post) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun LiveHighlightCard(
    highlight: LiveHighlight,
    onClick: () -> Unit
) {
    val isLive = highlight.badge.equals("Live", ignoreCase = true)
    Box(
        modifier = Modifier
            .width(178.dp)
            .aspectRatio(0.95f)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, VyoraCardBorder.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("live_card_${highlight.id}")
    ) {
        VyoraMediaImage(
            mediaKey = highlight.mediaKey,
            contentDescription = highlight.title,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .align(Alignment.BottomCenter)
                .background(VyoraMediaScrimBottom)
        )

        // Top badge row: Live / Premier + Viewer Eye Count
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .then(
                        if (isLive) Modifier.background(VyoraAccentGradient)
                        else Modifier.background(Color.Black.copy(alpha = 0.65f))
                    )
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    text = highlight.badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 7.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Visibility,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = formatCompactCount(highlight.viewers),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = highlight.title,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = formatCompactCount(highlight.likes),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = formatCompactCount(highlight.comments),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}
