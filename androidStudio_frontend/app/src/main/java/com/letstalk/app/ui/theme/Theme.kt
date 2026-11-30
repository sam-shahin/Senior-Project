package com.letstalk.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

private val LetsTalkColors
    get() = lightColorScheme(
        primary = AppPrimaryColor,
        onPrimary = Color.White,

        primaryContainer = PrimaryLighter,
        onPrimaryContainer = PrimaryDark,

        secondary = PrimaryDark,
        onSecondary = Color.White,

        secondaryContainer = PrimaryLightest,
        onSecondaryContainer = PrimaryDark,

        background = Color.White,
        onBackground = Color(0xFF171527),

        surface = Color.White,
        onSurface = Color(0xFF171527),

        surfaceVariant = Color(0xFFF3F3F5),
        onSurfaceVariant = Color(0xFF555563),

        outline = Color(0xFFCBCBD3)
    )

@Composable
fun LetsTalkTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LetsTalkColors,
        typography = Typography,
        content = content
    )
}

@Composable
fun UI_v01Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}