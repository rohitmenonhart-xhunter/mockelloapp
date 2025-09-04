package com.example.mockello.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import kotlinx.coroutines.launch
import com.example.mockello.ui.theme.*
import com.example.mockello.api.*
import com.example.mockello.ui.components.admin.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminLoginScreen(
    onLoginSuccess: (User) -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("admin@mockello.com") }
    var password by remember { mutableStateOf("admin123") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MockelloBackground)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Admin Icon
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Admin",
                    tint = MockelloOrange,
                    modifier = Modifier.size(64.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Admin Portal",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MockelloDark
                    )
                )
                
                Text(
                    text = "System Administration",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MockelloGray
                    )
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Email Field
                OutlinedTextField(
                    value = email,
                    onValueChange = { 
                        email = it
                        errorMessage = ""
                    },
                    label = { Text("Email") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Email",
                            tint = MockelloOrange
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MockelloOrange,
                        focusedLabelColor = MockelloOrange
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Password Field
                OutlinedTextField(
                    value = password,
                    onValueChange = { 
                        password = it
                        errorMessage = ""
                    },
                    label = { Text("Password") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Password",
                            tint = MockelloOrange
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Default.Star else Icons.Default.Close,
                                contentDescription = if (isPasswordVisible) "Hide password" else "Show password",
                                tint = MockelloGray
                            )
                        }
                    },
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MockelloOrange,
                        focusedLabelColor = MockelloOrange
                    )
                )
                
                if (errorMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage,
                        color = Color.Red,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Login Button
                Button(
                    onClick = {
                        if (email.isBlank() || password.isBlank()) {
                            errorMessage = "Please fill in all fields"
                            return@Button
                        }
                        
                        isLoading = true
                        scope.launch {
                            try {
                                val response = ApiService.login(email, password)
                                isLoading = false
                                
                                if (response.success && response.user != null) {
                                    if (response.user.role == "admin") {
                                        onLoginSuccess(response.user)
                                    } else {
                                        errorMessage = "Access denied. Admin privileges required."
                                    }
                                } else {
                                    errorMessage = response.message.ifEmpty { "Login failed. Please check your credentials." }
                                }
                            } catch (e: Exception) {
                                isLoading = false
                                errorMessage = "Network error. Please check your connection."
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MockelloOrange
                    ),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = "Login",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Default: admin@mockello.com / admin123",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MockelloGray
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPortalScreen(
    currentUser: User? = null,
    modifier: Modifier = Modifier
) {
    var adminStats by remember { mutableStateOf<AdminStats?>(null) }
    var showProjectManagement by remember { mutableStateOf(false) }
    var clients by remember { mutableStateOf<List<User>>(emptyList()) }
    var selectedClient by remember { mutableStateOf<User?>(null) }
    var clientProjects by remember { mutableStateOf<List<Project>>(emptyList()) }
    var selectedProject by remember { mutableStateOf<Project?>(null) }
    var isLoadingStats by remember { mutableStateOf(true) }
    var isLoadingClients by remember { mutableStateOf(true) }
    var isLoadingProjects by remember { mutableStateOf(false) }
    var showCreateClientDialog by remember { mutableStateOf(false) }
    var showCreateProjectDialog by remember { mutableStateOf(false) }
    var showPhaseManagement by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    
    // Load admin dashboard data
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                // Load dashboard stats
                val statsResponse = ApiService.getAdminDashboardStats()
                if (statsResponse.success && statsResponse.data != null) {
                    adminStats = statsResponse.data
                } else {
                    errorMessage = statsResponse.message
                }
                
                // Load clients
                val clientsResponse = ApiService.getAllClients()
                if (clientsResponse.success && clientsResponse.data != null) {
                    clients = clientsResponse.data
                } else {
                    errorMessage = clientsResponse.message
                }
            } catch (e: Exception) {
                errorMessage = "Failed to load data: ${e.message}"
            } finally {
                isLoadingStats = false
                isLoadingClients = false
            }
        }
    }
    
    // Load projects when client is selected
    LaunchedEffect(selectedClient) {
        selectedClient?.let { client ->
            if (client.id.isNotEmpty()) {
                isLoadingProjects = true
                errorMessage = "" // Clear previous errors
                scope.launch {
                    try {
                        println("Loading projects for client: ${client.name} (ID: ${client.id})")
                        val response = ApiService.getProjectsForClient(client.id)
                        println("Projects response: success=${response.success}, message=${response.message}")
                        if (response.success && response.data != null) {
                            clientProjects = response.data
                            println("Loaded ${response.data.size} projects for client ${client.name}")
                        } else {
                            errorMessage = response.message
                            clientProjects = emptyList()
                            println("Failed to load projects: ${response.message}")
                        }
                    } catch (e: Exception) {
                        errorMessage = "Failed to load projects: ${e.message}"
                        clientProjects = emptyList()
                        println("Exception loading projects: ${e.message}")
                    } finally {
                        isLoadingProjects = false
                    }
                }
            }
        } ?: run {
            // Clear projects when no client is selected
            clientProjects = emptyList()
            isLoadingProjects = false
            errorMessage = ""
        }
    }
    
    // Navigate to project management when client is selected
    LaunchedEffect(selectedClient) {
        selectedClient?.let {
            showProjectManagement = true
        } ?: run {
            showProjectManagement = false
        }
    }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MockelloBackground)
    ) {
        // Header Section
        AdminHeader(currentUser)
        
        Spacer(modifier = Modifier.height(24.dp))
        
        if (isLoadingStats) {
            // Loading indicator
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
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
        } else if (errorMessage.isNotEmpty()) {
            // Error message
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Error",
                        tint = Color.Red,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Failed to Load Data",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MockelloGray
                        )
                    )
                }
            }
        } else if (showProjectManagement && selectedClient != null) {
            // Client Detail View with embedded project management
            ClientDetailScreen(
                client = selectedClient!!,
                onBackClick = { 
                    selectedClient = null
                    showProjectManagement = false
                }
            )
        } else {
            // Dashboard Stats
            AdminStatsSection(adminStats)
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Client Management
            ClientListSection(
                clients = clients,
                selectedClient = selectedClient,
                isLoading = isLoadingClients,
                onCreateClient = { showCreateClientDialog = true },
                onClientSelected = { client ->
                    selectedClient = client
                }
            )
        }
        
        // Dialogs
        CreateClientDialog(
            isVisible = showCreateClientDialog,
            onDismiss = { showCreateClientDialog = false },
            onClientCreated = { newClient ->
                clients = clients + newClient
                showCreateClientDialog = false
                selectedClient = newClient
            }
        )
        
        // Create Project Dialog
        selectedClient?.let { client ->
            if (showCreateProjectDialog) {
                CreateProjectDialog(
                    client = client,
                    onDismiss = { showCreateProjectDialog = false },
                    onProjectCreated = { newProject ->
                        clientProjects = clientProjects + newProject
                        showCreateProjectDialog = false
                    }
                )
            }
        }
        
        PhaseManagementDialog(
            isVisible = showPhaseManagement,
            project = selectedProject,
            onDismiss = { showPhaseManagement = false },
            onPhaseUpdated = { updatedProject ->
                // Update the project in the list
                clientProjects = clientProjects.map { project ->
                    if (project._id == updatedProject._id) updatedProject else project
                }
                selectedProject = updatedProject
            }
        )
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun AdminHeader(currentUser: User? = null) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Admin",
                    tint = MockelloOrange,
                    modifier = Modifier.size(32.dp)
                )
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column {
                    Text(
                        text = "Admin Dashboard",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MockelloDark
                        )
                    )
                    Text(
                        text = currentUser?.name ?: "System Administrator",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MockelloGray
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Status Indicator
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(Color.Green, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "All Systems Operational",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.Green,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}

@Composable
fun AdminStatsSection(adminStats: AdminStats? = null) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Text(
            text = "System Statistics",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MockelloDark
            ),
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            // Use real data if available, otherwise show static demo data
            val statsToShow = if (adminStats != null) {
                listOf(
                    AdminStatDisplayData("Total Clients", adminStats.totalClients.toString(), Icons.Default.Person, 0),
                    AdminStatDisplayData("Active Clients", adminStats.activeClients.toString(), Icons.Default.CheckCircle, 0),
                    AdminStatDisplayData("Total Projects", adminStats.totalProjects.toString(), Icons.Default.Build, 0)
                ) + adminStats.projectsByStatus.take(3).map { projectStat ->
                    AdminStatDisplayData(
                        projectStat._id.replaceFirstChar { it.uppercase() },
                        projectStat.count.toString(),
                        when(projectStat._id) {
                            "ongoing" -> Icons.Default.Refresh
                            "past" -> Icons.Default.CheckCircle
                            "future" -> Icons.Default.DateRange
                            else -> Icons.Default.Build
                        },
                        0
                    )
                }
            } else {
                listOf(
                    AdminStatDisplayData("Loading...", "...", Icons.Default.Info, 0)
                )
            }
            
            items(statsToShow) { stat ->
                AdminStatDisplayCard(stat = stat)
            }
        }
    }
}

