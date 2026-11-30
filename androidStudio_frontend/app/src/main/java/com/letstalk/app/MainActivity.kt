package com.letstalk.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.letstalk.app.ui.LetsTalkApp
import com.letstalk.app.ui.theme.LetsTalkTheme
import com.letstalk.app.ui.theme.UI_v01Theme
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import com.letstalk.app.ui.SplashScreen
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.delay
import com.letstalk.app.ui.SplashScreen
import com.letstalk.app.ui.SignInScreen
import com.letstalk.app.ui.SignUpScreen
import com.letstalk.app.ui.PinScreen
import com.letstalk.app.ui.LetsTalkApp
import com.letstalk.app.ui.theme.LetsTalkTheme
import com.letstalk.app.api.BackendManager
import com.letstalk.app.api.UserDataState
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment

private enum class StartupScreen {
    SPLASH,
    SIGN_IN,
    SIGN_UP,
    PIN,
    HOME
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()


        setContent {
            LetsTalkTheme {

                var currentScreen by rememberSaveable {
                    mutableStateOf(StartupScreen.SPLASH)
                }

                // User data retrieved during login
                var userDataState by remember {
                    mutableStateOf<UserDataState?>(null)
                }

                val scope = rememberCoroutineScope()

                suspend fun refreshUserData() {
                    // Keep existing histories visible during an in-session refresh.
                    val previousState = userDataState
                    if (previousState !is UserDataState.Success) {
                        userDataState = UserDataState.Loading
                    }

                    try {
                        val data = BackendManager.backend.getUserData()
                        userDataState = UserDataState.Success(data)
                    } catch (e: Exception) {
                        // Preserve already-loaded conversations if a refresh fails.
                        userDataState = if (previousState is UserDataState.Success) {
                            previousState
                        } else {
                            UserDataState.Error()
                        }
                    }
                }

                // Simulated startup loading
                LaunchedEffect(currentScreen) {
                    if (currentScreen == StartupScreen.SPLASH) {
                        delay(2000)
                        currentScreen = StartupScreen.SIGN_UP
                    }
                }

                when (currentScreen) {

                    StartupScreen.SPLASH -> {
                        SplashScreen()
                    }


                    StartupScreen.SIGN_IN -> {

                        if (userDataState is UserDataState.Loading) {

                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Loading...")
                            }

                        } else {

                            SignInScreen(
                                onSignIn = {
                                    scope.launch {
                                        BackendManager.startSession()
                                        refreshUserData()
                                        currentScreen = StartupScreen.PIN
                                    }
                                },
                                onSignUp = {
                                    // Disabled for Expo
                                }
                            )
                        }
                    }


                    StartupScreen.SIGN_UP -> {
                        SignUpScreen(
                            onCreateAccount = {
                                currentScreen = StartupScreen.SIGN_IN
                            },
                            onSignIn = {
//                                currentScreen = StartupScreen.SIGN_IN
                                // Disabled for Expo
                            }
                        )
                    }

                    StartupScreen.PIN -> {
                        PinScreen(
                            onContinue = {
                                currentScreen = StartupScreen.HOME
                            }
                        )
                    }

                    StartupScreen.HOME -> {
                        LetsTalkApp(
                            userDataState = userDataState,
                            onRefreshUserData = {
                                scope.launch {
                                    refreshUserData()
                                }
                            }
                        )
                    }
                }
            }
        }


    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    UI_v01Theme {
        Greeting("Android")
    }
}