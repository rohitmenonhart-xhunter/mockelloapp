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
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.launch
import com.example.mockello.ui.theme.*
import com.example.mockello.api.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhaseManagementDialog(
    isVisible: Boolean,
    project: Project?,
    onDismiss: () -> Unit,
    onPhaseUpdated: (Project) -> Unit
) {
    if (isVisible && project != null) {
        Dialog(onDismissRequest = onDismiss) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.8f)
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Manage Project Phases",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MockelloDark
                                )
                            )
                            Text(
                                text = project.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MockelloOrange,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = MockelloGray
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Phases List
                    LazyColumn(
                        modifier = Modifier.height(400.dp), // Fixed height to prevent infinite constraints
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(project.phases) { phase ->
                            PhaseCard(
                                phase = phase,
                                projectId = project._id,
                                onPhaseUpdated = onPhaseUpdated
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PhaseCard(
    phase: Phase,
    projectId: String,
    onPhaseUpdated: (Project) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var newProgress by remember { mutableStateOf(phase.progress.toString()) }
    var newStatus by remember { mutableStateOf(phase.status) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when (phase.status) {
                "completed" -> Color.Green.copy(alpha = 0.05f)
                "in-progress" -> MockelloOrange.copy(alpha = 0.05f)
                "not-started" -> Color.Gray.copy(alpha = 0.05f)
                else -> Color.White
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = phase.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MockelloDark
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = phase.description,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MockelloGray
                        )
                    )
                }
                
                // Status Badge
                Surface(
                    color = when (phase.status) {
                        "completed" -> Color.Green.copy(alpha = 0.1f)
                        "in-progress" -> MockelloOrange.copy(alpha = 0.1f)
                        "not-started" -> Color.Gray.copy(alpha = 0.1f)
                        else -> Color.Gray.copy(alpha = 0.1f)
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = when (phase.status) {
                            "in-progress" -> "In Progress"
                            "not-started" -> "Not Started"
                            "completed" -> "Completed"
                            else -> phase.status.replaceFirstChar { it.uppercase() }
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = when (phase.status) {
                                "completed" -> Color.Green
                                "in-progress" -> MockelloOrange
                                "not-started" -> Color.Gray
                                else -> MockelloGray
                            },
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (isEditing) {
                // Edit Mode
                Column {
                    // Progress Input
                    OutlinedTextField(
                        value = newProgress,
                        onValueChange = { 
                            if (it.all { char -> char.isDigit() } && (it.isEmpty() || it.toInt() <= 100)) {
                                newProgress = it
                                errorMessage = ""
                            }
                        },
                        label = { Text("Progress (0-100)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MockelloOrange,
                            focusedLabelColor = MockelloOrange
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Status Selection Buttons
                    Text(
                        text = "Status",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = MockelloDark
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val statusOptions = listOf(
                            "not-started" to "Not Started",
                            "in-progress" to "In Progress", 
                            "completed" to "Completed"
                        )
                        
                        statusOptions.forEach { (statusValue, statusLabel) ->
                            FilterChip(
                                onClick = { newStatus = statusValue },
                                label = { Text(statusLabel) },
                                selected = newStatus == statusValue,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MockelloOrange,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                    
                    if (errorMessage.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorMessage,
                            color = Color.Red,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                isEditing = false
                                newProgress = phase.progress.toString()
                                newStatus = phase.status
                                errorMessage = ""
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }
                        
                        Button(
                            onClick = {
                                if (newProgress.isBlank()) {
                                    errorMessage = "Progress is required"
                                    return@Button
                                }
                                
                                isLoading = true
                                scope.launch {
                                    try {
                                        val request = UpdatePhaseRequest(
                                            status = newStatus,
                                            progress = newProgress.toInt()
                                        )
                                        val response = ApiService.updateProjectPhase(projectId, phase._id, request)
                                        isLoading = false
                                        
                                        if (response.success && response.data != null) {
                                            onPhaseUpdated(response.data)
                                            isEditing = false
                                        } else {
                                            errorMessage = response.message.ifEmpty { "Failed to update phase" }
                                        }
                                    } catch (e: Exception) {
                                        isLoading = false
                                        errorMessage = "Network error: ${e.message}"
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MockelloOrange
                            )
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Text("Update")
                            }
                        }
                    }
                }
            } else {
                // View Mode
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Progress: ${phase.progress}%",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MockelloDark,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    
                    TextButton(
                        onClick = { isEditing = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit")
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                LinearProgressIndicator(
                    progress = { phase.progress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = when (phase.status) {
                        "completed" -> Color.Green
                        "in-progress" -> MockelloOrange
                        else -> Color.Gray
                    },
                    trackColor = Color.Gray.copy(alpha = 0.2f)
                )
            }
        }
    }
}