@Composable
fun AdminStatDisplayCard(stat: AdminStatDisplayData) {
    Card(
        modifier = Modifier
            .width(180.dp)
            .height(120.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = stat.value,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MockelloDark
                        )
                    )
                    Text(
                        text = stat.label,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MockelloGray
                        )
                    )
                }
                
                Icon(
                    imageVector = stat.icon,
                    contentDescription = stat.label,
                    tint = MockelloOrange,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun AdminStatCard(stat: AdminStat) {
    Card(
        modifier = Modifier
            .width(180.dp)
            .height(120.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = stat.value,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MockelloDark
                        )
                    )
                    Text(
                        text = stat.label,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MockelloGray
                        )
                    )
                }
                
                Icon(
                    imageVector = stat.icon,
                    contentDescription = stat.label,
                    tint = MockelloOrange,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            // Trend indicator
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (stat.trend > 0) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Trend",
                    tint = if (stat.trend > 0) Color.Green else Color.Red,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${if (stat.trend > 0) "+" else ""}${stat.trend}%",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (stat.trend > 0) Color.Green else Color.Red,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}

@Composable
fun QuickActionsSection() {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Quick Actions",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MockelloDark
            ),
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(quickActions) { action ->
                QuickActionCard(action = action)
            }
        }
    }
}

