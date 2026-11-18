package com.letstalk.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)


// Single point for changing the app's primary color (select one)

 val AppPrimaryColor = Color(0xFF6633AA) // Original Purple
// val AppPrimaryColor = Color(0xFF5726A8) // Royal Purple
// val AppPrimaryColor = Color(0xFF3949AB) // Indigo
// val AppPrimaryColor = Color(0xFF1769AA) // Ocean Blue
//val AppPrimaryColor = Color(0xFF007F86) // Teal
//val AppPrimaryColor = Color(0xFF287D59) // Forest Green
//val AppPrimaryColor = Color(0xFFA34F79) // Muted Rose
//val AppPrimaryColor = Color(0xFF536D98) // Slate Blue


// Darker shade
val PrimaryDark = lerp(AppPrimaryColor, Color.Black, 0.25f)

// Lighter shades
val PrimaryMedium = lerp(AppPrimaryColor, Color.White, 0.30f)
val PrimaryLight = lerp(AppPrimaryColor, Color.White, 0.60f)
val PrimaryLighter = lerp(AppPrimaryColor, Color.White, 0.85f)
val PrimaryLightest = lerp(AppPrimaryColor, Color.White, 0.95f)
val PrimaryWhite = lerp(AppPrimaryColor, Color.White, 0.98f)
