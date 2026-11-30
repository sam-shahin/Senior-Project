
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
import com.letstalk.app.ui.theme.AppPrimaryColor
import com.letstalk.app.ui.theme.PrimaryLight
import com.letstalk.app.ui.theme.PrimaryWhite
import com.letstalk.app.api.UserDataState

//private data class Contact(
//    val name: String,
//    val relationship: String
//)
//
//private data class SavedOrganization(
//    val name: String,
//    val description: String,
//    val icon: ImageVector
//)
//
//private val mockContacts = listOf(
//    Contact("Jamie Doe", "Co-parent"),
//    Contact("Riley Smith", "Family"),
//    Contact("Alex Taylor", "Attorney")
//)
//
//
//private data class Organization(
//    val name: String,
//    val description: String,
//    val icon: ImageVector
//)
//
//private val mockOrganizations = listOf(
//    Organization(
//        "Example Family Court",
//        "Family law, custody, and support services",
//        Icons.Default.AccountBalance
//    ),
//    Organization(
//        "Example Legal Aid Center",
//        "Legal assistance and family law guidance",
//        Icons.Default.Gavel
//    ),
//    Organization(
//        "Example Mediation Center",
//        "Family mediation and conflict resolution",
//        Icons.Default.Groups
//    ),
//    Organization(
//        "Example Community Center",
//        "Community programs and family support",
//        Icons.Default.LocationCity
//    )
//)


@Composable
fun ContactsScreen(
    userDataState: UserDataState?,
    onContactClick: (String) -> Unit,
    onOrganizationClick: (String) -> Unit
) {
    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    val userData = (userDataState as? UserDataState.Success)?.data

    val contacts = userData?.contacts?.data.orEmpty()
    val organizations = userData?.savedOrganizations?.data.orEmpty()

    val contactsError =
        userDataState is UserDataState.Error ||
                userData?.contacts?.status in listOf("error", "unavailable")

    val organizationsError =
        userDataState is UserDataState.Error ||
                userData?.savedOrganizations?.status in listOf("error", "unavailable")

    val dataLoading =
        userDataState == UserDataState.Loading || userDataState == null

    val filteredContacts = contacts.filter {
        it.name.contains(searchQuery, ignoreCase = true)
    }

    val filteredOrganizations = organizations.filter {
        it.name.contains(searchQuery, ignoreCase = true)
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
            item {
                SectionHeading(
                    title = "People",
                    icon = Icons.Default.Groups
                )
            }

            when {
                dataLoading -> {
                    item { Text("Loading...") }
                }

                contactsError -> {
                    item { Text("Unable to load data.") }
                }

                filteredContacts.isEmpty() -> {
                    item {
                        Text(
                            text = if (searchQuery.isNotBlank()) {
                                "No matching people."
                            } else {
                                "No contacts yet."
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    items(filteredContacts) { contact ->
                        DirectoryItem(
                            title = contact.name,
                            subtitle = "Contact",
                            icon = Icons.Default.Person,
                            onClick = {
                                onContactClick(contact.name)
                            }
                        )
                    }
                }
            }

            // Organizations section
            item {
                Spacer(Modifier.height(4.dp))

                SectionHeading(
                    title = "Organizations",
                    icon = Icons.Default.AccountBalance
                )
            }

            when {
                dataLoading -> {
                    item { Text("Loading...") }
                }

                organizationsError -> {
                    item { Text("Unable to load data.") }
                }

                filteredOrganizations.isEmpty() -> {
                    item {
                        Text(
                            text = if (searchQuery.isNotBlank()) {
                                "No matching organizations."
                            } else {
                                "No saved organizations yet."
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    items(filteredOrganizations) { organization ->
                        DirectoryItem(
                            title = organization.name,
                            subtitle = organization.phone
                                ?: organization.website
                                ?: "Saved organization",
                            icon = Icons.Default.AccountBalance,
                            onClick = {
                                onOrganizationClick(organization.name)
                            }
                        )
                    }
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

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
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
                tint = AppPrimaryColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