@Composable
fun QuickActionCard(action: QuickAction) {
    Card(
        modifier = Modifier
            .size(100.dp)
            .clickable { /* TODO: Handle action */ },
        colors = CardDefaults.cardColors(
            containerColor = MockelloOrange.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = action.icon,
                contentDescription = action.label,
                tint = MockelloOrange,
                modifier = Modifier.size(28.dp)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = action.label,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MockelloDark,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 2
            )
        }
    }
}

@Composable
fun RecentProjectsSection(projects: List<Project>) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Recent Projects",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MockelloDark
            ),
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(projects.take(5)) { project ->
                RecentProjectCard(project = project)
            }
        }
    }
}

@Composable
fun RecentProjectCard(project: Project) {
    Card(
        modifier = Modifier
            .width(280.dp)
            .height(160.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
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
                        ),
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = project.category.replace("-", " ").replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MockelloGray
                        )
                    )
                }
                
                Surface(
                    color = when (project.status) {
                        "ongoing" -> MockelloOrange.copy(alpha = 0.1f)
                        "past" -> Color.Green.copy(alpha = 0.1f)
                        "future" -> Color.Blue.copy(alpha = 0.1f)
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
                                else -> MockelloGray
                            },
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = project.description,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MockelloGray
                ),
                maxLines = 2
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Progress bar
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Progress",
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
                
                Spacer(modifier = Modifier.height(4.dp))
                
                LinearProgressIndicator(
                    progress = project.overallProgress / 100f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = MockelloOrange,
                    trackColor = Color.Gray.copy(alpha = 0.2f)
                )
            }
        }
    }
}

@Composable
fun SystemOverviewSection() {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Text(
            text = "System Overview",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MockelloDark
            ),
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                systemMetrics.forEach { metric ->
                    SystemMetricRow(metric = metric)
                    if (metric != systemMetrics.last()) {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SystemMetricRow(metric: SystemMetric) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = metric.label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MockelloDark,
                    fontWeight = FontWeight.Medium
                )
            )
            Text(
                text = "${metric.value}%",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MockelloGray
                )
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        LinearProgressIndicator(
            progress = metric.value / 100f,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = when {
                metric.value >= 80 -> Color.Green
                metric.value >= 60 -> MockelloOrange
                else -> Color.Red
            },
            trackColor = Color.Gray.copy(alpha = 0.2f)
        )
    }
}

