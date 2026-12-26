package com.ottpulse.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.ottpulse.app.ui.OttPulseApp
import com.ottpulse.app.ui.screens.IntroSplashScreen
import com.ottpulse.app.ui.theme.OttPulseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OttPulseTheme {
                var showIntro by rememberSaveable { mutableStateOf(true) }
                Crossfade(
                    targetState = showIntro,
                    animationSpec = tween(durationMillis = 400),
                    label = "intro_transition"
                ) { isIntro ->
                    if (isIntro) {
                        IntroSplashScreen(onFinished = { showIntro = false })
                    } else {
                        OttPulseApp()
                    }
                }
            }
        }
    }
}
