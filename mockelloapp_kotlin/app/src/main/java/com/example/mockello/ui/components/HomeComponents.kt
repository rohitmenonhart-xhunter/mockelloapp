package com.example.mockello.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.mockello.ui.theme.MockelloOrange
import com.example.mockello.ui.theme.MockelloOrangeLight
import com.example.mockello.ui.theme.MockelloDark

@Composable
fun FloatingElements(
    onMenuClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var extended by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (extended) 180f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "rotation"
    )
    
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.End
    ) {
        // Additional action buttons when extended
        AnimatedVisibility(
            visible = extended,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            ),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            )
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                FloatingActionButton(
                    onClick = onMenuClick,
                    modifier = Modifier.size(48.dp),
                    containerColor = Color.White,
                    contentColor = MockelloOrange
                ) {
                    Icon(Icons.Default.Menu, contentDescription = "Menu")
                }
                
                FloatingActionButton(
                    onClick = { /* Share action */ },
                    modifier = Modifier.size(48.dp),
                    containerColor = Color.White,
                    contentColor = MockelloOrange
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share")
                }
                
                FloatingActionButton(
                    onClick = { /* Bookmark action */ },
                    modifier = Modifier.size(48.dp),
                    containerColor = Color.White,
                    contentColor = MockelloOrange
                ) {
                    Icon(Icons.Default.FavoriteBorder, contentDescription = "Bookmark")
                }
            }
        }
        
        // Main FAB
        FloatingActionButton(
            onClick = { extended = !extended },
            containerColor = MockelloOrange,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 12.dp)
        ) {
            Icon(
                imageVector = if (extended) Icons.Default.Close else Icons.Default.Add,
                contentDescription = if (extended) "Close" else "Open",
                modifier = Modifier.rotate(rotation)
            )
        }
    }
}

@Composable
fun GlassMorphismCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.25f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.25f),
                            Color.White.copy(alpha = 0.1f)
                        )
                    )
                )
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

@Composable
fun TypewriterText(
    text: String,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.headlineLarge,
    color: Color = MockelloDark,
    typingDelayMs: Long = 100L
) {
    var visibleText by remember { mutableStateOf("") }
    
    LaunchedEffect(text) {
        visibleText = ""
        text.forEachIndexed { index, _ ->
            delay(typingDelayMs)
            visibleText = text.substring(0, index + 1)
        }
    }
    
    Text(
        text = visibleText,
        modifier = modifier,
        style = style.copy(fontWeight = FontWeight.ExtraBold),
        color = color,
        textAlign = TextAlign.Center
    )
}

@Composable
fun AnimatedButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = true
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "buttonScale"
    )
    
    if (isPrimary) {
        Button(
            onClick = {
                isPressed = true
                onClick()
            },
            modifier = modifier
                .scale(scale)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MockelloOrange
            )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }
    } else {
        OutlinedButton(
            onClick = {
                isPressed = true
                onClick()
            },
            modifier = modifier
                .scale(scale)
                .height(56.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MockelloOrange
            )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
    
    LaunchedEffect(isPressed) {
        if (isPressed) {
            delay(100)
            isPressed = false
        }
    }
}
