
package com.letstalk.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.letstalk.app.mock.HomeScreen
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import com.letstalk.app.ui.theme.PrimaryLightest
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.size
import com.letstalk.app.api.UserDataState

private object Routes {
    const val HOME = "home"
    const val CONTACTS = "contacts"
    const val LEGAL_HELP = "legal_help"
    const val TBD = "TBD"
    const val SETTINGS = "settings"
    const val USER_CHAT = "user_chat"
    const val RECENT_ACTIVITY = "recent_activity"
    const val LEGAL_HISTORY = "legal_history"
    const val LEGAL_CHAT = "legal_chat"
    const val ORGANIZATION = "organization"
    const val SETTINGS_PROFILE = "settings_profile"
    const val SETTINGS_PRIVACY = "settings_privacy"
    const val SETTINGS_NOTIFICATIONS = "settings_notifications"
    const val SETTINGS_APPEARANCE = "settings_appearance"
    const val SETTINGS_ABOUT = "settings_about"
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LetsTalkApp(
    userDataState: UserDataState?,
    onRefreshUserData: () -> Unit
) {

    val navController = rememberNavController()

    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.HOME

    val snackbarHostState = remember { SnackbarHostState() }

    var showAddOptions by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()

    // The general navigation destinations
    val mainRoutes = listOf(
        Routes.HOME,
        Routes.CONTACTS,
        Routes.LEGAL_HELP,
        Routes.SETTINGS
    )

    var selectedContactName by remember {
        mutableStateOf("Jamie Doe") // default mock contact
    }
    var selectedOrganizationId by remember {
        mutableStateOf<String?>(null)
    }
    var focusLegalQuestion by remember {
        mutableStateOf(false)
    }
    var selectedLegalQuestion by remember {
        mutableStateOf("")
    }

    var selectedLegalChatId by remember {
        mutableStateOf<String?>(null)
    }

    val selectedOrganization =
        (userDataState as? UserDataState.Success)
            ?.data
            ?.savedOrganizations
            ?.data
            ?.firstOrNull { it.id == selectedOrganizationId }

    var selectedUserChatId by remember {
        mutableStateOf<String?>(null)
    }

    val selectedUserChat =
        (userDataState as? UserDataState.Success)
            ?.data
            ?.userChats
            ?.data
            ?.firstOrNull { it.id == selectedUserChatId }

    // Expo-only display association: contact and chat lists share the same order.
    // Navigation still uses the real chat ID.
    val selectedChatIndex = (userDataState as? UserDataState.Success)
        ?.data?.userChats?.data?.indexOfFirst { it.id == selectedUserChatId } ?: -1
    val selectedChatDisplayName = (userDataState as? UserDataState.Success)
        ?.data?.contacts?.data?.getOrNull(selectedChatIndex)?.name
        ?: selectedUserChat?.title

    // Header title for the current screen
    val screenTitle = when (currentRoute) {
        Routes.HOME -> "Let's Talk"
        Routes.CONTACTS -> "Contacts & Organizations"
        Routes.LEGAL_HELP -> "Legal Help"
        Routes.LEGAL_CHAT -> "Legal Help"
        Routes.SETTINGS -> "Settings"
        Routes.USER_CHAT -> selectedChatDisplayName ?: "Messages"
        Routes.RECENT_ACTIVITY -> "Recent Activity"
        Routes.LEGAL_HISTORY -> "Legal Help History"
        Routes.ORGANIZATION -> "Organization"
        Routes.SETTINGS_PROFILE -> "Profile"
        Routes.SETTINGS_PRIVACY -> "Privacy & Security"
        Routes.SETTINGS_NOTIFICATIONS -> "Notifications"
        Routes.SETTINGS_APPEARANCE -> "Appearance"
        Routes.SETTINGS_ABOUT -> "About Let's Talk"
        else -> "Let's Talk"
    }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val selectedMainRoute = when (currentRoute) {
        Routes.RECENT_ACTIVITY -> Routes.HOME

        Routes.USER_CHAT,
        Routes.ORGANIZATION -> Routes.CONTACTS

        Routes.LEGAL_CHAT,
        Routes.LEGAL_HISTORY -> Routes.LEGAL_HELP

        Routes.SETTINGS_PROFILE,
        Routes.SETTINGS_PRIVACY,
        Routes.SETTINGS_NOTIFICATIONS,
        Routes.SETTINGS_APPEARANCE,
        Routes.SETTINGS_ABOUT -> Routes.SETTINGS

        else -> currentRoute
    }

    Scaffold(
        containerColor = PrimaryLightest,

        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryLightest
                ),
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                },


