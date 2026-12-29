package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CreatorInfo
import com.example.data.FeedItemUi
import com.example.data.UserProfile
import com.example.data.VyoraCatalog
import com.example.ui.components.AvatarRing
import com.example.ui.components.DarkPillButton
import com.example.ui.components.GlassCircleButton
import com.example.ui.components.GradientPillButton
import com.example.ui.components.VyoraMediaImage
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.VyoraAccentGradient
import com.example.ui.theme.VyoraBannerGradient
import com.example.ui.theme.VyoraCardBorder
import com.example.ui.theme.VyoraMagenta
import com.example.ui.theme.VyoraMediaScrimBottom
import com.example.ui.theme.VyoraObsidian
import com.example.ui.theme.VyoraPurple
import com.example.ui.theme.VyoraSurfaceElevated
import com.example.ui.theme.VyoraTextMuted
import com.example.ui.theme.VyoraTextPrimary
import com.example.ui.theme.VyoraTextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnProfileScreen(
    profile: UserProfile,
    allPosts: List<FeedItemUi>,
    followingCount: Int,
    onMenuClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onTogglePassion: (String) -> Unit,
    onPostClick: (FeedItemUi) -> Unit,
    onCreateClick: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("Videos") }
    val ownPosts = remember(allPosts, profile.userId) {
        allPosts.filter { it.userId == profile.userId }
    }
    val savedPosts = remember(allPosts) {
        allPosts.filter { it.isSaved }
    }
    val tabPosts = remember(selectedTab, ownPosts, savedPosts) {
        when (selectedTab) {
            "Saved" -> savedPosts
            "Photos" -> ownPosts.filter { it.mediaType == "photo" }
            "Reels" -> ownPosts.filter { it.mediaType == "reel" }
            else -> ownPosts.filter { it.mediaType == "video" }.ifEmpty { ownPosts }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("own_profile_screen"),
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Bar: Menu | Profile | Edit (matches mockup 2 Screen 1)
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
                    tag = "profile_menu_button"
                )
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.headlineSmall,
                    color = VyoraTextPrimary
                )
                GlassCircleButton(
                    icon = Icons.Rounded.Edit,
                    contentDescription = "Edit profile",
                    onClick = onEditProfileClick,
                    tag = "profile_edit_button"
                )
            }
        }

        // Elevated Dark Glass Card with Vivid Purple Banner Strip + Overlapping Avatar
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(VyoraSurfaceElevated.copy(alpha = 0.85f))
                    .border(1.dp, VyoraCardBorder.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Vivid purple-magenta gradient banner inside profile card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .height(78.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(VyoraBannerGradient)
                    )

                    // Overlapping Avatar
                    Box(modifier = Modifier.offset(y = (-44).dp)) {
                        AvatarRing(
                            avatarKey = profile.avatarKey,
                            avatarData = profile.avatarData,
                            contentDescription = profile.displayName,
                            size = 86.dp,
                            hasUnseenStory = true,
                            onClick = onEditProfileClick
                        )
                    }

                    Column(
                        modifier = Modifier
                            .offset(y = (-34).dp)
                            .padding(horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = profile.displayName,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = VyoraTextPrimary
                        )
                        Text(
                            text = "@${profile.handle}",
                            style = MaterialTheme.typography.labelMedium,
                            color = VyoraTextMuted
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = profile.bio.ifBlank { "Creator on Vyora" },
                            style = MaterialTheme.typography.bodySmall,
                            color = VyoraTextSecondary,
                            textAlign = TextAlign.Center
                        )
                        if (profile.location.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = VyoraMagenta,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = profile.location,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VyoraTextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Social Icon Row (matches mockup 2 Screen 1)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            SocialMiniCircle(Icons.Outlined.ChatBubbleOutline, "Messages")
                            SocialMiniCircle(Icons.Outlined.CameraAlt, "Photos")
                            SocialMiniCircle(Icons.Outlined.PlayCircleOutline, "Reels")
                            SocialMiniCircle(Icons.Outlined.Public, "Website")
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Stats Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatColumn(formatCompactCount(profile.followersCount), "Followers")
                            StatColumn(formatCompactCount(maxOf(profile.followingCount, followingCount.toLong())), "Following")
                            StatColumn(formatCompactCount(ownPosts.size.toLong()), "Posts")
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Bright Magenta "Adjust Preferences" Pill Button (matches mockup 2)
                        GradientPillButton(
                            text = "Adjust Preferences",
                            onClick = onEditProfileClick,
                            modifier = Modifier.fillMaxWidth(0.86f),
                            tag = "adjust_preferences_button"
                        )
                    }
                }
            }
        }

        // Passion Section with Interactive Chips (matches mockup 2 Screen 1)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(VyoraSurfaceElevated.copy(alpha = 0.7f))
                    .border(1.dp, VyoraCardBorder.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Passion",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = VyoraTextPrimary
                    )
                    Text(
                        text = "${profile.passions.size} selected",
                        style = MaterialTheme.typography.labelSmall,
                        color = VyoraMagenta
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VyoraCatalog.allPassions.forEach { passion ->
                        val selected = passion in profile.passions
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (selected) VyoraAccentGradient
                                    else Brush.linearGradient(
                                        listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.08f))
                                    )
                                )
                                .border(
                                    1.dp,
                                    if (selected) Color.Transparent else VyoraCardBorder,
                                    RoundedCornerShape(20.dp)
                                )
                                .clickable { onTogglePassion(passion) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("passion_chip_$passion"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (selected) Icons.Rounded.Check else Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = if (selected) Color.White else VyoraTextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = passion,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) Color.White else VyoraTextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Media Tabs: Videos | Photos | Reels | Saved
        item {
            ProfileUnderlineTabs(
                tabs = listOf("Videos", "Photos", "Reels", "Saved"),
                selectedTab = selectedTab,
                onSelect = { selectedTab = it },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // 2-Column Rounded Media Grid
        if (tabPosts.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (selectedTab == "Saved") "No saved posts yet" else "Share your first moment",
                        style = MaterialTheme.typography.titleMedium,
                        color = VyoraTextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (selectedTab == "Saved") "Tap the bookmark icon on any post to save it here."
                        else "Create photos, videos, or reels to build your Vyora profile grid.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VyoraTextSecondary,
                        textAlign = TextAlign.Center
                    )
                    if (selectedTab != "Saved") {
                        Spacer(modifier = Modifier.height(14.dp))
                        GradientPillButton(
                            text = "Create Post",
                            leadingIcon = Icons.Rounded.Add,
                            onClick = onCreateClick
                        )
                    }
                }
            }
        } else {
            item {
                MediaTwoColumnGrid(
                    posts = tabPosts,
                    onPostClick = onPostClick,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
fun CreatorProfileScreen(
    creator: CreatorInfo,
    isFollowing: Boolean,
    creatorPosts: List<FeedItemUi>,
    onBack: () -> Unit,
    onFollowClick: () -> Unit,
    onMessageClick: () -> Unit,
    onCopyHandle: (String) -> Unit,
    onPostClick: (FeedItemUi) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var selectedTab by remember { mutableStateOf("Videos") }
    val displayPosts = remember(selectedTab, creatorPosts) {
        when (selectedTab) {
            "Photos" -> creatorPosts.filter { it.mediaType == "photo" }
            "Reels" -> creatorPosts.filter { it.mediaType == "reel" }
            "Space" -> creatorPosts
            else -> creatorPosts.filter { it.mediaType == "video" }.ifEmpty { creatorPosts }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("creator_profile_screen"),
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header: Back | Profile | Bell (matches mockup 1 Screen 3 & mockup 2 Screen 2)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCircleButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack,
                    tag = "creator_back_button"
                )
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.headlineSmall,
                    color = VyoraTextPrimary
                )
                GlassCircleButton(
                    icon = Icons.Outlined.Notifications,
                    contentDescription = "Creator alerts",
                    onClick = { onCopyHandle("Alerts enabled for @${creator.handle}") },
                    tag = "creator_alert_button"
                )
            }
        }

        // Creator Profile Card (matches Eleanor Rosie / Bessie Cooper mockups)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(VyoraSurfaceElevated.copy(alpha = 0.85f))
                    .border(1.dp, VyoraCardBorder.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AvatarRing(
                    avatarKey = creator.avatarKey,
                    contentDescription = creator.displayName,
                    size = 88.dp,
                    hasUnseenStory = true,
                    isLive = creator.isLive
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = creator.displayName,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = VyoraTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            clipboard.setText(AnnotatedString("@${creator.handle}"))
                            onCopyHandle("Copied @${creator.handle}")
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "@${creator.handle}",
                        style = MaterialTheme.typography.labelMedium,
                        color = VyoraTextSecondary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Copy handle",
                        tint = VyoraTextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = creator.bio,
                    style = MaterialTheme.typography.bodySmall,
                    color = VyoraTextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                // 3-Column Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatColumn(formatCompactCount(creator.followersCount), "Followers")
                    StatColumn(formatCompactCount(creator.followingCount), "Following")
                    StatColumn(formatCompactCount(creator.likesCount), "Likes")
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Side-by-side Follow (Gradient Pill) + Message (Dark Pill)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isFollowing) {
                        DarkPillButton(
                            text = "Following",
                            leadingIcon = Icons.Rounded.Check,
                            onClick = onFollowClick,
                            modifier = Modifier.weight(1f),
                            tag = "creator_follow_button"
                        )
                    } else {
                        GradientPillButton(
                            text = "Follow",
                            leadingIcon = Icons.Rounded.Add,
                            onClick = onFollowClick,
                            modifier = Modifier.weight(1f),
                            tag = "creator_follow_button"
                        )
                    }
                    DarkPillButton(
                        text = "Message",
                        leadingIcon = Icons.Outlined.ChatBubbleOutline,
                        onClick = onMessageClick,
                        modifier = Modifier.weight(1f),
                        tag = "creator_message_button"
                    )
                }
            }
        }

        // Pill Tabs: Space | Videos | Photos | Reels
        item {
            ProfileUnderlineTabs(
                tabs = listOf("Space", "Videos", "Photos", "Reels"),
                selectedTab = selectedTab,
                onSelect = { selectedTab = it },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        item {
            MediaTwoColumnGrid(
                posts = if (displayPosts.isEmpty()) VyoraCatalog.curatedPosts.take(4) else displayPosts,
                onPostClick = onPostClick,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun StatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = VyoraTextPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = VyoraTextMuted
        )
    }
}

@Composable
private fun SocialMiniCircle(icon: ImageVector, label: String) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.09f))
            .border(1.dp, VyoraCardBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = VyoraTextPrimary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ProfileUnderlineTabs(
    tabs: List<String>,
    selectedTab: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tabs.forEach { tab ->
            val active = tab == selectedTab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .then(
                        if (active) Modifier.background(VyoraAccentGradient)
                        else Modifier
                            .background(Color.White.copy(alpha = 0.07f))
                            .border(1.dp, VyoraCardBorder.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                    )
                    .clickable { onSelect(tab) }
                    .testTag("profile_tab_$tab"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tab,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (active) Color.White else VyoraTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MediaTwoColumnGrid(
    posts: List<FeedItemUi>,
    onPostClick: (FeedItemUi) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        posts.chunked(2).forEach { rowPosts ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowPosts.forEach { post ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.78f)
                            .clip(RoundedCornerShape(20.dp))
                            .border(1.dp, VyoraCardBorder.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                            .clickable { onPostClick(post) }
                            .testTag("grid_post_${post.id}")
                    ) {
                        VyoraMediaImage(
                            mediaKey = post.mediaKey,
                            mediaData = post.mediaData,
                            contentDescription = post.caption,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .align(Alignment.BottomCenter)
                                .background(VyoraMediaScrimBottom)
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = formatCompactCount(post.viewsCount),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White
                            )
                        }
                    }
                }
                if (rowPosts.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
