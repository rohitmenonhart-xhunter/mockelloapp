package com.example.mockello.ui.components.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.mockello.api.ApiService
import com.example.mockello.api.SimpleCreateProjectRequest
import com.example.mockello.api.User
import com.example.mockello.api.Project
import com.example.mockello.ui.theme.MockelloOrange
import com.example.mockello.ui.theme.MockelloDark
import com.example.mockello.ui.theme.MockelloGray
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateProjectDialog(
    client: User,
    onDismiss: () -> Unit,
    onProjectCreated: (Project) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("web-development") }
    var status by remember { mutableStateOf("future") }
    
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    
    val categories = listOf(
        "web-development" to "Web Development",
        "mobile-app" to "Mobile App",
        "design" to "Design",
        "consulting" to "Consulting",
        "maintenance" to "Maintenance",
        "other" to "Other"
    )
    
    val statuses = listOf(
        "future" to "Future Project",
        "ongoing" to "Ongoing Project"
    )
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Text(
                    text = "Create New Project",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MockelloDark
                    )
                )
                
                Text(
                    text = "For: ${client.name} (${client.company})",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MockelloGray
                    )
                )
                
                // Error message
                if (errorMessage.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = errorMessage,
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                
                // Title
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Project Title *") },
                    placeholder = { Text("e.g., E-commerce Website") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MockelloOrange,
                        focusedLabelColor = MockelloOrange
                    ),
                    supportingText = { Text("Minimum 2 characters") }
                )
                
                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Project Description *") },
                    placeholder = { Text("Brief description of the project requirements and goals") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MockelloOrange,
                        focusedLabelColor = MockelloOrange
                    ),
                    supportingText = { Text("Minimum 5 characters") }
                )
                
                // Project Status
                Column {
                    Text(
                        text = "Project Status *",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = MockelloDark
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        statuses.forEach { (value, label) ->
                            FilterChip(
                                onClick = { status = value },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                },
                                selected = status == value,
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MockelloOrange,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color.Transparent,
                                    labelColor = MockelloDark
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = status == value,
                                    borderColor = if (status == value) MockelloOrange else MockelloGray,
                                    selectedBorderColor = MockelloOrange
                                )
                            )
                        }
                    }
                }
                
                // Category
                Column {
                    Text(
                        text = "Project Category",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = MockelloDark
                        )
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.take(3).forEach { (value, label) ->
                            FilterChip(
                                onClick = { category = value },
                                label = { Text(label, style = MaterialTheme.typography.bodySmall) },
                                selected = category == value,
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MockelloOrange,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.drop(3).forEach { (value, label) ->
                            FilterChip(
                                onClick = { category = value },
                                label = { Text(label, style = MaterialTheme.typography.bodySmall) },
                                selected = category == value,
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MockelloOrange,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
                
                // Smart defaults info
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MockelloOrange.copy(alpha = 0.1f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "✨ Smart Defaults Applied Automatically",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                                color = MockelloDark
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "• Status: Future\n• Priority: Medium\n• Timeline: Current date + 90 days\n• Phases: Auto-generated based on category\n• Budget & Team: Can be set later",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MockelloGray
                            )
                        )
                    }
                }
                
                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        enabled = !isLoading
                    ) {
                        Text("Cancel")
                    }
                    
                    Button(
                        onClick = {
                            scope.launch {
                                isLoading = true
                                errorMessage = ""
                                
                                try {
                                    // Validate required fields according to API requirements
                                    if (title.isBlank() || title.length < 2) {
                                        errorMessage = "Project title is required (minimum 2 characters)"
                                        return@launch
                                    }
                                    if (description.isBlank() || description.length < 5) {
                                        errorMessage = "Project description is required (minimum 5 characters)"
                                        return@launch
                                    }
                                    
                                    // Use simplified API endpoint that handles defaults automatically
                                    val request = SimpleCreateProjectRequest(
                                        title = title.trim(),
                                        description = description.trim(),
                                        client = client.id,
                                        status = status
                                    )
                                    
                                    // Debug logging
                                    println("Creating project with simplified request:")
                                    println("Title: ${request.title}")
                                    println("Description: ${request.description}")
                                    println("Client ID: ${request.client}")
                                    
                                    val response = ApiService.createSimpleProject(request)
                                    println("Create project response: success=${response.success}, message=${response.message}")
                                    
                                    if (response.success && response.data != null) {
                                        onProjectCreated(response.data)
                                        onDismiss()
                                    } else {
                                        errorMessage = response.message
                                    }
                                } catch (e: Exception) {
                                    println("Exception creating project: ${e.message}")
                                    errorMessage = "Failed to create project: ${e.message}"
                                } finally {
                                    isLoading = false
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
                                modifier = Modifier.size(16.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Create Project")
                        }
                    }
                }
            }
        }
    }
}