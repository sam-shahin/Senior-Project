
package com.letstalk.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Button

private data class OrganizationDetails(
    val name: String,
    val type: String,
    val address: String,
    val phone: String,
    val hours: String,
    val website: String,
    val services: List<String>
)

// All records and contact information below are fictional.
private val organizationDetails = listOf(
    OrganizationDetails(
        name = "Example Family Court",
        type = "Family law, custody, and support services",
        address = "123 Example Street\nBakersfield, CA 93301",
        phone = "202-555-0101",
        hours = "Monday–Friday\n8:00 AM–4:00 PM",
        website = "www.example.org/court",
        services = listOf(
            "Family Law Forms",
            "Custody Information",
            "Filing Instructions"
        )
    ),
    OrganizationDetails(
        name = "Example Legal Aid Center",
        type = "Legal assistance and family law guidance",
        address = "456 Example Avenue\nBakersfield, CA 93301",
        phone = "202-555-0102",
        hours = "Monday–Friday\n9:00 AM–5:00 PM",
        website = "www.example.org/legal-aid",
        services = listOf(
            "Legal Assistance",
            "Application Forms",
            "Eligibility Information"
        )
    ),
    OrganizationDetails(
        name = "Example Mediation Center",
        type = "Family mediation and conflict resolution",
        address = "789 Example Road\nBakersfield, CA 93301",
        phone = "202-555-0103",
        hours = "Monday–Friday\n9:00 AM–4:00 PM",
        website = "www.example.org/mediation",
        services = listOf(
            "Mediation Services",
            "Appointment Information",
            "Preparation Guide"
        )
    ),
    OrganizationDetails(
        name = "Example Community Center",
        type = "Community programs and family support",
        address = "100 Example Boulevard\nBakersfield, CA 93301",
        phone = "202-555-0104",
        hours = "Monday–Saturday\n9:00 AM–6:00 PM",
        website = "www.example.org/community",
        services = listOf(
            "Family Support Programs",
            "Community Assistance",
            "Program Information"
        )
    )
)

@Composable
fun OrganizationScreen(
    organizationName: String
) {
    val organization = organizationDetails.find {
        it.name == organizationName
    } ?: OrganizationDetails(
        name = organizationName,
        type = "Organization",
        address = "Not available",
        phone = "",
        hours = "Not available",
        website = "Not available",
        services = emptyList()
    )

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // Organization identity
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalance,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(18.dp)
                        .size(36.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = organization.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = organization.type,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Contact information
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            ),
            shadowElevation = 3.dp,
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = "Contact Information",
                    style = MaterialTheme.typography.titleMedium
                )

                ContactDetailRow(
                    icon = Icons.Default.LocationOn,
                    label = "Address",
                    value = organization.address
                )

                HorizontalDivider()

                ContactDetailRow(
                    icon = Icons.Default.Phone,
                    label = "Phone",
                    value = organization.phone.ifBlank {
                        "Not available"
                    }
                )

                if (organization.phone.isNotBlank()) {
                    Button(
                        onClick = {
                            val intent = Intent(
                                Intent.ACTION_DIAL,
                                Uri.fromParts(
                                    "tel",
                                    organization.phone.filter {
                                        it.isDigit() || it == '+'
                                    },
                                    null
                                )
                            )
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Open Dialer")
                    }
                }

                HorizontalDivider()

                ContactDetailRow(
                    icon = Icons.Default.AccessTime,
                    label = "Hours",
                    value = organization.hours
                )

                HorizontalDivider()

                ContactDetailRow(
                    icon = Icons.Default.Language,
                    label = "Website",
                    value = organization.website
                )
            }
        }

        // Associated forms and information
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            ),
            shadowElevation = 3.dp,
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Services",
                    style = MaterialTheme.typography.titleMedium
                )

                if (organization.services.isEmpty()) {
                    Text(
                        text = "No services listed.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    organization.services.forEach { service ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )

                            Text(
                                text = service,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.weight(1f)
                            )

                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "Sample organization information for UI development. Contact details and services are not verified.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ContactDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 3.dp)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
