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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Menu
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CreatorInfo
import com.example.data.VyoraConversation
import com.example.data.VyoraMessage
import com.example.ui.components.AvatarRing
import com.example.ui.components.GlassCircleButton
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.VyoraAccentGradient
import com.example.ui.theme.VyoraCardBorder
import com.example.ui.theme.VyoraSuccess
import com.example.ui.theme.VyoraSurfaceElevated
import com.example.ui.theme.VyoraTextMuted
import com.example.ui.theme.VyoraTextPrimary
import com.example.ui.theme.VyoraTextSecondary

@Composable
fun MessagesInboxScreen(
    creators: List<CreatorInfo>,
    conversations: List<VyoraConversation>,
    onMenuClick: () -> Unit,
    onOpenChat: (CreatorInfo) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("messages_inbox_screen"),
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                    icon = Icons.Rounded.Menu,
                    contentDescription = "Open menu",
                    onClick = onMenuClick
                )
                Text(
                    text = "Messages",
                    style = MaterialTheme.typography.headlineSmall,
                    color = VyoraTextPrimary
                )
                Spacer(modifier = Modifier.size(48.dp))
            }
        }

        // Active Creators Row for starting a new DM
        item {
            Column {
                Text(
                    text = "Active Now",
                    style = MaterialTheme.typography.labelMedium,
                    color = VyoraTextSecondary,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(creators, key = { it.id }) { creator ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(66.dp)
                                .clickable { onOpenChat(creator) }
                                .testTag("dm_creator_${creator.id}")
                        ) {
                            Box {
                                AvatarRing(
                                    avatarKey = creator.avatarKey,
                                    contentDescription = creator.displayName,
                                    size = 56.dp,
                                    hasUnseenStory = creator.isLive
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(VyoraSuccess)
                                        .border(2.dp, Color(0xFF090512), CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = creator.displayName.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall,
                                color = VyoraTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Recent Chats",
                style = MaterialTheme.typography.titleMedium,
                color = VyoraTextPrimary,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
            )
        }

        if (conversations.isEmpty()) {
            // Show quick-start list of creators when no DMs exist yet
            items(creators, key = { "start_${it.id}" }) { creator ->
                ConversationRow(
                    avatarKey = creator.avatarKey,
                    name = creator.displayName,
                    subtitle = "Tap to start a chat with @${creator.handle}",
                    timeLabel = "New",
                    onClick = { onOpenChat(creator) }
                )
            }
        } else {
            items(conversations, key = { it.id }) { conv ->
                val matchedCreator = creators.firstOrNull { it.id == conv.peerId }
                    ?: CreatorInfo(
                        id = conv.peerId,
                        displayName = conv.peerName,
                        handle = conv.peerHandle,
                        bio = "Vyora creator",
                        location = "",
                        avatarKey = conv.peerAvatarKey,
                        followersCount = 0L,
                        followingCount = 0L,
                        likesCount = 0L
                    )
                ConversationRow(
                    avatarKey = conv.peerAvatarKey,
                    name = conv.peerName,
                    subtitle = conv.lastMessage,
                    timeLabel = formatRelativeTime(conv.updatedAt?.toDate()?.time ?: 0L),
                    onClick = { onOpenChat(matchedCreator) }
                )
            }
        }
    }
}

@Composable
private fun ConversationRow(
    avatarKey: String,
    name: String,
    subtitle: String,
    timeLabel: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(VyoraSurfaceElevated.copy(alpha = 0.72f))
            .border(1.dp, VyoraCardBorder.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarRing(
            avatarKey = avatarKey,
            contentDescription = name,
            size = 52.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = VyoraTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = VyoraTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = timeLabel,
            style = MaterialTheme.typography.labelSmall,
            color = VyoraTextMuted
        )
    }
}

@Composable
fun ChatThreadScreen(
    peer: CreatorInfo,
    currentUserId: String,
    messages: List<VyoraMessage>,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onOpenProfile: () -> Unit
) {
    BackHandler(onBack = onBack)
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .testTag("chat_thread_screen")
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassCircleButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                onClick = onBack,
                tag = "chat_back_button"
            )
            Spacer(modifier = Modifier.width(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenProfile)
            ) {
                AvatarRing(
                    avatarKey = peer.avatarKey,
                    contentDescription = peer.displayName,
                    size = 42.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = peer.displayName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = VyoraTextPrimary
                    )
                    Text(
                        text = "@${peer.handle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = VyoraSuccess
                    )
                }
            }
        }

        // Messages List
        if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        tint = VyoraTextMuted,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Say hi to ${peer.displayName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = VyoraTextPrimary
                    )
                    Text(
                        text = "Messages sync securely in real time.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VyoraTextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    val isMine = msg.senderId == currentUserId
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 280.dp)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 20.dp,
                                        topEnd = 20.dp,
                                        bottomStart = if (isMine) 20.dp else 6.dp,
                                        bottomEnd = if (isMine) 6.dp else 20.dp
                                    )
                                )
                                .then(
                                    if (isMine) Modifier.background(VyoraAccentGradient)
                                    else Modifier
                                        .background(VyoraSurfaceElevated)
                                        .border(1.dp, VyoraCardBorder.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Compose Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(VyoraSurfaceElevated)
                .border(1.dp, VyoraCardBorder, RoundedCornerShape(28.dp))
                .padding(start = 18.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (draft.isEmpty()) {
                    Text(
                        text = "Message ${peer.displayName.substringBefore(" ")}...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VyoraTextMuted
                    )
                }
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    maxLines = 4,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = VyoraTextPrimary),
                    cursorBrush = SolidColor(VyoraTextPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_message_input")
                )
            }
            IconButton(
                onClick = {
                    val toSend = draft.trim()
                    if (toSend.isNotEmpty()) {
                        draft = ""
                        onSendMessage(toSend)
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(VyoraAccentGradient)
                    .testTag("chat_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Send message",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
