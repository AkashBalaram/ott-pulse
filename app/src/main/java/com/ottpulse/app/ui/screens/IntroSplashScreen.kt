package com.ottpulse.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ottpulse.app.ui.theme.OttColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun IntroSplashScreen(onFinished: () -> Unit) {
    val logoScale = remember { Animatable(0.78f) }
    val logoAlpha = remember { Animatable(0f) }
    val creditAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
            )
        }
        launch {
            logoAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 550)
            )
        }
        delay(350)
        creditAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600)
        )
        delay(1300)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1E263B),
                        OttColors.Background
                    ),
                    radius = 900f
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(logoScale.value)
                .alpha(logoAlpha.value)
                .padding(horizontal = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(OttColors.GoldContainer)
                    .border(
                        width = 1.5.dp,
                        color = OttColors.Gold.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(24.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "OP",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = OttColors.Gold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "OTT Pulse",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = OttColors.TextPrimary,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Indian & Hollywood OTT Releases",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = OttColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .alpha(creditAlpha.value)
                    .clip(RoundedCornerShape(999.dp))
                    .background(OttColors.SurfaceElevated)
                    .border(
                        width = 1.dp,
                        color = OttColors.Gold.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(999.dp)
                    )
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "developed by akashbalaram",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = OttColors.Gold,
                    letterSpacing = 0.4.sp
                )
            }
        }

        Text(
            text = "Tap anywhere to continue",
            fontSize = 11.sp,
            color = OttColors.TextMuted.copy(alpha = creditAlpha.value * 0.8f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 42.dp)
        )
    }
}
