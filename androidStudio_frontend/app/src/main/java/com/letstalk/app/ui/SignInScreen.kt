
package com.letstalk.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.letstalk.app.ui.theme.AppPrimaryColor
import com.letstalk.app.ui.theme.PrimaryLight
import com.letstalk.app.ui.theme.PrimaryLightest
import com.letstalk.app.api.BackendManager
import com.letstalk.app.api.BackendMode

@Composable
fun SignInScreen(
    onSignIn: () -> Unit,
    onSignUp: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val backgroundInteraction = remember {
        MutableInteractionSource()
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AppPrimaryColor,
        unfocusedBorderColor = PrimaryLight,

        focusedContainerColor = Color(0xFFF0F0F2),
        unfocusedContainerColor = Color(0xFFF0F0F2),

        focusedTextColor = Color(0xFF555563),
        unfocusedTextColor = Color(0xFF555563),

        focusedLabelColor = Color(0xFF555563),
        unfocusedLabelColor = Color(0xFF555563),

        focusedLeadingIconColor = Color(0xFF555563),
        unfocusedLeadingIconColor = Color(0xFF555563)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryLightest)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = backgroundInteraction,
                    indication = null
                ) {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                }
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(24.dp))

            // Heading
            Text(
                text = "Log In",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Welcome back to Let's Talk.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF171527),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(28.dp))

            // Email
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                leadingIcon = {
                    Icon(
                        Icons.Default.Email,
                        contentDescription = null
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )

            Spacer(Modifier.height(12.dp))

            // Password
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                leadingIcon = {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null
                    )
                },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors
            )

            Spacer(Modifier.height(28.dp))

            // Sign in button
            Button(
                onClick = onSignIn,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Log In")
            }

            Spacer(Modifier.height(12.dp))

//            // Sign up navigation
//            TextButton(onClick = onSignUp) {
//                Text(
//                    text = buildAnnotatedString {
//                        withStyle(
//                            SpanStyle(
//                                color = MaterialTheme.colorScheme.onSurface
//                            )
//                        ) {
//                            append("Don't have an account? ")
//                        }
//
//                        withStyle(
//                            SpanStyle(
//                                color = AppPrimaryColor,
//                                fontWeight = FontWeight.Bold
//                            )
//                        ) {
//                            append("Sign Up")
//                        }
//                    }
//                )
//            }

            // Sign up navigation (disabled for Expo)
            TextButton(
                onClick = {},
                enabled = false
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
//                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                color = Color.Gray
                            )
                        ) {
                            append("Don't have an account? ")
                        }

                        withStyle(
                            SpanStyle(
//                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                color = Color.Gray,
                                fontWeight = FontWeight.Bold
                            )
                        ) {
                            append("Sign Up")
                        }
                    }
                )
            }

            // Expo backend mode toggle - removable after development
            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    val nextMode = when (BackendManager.currentMode) {
                        BackendMode.FRONTEND_DEBUG -> BackendMode.FULL_FUNCTION
                        BackendMode.FULL_FUNCTION -> BackendMode.FRONTEND_DEBUG
                    }

                    BackendManager.selectMode(nextMode)
                }
            ) {
                Text(
                    text = when (BackendManager.currentMode) {
                        BackendMode.FRONTEND_DEBUG -> "Mode: Frontend Debug"
                        BackendMode.FULL_FUNCTION -> "Mode: Full Function"
                    }
                )
            }

//            Spacer(Modifier.height(48.dp))
//
//            // Decorative legal illustration
//            AuthBottomDecoration()
        }
        AuthBottomDecoration(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
        )
    }
}

// Shared illustration for Sign In and Sign Up
@Composable
fun AuthBottomDecoration(
    modifier: Modifier = Modifier
) {
    val decorationColor = PrimaryLight

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Eco,
                contentDescription = null,
                tint = decorationColor.copy(alpha = 0.55f),
                modifier = Modifier.size(65.dp)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Balance,
                    contentDescription = null,
                    tint = decorationColor,
                    modifier = Modifier.size(100.dp)
                )

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = decorationColor.copy(alpha = 0.75f),
                    modifier = Modifier.size(85.dp)
                )
            }

            Icon(
                imageVector = Icons.Default.Eco,
                contentDescription = null,
                tint = decorationColor.copy(alpha = 0.55f),
                modifier = Modifier.size(65.dp)
            )
        }
    }
}
