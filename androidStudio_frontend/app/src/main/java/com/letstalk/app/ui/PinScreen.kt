
package com.letstalk.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.letstalk.app.ui.theme.AppPrimaryColor
import com.letstalk.app.ui.theme.PrimaryLight
import com.letstalk.app.ui.theme.PrimaryLightest
import androidx.compose.material3.Button
import com.letstalk.app.api.BackendManager

// Change this value to set the required PIN.
private const val REQUIRED_PIN = "5555"

@Composable
fun PinScreen(
    onContinue: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    fun enterDigit(digit: String) {
        if (pin.length >= 4) return

        showError = false
        pin += digit

        if (pin.length == 4) {
            if (pin == REQUIRED_PIN) {
                onContinue()
            } else {
                showError = true
                pin = ""
            }
        }
    }

    fun deleteDigit() {
        if (pin.isNotEmpty()) {
            pin = pin.dropLast(1)
        }
        showError = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryLightest)
            .offset(y = (-65).dp)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // Lock icon
        Surface(
            shape = RoundedCornerShape(50),
            color = PrimaryLight.copy(alpha = 0.35f)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = AppPrimaryColor,
                modifier = Modifier
                    .padding(16.dp)
                    .size(32.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        // Heading
        Text(
            text = "Enter Your PIN",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Enter your 4-digit PIN to continue.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))

        // Four PIN boxes
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            Color(0xFFF0F0F2),
                            RoundedCornerShape(10.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (showError) {
                                MaterialTheme.colorScheme.error
                            } else {
                                AppPrimaryColor
                            },
                            shape = RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (index < pin.length) {
                        Text(
                            text = "●",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Error message area
        Box(
            modifier = Modifier.height(46.dp),
            contentAlignment = Alignment.Center
        ) {
            if (showError) {
                Text(
                    text = "Incorrect PIN. Try again.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Numeric keypad
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val keypadRows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("⌫", "0", "")
            )

            keypadRows.forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { key ->
                        if (key.isEmpty()) {
                            Spacer(Modifier.size(64.dp))
                        } else {
                            Surface(
                                modifier = Modifier
                                    .size(
                                        width = 64.dp,
                                        height = 52.dp
                                    )
                                    .clickable {
                                        if (key == "⌫") {
                                            deleteDigit()
                                        } else {
                                            enterDigit(key)
                                        }
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = PrimaryLight.copy(alpha = 0.20f),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    PrimaryLight.copy(alpha = 0.40f)
                                )
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (key == "⌫") {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                                            contentDescription = "Delete",
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    } else {
                                        Text(
                                            text = key,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
