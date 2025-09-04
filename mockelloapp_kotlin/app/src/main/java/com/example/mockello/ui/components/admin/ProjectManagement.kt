package com.example.mockello.ui.components.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mockello.ui.theme.*
import com.example.mockello.api.*

@Composable
fun ProjectManagementSection(
    selectedClient: User?,
    projects: List<Project>,
    isLoading: Boolean,
    onCreateProject: () -> Unit,
    onProjectSelected: (Project) -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Project Management",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MockelloDark
                    )
                )
                if (selectedClient != null) {
                    Text(
                        text = "Client: ${selectedClient.name}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MockelloOrange,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Text(
                        text = "${selectedClient.company} • ${selectedClient.email}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MockelloGray
                        )
                    )
                }
            }
            
            if (selectedClient != null) {
                Button(
                    onClick = onCreateProject,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MockelloOrange
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("New Project")
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (selectedClient == null) {
            // No Client Selected
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Select client",
                        tint = MockelloGray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Select a Client",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MockelloDark
                        )
                    )
                    Text(
                        text = "Choose a client from the list above to manage their projects",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MockelloGray
                        )
                    )
                }
            }
        } else if (isLoading) {
            // Loading State
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MockelloOrange)
                }
            }
        } else if (projects.isEmpty()) {
            // Empty State
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Build,
                        contentDescription = "No projects",
                        tint = MockelloGray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Projects Yet",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MockelloDark
                        )
                    )
                    Text(
                        text = "Create the first project for ${selectedClient.name}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MockelloGray
                        )
                    )
                }
            }
        } else {
            // Project List
            LazyColumn(
                modifier = Modifier.height(300.dp), // Fixed height to prevent infinite constraints
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(projects) { project ->
                    AdminProjectCard(
                        project = project,
                        onProjectSelected = onProjectSelected
                    )
                }
            }
        }
    }
}

@Composable
fun AdminProjectCard(
    project: Project,
    onProjectSelected: (Project) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        onClick = { onProjectSelected(project) }
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MockelloDark
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = project.description,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MockelloGray
                        ),
                        maxLines = 2
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = project.category.replace("-", " ").replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MockelloOrange,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
                
                // Status Badge
                Surface(
                    color = when (project.status) {
                        "ongoing" -> MockelloOrange.copy(alpha = 0.1f)
                        "past" -> Color.Green.copy(alpha = 0.1f)
                        "future" -> Color.Blue.copy(alpha = 0.1f)
                        "cancelled" -> Color.Red.copy(alpha = 0.1f)
                        else -> Color.Gray.copy(alpha = 0.1f)
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = project.status.replaceFirstChar { it.uppercase() },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = when (project.status) {
                                "ongoing" -> MockelloOrange
                                "past" -> Color.Green
                                "future" -> Color.Blue
                                "cancelled" -> Color.Red
                                else -> MockelloGray
                            },
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Progress Bar
            if (project.status == "ongoing" || project.status == "past") {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Overall Progress",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MockelloDark,
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Text(
                            text = "${project.overallProgress}%",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MockelloGray
                            )
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    LinearProgressIndicator(
                        progress = { project.overallProgress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MockelloOrange,
                        trackColor = Color.Gray.copy(alpha = 0.2f)
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Project Info Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Phases Info
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = "Phases",
                        tint = MockelloGray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${project.phases.size} phases",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MockelloGray
                        )
                    )
                }
                
                // Manage Button
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Manage",
                        tint = MockelloOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Manage Phases",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MockelloOrange,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}
