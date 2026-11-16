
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.unit.dp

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
fun LetsTalkApp() {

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
    var selectedOrganizationName by remember {
        mutableStateOf("Example Family Court") // default mock organization
    }
    var focusLegalQuestion by remember {
        mutableStateOf(false)
    }
    var selectedLegalQuestion by remember {
        mutableStateOf("")
    }


    // Header title for the current screen
    val screenTitle = when (currentRoute) {
        Routes.HOME -> "Let's Talk"
        Routes.CONTACTS -> "Contacts & Organizations"
        Routes.LEGAL_HELP -> "Legal Help"
        Routes.LEGAL_CHAT -> "Legal Help"
        Routes.SETTINGS -> "Settings"
        Routes.USER_CHAT -> selectedContactName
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

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                },

                title = { Text(screenTitle) },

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
                            selected = currentRoute == route,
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
                    NavButton("Contacts", Routes.CONTACTS, Icons.Default.Person)
                    NavButton("Legal Help", Routes.LEGAL_HELP, Icons.Default.Info)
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
                    onMessage = {
                        navController.navigate(Routes.USER_CHAT)
                    },
                    onAskLegal = {
                        focusLegalQuestion = true
                        navController.navigate(Routes.LEGAL_HELP) {
                            launchSingleTop = true
                        }
                    },
                    onRecentLegal = {
                        navController.navigate(Routes.LEGAL_CHAT)
                    },
                    onRecentOrganization = {
                        navController.navigate(Routes.ORGANIZATION)
                    },
                    onViewAll = {
                        navController.navigate(Routes.RECENT_ACTIVITY)
                    }
                )
            }

            composable(Routes.LEGAL_CHAT) {
                LegalHelpChatScreen(
                    initialQuestion = selectedLegalQuestion
                )
            }

            composable(Routes.ORGANIZATION) {
                OrganizationScreen(
                    organizationName = selectedOrganizationName
                )
            }

            composable(Routes.CONTACTS) {
                ContactsScreen(
                    onContactClick = { name ->
                        selectedContactName = name
                        navController.navigate(Routes.USER_CHAT)
                    },
                    onOrganizationClick = { name ->
                        selectedOrganizationName = name
                        navController.navigate(Routes.ORGANIZATION)
                    }
                )
            }

            composable(Routes.LEGAL_HELP) {
                LegalHelpScreen(
                    focusQuestionOnOpen = focusLegalQuestion,
                    onQuestionFocusHandled = {
                        focusLegalQuestion = false
                    },
                    onAskQuestion = { question ->
                        selectedLegalQuestion = question
                        navController.navigate(Routes.LEGAL_CHAT)
                    },
                    onRecentQuestionClick = { question ->
                        selectedLegalQuestion = question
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
                    contactName = selectedContactName
                )
            }

            composable(Routes.RECENT_ACTIVITY) {
                RecentActivityScreen(
                    onPersonClick = { name ->
                        selectedContactName = name
                        navController.navigate(Routes.USER_CHAT)
                    },
                    onLegalClick = { question ->
                        selectedLegalQuestion = question
                        navController.navigate(Routes.LEGAL_CHAT)
                    },
                    onOrganizationClick = { name ->
                        selectedOrganizationName = name
                        navController.navigate(Routes.ORGANIZATION)
                    }
                )
            }

            composable(Routes.LEGAL_HISTORY) {
                LegalHelpHistoryScreen(
                    onConversationClick = { question ->
                        selectedLegalQuestion = question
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
