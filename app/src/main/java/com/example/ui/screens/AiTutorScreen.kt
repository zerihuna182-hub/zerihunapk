package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.model.AiTutorBookmark
import com.example.model.ChatMessage
import com.example.model.Subject
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.EthioGlassCard
import com.example.ui.theme.LocalEthioColors
import com.example.ui.viewmodel.AiTaskState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTutorScreen(
    selectedSubject: Subject,
    selectedGrade: Int,
    messages: List<ChatMessage>,
    aiState: AiTaskState<Unit>,
    bookmarks: List<AiTutorBookmark>,
    currentLanguage: AppLanguage,
    onContextChanged: (Subject, Int) -> Unit,
    onSendMessage: (String, Bitmap?) -> Unit,
    onClearChat: () -> Unit,
    onSaveBookmark: (String, String) -> Unit,
    onDeleteBookmark: (String) -> Unit
) {
    val strings = LocalStrings.current
    val extra = LocalEthioColors.current
    val context = LocalContext.current

    var inputText by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showBookmarksSheet by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                @Suppress("DEPRECATION")
                val rawBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(
                        ImageDecoder.createSource(context.contentResolver, uri)
                    )
                } else {
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                // Scale down to keep payload well below 20MB
                val maxDim = 1024
                val ratio = minOf(maxDim.toFloat() / rawBitmap.width, maxDim.toFloat() / rawBitmap.height, 1f)
                attachedBitmap = if (ratio < 1f) {
                    Bitmap.createScaledBitmap(
                        rawBitmap,
                        (rawBitmap.width * ratio).toInt().coerceAtLeast(1),
                        (rawBitmap.height * ratio).toInt().coerceAtLeast(1),
                        true
                    )
                } else {
                    rawBitmap
                }
            } catch (_: Exception) {
                attachedBitmap = null
            }
        }
    }

    LaunchedEffect(messages.size, aiState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem((messages.size - 1).coerceAtLeast(0))
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(extra.accentBlue, extra.accentPurple))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = strings.aiTutorTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${strings.aiTutorSubtitle} • ${currentLanguage.nativeLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.accentBlue
                            )
                        }
                    }
                    Row {
                        IconButton(
                            onClick = { showBookmarksSheet = true },
                            modifier = Modifier.testTag("ai_bookmarks_button")
                        ) {
                            Icon(
                                Icons.Rounded.Bookmarks,
                                contentDescription = strings.savedAnswers,
                                tint = extra.accentPurple
                            )
                        }
                        IconButton(
                            onClick = onClearChat,
                            modifier = Modifier.testTag("ai_clear_chat_button")
                        ) {
                            Icon(
                                Icons.Rounded.Refresh,
                                contentDescription = strings.clearChat
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Grade pills (9-12)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (9..12).forEach { grade ->
                        FilterChip(
                            selected = selectedGrade == grade,
                            onClick = { onContextChanged(selectedSubject, grade) },
                            label = { Text("${strings.gradeWord} $grade") }
                        )
                    }
                }

                // Subject pills
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Subject.entries.forEach { subj ->
                        FilterChip(
                            selected = selectedSubject == subj,
                            onClick = { onContextChanged(subj, selectedGrade) },
                            label = { Text(strings.subjectName(subj)) },
                            leadingIcon = {
                                Icon(
                                    subj.icon,
                                    contentDescription = null,
                                    tint = subj.color,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
            }
        }

        // Chat Feed
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    EthioGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "${strings.subjectName(selectedSubject)} • ${strings.gradeWord} $selectedGrade",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = extra.accentBlue
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = strings.askAiCardDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        val quickPrompts = listOf(
                            strings.promptExplainUnit to "Explain the key concepts of ${selectedSubject.name} Grade $selectedGrade Unit 1 clearly.",
                            strings.promptStepByStep to "Give me a challenging ${selectedSubject.name} Grade $selectedGrade practice problem and solve it step-by-step.",
                            strings.promptExamTips to "Share top Ethiopian national exam tips and common mistakes in Grade $selectedGrade ${selectedSubject.name}.",
                            strings.promptRealLife to "Explain a major concept in Grade $selectedGrade ${selectedSubject.name} using an everyday example from Ethiopia.",
                            strings.promptSummarize to "Summarize the core formulas and definitions of Grade $selectedGrade ${selectedSubject.name}."
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            quickPrompts.forEach { (label, prompt) ->
                                SuggestionChip(
                                    onClick = { onSendMessage(prompt, null) },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val msgIndex = messages.indexOf(msg)
                val previousUserMsg = if (!msg.fromUser && msgIndex > 0) {
                    messages.subList(0, msgIndex).lastOrNull { it.fromUser }?.text ?: strings.subjectName(selectedSubject)
                } else {
                    strings.subjectName(selectedSubject)
                }
                ChatBubble(
                    message = msg,
                    onSaveClick = if (!msg.fromUser) {
                        { onSaveBookmark(previousUserMsg, msg.text) }
                    } else null
                )
            }

            if (aiState is AiTaskState.Loading) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = strings.loadingLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.accentBlue
                        )
                    }
                }
            } else if (aiState is AiTaskState.Streaming) {
                item {
                    ChatBubble(
                        message = ChatMessage(
                            id = "streaming",
                            fromUser = false,
                            text = aiState.partialText
                        ),
                        onSaveClick = null
                    )
                }
            } else if (aiState is AiTaskState.Error) {
                item {
                    ErrorRetryCard(message = aiState.message)
                }
            }
        }

        // Attached photo preview
        if (attachedBitmap != null) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        bitmap = attachedBitmap!!.asImageBitmap(),
                        contentDescription = strings.photoAttached,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = strings.photoAttached,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { attachedBitmap = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.removePhoto)
                        Spacer(Modifier.width(4.dp))
                        Text(strings.removePhoto)
                    }
                }
            }
        }

        // Composer
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("ai_attach_photo_button")
                ) {
                    Icon(
                        Icons.Rounded.AddPhotoAlternate,
                        contentDescription = strings.attachPhoto,
                        tint = extra.accentBlue
                    )
                }
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text(strings.askPlaceholder) },
                    maxLines = 3,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input")
                )
                Spacer(Modifier.width(8.dp))
                val isBusy = aiState is AiTaskState.Loading || aiState is AiTaskState.Streaming
                IconButton(
                    onClick = {
                        val toSend = inputText
                        val bmp = attachedBitmap
                        inputText = ""
                        attachedBitmap = null
                        onSendMessage(toSend, bmp)
                    },
                    enabled = !isBusy && (inputText.isNotBlank() || attachedBitmap != null),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (!isBusy && (inputText.isNotBlank() || attachedBitmap != null)) {
                                extra.accentBlue
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                        .testTag("ai_send_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        contentDescription = strings.send,
                        tint = Color.White
                    )
                }
            }
        }
    }

    if (showBookmarksSheet) {
        ModalBottomSheet(onDismissRequest = { showBookmarksSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = strings.savedAnswers,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(12.dp))
                if (bookmarks.isEmpty()) {
                    Text(
                        text = strings.noSavedAnswers,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.height(360.dp)
                    ) {
                        items(bookmarks, key = { it.id }) { item ->
                            EthioGlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${strings.subjectName(Subject.fromRaw(item.subject))} • ${strings.gradeWord} ${item.grade}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = extra.accentBlue
                                    )
                                    IconButton(onClick = { onDeleteBookmark(item.id) }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = strings.deleteBtn
                                        )
                                    }
                                }
                                Text(
                                    text = item.question,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = item.answer,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 5
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    onSaveClick: (() -> Unit)?
) {
    val strings = LocalStrings.current
    val extra = LocalEthioColors.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 330.dp),
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.fromUser) 18.dp else 4.dp,
                bottomEnd = if (message.fromUser) 4.dp else 18.dp
            ),
            color = if (message.fromUser) {
                MaterialTheme.colorScheme.primary
            } else {
                extra.glassSurface
            },
            border = if (message.fromUser) null else BorderStroke(1.dp, extra.cardBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (message.hasImage) {
                    Text(
                        text = "[${strings.photoAttached}]",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (message.fromUser) MaterialTheme.colorScheme.onPrimary else extra.accentBlue
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (message.fromUser) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                if (onSaveClick != null) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onSaveClick)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.BookmarkAdd,
                            contentDescription = strings.saveAnswer,
                            tint = extra.accentPurple,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = strings.saveAnswer,
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.accentPurple
                        )
                    }
                }
            }
        }
    }
}
