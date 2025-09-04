package com.example.mockello.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.mockello.ui.theme.MockelloOrange
import com.example.mockello.ui.theme.MockelloOrangeLight

@Composable
fun AnimatedBackground(scrollState: ScrollState) {
    val parallaxOffset = scrollState.value * 0.3f
    
    // Main gradient background
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFFBF7), // Very light cream
                        Color(0xFFFFF4E8), // Light peach
                        Color(0xFFFEF1E6), // Soft orange tint
                        Color(0xFFFFF8F3)  // Back to cream
                    ),
                    startY = 0f,
                    endY = 1200f + parallaxOffset
                )
            )
    )
    
    // Decorative geometric shapes
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Large decorative circle - top right
        Box(
            modifier = Modifier
                .offset(x = 280.dp, y = (-100 + parallaxOffset * 0.2f).dp)
                .size(300.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            MockelloOrange.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        radius = 150f
                    ),
                    shape = CircleShape
                )
        )
        
        // Medium circle - left side
        Box(
            modifier = Modifier
                .offset(x = (-80).dp, y = (200 + parallaxOffset * 0.15f).dp)
                .size(200.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            MockelloOrangeLight.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        radius = 100f
                    ),
                    shape = CircleShape
                )
        )
        
        // Small accent circles
        repeat(8) { index ->
            val animatedY by animateFloatAsState(
                targetValue = (scrollState.value * (0.05f + index * 0.02f)),
                animationSpec = infiniteRepeatable(
                    animation = tween(3000 + index * 500),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "float$index"
            )
            
            val animatedX by animateFloatAsState(
                targetValue = if (index % 2 == 0) 5f else -5f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000 + index * 300),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "drift$index"
            )
            
            Box(
                modifier = Modifier
                    .offset(
                        x = (50 + index * 45 + animatedX).dp,
                        y = (100 + index * 120 + animatedY).dp
                    )
                    .size((8 + index * 3).dp)
                    .background(
                        color = MockelloOrange.copy(alpha = 0.12f - index * 0.01f),
                        shape = CircleShape
                    )
            )
        }
        
        // Subtle pattern overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            MockelloOrange.copy(alpha = 0.02f),
                            Color.Transparent
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(1000f, 1000f)
                    )
                )
        )
    }
}

@Composable
fun AnimatedSpacer(height: Dp) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    Spacer(
        modifier = Modifier
            .height(height)
    )
}
