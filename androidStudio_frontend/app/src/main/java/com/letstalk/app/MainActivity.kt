package com.letstalk.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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

                // Simulated startup loading
                LaunchedEffect(currentScreen) {
                    if (currentScreen == StartupScreen.SPLASH) {
                        delay(1500)
                        currentScreen = StartupScreen.SIGN_IN
                    }
                }

                when (currentScreen) {

                    StartupScreen.SPLASH -> {
                        SplashScreen()
                    }

                    StartupScreen.SIGN_IN -> {
                        SignInScreen(
                            onSignIn = {
                                currentScreen = StartupScreen.PIN
                            },
                            onSignUp = {
                                currentScreen = StartupScreen.SIGN_UP
                            }
                        )
                    }

                    StartupScreen.SIGN_UP -> {
                        SignUpScreen(
                            onCreateAccount = {
                                currentScreen = StartupScreen.PIN
                            },
                            onSignIn = {
                                currentScreen = StartupScreen.SIGN_IN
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
                        LetsTalkApp()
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