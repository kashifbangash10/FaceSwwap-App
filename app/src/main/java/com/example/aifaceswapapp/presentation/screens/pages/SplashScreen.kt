package com.example.aifaceswapapp.presentation.screens.pages

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNavigateToHome: () -> Unit
) {
    // Auto navigate after 3 seconds
    LaunchedEffect(Unit) {
        delay(3000)
        onNavigateToHome()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE3F2FD),
                        Color(0xFFBBDEFB)
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxHeight()
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // App Icon
            AppIcon()

            Spacer(modifier = Modifier.height(32.dp))

            // Welcome Text
            Text(
                text = "Welcome to",
                fontSize = 18.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Title
            Text(
                text = "Remove background &\nObject",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                lineHeight = 40.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            // Loading Section
            LoadingSection()
        }
    }
}

@Composable
private fun AppIcon() {
    Box(
        modifier = Modifier
            .size(128.dp)
            .shadow(24.dp, RoundedCornerShape(32.dp))
            .clip(RoundedCornerShape(32.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF5E5CE6),
                        Color(0xFF3B82F6)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(200f, 200f)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Checkered Pattern (bottom-left)
        Box(
            modifier = Modifier
                .size(64.dp)
                .offset(x = (-16).dp, y = 16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.9f))
                .align(Alignment.BottomStart)
        ) {
            CheckeredPattern()
        }

        // Eraser (top-right)
        Box(
            modifier = Modifier
                .size(48.dp, 64.dp)
                .offset(x = 8.dp, y = (-8).dp)
                .rotate(45f)
                .align(Alignment.TopEnd)
        ) {
            // Eraser body
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF93C5FD))
                    .shadow(8.dp, RoundedCornerShape(8.dp))
            )
            // Eraser tip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                    .background(Color.White)
            )
        }

        // Sparkles
        Box(
            modifier = Modifier
                .size(8.dp)
                .offset(x = (-40).dp, y = (-40).dp)
                .background(Color.White, shape = RoundedCornerShape(50))
        )
        Box(
            modifier = Modifier
                .size(6.dp)
                .offset(x = (20).dp, y = (-30).dp)
                .background(Color.White, shape = RoundedCornerShape(50))
        )
    }
}

@Composable
private fun CheckeredPattern() {
    Column(modifier = Modifier.fillMaxSize()) {
        repeat(4) { row ->
            Row(modifier = Modifier.weight(1f)) {
                repeat(4) { col ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(
                                if ((row + col) % 2 == 0) Color(0xFFE5E7EB)
                                else Color.White
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingSection() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Please wait, loading...",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Animated Progress Bar
        val infiniteTransition = rememberInfiniteTransition(label = "progress")
        val progress by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 0.7f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "progress"
        )

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = Color(0xFF3B82F6),
            trackColor = Color(0xFFE5E7EB),
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "(This action may contain advertisement)",
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}