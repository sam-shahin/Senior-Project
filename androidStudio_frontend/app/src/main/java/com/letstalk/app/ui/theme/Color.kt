package com.letstalk.app.ui.theme

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)


// Available theme colors
private val themeColors = listOf(
    "Teal" to Color(0xFF007F86),
    "Forest Green" to Color(0xFF287D59),
    "Muted Rose" to Color(0xFFA34F79),
    "Slate Blue" to Color(0xFF536D98),
    "Original Purple" to Color(0xFF6633AA),
    "Royal Purple" to Color(0xFF5726A8),
    "Indigo" to Color(0xFF3949AB),
    "Ocean Blue" to Color(0xFF1769AA)
)

// Current selected color
var themeColorIndex by mutableIntStateOf(0)
    private set

val themeColorName: String
    get() = themeColors[themeColorIndex].first

val AppPrimaryColor: Color
    get() = themeColors[themeColorIndex].second

// Cycle to the next theme color
fun changeThemeColor() {
    themeColorIndex = (themeColorIndex + 1) % themeColors.size
}

// Automatically generated shades
val PrimaryDark: Color
    get() = lerp(AppPrimaryColor, Color.Black, 0.25f)

val PrimaryMedium: Color
    get() = lerp(AppPrimaryColor, Color.White, 0.30f)

val PrimaryLight: Color
    get() = lerp(AppPrimaryColor, Color.White, 0.60f)

val PrimaryLighter: Color
    get() = lerp(AppPrimaryColor, Color.White, 0.85f)

val PrimaryLightest: Color
    get() = lerp(AppPrimaryColor, Color.White, 0.95f)

val PrimaryWhite: Color
    get() = lerp(AppPrimaryColor, Color.White, 0.98f)
