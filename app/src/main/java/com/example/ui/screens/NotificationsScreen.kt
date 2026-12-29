package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.VyoraNotification
import com.example.ui.components.AvatarRing
import com.example.ui.components.GlassCircleButton
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.VyoraCardBorder
import com.example.ui.theme.VyoraHotPink
import com.example.ui.theme.VyoraMagenta
import com.example.ui.theme.VyoraSurfaceElevated
import com.example.ui.theme.VyoraTextMuted
import com.example.ui.theme.VyoraTextPrimary
import com.example.ui.theme.VyoraTextSecondary

@Composable
fun NotificationsScreen(
    notifications: List<VyoraNotification>,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenCreator: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("notifications_screen"),
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                    tag = "notifications_back_button"
                )
                Text(
                    text = "Activity",
                    style = MaterialTheme.typography.headlineSmall,
                    color = VyoraTextPrimary
                )
                GlassCircleButton(
                    icon = Icons.Rounded.DoneAll,
                    contentDescription = "Mark all read",
                    onClick = onMarkAllRead,
                    tag = "notifications_read_all_button"
                )
            }
        }

        items(notifications, key = { it.id }) { notif ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        if (!notif.read) VyoraMagenta.copy(alpha = 0.14f)
                        else VyoraSurfaceElevated.copy(alpha = 0.72f)
                    )
                    .border(
                        1.dp,
                        if (!notif.read) VyoraMagenta.copy(alpha = 0.4f) else VyoraCardBorder.copy(alpha = 0.25f),
                        RoundedCornerShape(22.dp)
                    )
                    .clickable { onOpenCreator(notif.fromUserId) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarRing(
                    avatarKey = notif.fromAvatarKey,
                    contentDescription = notif.fromName,
                    size = 48.dp,
                    hasUnseenStory = !notif.read
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${notif.fromName} ${notif.message}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (!notif.read) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        color = VyoraTextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formatRelativeTime(notif.createdAt?.toDate()?.time ?: 0L),
                        style = MaterialTheme.typography.labelSmall,
                        color = VyoraTextMuted
                    )
                }
                if (!notif.read) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(VyoraHotPink)
                    )
                }
            }
        }
    }
}
