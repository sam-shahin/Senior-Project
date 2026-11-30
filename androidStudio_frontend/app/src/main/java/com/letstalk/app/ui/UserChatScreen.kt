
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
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
import com.letstalk.app.ChatCache.messages
import com.letstalk.app.api.BackendManager
import com.letstalk.app.api.UserDataState
import kotlinx.coroutines.launch


////communication mock testing
////import com.letstalk.app.mock.getBackendTestResponse
//import com.letstalk.app.api.getLegalAnswer
//import com.letstalk.app.api.getTopicSlug // very simple parsing


private data class ChatMessage(
    val text: String,
    val time: String,
    val fromCurrentUser: Boolean
)

@Composable
fun UserChatScreen(
    chatId: String?,
    userDataState: UserDataState?,
    onRefreshUserData: () -> Unit
) {

    val userData = (userDataState as? UserDataState.Success)?.data

    val dataLoading =
        userDataState == UserDataState.Loading || userDataState == null

    val dataError =
        userDataState is UserDataState.Error ||
                userData?.userChats?.status in listOf("error", "unavailable")

    val selectedChat = userData?.userChats?.data
        ?.firstOrNull { it.id == chatId }

    // Temporary test identity from DemoBackend.
    val currentUserId = "user-1"

    val messages = remember(selectedChat?.id, selectedChat?.messages) {
        mutableStateListOf<ChatMessage>().apply {
            selectedChat?.messages
                ?.sortedBy { it.createdAt }
                ?.forEach { message ->
                    add(
                        ChatMessage(
                            text = message.text,
                            time = message.createdAt,
                            fromCurrentUser =
                                message.senderId == currentUserId
                        )
                    )
                }
        }
    }

    var sendingMessage by remember { mutableStateOf(false) }
    var sendError by remember { mutableStateOf(false) }


    var messageText by rememberSaveable(chatId) {
        mutableStateOf("")
    }

    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val backgroundInteraction = remember {
        MutableInteractionSource()
    }

    //communication mock testing
    val scope = rememberCoroutineScope()

    fun sendMessage() {
        val text = messageText.trim()
        val chatId = selectedChat?.id ?: return

        if (text.isEmpty() || sendingMessage) return

        sendingMessage = true
        sendError = false

        scope.launch {
            try {
                val response = BackendManager.backend.sendUserMessage(
                    chatId = chatId,
                    text = text
                )

                messages.add(
                    ChatMessage(
                        text = response.text,
                        time = response.createdAt,
                        fromCurrentUser = true
                    )
                )

                messageText = ""
                onRefreshUserData()
            } catch (e: Exception) {
                sendError = true
            } finally {
                sendingMessage = false
            }
        }
    }


    // Show the newest message when a message is added.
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


        // Scrollable conversation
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when {
                dataLoading -> {
                    item {
                        Text("Loading...")
                    }
                }

                dataError -> {
                    item {
                        Text("Unable to load data.")
                    }
                }

                selectedChat == null -> {
                    item {
                        Text("Conversation unavailable.")
                    }
                }

                messages.isEmpty() -> {
                    item {
                        Text("No messages yet.")
                    }
                }

                else -> {
                    itemsIndexed(messages) { _, message ->
                        MessageBubble(message)
                    }
                }
            }

            if (sendError) {
                item {
                    Text(
                        text = "Unable to send message.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }


        // Divider above message entry
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )

        // Message entry area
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
                value = messageText,
                onValueChange = { messageText = it },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text("Type a message...")
                },
                shape = RoundedCornerShape(24.dp),
                maxLines = 4,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = { sendMessage() }
                )
            )

            FilledIconButton(
                onClick = { sendMessage() },
                enabled = messageText.isNotBlank() &&
                        selectedChat != null &&
                        !sendingMessage &&
                        !dataError &&
                        !dataLoading,
                modifier = Modifier.size(52.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send message"
                )
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessage
) {
    val backgroundColor = if (message.fromCurrentUser) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }

    val textColor = if (message.fromCurrentUser) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromCurrentUser) {
            Arrangement.End
        } else {
            Arrangement.Start
        }
    ) {
        Surface(
            color = backgroundColor,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.widthIn(max = 290.dp)
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 14.dp,
                    vertical = 10.dp
                ),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = message.text,
                    color = textColor,
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = message.time,
                    color = textColor.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}