@Composable
fun RecentActivitiesSection() {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Recent Activities",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MockelloDark
            ),
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                recentActivities.forEach { activity ->
                    ActivityRow(activity = activity)
                    if (activity != recentActivities.last()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = Color.Gray.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ActivityRow(activity: Activity) {
    Row(
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = activity.icon,
            contentDescription = activity.type,
            tint = MockelloOrange,
            modifier = Modifier.size(20.dp)
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = activity.description,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MockelloDark
                )
            )
            Text(
                text = activity.timestamp,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MockelloGray
                )
            )
        }
        
        Surface(
            color = when (activity.type) {
                "Success" -> Color.Green.copy(alpha = 0.1f)
                "Warning" -> MockelloOrange.copy(alpha = 0.1f)
                "Error" -> Color.Red.copy(alpha = 0.1f)
                else -> Color.Gray.copy(alpha = 0.1f)
            },
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = activity.type,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = when (activity.type) {
                        "Success" -> Color.Green
                        "Warning" -> MockelloOrange
                        "Error" -> Color.Red
                        else -> MockelloGray
                    },
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}

// Data classes for admin portal
data class AdminStat(
    val label: String,
    val value: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val trend: Int
)

data class AdminStatDisplayData(
    val label: String,
    val value: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val trend: Int
)

data class QuickAction(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

data class SystemMetric(
    val label: String,
    val value: Int
)

data class Activity(
    val description: String,
    val timestamp: String,
    val type: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

// Sample data
val adminStats = listOf(
    AdminStat("Active Users", "1,247", Icons.Default.Person, 12),
    AdminStat("Projects", "89", Icons.Default.Build, 8),
    AdminStat("Revenue", "$47K", Icons.Default.Star, 15),
    AdminStat("Servers", "6", Icons.Default.Settings, 0),
    AdminStat("API Calls", "2.4M", Icons.Default.Build, -3)
)

val quickActions = listOf(
    QuickAction("Add User", Icons.Default.Person),
    QuickAction("New Project", Icons.Default.Add),
    QuickAction("System Logs", Icons.Default.List),
    QuickAction("Backup", Icons.Default.Check),
    QuickAction("Analytics", Icons.Default.Info),
    QuickAction("Settings", Icons.Default.Settings)
)

val systemMetrics = listOf(
    SystemMetric("CPU Usage", 45),
    SystemMetric("Memory Usage", 72),
    SystemMetric("Disk Space", 38),
    SystemMetric("Network Load", 82),
    SystemMetric("Database Load", 56)
)

val recentActivities = listOf(
    Activity("New user registration: john.doe@email.com", "2 minutes ago", "Success", Icons.Default.Person),
    Activity("Project 'Mobile App v2.0' completed", "15 minutes ago", "Success", Icons.Default.CheckCircle),
    Activity("High memory usage detected on Server 3", "1 hour ago", "Warning", Icons.Default.Warning),
    Activity("Backup completed successfully", "2 hours ago", "Success", Icons.Default.Check),
    Activity("Failed login attempt from IP 192.168.1.100", "3 hours ago", "Error", Icons.Default.Warning)
)

@Composable
fun ProjectManagementScreen(
    client: User,
    projects: List<Project>,
    isLoading: Boolean,
    onBackClick: () -> Unit,
    onCreateProject: () -> Unit,
    onProjectSelected: (Project) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Back button and client info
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
                    contentDescription = "Back to Dashboard",
                    tint = MockelloOrange,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Project Management",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MockelloDark
                    )
                )
                Text(
                    text = "Managing projects for ${client.name}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MockelloGray
                    )
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Client Information Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MockelloOrange.copy(alpha = 0.1f)),
            border = BorderStroke(1.dp, MockelloOrange)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Client",
                        tint = MockelloOrange,
                        modifier = Modifier.size(32.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = client.name,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MockelloDark
                            )
                        )
                        Text(
                            text = client.email,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MockelloGray
                            )
                        )
                        if (client.company.isNotEmpty()) {
                            Text(
                                text = client.company,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MockelloOrange,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                    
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
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Projects Section
        if (isLoading) {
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
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = MockelloOrange)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Loading projects...",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MockelloGray
                            )
                        )
                    }
                }
            }
        } else if (projects.isEmpty()) {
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
                        text = "Create the first project for ${client.name}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MockelloGray
                        )
                    )
                    Spacer(modifier = Modifier.height(24.dp))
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
                        Text("Create First Project")
                    }
                }
            }
        } else {
            // Projects List
            LazyColumn(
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
