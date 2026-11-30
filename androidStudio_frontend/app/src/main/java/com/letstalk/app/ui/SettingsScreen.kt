
package com.letstalk.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.letstalk.app.ui.theme.changeThemeColor
import com.letstalk.app.ui.theme.themeColorName

@Composable
fun SettingsScreen(
    onProfileClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onAppearanceClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        SettingsSection("Account") {
            SettingsLink(
                "Profile",
                "Name and account information",
                Icons.Default.Person,
                onProfileClick
            )
            HorizontalDivider()
            SettingsLink(
                "Privacy & Security",
                "App access and security preferences",
                Icons.Default.Lock,
                onPrivacyClick
            )
        }

        SettingsSection("Preferences") {
            SettingsLink(
                "Notifications",
                "Notification preferences",
                Icons.Default.Notifications,
                onNotificationsClick
            )
            HorizontalDivider()
            SettingsLink(
                "Appearance",
                "Display and text preferences",
                Icons.Default.Palette,
                onAppearanceClick
            )
        }

        SettingsSection("Information") {
            SettingsLink(
                "About Let's Talk",
                "App information",
                Icons.Default.Info,
                onAboutClick
            )
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )

        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(content = content)
        }
    }
}

@Composable
private fun SettingsLink(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = description,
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

@Composable
fun SettingsDetailScreen(
    category: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        when (category) {
            "Profile" -> {
                SettingsInfoRow("Display name", "Example User")
                SettingsInfoRow("Email", "user@example.com")
                SettingsInfoRow("Account status", "Demo account")
            }

            "Privacy & Security" -> {
                MockSettingSwitch(
                    title = "Require app PIN",
                    description = "Ask for a PIN when opening the app",
                    initiallyChecked = true
                )
                MockSettingSwitch(
                    title = "Automatic lock",
                    description = "Lock the app after inactivity",
                    initiallyChecked = true
                )
                MockSettingSwitch(
                    title = "Hide message previews",
                    description = "Protect message content on notifications",
                    initiallyChecked = false
                )
            }

            "Notifications" -> {
                MockSettingSwitch(
                    title = "Message notifications",
                    description = "Notifications for new messages",
                    initiallyChecked = true
                )
                MockSettingSwitch(
                    title = "Legal Help updates",
                    description = "Notifications related to Legal Help",
                    initiallyChecked = false
                )
            }

            "Appearance" -> {
                MockSettingSwitch(
                    title = "Dark mode",
                    description = "Use a dark appearance",
                    initiallyChecked = false
                )

                MockSettingSwitch(
                    title = "Larger text",
                    description = "Increase text size in the app",
                    initiallyChecked = false
                )

                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Theme color",
                                style = MaterialTheme.typography.bodyLarge
                            )

                            Text(
                                text = themeColorName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = { changeThemeColor() }
                        ) {
                            Text("Change color")
                        }
                    }
                }
            }

            "About Let's Talk" -> {
                SettingsInfoRow("Application", "Let's Talk")
                SettingsInfoRow("Version", "MVP Prototype")
                SettingsInfoRow(
                    "Purpose",
                    "Co-parent communication and general legal information"
                )
            }
        }

        Text(
            text = if (category == "Appearance") {
                "Dark mode and larger text are prototype settings only."
            } else {
                "Prototype settings only. Changes are not yet applied to the application."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MockSettingSwitch(
    title: String,
    description: String,
    initiallyChecked: Boolean
) {
    var checked by remember {
        mutableStateOf(initiallyChecked)
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Switch(
                checked = checked,
                onCheckedChange = { checked = it }
            )
        }
    }
}

@Composable
private fun SettingsInfoRow(
    label: String,
    value: String
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
