package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ImageUtils
import com.example.data.VyoraCatalog
import com.example.ui.theme.VyoraAccentGradient
import com.example.ui.theme.VyoraCardBorder
import com.example.ui.theme.VyoraDeepPlum
import com.example.ui.theme.VyoraHotPink
import com.example.ui.theme.VyoraMagenta
import com.example.ui.theme.VyoraNavPillBg
import com.example.ui.theme.VyoraObsidian
import com.example.ui.theme.VyoraPurple
import com.example.ui.theme.VyoraStoryRingGradient
import com.example.ui.theme.VyoraSurfaceElevated
import com.example.ui.theme.VyoraTextMuted
import com.example.ui.theme.VyoraTextPrimary
import com.example.ui.theme.VyoraTopGlow
import kotlin.math.abs

@Composable
fun VyoraBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VyoraObsidian)
            .drawBehind {
                // Atmospheric radial top glow matching the attached Vyora mockups
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            VyoraTopGlow.copy(alpha = 0.85f),
                            VyoraDeepPlum.copy(alpha = 0.45f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.width * 0.95f
                    ),
                    center = Offset(size.width * 0.5f, 0f),
                    radius = size.width * 0.95f
                )
            },
        content = content
    )
}

@Composable
fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBadge: Boolean = false,
    tag: String = ""
) {
    Box(
        modifier = modifier
            .testTag(tag.ifBlank { "glass_circle_btn" })
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.12f))
                .border(1.dp, VyoraCardBorder, CircleShape)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = VyoraTextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        if (showBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(VyoraHotPink)
                    .border(1.5.dp, VyoraObsidian, CircleShape)
            )
        }
    }
}

@Composable
fun VyoraMediaImage(
    mediaKey: String,
    mediaData: String = "",
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val decodedBitmap = remember(mediaData) {
        if (mediaData.isNotBlank()) ImageUtils.decodeBase64ToBitmap(mediaData) else null
    }
    if (decodedBitmap != null) {
        Image(
            bitmap = decodedBitmap.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        val resId = remember(mediaKey) { VyoraCatalog.drawableForKey(mediaKey) }
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(resId)
        } else null
        AsyncImage(
            model = resId,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

@Composable
fun AvatarRing(
    avatarKey: String,
    avatarData: String = "",
    contentDescription: String,
    size: Dp = 56.dp,
    hasUnseenStory: Boolean = false,
    isLive: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = size / 2 + 4.dp),
                            onClick = onClick
                        )
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        val ringModifier = if (hasUnseenStory || isLive) {
            Modifier.border(2.5.dp, VyoraStoryRingGradient, CircleShape)
        } else {
            Modifier.border(1.5.dp, VyoraCardBorder, CircleShape)
        }
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .then(ringModifier)
                .padding(if (hasUnseenStory || isLive) 3.dp else 1.dp)
                .clip(CircleShape)
                .background(VyoraSurfaceElevated)
        ) {
            VyoraMediaImage(
                mediaKey = avatarKey,
                mediaData = avatarData,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (isLive) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 5.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(VyoraAccentGradient)
                    .border(1.5.dp, VyoraObsidian, RoundedCornerShape(8.dp))
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "LIVE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun GradientPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    tag: String = ""
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(VyoraAccentGradient)
            .testTag(tag.ifBlank { "gradient_pill_button" })
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
fun DarkPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    tag: String = ""
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White.copy(alpha = 0.14f),
            contentColor = VyoraTextPrimary
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
        modifier = modifier
            .height(48.dp)
            .border(1.dp, VyoraCardBorder, RoundedCornerShape(26.dp))
            .testTag(tag.ifBlank { "dark_pill_button" })
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = VyoraTextPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = VyoraTextPrimary,
            maxLines = 1
        )
    }
}

enum class VyoraTab {
    Discover, Search, Messages, Profile
}

@Composable
fun VyoraBottomNavBar(
    currentTab: VyoraTab,
    onSelectTab: (VyoraTab) -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .height(66.dp),
            contentAlignment = Alignment.Center
        ) {
            // Translucent glass pill bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .shadow(16.dp, RoundedCornerShape(32.dp), ambientColor = VyoraPurple)
                    .clip(RoundedCornerShape(32.dp))
                    .background(VyoraNavPillBg)
                    .border(1.dp, VyoraCardBorder, RoundedCornerShape(32.dp))
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavIconSlot(
                    selected = currentTab == VyoraTab.Discover,
                    selectedIcon = Icons.Rounded.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    contentDesc = "Discover",
                    tag = "nav_discover",
                    onClick = { onSelectTab(VyoraTab.Discover) }
                )
                NavIconSlot(
                    selected = currentTab == VyoraTab.Search,
                    selectedIcon = Icons.Rounded.Search,
                    unselectedIcon = Icons.Outlined.Search,
                    contentDesc = "Search",
                    tag = "nav_search",
                    onClick = { onSelectTab(VyoraTab.Search) }
                )
                // Center spacer for floating gradient + button
                Spacer(modifier = Modifier.width(64.dp))
                NavIconSlot(
                    selected = currentTab == VyoraTab.Messages,
                    selectedIcon = Icons.Rounded.ChatBubble,
                    unselectedIcon = Icons.Outlined.ChatBubbleOutline,
                    contentDesc = "Messages",
                    tag = "nav_messages",
                    onClick = { onSelectTab(VyoraTab.Messages) }
                )
                NavIconSlot(
                    selected = currentTab == VyoraTab.Profile,
                    selectedIcon = Icons.Rounded.Person,
                    unselectedIcon = Icons.Outlined.PersonOutline,
                    contentDesc = "Profile",
                    tag = "nav_profile",
                    onClick = { onSelectTab(VyoraTab.Profile) }
                )
            }

            // Prominent raised purple-to-magenta circular + Create button
            Box(
                modifier = Modifier
                    .offset(y = (-6).dp)
                    .size(56.dp)
                    .shadow(14.dp, CircleShape, ambientColor = VyoraMagenta, spotColor = VyoraHotPink)
                    .clip(CircleShape)
                    .background(VyoraAccentGradient)
                    .border(2.dp, VyoraObsidian.copy(alpha = 0.6f), CircleShape)
                    .semantics { contentDescription = "Create post or story" }
                    .clickable(onClick = onCreateClick)
                    .testTag("nav_create_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Create",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun NavIconSlot(
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    contentDesc: String,
    tag: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .then(
                if (selected) Modifier.background(VyoraAccentGradient)
                else Modifier
            )
            .testTag(tag)
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = contentDesc,
            tint = if (selected) Color.White else VyoraTextMuted,
            modifier = Modifier.size(23.dp)
        )
    }
}

fun formatCompactCount(count: Long): String {
    val safe = abs(count)
    return when {
        safe >= 1_000_000L -> String.format("%.1fM", safe / 1_000_000.0).replace(".0M", "M")
        safe >= 1_000L -> String.format("%.1fk", safe / 1_000.0).replace(".0k", "k")
        else -> safe.toString()
    }
}

fun formatRelativeTime(millis: Long): String {
    if (millis <= 0L) return "Just now"
    val diff = System.currentTimeMillis() - millis
    val mins = diff / 60_000L
    val hours = mins / 60L
    val days = hours / 24L
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "${mins}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> "${days / 7}w ago"
    }
}
