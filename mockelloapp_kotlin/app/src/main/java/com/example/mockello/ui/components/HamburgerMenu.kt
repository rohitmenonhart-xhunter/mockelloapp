package com.example.mockello.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mockello.navigation.Screen
import com.example.mockello.ui.theme.MockelloDark
import com.example.mockello.ui.theme.MockelloOrange
import com.example.mockello.ui.theme.MockelloOrangeLight

// Hamburger Menu Component
@Composable
fun HamburgerMenu(
    onNavigateToPortal: (Screen) -> Unit,
    onNavigateHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(300.dp)
            .background(Color.White)
            .padding(16.dp)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(MockelloOrange, MockelloOrangeLight)
                    )
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Mockello",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color.White
                )
                Text(
                    text = "AI + Full-Stack",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Portal Options
        PortalMenuItem(
            title = "Client Portal",
            description = "Track your projects and progress",
            icon = Icons.Default.Person,
            onClick = { onNavigateToPortal(Screen.CLIENT_PORTAL) }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        PortalMenuItem(
            title = "Employer Portal",
            description = "Manage hiring and teams",
            icon = Icons.Default.Build,
            onClick = { onNavigateToPortal(Screen.EMPLOYER_PORTAL) }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        PortalMenuItem(
            title = "Partner Portal",
            description = "Partnership management",
            icon = Icons.Default.Star,
            onClick = { onNavigateToPortal(Screen.PARTNER_PORTAL) }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        PortalMenuItem(
            title = "Admin Portal",
            description = "System administration and control",
            icon = Icons.Default.Settings,
            onClick = { onNavigateToPortal(Screen.ADMIN_LOGIN) }
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Home Button
        OutlinedButton(
            onClick = onNavigateHome,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MockelloOrange
            )
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Back to Home")
        }
    }
}

@Composable
fun PortalMenuItem(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        MockelloOrange.copy(alpha = 0.1f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MockelloOrange,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MockelloDark
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MockelloDark.copy(alpha = 0.7f)
                )
            }
        }
    }
}
