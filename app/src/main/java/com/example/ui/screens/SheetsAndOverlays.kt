package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.FeedItemUi
import com.example.data.ImageUtils
import com.example.data.LiveHighlight
import com.example.data.StoryItemUi
import com.example.data.UserProfile
import com.example.data.VyoraCatalog
import com.example.data.VyoraComment
import com.example.ui.components.AvatarRing
import com.example.ui.components.DarkPillButton
import com.example.ui.components.GlassCircleButton
import com.example.ui.components.GradientPillButton
import com.example.ui.components.VyoraMediaImage
import com.example.ui.components.formatCompactCount
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.VyoraAccentGradient
import com.example.ui.theme.VyoraCardBorder
import com.example.ui.theme.VyoraHotPink
import com.example.ui.theme.VyoraMagenta
import com.example.ui.theme.VyoraMediaScrimBottom
import com.example.ui.theme.VyoraMediaScrimTop
import com.example.ui.theme.VyoraSurface
import com.example.ui.theme.VyoraSurfaceElevated
import com.example.ui.theme.VyoraTextMuted
import com.example.ui.theme.VyoraTextPrimary
import com.example.ui.theme.VyoraTextSecondary
import kotlinx.coroutines.launch

@Composable
fun StoryViewerOverlay(
    stories: List<StoryItemUi>,
    initialStoryId: String,
    onDismiss: () -> Unit,
    onStorySeen: (String) -> Unit,
    onReplyStory: (StoryItemUi, String) -> Unit
) {
    BackHandler(onBack = onDismiss)
    val startIndex = remember(initialStoryId, stories) {
        stories.indexOfFirst { it.id == initialStoryId }.coerceAtLeast(0)
    }
    var index by remember { mutableIntStateOf(startIndex) }
    val current = stories.getOrNull(index) ?: run {
        onDismiss()
        return
    }
    val progress = remember(index) { Animatable(0f) }
    var replyText by remember { mutableStateOf("") }
    var liked by remember(index) { mutableStateOf(false) }

    LaunchedEffect(index) {
        onStorySeen(current.id)
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 5500, easing = LinearEasing)
        )
        if (index < stories.lastIndex) {
            index += 1
        } else {
            onDismiss()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("story_viewer_overlay")
    ) {
        VyoraMediaImage(
            mediaKey = current.mediaKey,
            mediaData = current.mediaData,
            contentDescription = current.caption,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(index, stories.size) {
                    detectTapGestures { offset ->
                        if (offset.x < size.width * 0.35f) {
                            if (index > 0) index -= 1
                        } else {
                            if (index < stories.lastIndex) index += 1 else onDismiss()
                        }
                    }
                }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .align(Alignment.TopCenter)
                .background(VyoraMediaScrimTop)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .align(Alignment.BottomCenter)
                .background(VyoraMediaScrimBottom)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            // Multi-segment progress bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                stories.forEachIndexed { idx, _ ->
                    val frac = when {
                        idx < index -> 1f
                        idx == index -> progress.value
                        else -> 0f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.35f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(frac)
                                .background(Color.White)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarRing(
                    avatarKey = current.authorAvatarKey,
                    contentDescription = current.authorName,
                    size = 40.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = current.authorName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "@${current.authorHandle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                GlassCircleButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Close story",
                    onClick = onDismiss,
                    tag = "story_close_button"
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            if (current.caption.isNotBlank()) {
                Text(
                    text = current.caption,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(1.dp, VyoraCardBorder, RoundedCornerShape(24.dp))
                        .padding(start = 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (replyText.isEmpty()) {
                            Text(
                                text = "Send reply...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                        BasicTextField(
                            value = replyText,
                            onValueChange = { replyText = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            cursorBrush = SolidColor(Color.White),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    IconButton(
                        onClick = {
                            val trimmed = replyText.trim()
                            if (trimmed.isNotEmpty()) {
                                replyText = ""
                                onReplyStory(current, trimmed)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send story reply",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                IconButton(
                    onClick = { liked = !liked },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(1.dp, VyoraCardBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = if (liked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like story",
                        tint = if (liked) VyoraHotPink else Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    post: FeedItemUi,
    comments: List<VyoraComment>,
    onDismiss: () -> Unit,
    onAddComment: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var text by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VyoraSurface,
        contentColor = VyoraTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp)
                .testTag("comments_sheet")
        ) {
            Text(
                text = "Comments (${comments.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = VyoraTextPrimary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (comments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No comments yet. Be the first to reply!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VyoraTextSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(comments, key = { it.id }) { comment ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            AvatarRing(
                                avatarKey = comment.authorAvatarKey,
                                contentDescription = comment.authorName,
                                size = 38.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = comment.authorName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = VyoraTextPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = formatRelativeTime(comment.createdAt?.toDate()?.time ?: 0L),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VyoraTextMuted
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = comment.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = VyoraTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(VyoraSurfaceElevated)
                    .border(1.dp, VyoraCardBorder, RoundedCornerShape(26.dp))
                    .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (text.isEmpty()) {
                        Text(
                            text = "Add a comment...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VyoraTextMuted
                        )
                    }
                    BasicTextField(
                        value = text,
                        onValueChange = { text = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = VyoraTextPrimary),
                        cursorBrush = SolidColor(VyoraTextPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("comment_input")
                    )
                }
                IconButton(
                    onClick = {
                        val trimmed = text.trim()
                        if (trimmed.isNotEmpty()) {
                            text = ""
                            onAddComment(trimmed)
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(VyoraAccentGradient)
                        .testTag("comment_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Post comment",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateContentSheet(
    initialMode: String = "Post", // Post, Reel, Story
    isPublishing: Boolean,
    onDismiss: () -> Unit,
    onPublishPost: (caption: String, location: String, mediaType: String, mediaKey: String, mediaData: String, tags: List<String>) -> Unit,
    onPublishStory: (mediaKey: String, mediaData: String, caption: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var mode by remember { mutableStateOf(initialMode) }
    var caption by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var selectedMediaKey by remember { mutableStateOf("city_night") }
    var pickedMediaData by remember { mutableStateOf("") }
    var isEncoding by remember { mutableStateOf(false) }
    var selectedTags by remember { mutableStateOf(setOf("Design")) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isEncoding = true
            scope.launch {
                val encoded = ImageUtils.encodeUriToBase64(context, uri)
                if (encoded != null) pickedMediaData = encoded
                isEncoding = false
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VyoraSurface,
        contentColor = VyoraTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 8.dp)
                .testTag("create_content_sheet"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Create on Vyora",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = VyoraTextPrimary
            )

            // Mode Toggle: Post | Reel | Story
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Post", "Reel", "Story").forEach { item ->
                    val active = mode == item
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .then(
                                if (active) Modifier.background(VyoraAccentGradient)
                                else Modifier
                                    .background(VyoraSurfaceElevated)
                                    .border(1.dp, VyoraCardBorder, RoundedCornerShape(24.dp))
                            )
                            .clickable { mode = item }
                            .testTag("create_mode_$item"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) Color.White else VyoraTextSecondary
                        )
                    }
                }
            }

            // Media Preview + Zero-Permission Photo Picker
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, VyoraCardBorder, RoundedCornerShape(22.dp))
            ) {
                VyoraMediaImage(
                    mediaKey = selectedMediaKey,
                    mediaData = pickedMediaData,
                    contentDescription = "Selected media preview",
                    modifier = Modifier.fillMaxSize()
                )
                if (isEncoding) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = VyoraMagenta)
                    }
                }
                DarkPillButton(
                    text = if (pickedMediaData.isBlank()) "Choose from Gallery" else "Change Photo",
                    leadingIcon = Icons.Outlined.PhotoLibrary,
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp),
                    tag = "pick_gallery_button"
                )
            }

            // Preset Artwork Swatches
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(VyoraCatalog.mediaPresetKeys, key = { it.first }) { (key, label) ->
                    val active = pickedMediaData.isBlank() && selectedMediaKey == key
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable {
                                pickedMediaData = ""
                                selectedMediaKey = key
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (active) 2.5.dp else 1.dp,
                                    brush = if (active) VyoraAccentGradient else Brush.linearGradient(listOf(VyoraCardBorder, VyoraCardBorder)),
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            VyoraMediaImage(
                                mediaKey = key,
                                contentDescription = label,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) VyoraTextPrimary else VyoraTextMuted
                        )
                    }
                }
            }

            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it.take(if (mode == "Story") 200 else 500) },
                label = { Text(if (mode == "Story") "Story caption" else "Write a caption...") },
                minLines = 2,
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VyoraMagenta,
                    unfocusedBorderColor = VyoraCardBorder,
                    focusedTextColor = VyoraTextPrimary,
                    unfocusedTextColor = VyoraTextPrimary,
                    focusedLabelColor = VyoraMagenta,
                    unfocusedLabelColor = VyoraTextSecondary
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_caption_input")
            )

            if (mode != "Story") {
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it.take(80) },
                    label = { Text("Location (optional)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VyoraMagenta,
                        unfocusedBorderColor = VyoraCardBorder,
                        focusedTextColor = VyoraTextPrimary,
                        unfocusedTextColor = VyoraTextPrimary,
                        focusedLabelColor = VyoraMagenta,
                        unfocusedLabelColor = VyoraTextSecondary
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Tags",
                    style = MaterialTheme.typography.labelMedium,
                    color = VyoraTextSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VyoraCatalog.allPassions.take(8).forEach { tag ->
                        val active = tag in selectedTags
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .then(
                                    if (active) Modifier.background(VyoraAccentGradient)
                                    else Modifier
                                        .background(VyoraSurfaceElevated)
                                        .border(1.dp, VyoraCardBorder, RoundedCornerShape(18.dp))
                                )
                                .clickable {
                                    selectedTags = if (active) selectedTags - tag else (selectedTags + tag).take(5).toSet()
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "#$tag",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) Color.White else VyoraTextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            GradientPillButton(
                text = when {
                    isPublishing -> "Publishing..."
                    mode == "Story" -> "Share Story"
                    mode == "Reel" -> "Publish Reel"
                    else -> "Publish Post"
                },
                onClick = {
                    if (isPublishing || isEncoding) return@GradientPillButton
                    if (mode == "Story") {
                        onPublishStory(selectedMediaKey, pickedMediaData, caption)
                    } else {
                        val mediaType = if (mode == "Reel") "reel" else "photo"
                        onPublishPost(
                            caption.ifBlank { "Shared on Vyora" },
                            location,
                            mediaType,
                            selectedMediaKey,
                            pickedMediaData,
                            selectedTags.toList()
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                tag = "publish_content_button"
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileSheet(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (displayName: String, handle: String, bio: String, location: String, avatarKey: String, avatarData: String?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf(profile.displayName) }
    var handle by remember { mutableStateOf(profile.handle) }
    var bio by remember { mutableStateOf(profile.bio) }
    var location by remember { mutableStateOf(profile.location) }
    var avatarKey by remember { mutableStateOf(profile.avatarKey) }
    var avatarData by remember { mutableStateOf<String?>(profile.avatarData.ifBlank { null }) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = ImageUtils.encodeUriToBase64(context, uri)
                if (encoded != null) avatarData = encoded
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VyoraSurface,
        contentColor = VyoraTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Edit Profile & Preferences",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = VyoraTextPrimary
            )
            AvatarRing(
                avatarKey = avatarKey,
                avatarData = avatarData.orEmpty(),
                contentDescription = "Change avatar",
                size = 84.dp,
                hasUnseenStory = true,
                onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )
            Text(
                text = "Tap photo to change avatar",
                style = MaterialTheme.typography.labelSmall,
                color = VyoraMagenta
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(60) },
                label = { Text("Display Name") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VyoraMagenta,
                    unfocusedBorderColor = VyoraCardBorder,
                    focusedTextColor = VyoraTextPrimary,
                    unfocusedTextColor = VyoraTextPrimary
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = handle,
                onValueChange = { handle = it.take(40) },
                label = { Text("Handle") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VyoraMagenta,
                    unfocusedBorderColor = VyoraCardBorder,
                    focusedTextColor = VyoraTextPrimary,
                    unfocusedTextColor = VyoraTextPrimary
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it.take(240) },
                label = { Text("Bio") },
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VyoraMagenta,
                    unfocusedBorderColor = VyoraCardBorder,
                    focusedTextColor = VyoraTextPrimary,
                    unfocusedTextColor = VyoraTextPrimary
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it.take(80) },
                label = { Text("Location") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VyoraMagenta,
                    unfocusedBorderColor = VyoraCardBorder,
                    focusedTextColor = VyoraTextPrimary,
                    unfocusedTextColor = VyoraTextPrimary
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            GradientPillButton(
                text = "Save Changes",
                onClick = { onSave(name, handle, bio, location, avatarKey, avatarData) },
                modifier = Modifier.fillMaxWidth(),
                tag = "save_profile_button"
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterSheet(
    activeFilter: String,
    onSelectFilter: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val options = listOf("All", "Photos", "Videos", "Reels") + VyoraCatalog.allPassions.take(8)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = VyoraSurface,
        contentColor = VyoraTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Filter Explore Feed",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = VyoraTextPrimary
            )
            Spacer(modifier = Modifier.height(14.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                options.forEach { option ->
                    val selected = option == activeFilter
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .then(
                                if (selected) Modifier.background(VyoraAccentGradient)
                                else Modifier
                                    .background(VyoraSurfaceElevated)
                                    .border(1.dp, VyoraCardBorder, RoundedCornerShape(22.dp))
                            )
                            .clickable {
                                onSelectFilter(option)
                                onDismiss()
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = option,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else VyoraTextSecondary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveViewerSheet(
    highlight: LiveHighlight,
    onDismiss: () -> Unit,
    onOpenCreator: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = VyoraSurface,
        contentColor = VyoraTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.2f)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                VyoraMediaImage(
                    mediaKey = highlight.mediaKey,
                    contentDescription = highlight.title,
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(VyoraAccentGradient)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = highlight.badge.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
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
                        text = formatCompactCount(highlight.viewers),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
            Text(
                text = highlight.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = VyoraTextPrimary
            )
            Text(
                text = "Hosted by ${highlight.creator.displayName} (@${highlight.creator.handle})",
                style = MaterialTheme.typography.bodyMedium,
                color = VyoraTextSecondary
            )
            GradientPillButton(
                text = "Visit Creator Profile",
                onClick = {
                    onDismiss()
                    onOpenCreator()
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuSheet(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onOpenReels: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSaved: () -> Unit,
    onEditProfile: () -> Unit,
    onSignOut: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = VyoraSurface,
        contentColor = VyoraTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                AvatarRing(
                    avatarKey = profile.avatarKey,
                    avatarData = profile.avatarData,
                    contentDescription = profile.displayName,
                    size = 52.dp,
                    hasUnseenStory = true
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = VyoraTextPrimary
                    )
                    Text(
                        text = "@${profile.handle} · Vyora",
                        style = MaterialTheme.typography.labelSmall,
                        color = VyoraMagenta
                    )
                }
            }

            MenuRow(Icons.Outlined.PlayCircleOutline, "Watch Reels") { onDismiss(); onOpenReels() }
            MenuRow(Icons.Outlined.Notifications, "Activity & Notifications") { onDismiss(); onOpenNotifications() }
            MenuRow(Icons.Outlined.BookmarkBorder, "Saved Collection") { onDismiss(); onOpenSaved() }
            MenuRow(Icons.Rounded.Edit, "Edit Profile & Passions") { onDismiss(); onEditProfile() }
            Spacer(modifier = Modifier.height(6.dp))
            MenuRow(Icons.AutoMirrored.Rounded.Logout, "Sign Out", isDestructive = true) { onDismiss(); onSignOut() }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(VyoraSurfaceElevated.copy(alpha = 0.7f))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isDestructive) MaterialTheme.colorScheme.error else VyoraTextPrimary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = if (isDestructive) MaterialTheme.colorScheme.error else VyoraTextPrimary
        )
    }
}