                title = {
                    when (currentRoute) {

                        Routes.USER_CHAT -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .padding(10.dp)
                                            .size(24.dp)
                                    )
                                }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = selectedChatDisplayName ?: "Messages",
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text(
                                        text = "Contact",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Routes.LEGAL_CHAT -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Balance,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .padding(10.dp)
                                            .size(24.dp)
                                    )
                                }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Legal Help",
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text(
                                        text = "Legal Assistant",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        else -> {
                            Text(screenTitle)
                        }
                    }
                },


                navigationIcon = {
                    if (navController.previousBackStackEntry != null) {
                        IconButton(
                            onClick = {
                                navController.popBackStack()
                            }
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                }
            )
        },

        bottomBar = {
            if (!WindowInsets.isImeVisible) {
                NavigationBar {

                    @Composable
                    fun NavButton(
                        label: String,
                        route: String,
                        icon: androidx.compose.ui.graphics.vector.ImageVector,
                        enabled: Boolean = true
                    ) {
                        NavigationBarItem(
                            selected = selectedMainRoute == route,
                            enabled = enabled,
                            onClick = {
                                if (currentRoute != route) {
                                    navController.navigate(route) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            icon = {
                                Icon(icon, contentDescription = label)
                            },
                            label = { Text(label) }
                        )
                    }

                    NavButton("Home", Routes.HOME, Icons.Default.Home)
                    NavButton("Contacts", Routes.CONTACTS, Icons.Default.Groups)
                    NavButton("Legal Help", Routes.LEGAL_HELP, Icons.Default.Balance)
                    // Spacer(modifier = Modifier.weight(1f))
                    NavButton(
                        "TBD",
                        Routes.TBD,
                        Icons.Default.DateRange,
                        enabled = false
                    )
                    NavButton("Settings", Routes.SETTINGS, Icons.Default.Settings)
                }
            }
        },

        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },

        floatingActionButton = {
            if (currentRoute == Routes.CONTACTS) {
                ExtendedFloatingActionButton(
                    onClick = {
                        showAddOptions = true
                    },
                    icon = {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text("Add")
                    }
                )
            }
        },

    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable(Routes.HOME) {
                HomeScreen(
                    userDataState = userDataState,
                    onMessage = {
                        val recentChat = (userDataState as? UserDataState.Success)
                            ?.data
                            ?.userChats
                            ?.data
                            ?.maxByOrNull { chat ->
                                chat.messages.maxOfOrNull { it.createdAt } ?: ""
                            }

                        if (recentChat != null) {
                            selectedUserChatId = recentChat.id
                            navController.navigate(Routes.USER_CHAT)
                        }
                    },
                    onAskLegal = {
                        focusLegalQuestion = true
                        navController.navigate(Routes.LEGAL_HELP) {
                            launchSingleTop = true
                        }
                    },
                    onRecentLegal = { chatId ->
                        selectedLegalChatId = chatId
                        selectedLegalQuestion = ""
                        navController.navigate(Routes.LEGAL_CHAT)
                    },
                    onRecentUser = { chatId ->
                        selectedUserChatId = chatId
                        navController.navigate(Routes.USER_CHAT)
                    },
                    onViewAll = {
                        navController.navigate(Routes.RECENT_ACTIVITY)
                    }
                )
            }

            composable(Routes.LEGAL_CHAT) {
                LegalHelpChatScreen(
                    initialQuestion = selectedLegalQuestion,
                    initialChatId = selectedLegalChatId,
                    userDataState = userDataState,
                    onRefreshUserData = onRefreshUserData
                )
            }

            composable(Routes.ORGANIZATION) {
                OrganizationScreen(
                    organization = selectedOrganization
                )
            }

            composable(Routes.CONTACTS) {
                ContactsScreen(
                    userDataState = userDataState,
                    onContactClick = { contactId ->
                        val data = (userDataState as? UserDataState.Success)?.data
                        // Expo-only association: contacts and user chats share list order.
                        // Navigate by chat ID; never compare display names or titles.
                        val contactIndex = data?.contacts?.data.orEmpty() //---------THIS IS A BANDAID BECAUSE THERE IS NO ID ASSOCATION BETWEEN CHATS AND USERS YET
                            .indexOfFirst { it.id == contactId }
                        val chat = if (contactIndex >= 0) {
                            data?.userChats?.data?.getOrNull(contactIndex)
                        } else null

                        if (chat != null) {
                            selectedUserChatId = chat.id
                            navController.navigate(Routes.USER_CHAT)
                        }
                    },
                    onOrganizationClick = { organizationId ->
                        val organization =
                            (userDataState as? UserDataState.Success)
                                ?.data
                                ?.savedOrganizations
                                ?.data
                                ?.firstOrNull { it.id == organizationId }

                        if (organization != null) {
                            selectedOrganizationId = organization.id
                            navController.navigate(Routes.ORGANIZATION)
                        }
                    }
                )
            }

            composable(Routes.LEGAL_HELP) {
                LegalHelpScreen(
                    userDataState = userDataState,
                    focusQuestionOnOpen = focusLegalQuestion,
                    onQuestionFocusHandled = {
                        focusLegalQuestion = false
                    },
                    onAskQuestion = { question ->
                        selectedLegalQuestion = question
                        selectedLegalChatId = null
                        navController.navigate(Routes.LEGAL_CHAT)
                    },
                    onRecentQuestionClick = { chatId ->
                        selectedLegalChatId = chatId
                        selectedLegalQuestion = ""
                        navController.navigate(Routes.LEGAL_CHAT)
                    },
                    onViewAllHistory = {
                        navController.navigate(Routes.LEGAL_HISTORY)
                    }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    onProfileClick = {
                        navController.navigate(Routes.SETTINGS_PROFILE)
                    },
                    onPrivacyClick = {
                        navController.navigate(Routes.SETTINGS_PRIVACY)
                    },
                    onNotificationsClick = {
                        navController.navigate(Routes.SETTINGS_NOTIFICATIONS)
                    },
                    onAppearanceClick = {
                        navController.navigate(Routes.SETTINGS_APPEARANCE)
                    },
                    onAboutClick = {
                        navController.navigate(Routes.SETTINGS_ABOUT)
                    }
                )
            }
            composable(Routes.SETTINGS_PROFILE) {
                SettingsDetailScreen(category = "Profile")
            }

            composable(Routes.SETTINGS_PRIVACY) {
                SettingsDetailScreen(category = "Privacy & Security")
            }

            composable(Routes.SETTINGS_NOTIFICATIONS) {
                SettingsDetailScreen(category = "Notifications")
            }

            composable(Routes.SETTINGS_APPEARANCE) {
                SettingsDetailScreen(category = "Appearance")
            }

            composable(Routes.SETTINGS_ABOUT) {
                SettingsDetailScreen(category = "About Let's Talk")
            }


            composable(Routes.USER_CHAT) {
                UserChatScreen(
                    chatId = selectedUserChatId,
                    userDataState = userDataState,
                    onRefreshUserData = onRefreshUserData
                )
            }

            composable(Routes.RECENT_ACTIVITY) {
                RecentActivityScreen(
                    userDataState = userDataState,
                    onPersonClick = { chatId ->
                        selectedUserChatId = chatId
                        navController.navigate(Routes.USER_CHAT)
                    },
                    onLegalClick = { chatId ->
                        selectedLegalChatId = chatId
                        selectedLegalQuestion = ""
                        navController.navigate(Routes.LEGAL_CHAT)
                    },
                    onOrganizationClick = { organizationId ->
                        val organization =
                            (userDataState as? UserDataState.Success)
                                ?.data
                                ?.savedOrganizations
                                ?.data
                                ?.firstOrNull { it.id == organizationId }

                        if (organization != null) {
                            selectedOrganizationId = organization.id
                            navController.navigate(Routes.ORGANIZATION)
                        }
                    }
                )
            }

            composable(Routes.LEGAL_HISTORY) {
                LegalHelpHistoryScreen(
                    userDataState = userDataState,
                    onConversationClick = { chatId ->
                        selectedLegalChatId = chatId
                        selectedLegalQuestion = ""
                        navController.navigate(Routes.LEGAL_CHAT)
                    }
                )
            }
        }
    }

    if (showAddOptions) {
        AlertDialog(
            onDismissRequest = {
                showAddOptions = false
            },
            title = {
                Text("What would you like to add?")
            },
            text = {
                Column {
                    TextButton(
                        onClick = {
                            showAddOptions = false

                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Add Contact — Coming soon"
                                )
                            }
                        }
                    ) {
                        Text("Add Contact")
                    }

                    TextButton(
                        onClick = {
                            showAddOptions = false
                            scope.launch {
                                snackbarHostState.showSnackbar("Add Organization — Coming soon")
                            }
                        }
                    ) {
                        Text("Add Organization")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddOptions = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

}

@Composable
private fun PlaceholderScreen(name: String) {
    Text("$name screen — not implemented yet")
}
