// SplashScreen.kt
package com.example.carehub.ui.screens.splash

import android.view.animation.OvershootInterpolator
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.carehub.R

@Composable
fun SplashScreen(onFinished: () -> Unit) {

    // Animation states
    val scale = remember { Animatable(0.5f) }
    var startTextAnimation by remember { mutableStateOf(false) }

    // Launch the animations
    LaunchedEffect(true) {

        // Logo pop-in animation
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 900,
                easing = OvershootInterpolator(3f).toEasing()
            )
        )

        delay(200)
        startTextAnimation = true

        // Total splash duration
        delay(300)
        onFinished()
    }


    // Background gradient (modern + soft)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEEF2F7),
                        Color(0xFFDDE7F2),
                        Color(0xFFC7D8EB)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // --- LOGO (circular, dynamic, no container) ---
            Image(
                painter = painterResource(id = R.drawable.carehub_logo),
                contentDescription = "App Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .border(
                        BorderStroke(3.dp, Color(0xFF3E6BE6)),
                        CircleShape
                    )
                    .scale(scale.value)  // animation
            )

            Spacer(modifier = Modifier.height(25.dp))

            // --- WELCOME TEXT (animated) ---
            AnimatedVisibility(
                visible = startTextAnimation,
                enter = fadeIn(tween(600)) + slideInVertically(tween(600)),
            ) {
                Text(
                    text = "Welcome to CareHub",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2A44)
                )
            }

            AnimatedVisibility(
                visible = startTextAnimation,
                enter = fadeIn(tween(900)),
            ) {
                Text(
                    text = "Your health, our priority",
                    fontSize = 16.sp,
                    color = Color(0xFF3E4A63),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

// Helper to convert interpolator to easing
fun OvershootInterpolator.toEasing(): Easing = Easing { x -> getInterpolation(x) }
