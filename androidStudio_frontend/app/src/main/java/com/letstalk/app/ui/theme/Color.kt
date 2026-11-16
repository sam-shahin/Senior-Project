package com.letstalk.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)



// Change this one value to recolor the app.
val AppPrimaryColor = Color(0xFF6633AA)
// Automatically derived shades between two colors
val PrimaryDark = lerp(AppPrimaryColor, Color.Black, 0.25f
)
val PrimaryLight = lerp(AppPrimaryColor, Color.White, 0.60f
)
val PrimaryLighter = lerp(AppPrimaryColor, Color.White, 0.85f
)
val PrimaryLightest = lerp(AppPrimaryColor, Color.White, 0.95f
)
