
package com.letstalk.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.letstalk.app.api.UserDataState
import com.letstalk.app.ui.theme.AppPrimaryColor
import com.letstalk.app.ui.theme.PrimaryLight
import com.letstalk.app.ui.theme.PrimaryLighter
import com.letstalk.app.ui.theme.PrimaryWhite

private data class CommonLegalQuestion(
    val question: String,
    val icon: ImageVector
)

private val commonQuestions = listOf(
    CommonLegalQuestion(
        "How does child custody work?",
        Icons.Default.Groups
    ),
    CommonLegalQuestion(
        "How is child support determined?",
        Icons.Default.Description
    ),
    CommonLegalQuestion(
        "How can a parenting agreement be changed?",
        Icons.Default.Gavel
    ),
    CommonLegalQuestion(
        "What happens if a parenting schedule is not followed?",
        Icons.AutoMirrored.Filled.EventNote
    )
)

@Composable
fun LegalHelpScreen(
    userDataState: UserDataState?,
    focusQuestionOnOpen: Boolean = false,
    onQuestionFocusHandled: () -> Unit = {},
    onAskQuestion: (String) -> Unit,
    onRecentQuestionClick: (String) -> Unit,
    onViewAllHistory: () -> Unit
) {
    val userData = (userDataState as? UserDataState.Success)?.data

    val legalChats = userData?.legalHelpChats?.data.orEmpty()

    val dataLoading =
        userDataState == UserDataState.Loading || userDataState == null

    val dataError =
        userDataState is UserDataState.Error ||
                userData?.legalHelpChats?.status in listOf("error", "unavailable")

// Most recently active conversations first.
    val recentQuestions = legalChats.sortedByDescending { chat ->
        chat.messages.maxOfOrNull { it.createdAt } ?: ""
    }


    var questionText by rememberSaveable {
        mutableStateOf("")
    }

    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val backgroundInteraction = remember {
        MutableInteractionSource()
    }

    LaunchedEffect(focusQuestionOnOpen) {
        if (focusQuestionOnOpen) {
            focusRequester.requestFocus()
            keyboardController?.show()
            onQuestionFocusHandled()
        }
    }

    fun submitQuestion(question: String) {
        val trimmed = question.trim()

        if (trimmed.isNotEmpty()) {
            questionText = ""
            focusManager.clearFocus()
            keyboardController?.hide()
            onAskQuestion(trimmed)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {

        LazyColumn(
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
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Welcome card
            item {
                LegalWelcomeCard()
            }

            // Common Questions heading
            item {
                Spacer(Modifier.height(4.dp))

                LegalSectionHeading(
                    title = "Common Questions",
                    icon = Icons.Default.Lightbulb
                )
            }

            // Common Questions cards
            items(commonQuestions) { item ->
                LegalQuestionCard(
                    title = item.question,
                    icon = item.icon,
                    onClick = {
                        submitQuestion(item.question)
                    }
                )
            }

            // Recent Questions heading
            item {
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegalSectionHeading(
                        title = "Recent Questions",
                        icon = Icons.Default.History
                    )

                    TextButton(
                        onClick = onViewAllHistory
                    ) {
                        Text("View All")
                    }
                }
            }


            // Recent Question cards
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

                recentQuestions.isEmpty() -> {
                    item {
                        Text(
                            text = "No recent questions yet.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    items(recentQuestions) { chat ->
                        LegalQuestionCard(
                            title = chat.title,
                            icon = Icons.AutoMirrored.Filled.Chat,
                            onClick = {
                                onRecentQuestionClick(chat.id)
                            }
                        )
                    }
                }
            }


            // Legal disclaimer
            item {
                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Legal Help provides general legal information, not personalized legal advice.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Divider above entry
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )

        // Question entry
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
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                placeholder = {
                    Text("Ask a legal question...")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null
                    )
                },
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AppPrimaryColor,
                    unfocusedBorderColor = PrimaryLight,
                    focusedContainerColor = PrimaryLighter,
                    unfocusedContainerColor = PrimaryLighter,
                ),
                maxLines = 4,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = {
                        submitQuestion(questionText)
                    }
                )
            )

            FilledIconButton(
                onClick = {
                    submitQuestion(questionText)
                },
                enabled = questionText.isNotBlank(),
                modifier = Modifier.size(52.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Ask question"
                )
            }
        }
    }
}

// Lavender welcome section
@Composable
private fun LegalWelcomeCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = PrimaryLighter
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Surface(
                shape = RoundedCornerShape(50),
                color = PrimaryLight.copy(alpha = 0.45f)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = null,
                    tint = AppPrimaryColor,
                    modifier = Modifier
                        .padding(12.dp)
                        .size(30.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "How can we help you today?",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Ask a legal question, explore common topics, or continue a previous conversation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Reusable section heading
@Composable
private fun LegalSectionHeading(
    title: String,
    icon: ImageVector
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AppPrimaryColor,
            modifier = Modifier.size(22.dp)
        )

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// Reusable question card style
@Composable
private fun LegalQuestionCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = PrimaryWhite,
        border = BorderStroke(
            width = 1.dp,
            color = PrimaryLight.copy(alpha = 0.65f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 14.dp,
                    vertical = 12.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AppPrimaryColor,
                modifier = Modifier.size(22.dp)
            )

            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = AppPrimaryColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
