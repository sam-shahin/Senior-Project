
package com.letstalk.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.letstalk.app.api.UserDataState

//private data class LegalHistoryEntry(
//    val question: String,
//    val preview: String,
//    val date: String
//)
//
//private val mockLegalHistory = listOf(
//    LegalHistoryEntry(
//        question = "Understanding joint custody",
//        preview = "General information about custody arrangements.",
//        date = "November 12"
//    ),
//    LegalHistoryEntry(
//        question = "Changing a parenting schedule",
//        preview = "Information about modifying parenting arrangements.",
//        date = "November 10"
//    ),
//    LegalHistoryEntry(
//        question = "Preparing for a family court hearing",
//        preview = "General preparation and court procedures.",
//        date = "November 7"
//    ),
//    LegalHistoryEntry(
//        question = "How is child support determined?",
//        preview = "An overview of child support considerations.",
//        date = "November 4"
//    ),
//    LegalHistoryEntry(
//        question = "What happens if a parenting plan is not followed?",
//        preview = "General information about parenting-plan compliance.",
//        date = "October 29"
//    )
//)

@Composable
fun LegalHelpHistoryScreen(
    userDataState: UserDataState?,
    onConversationClick: (String) -> Unit
) {
    val userData = (userDataState as? UserDataState.Success)?.data

    val legalChats = userData?.legalHelpChats?.data.orEmpty()

    val dataLoading =
        userDataState == UserDataState.Loading || userDataState == null

    val dataError =
        userDataState is UserDataState.Error ||
                userData?.legalHelpChats?.status in listOf("error", "unavailable")

    val history = legalChats.sortedByDescending { chat ->
        chat.messages.maxOfOrNull { it.createdAt } ?: ""
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Previous conversations",
                style = MaterialTheme.typography.titleMedium
            )
        }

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

            history.isEmpty() -> {
                item {
                    Text("No previous conversations yet.")
                }
            }

            else -> {
                items(history) { chat ->
                    OutlinedCard(
                        onClick = {
                            onConversationClick(chat.id)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 14.dp,
                                    vertical = 10.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = chat.title,
                                    style = MaterialTheme.typography.titleSmall
                                )

                                Text(
                                    text = chat.messages.lastOrNull()?.text
                                        ?: "No messages yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = chat.messages.lastOrNull()?.createdAt
                                        ?.take(10)
                                        ?: "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

    }
}
