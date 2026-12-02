
package com.letstalk.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.letstalk.app.api.BackendChat
import com.letstalk.app.api.UserDataState
import com.letstalk.app.ui.theme.AppPrimaryColor
import com.letstalk.app.ui.theme.PrimaryLight
import com.letstalk.app.ui.theme.PrimaryLighter
import com.letstalk.app.ui.theme.PrimaryLightest
import com.letstalk.app.ui.theme.PrimaryWhite

private data class HomeActivity(
    val id: String,
    val title: String,
    val timestamp: String,
    val isLegal: Boolean
)

@Composable
fun HomeScreen(
    userDataState: UserDataState?,
    onMessage: () -> Unit,
    onAskLegal: () -> Unit,
    onRecentLegal: (String) -> Unit,
    onRecentUser: (String) -> Unit,
    onViewAll: () -> Unit
) {

    val userData = (userDataState as? UserDataState.Success)?.data

    val userChats = userData?.userChats?.data
    val legalChats = userData?.legalHelpChats?.data

    // Find the most recently active user conversation.
    fun latestChat(chats: List<BackendChat>?): BackendChat? {
        return chats?.maxByOrNull { chat ->
            chat.messages.maxOfOrNull { it.createdAt } ?: ""
        }
    }

    val recentUserChat = latestChat(userChats)
    // Expo-only display association: contact and chat lists share the same order.
    val recentChatIndex = userChats?.indexOfFirst { it.id == recentUserChat?.id } ?: -1
    val recentContactName = userData?.contacts?.data?.getOrNull(recentChatIndex)?.name



    // User-chat activity, excluding the featured conversation.
    val userActivities = userChats.orEmpty()
        .filter { chat ->
            chat.id != recentUserChat?.id && chat.messages.isNotEmpty()
        }
        .map { chat ->
            HomeActivity(
                id = chat.id,
                title = chat.title,
                timestamp = chat.messages.maxOf { it.createdAt },
                isLegal = false
            )
        }

    // Legal-help conversation activity.
    val legalActivities = legalChats.orEmpty()
        .filter { it.messages.isNotEmpty() }
        .map { chat ->
            HomeActivity(
                id = chat.id,
                title = chat.title,
                timestamp = chat.messages.maxOf { it.createdAt },
                isLegal = true
            )
        }

    // Combine, sort, and keep the three most recent entries.
    val recentActivities = (userActivities + legalActivities)
        .sortedByDescending { it.timestamp }
        .take(3)


    val dataError = userDataState is UserDataState.Error
    val dataLoading = userDataState == UserDataState.Loading

    val userChatsError = dataError ||
            userData?.userChats?.status in listOf("error", "unavailable")

    val legalChatsError = dataError ||
            userData?.legalHelpChats?.status in listOf("error", "unavailable")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryLightest),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        // Welcome section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Hi, Taylor",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "How can we help you today?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                HomeFamilyDecoration()
            }
        }

        // Primary action: Message co-parent
        item {
            Card(
                onClick = onMessage,
                enabled = recentUserChat != null,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = AppPrimaryColor
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                dataLoading -> "Loading..."
                                userChatsError -> "Unable to load data."
                                recentUserChat == null -> "No conversations yet"
                                else -> "Message ${recentContactName ?: recentUserChat.title}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = if (recentUserChat != null) {
                                "Continue your conversation"
                            } else {
                                "Your conversations will appear here."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }

        // Secondary action: Legal Help
        item {
            Surface(
                onClick = onAskLegal,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = PrimaryWhite,
                border = BorderStroke(
                    1.dp,
                    PrimaryLight
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PrimaryLighter
                    ) {
                        Icon(
                            imageVector = Icons.Default.Balance,
                            contentDescription = null,
                            tint = AppPrimaryColor,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(28.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ask a Legal Question",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = "Get clear, reliable legal information",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = AppPrimaryColor
                    )
                }
            }
        }

        // Recent Activity heading
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Recent Activity",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                TextButton(onClick = onViewAll) {
                    Text("View All")
                }
            }
        }


        // Recent Activity content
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

            else -> {
                items(recentActivities) { activity ->
                    RecentActivityCard(
                        icon = if (activity.isLegal) {
                            Icons.Default.QuestionAnswer
                        } else {
                            Icons.AutoMirrored.Filled.Chat
                        },
                        title = activity.title,
                        description = if (activity.isLegal) {
                            "Legal Help conversation"
                        } else {
                            "Recent message"
                        },
                        date = activity.timestamp.take(10),
                        onClick = {
                            if (activity.isLegal) {
                                onRecentLegal(activity.id)
                            } else {
                                onRecentUser(activity.id)
                            }
                        }
                    )
                }

                if (userChatsError || legalChatsError) {
                    item {
                        Text("Unable to load data.")
                    }
                } else if (recentActivities.isEmpty()) {
                    item {
                        Text("No recent activity yet.")
                    }
                }
            }
        }

    }
}

// Decorative family illustration beside welcome message
@Composable
private fun HomeFamilyDecoration() {
    Box(
        modifier = Modifier.size(
            width = 110.dp,
            height = 85.dp
        ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Groups,
            contentDescription = null,
            tint = PrimaryLight,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(75.dp)
        )

        Icon(
            imageVector = Icons.Default.Eco,
            contentDescription = null,
            tint = PrimaryLighter,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(55.dp)
        )
    }
}

// Reusable recent activity card
@Composable
private fun RecentActivityCard(
    icon: ImageVector,
    title: String,
    description: String,
    date: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = PrimaryWhite,
        border = BorderStroke(
            0.5.dp,
            MaterialTheme.colorScheme.outlineVariant
        ),
        shadowElevation = 1.dp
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
            Surface(
                color = PrimaryLighter,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AppPrimaryColor,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(24.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(3.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = date,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
