
package com.letstalk.app.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.letstalk.app.R
import com.letstalk.app.ui.theme.AppPrimaryColor
import com.letstalk.app.ui.theme.PrimaryDark
import com.letstalk.app.ui.theme.PrimaryLight
import com.letstalk.app.ui.theme.PrimaryLighter
import com.letstalk.app.ui.theme.PrimaryLightest

/*
 * Splash screen photograph:
 * Photo by Alex Jackson on Unsplash
 * https://unsplash.com/photos/iaJTKCkwPEE
 * (Breckenridge Road)
 */

@Composable
fun SplashScreen() {

    val primary = AppPrimaryColor
    val lavender = PrimaryLighter
    val darkText = PrimaryDark

    val infiniteTransition =
        rememberInfiniteTransition(label = "LoadingAnimation")

    val loadingAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 900,
                easing = EaseInOut
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "LoadingAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        PrimaryLighter,
                        PrimaryLightest,
                        Color.White
                    )
                )
            )
    ) {

        // Landscape photograph at bottom
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.55f)
                .align(Alignment.BottomCenter)
        ) {
            Image(
                painter = painterResource(
                    R.drawable.alex_jackson_splash
                ),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Fade photograph into background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to PrimaryLightest,
                            0.25f to PrimaryLightest.copy(alpha = 0.60f),
                            0.55f to Color.Transparent,
                            1f to Color.Transparent
                        )
                    )
            )
        }

        // Decorative purple wave at bottom
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(85.dp)
                .align(Alignment.BottomCenter)
        ) {
            val wave = Path().apply {
                moveTo(0f, size.height * 0.65f)

                cubicTo(
                    size.width * 0.35f,
                    size.height * 1.1f,
                    size.width * 0.65f,
                    size.height * 0.10f,
                    size.width,
                    size.height * 0.25f
                )

                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }

            drawPath(
                path = wave,
                color = PrimaryLight
            )
        }

        // Logo, title, subtitle
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(
                    top = 72.dp,
                    start = 24.dp,
                    end = 24.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = primary.copy(alpha = 0.12f)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = null,
                    tint = primary,
                    modifier = Modifier
                        .padding(18.dp)
                        .size(54.dp)
                )
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = "Let's Talk",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = darkText
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "A co-parenting and\nlegal support app",
                fontSize = 16.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                color = darkText
            )
        }

        // Loading animation
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Loading...",
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.sp,
                color = darkText.copy(
                    alpha = loadingAlpha
                )
            )
        }
    }
}
