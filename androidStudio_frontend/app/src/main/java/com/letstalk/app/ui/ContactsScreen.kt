
package com.letstalk.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.layout.imePadding

private data class Contact(
    val name: String,
    val relationship: String
)

private data class SavedOrganization(
    val name: String,
    val description: String,
    val icon: ImageVector
)

private val mockContacts = listOf(
    Contact("Jamie Doe", "Co-parent"),
    Contact("Riley Smith", "Family"),
    Contact("Alex Taylor", "Attorney")
)


private data class Organization(
    val name: String,
    val description: String,
    val icon: ImageVector
)

private val mockOrganizations = listOf(
    Organization(
        "Example Family Court",
        "Family law, custody, and support services",
        Icons.Default.AccountBalance
    ),
    Organization(
        "Example Legal Aid Center",
        "Legal assistance and family law guidance",
        Icons.Default.Gavel
    ),
    Organization(
        "Example Mediation Center",
        "Family mediation and conflict resolution",
        Icons.Default.Groups
    ),
    Organization(
        "Example Community Center",
        "Community programs and family support",
        Icons.Default.LocationCity
    )
)


@Composable
fun ContactsScreen(
    onContactClick: (String) -> Unit,
    onOrganizationClick: (String) -> Unit
) {
    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    val filteredContacts = mockContacts.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.relationship.contains(searchQuery, ignoreCase = true)
    }

    val filteredOrganizations = mockOrganizations.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
    }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val backgroundInteraction = remember {
        MutableInteractionSource()
    }




    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .clickable(
                interactionSource = backgroundInteraction,
                indication = null
            ) {
                focusManager.clearFocus()
                keyboardController?.hide()
            }
    ) {
        // Fixed search field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = {
                Text("Search contacts or organizations")
            },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { searchQuery = "" }
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Clear search"
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp)
        )

        // Scrollable list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                bottom = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // People section
            if (filteredContacts.isNotEmpty()) {
                item {
                    SectionHeading(
                        title = "People",
                        icon = Icons.Default.Groups
                    )
                }

                items(filteredContacts) { contact ->
                    DirectoryItem(
                        title = contact.name,
                        subtitle = contact.relationship,
                        icon = Icons.Default.Person,
                        onClick = {
                            onContactClick(contact.name)
                        }
                    )
                }
            }

            // Organizations section
            if (filteredOrganizations.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))

                    SectionHeading(
                        title = "Organizations",
                        icon = Icons.Default.AccountBalance
                    )
                }

                items(filteredOrganizations) { organization ->
                    DirectoryItem(
                        title = organization.name,
                        subtitle = organization.description,
                        icon = organization.icon,
                        onClick = {
                            onOrganizationClick(organization.name)
                        }
                    )
                }
            }

            // No search results
            if (
                filteredContacts.isEmpty() &&
                filteredOrganizations.isEmpty()
            ) {
                item {
                    Text(
                        text = "No matching people or organizations.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            }
        }
    }

}

@Composable
private fun SectionHeading(
    title: String,
    icon: ImageVector
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun DirectoryItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.outlinedCardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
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
