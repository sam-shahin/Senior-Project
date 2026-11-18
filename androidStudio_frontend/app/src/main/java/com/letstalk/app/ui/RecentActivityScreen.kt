
package com.letstalk.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

private enum class ActivityType {
    PERSON, LEGAL, ORGANIZATION
}

private data class ActivityEntry(
    val title: String,
    val description: String,
    val time: String,
    val type: ActivityType
)

private val mockActivity = listOf(
    ActivityEntry(
        "Changing a parenting schedule",
        "Legal Help conversation",
        "Today",
        ActivityType.LEGAL
    ),
    ActivityEntry(
        "Jamie Doe",
        "Recent message",
        "Yesterday",
        ActivityType.PERSON
    ),
    ActivityEntry(
        "Example Family Court",
        "Organization viewed",
        "2 days ago",
        ActivityType.ORGANIZATION
    ),
    ActivityEntry(
        "Understanding joint custody",
        "Legal Help conversation",
        "3 days ago",
        ActivityType.LEGAL
    ),
    ActivityEntry(
        "Riley Smith",
        "Recent message",
        "Last week",
        ActivityType.PERSON
    )
)

@Composable
fun RecentActivityScreen(
    onPersonClick: (String) -> Unit,
    onLegalClick: (String) -> Unit,
    onOrganizationClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Your recent activity",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        items(mockActivity) { activity ->
            val icon: ImageVector = when (activity.type) {
                ActivityType.PERSON -> Icons.AutoMirrored.Filled.Chat
                ActivityType.LEGAL -> Icons.Default.Gavel
                ActivityType.ORGANIZATION -> Icons.Default.AccountBalance
            }

            Surface(
                onClick = {
                    when (activity.type) {
                        ActivityType.PERSON ->
                            onPersonClick(activity.title)
                        ActivityType.LEGAL ->
                            onLegalClick(activity.title)
                        ActivityType.ORGANIZATION ->
                            onOrganizationClick(activity.title)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    0.5.dp,
                    MaterialTheme.colorScheme.outlineVariant
                ),
                shadowElevation = 1.dp,
                tonalElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = 14.dp,
                        vertical = 10.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(8.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = activity.title,
                            style = MaterialTheme.typography.titleSmall
                        )

                        Text(
                            text = activity.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = activity.time,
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
    }
}
