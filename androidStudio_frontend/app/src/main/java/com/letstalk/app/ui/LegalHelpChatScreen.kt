
package com.letstalk.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.letstalk.app.api.BackendManager
import com.letstalk.app.api.UserDataState
import kotlinx.coroutines.launch

private data class LegalChatMessage(
    val text: String,
    val fromUser: Boolean,
    val sources: List<String> = emptyList()
)

@Composable
fun LegalHelpChatScreen(
    initialQuestion: String,
    initialChatId: String?,
    userDataState: UserDataState?,
    onRefreshUserData: () -> Unit
) {

    val userData = (userDataState as? UserDataState.Success)?.data

    var activeChatId by remember(initialQuestion, initialChatId) {
        mutableStateOf(initialChatId)
    }

    val selectedChat = userData?.legalHelpChats?.data
        ?.firstOrNull { it.id == activeChatId }


    // Keep the visible conversation stable while refreshed data is loading.
    val messages = remember(initialQuestion, initialChatId) {
        mutableStateListOf<LegalChatMessage>().apply {
            if (initialChatId == null && initialQuestion.isNotBlank()) {
                add(LegalChatMessage(text = initialQuestion, fromUser = true))
            }
        }
    }

    // When the backend returns an updated history, display that saved history.
    LaunchedEffect(selectedChat?.messages) {
        selectedChat?.let { chat ->
            messages.clear()
            chat.messages.sortedBy { it.createdAt }.forEach { message ->
                messages.add(
                    LegalChatMessage(
                        text = message.text,
                        fromUser = message.senderId == "user-1"
                    )
                )
            }
        }
    }

    val scope = rememberCoroutineScope()
    var answerLoading by remember { mutableStateOf(false) }
    var answerError by remember { mutableStateOf(false) }

    fun requestAnswer(question: String) {
        if (answerLoading) return

        answerLoading = true
        answerError = false

        scope.launch {
            try {
                val result = BackendManager.backend.askLegalQuestion(
                    question = question,
                    chatId = activeChatId
                )

                if (result.chatId.isNotBlank()) {
                    activeChatId = result.chatId
                }

                val answer = result.answer

                messages.add(
                    LegalChatMessage(
                        text = listOf(
                            answer.shortAnswer,
                            answer.explanation
                        ).filter { it.isNotBlank() }
                            .joinToString("\n\n"),
                        fromUser = false,
                        sources = answer.sources.map {
                            "${it.title}: ${it.url}"
                        }
                    )
                )

                onRefreshUserData()

            } catch (e: Exception) {
                answerError = true
            } finally {
                answerLoading = false
            }
        }
    }

    // Submit a new conversation's first question once, not after each refresh.
    LaunchedEffect(initialQuestion, initialChatId) {
        if (initialChatId == null && initialQuestion.isNotBlank()) {
            requestAnswer(initialQuestion)
        }
    }

    var questionText by rememberSaveable {
        mutableStateOf("")
    }

    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val backgroundInteraction = remember {
        MutableInteractionSource()
    }

    fun sendQuestion() {
        val question = questionText.trim()

        if (question.isEmpty() || answerLoading) return

        messages.add(
            LegalChatMessage(
                text = question,
                fromUser = true
            )
        )

        questionText = ""
        requestAnswer(question)
    }

    // Scroll to the newest message when the conversation grows.
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clickable(
                    interactionSource = backgroundInteraction,
                    indication = null
                ) {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                },
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Text(
                        text = "Ask a question to begin.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(messages) { message ->
                LegalMessageBubble(message)
            }

            if (answerLoading) {
                item {
                    Text("Loading...")
                }
            }

            if (answerError) {
                item {
                    Text(
                        text = "Unable to load legal answer.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 12.dp,
                    end = 12.dp,
                    top = 8.dp,
                    bottom = 8.dp
                ),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = questionText,
                onValueChange = { questionText = it },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text("Ask a follow-up question...")
                },
                shape = RoundedCornerShape(24.dp),
                maxLines = 4,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = { sendQuestion() }
                )
            )

            FilledIconButton(
                onClick = { sendQuestion() },
                enabled = questionText.isNotBlank() && !answerLoading,
                modifier = Modifier.size(52.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send question"
                )
            }
        }
    }
}

@Composable
private fun LegalMessageBubble(
    message: LegalChatMessage
) {
    val isUser = message.fromUser

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) {
            Arrangement.End
        } else {
            Arrangement.Start
        }
    ) {
        Column(
            modifier = Modifier.widthIn(max = 320.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isUser) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                border = if (isUser) {
                    null
                } else {
                    androidx.compose.foundation.BorderStroke(
                        0.5.dp,
                        MaterialTheme.colorScheme.outlineVariant
                    )
                },
                shadowElevation = if (isUser) 0.dp else 3.dp,
                tonalElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!isUser) {
                        Text(
                            text = "Legal Help",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isUser) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }

            // Source references attached to assistant responses.
            if (message.sources.isNotEmpty()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(start = 4.dp)
                ) {
                    Text(
                        text = "Sources",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    message.sources.forEach { source ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )

                                Text(
                                    text = source,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

