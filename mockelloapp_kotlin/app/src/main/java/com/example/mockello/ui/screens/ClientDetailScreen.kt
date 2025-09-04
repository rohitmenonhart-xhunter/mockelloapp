package com.example.mockello.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.mockello.api.ApiService
import com.example.mockello.api.User
import com.example.mockello.api.Project
import com.example.mockello.api.ProjectUpdate
import com.example.mockello.api.AddUpdateRequest
import com.example.mockello.ui.theme.MockelloOrange
import com.example.mockello.ui.theme.MockelloDark
import com.example.mockello.ui.theme.MockelloGray
import com.example.mockello.ui.components.admin.CreateProjectDialog
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientDetailScreen(
    client: User,
    onBackClick: () -> Unit
) {
    var projects by remember { mutableStateOf<List<Project>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedProject by remember { mutableStateOf<Project?>(null) }
    var showProjectDetails by remember { mutableStateOf(false) }
    var projectUpdates by remember { mutableStateOf<List<ProjectUpdate>>(emptyList()) }
    var showAddUpdateDialog by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    
    // Load projects for this client
    LaunchedEffect(client.id) {
        scope.launch {
            isLoading = true
            errorMessage = ""
            try {
                val response = ApiService.getProjectsForClient(client.id)
                if (response.success && response.data != null) {
                    projects = response.data
                } else {
                    errorMessage = response.message
                }
            } catch (e: Exception) {
                errorMessage = "Failed to load projects: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header with back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back to Client List",
                    tint = MockelloOrange,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = client.name,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MockelloDark
                    )
                )
                Text(
                    text = "${client.company} • ${projects.size} Projects",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MockelloGray
                    )
                )
            }
            
            // Create Project Button
            Button(
                onClick = { showCreateDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MockelloOrange
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("New Project")
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Client Information Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Client Information",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MockelloDark
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Contact Info
                    Column(modifier = Modifier.weight(1f)) {
                        InfoItem(
                            icon = Icons.Default.Email,
                            label = "Email",
                            value = client.email.ifEmpty { "Not provided" }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        InfoItem(
                            icon = Icons.Default.Phone,
                            label = "Phone",
                            value = client.phone.ifEmpty { "Not provided" }
                        )
                    }
                    
                    // Company Info
                    Column(modifier = Modifier.weight(1f)) {
                        InfoItem(
                            icon = Icons.Default.Settings,
                            label = "Company",
                            value = client.company.ifEmpty { "Not provided" }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        InfoItem(
                            icon = Icons.Default.CheckCircle,
                            label = "Status",
                            value = if (client.isActive) "Active" else "Inactive"
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Projects Section
        Card(
            modifier = Modifier.fillMaxWidth().weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp).fillMaxHeight()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Projects (${projects.size})",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MockelloDark
                        )
                    )
                    
                    if (projects.isNotEmpty()) {
                        Row {
                            Text(
                                text = "${projects.count { it.status == "ongoing" }} Ongoing",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MockelloOrange
                                )
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = "${projects.count { it.status == "future" }} Future",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MockelloGray
                                )
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MockelloOrange)
                        }
                    }
                    
                    errorMessage.isNotEmpty() -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Text(
                                text = errorMessage,
                                modifier = Modifier.padding(16.dp),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                    
                    projects.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.List,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MockelloGray
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "No projects yet",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = MockelloGray
                                    )
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Create the first project for this client",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = MockelloGray
                                    )
                                )
                            }
                        }
                    }
                    
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(projects) { project ->
                                ProjectCard(
                                    project = project,
                                    onClick = {
                                        selectedProject = project
                                        showProjectDetails = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Dialogs
    if (showCreateDialog) {
        CreateProjectDialog(
            client = client,
            onDismiss = { showCreateDialog = false },
            onProjectCreated = { newProject ->
                projects = projects + newProject
                showCreateDialog = false
            }
        )
    }
    
    // Project Details Dialog with Updates
    if (showProjectDetails && selectedProject != null) {
        ProjectDetailsDialog(
            project = selectedProject!!,
            onDismiss = { 
                showProjectDetails = false
                selectedProject = null
                projectUpdates = emptyList()
            },
            onAddUpdate = { showAddUpdateDialog = true },
            onProjectUpdated = { updatedProject ->
                projects = projects.map { if (it._id == updatedProject._id) updatedProject else it }
            }
        )
    }
    
    // Add Update Dialog
    if (showAddUpdateDialog && selectedProject != null) {
        AddUpdateDialog(
            project = selectedProject!!,
            onDismiss = { showAddUpdateDialog = false },
            onUpdateAdded = { 
                showAddUpdateDialog = false
                // Refresh project details to show new update
                showProjectDetails = false
                showProjectDetails = true
            }
        )
    }
}

@Composable
private fun InfoItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MockelloOrange
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MockelloGray
                )
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = MockelloDark
                )
            )
        }
    }
}

@Composable
private fun ProjectCard(
    project: Project,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MockelloDark
                        )
                    )
                    if (project.description.isNotEmpty()) {
                        Text(
                            text = project.description,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MockelloGray
                            ),
                            maxLines = 2
                        )
                    }
                }
                
                // Status Badge
                Surface(
                    color = when (project.status) {
                        "ongoing" -> MockelloOrange.copy(alpha = 0.2f)
                        "future" -> Color.Blue.copy(alpha = 0.2f)
                        "past" -> Color.Green.copy(alpha = 0.2f)
                        else -> MockelloGray.copy(alpha = 0.2f)
                    },
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = project.status.replaceFirstChar { it.uppercase() },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            color = when (project.status) {
                                "ongoing" -> MockelloOrange
                                "future" -> Color.Blue
                                "past" -> Color.Green
                                else -> MockelloGray
                            }
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Category
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Build,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MockelloGray
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = project.category.replace("-", " ").split(" ")
                            .joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } },
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MockelloGray
                        )
                    )
                }
                
                // Progress
                if (project.overallProgress > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MockelloGray
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${project.overallProgress}% Complete",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MockelloGray
                            )
                        )
                    }
                }
                
                // Phases Count
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MockelloGray
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${project.phases.size} Phases",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MockelloGray
                        )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProjectDetailsDialog(
    project: Project,
    onDismiss: () -> Unit,
    onAddUpdate: () -> Unit,
    onProjectUpdated: (Project) -> Unit
) {
    var updates by remember { mutableStateOf<List<ProjectUpdate>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    
    // Load project updates
    LaunchedEffect(project._id) {
        scope.launch {
            isLoading = true
            try {
                val response = ApiService.getProjectUpdates(project._id)
                if (response.success && response.data != null) {
                    updates = response.data.updates
                } else {
                    errorMessage = response.message
                }
            } catch (e: Exception) {
                errorMessage = "Failed to load updates: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = project.title,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MockelloDark
                            )
                        )
                        Text(
                            text = project.description,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MockelloGray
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
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Project Status and Info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        color = when (project.status) {
                            "ongoing" -> MockelloOrange.copy(alpha = 0.2f)
                            "future" -> Color.Blue.copy(alpha = 0.2f)
                            else -> MockelloGray.copy(alpha = 0.2f)
                        },
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = project.status.replaceFirstChar { it.uppercase() },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                color = when (project.status) {
                                    "ongoing" -> MockelloOrange
                                    "future" -> Color.Blue
                                    else -> MockelloGray
                                }
                            )
                        )
                    }
                    
                    Text(
                        text = project.category.replace("-", " ").split(" ")
                            .joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MockelloGray
                        )
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Updates Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Project Updates (${updates.size})",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MockelloDark
                        )
                    )
                    
                    if (project.status == "ongoing") {
                        Button(
                            onClick = onAddUpdate,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MockelloOrange
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add Update")
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Updates List
                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MockelloOrange)
                        }
                    }
                    
                    errorMessage.isNotEmpty() -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Text(
                                text = errorMessage,
                                modifier = Modifier.padding(16.dp),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                    
                    updates.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MockelloGray
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = if (project.status == "ongoing") "No updates yet" else "Project not started",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = MockelloGray
                                    )
                                )
                                if (project.status == "ongoing") {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Add the first project update to keep the client informed",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = MockelloGray
                                        )
                                    )
                                }
                            }
                        }
                    }
                    
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(updates) { update ->
                                UpdateCard(update = update)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateCard(update: ProjectUpdate) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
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
                        text = update.message,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = MockelloDark
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "By ${update.createdBy?.name ?: "Unknown"}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MockelloGray
                            )
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = update.createdAt.split("T")[0], // Simple date formatting
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MockelloGray
                            )
                        )
                    }
                }
                
                if (update.isVisible) {
                    Surface(
                        color = Color.Green.copy(alpha = 0.2f),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = "Visible to Client",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.Green,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddUpdateDialog(
    project: Project,
    onDismiss: () -> Unit,
    onUpdateAdded: () -> Unit
) {
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = "Add Project Update",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MockelloDark
                    )
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "for ${project.title}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MockelloGray
                    )
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Update Message *") },
                    placeholder = { Text("e.g., Frontend development completed. Moving to backend API integration phase.") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MockelloOrange,
                        focusedLabelColor = MockelloOrange
                    ),
                    supportingText = { Text("1-200 characters") }
                )
                
                if (errorMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Button(
                        onClick = {
                            scope.launch {
                                if (message.trim().length < 1) {
                                    errorMessage = "Update message is required"
                                    return@launch
                                }
                                if (message.trim().length > 200) {
                                    errorMessage = "Update message must be 200 characters or less"
                                    return@launch
                                }
                                
                                isLoading = true
                                errorMessage = ""
                                
                                val request = AddUpdateRequest(message = message.trim())
                                val response = ApiService.addProjectUpdate(project._id, request)
                                
                                if (response.success) {
                                    onUpdateAdded()
                                } else {
                                    errorMessage = response.message
                                }
                                isLoading = false
                            }
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MockelloOrange
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color.White
                            )
                        } else {
                            Text("Add Update")
                        }
                    }
                }
            }
        }
    }
}
