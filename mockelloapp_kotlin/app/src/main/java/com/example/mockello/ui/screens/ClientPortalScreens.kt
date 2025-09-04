package com.example.mockello.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.launch
import com.example.mockello.ui.theme.*
import com.example.mockello.api.*
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientPortalScreens(
    user: User,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentScreen by remember { mutableStateOf("dashboard") }
    var selectedProject by remember { mutableStateOf<Project?>(null) }
    
    // Set auth token for client API
    LaunchedEffect(user) {
        // Assume we have the token stored somewhere accessible
        // ClientApiService.setAuthToken(token)
    }
    
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Top App Bar
        ClientTopAppBar(
            user = user,
            currentScreen = currentScreen,
            onScreenChange = { currentScreen = it },
            onLogout = onLogout
        )
        
        // Content based on current screen
        when (currentScreen) {
            "dashboard" -> ClientDashboardScreen(
                onProjectClick = { project ->
                    selectedProject = project
                    currentScreen = "project-detail"
                }
            )
            "project-detail" -> selectedProject?.let { project ->
                ClientProjectDetailScreen(
                    project = project,
                    onBackClick = { 
                        currentScreen = "dashboard"
                        selectedProject = null
                    }
                )
            }
            "timeline" -> ClientTimelineScreen()
            "updates" -> ClientUpdatesScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClientTopAppBar(
    user: User,
    currentScreen: String,
    onScreenChange: (String) -> Unit,
    onLogout: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = null,
                            tint = MockelloOrange,
                            modifier = Modifier.size(28.dp)
                        )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Mockello Client",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MockelloDark
                        )
                    )
                    Text(
                        text = "Welcome, ${user.name}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MockelloGray
                        )
                    )
                }
            }
        },
        actions = {
            // Navigation buttons
            Row {
                IconButton(
                    onClick = { onScreenChange("dashboard") }
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Dashboard",
                        tint = if (currentScreen == "dashboard") MockelloOrange else MockelloGray
                    )
                }
                
                IconButton(
                    onClick = { onScreenChange("timeline") }
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Timeline",
                        tint = if (currentScreen == "timeline") MockelloOrange else MockelloGray
                    )
                }
                
                IconButton(
                    onClick = { onScreenChange("updates") }
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Updates",
                        tint = if (currentScreen == "updates") MockelloOrange else MockelloGray
                    )
                }
                
                // User menu
                IconButton(
                    onClick = { showMenu = true }
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = MockelloGray
                    )
                }
                
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Profile") },
                        onClick = { showMenu = false },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null)
                        }
                    )
                    
                    DropdownMenuItem(
                        text = { Text("Logout") },
                        onClick = {
                            showMenu = false
                            onLogout()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.ExitToApp, contentDescription = null)
                        }
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
private fun ClientDashboardScreen(
    onProjectClick: (Project) -> Unit
) {
    var dashboardStats by remember { mutableStateOf<ClientDashboardStats?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(Unit) {
        scope.launch {
            isLoading = true
            try {
                val response = ClientApiService.getClientDashboardStats()
                if (response.success && response.data != null) {
                    dashboardStats = response.data
                } else {
                    errorMessage = response.message
                }
            } catch (e: Exception) {
                errorMessage = "Failed to load dashboard: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    
    when {
        isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MockelloOrange)
            }
        }
        
        errorMessage.isNotEmpty() -> {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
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
        }
        
        dashboardStats != null -> {
            ClientDashboardContent(
                stats = dashboardStats!!,
                onProjectClick = onProjectClick
            )
        }
    }
}

@Composable
private fun ClientDashboardContent(
    stats: ClientDashboardStats,
    onProjectClick: (Project) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Text(
                text = "Dashboard Overview",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MockelloDark
                )
            )
        }
        
        // Project Statistics
        item {
            ClientProjectStatsSection(stats.projectStats)
        }
        
        // Recent Projects
        if (stats.recentProjects.isNotEmpty()) {
            item {
                ClientRecentProjectsSection(
                    projects = stats.recentProjects,
                    onProjectClick = { recentProject ->
                        // Convert RecentProject to Project for navigation
                        // This is a simplified approach
                        val project = Project(
                            _id = recentProject._id,
                            title = recentProject.title,
                            status = recentProject.status,
                            description = "",
                            category = "",
                            overallProgress = recentProject.overallProgress,
                            timeline = recentProject.timeline,
                            phases = recentProject.phases
                        )
                        onProjectClick(project)
                    }
                )
            }
        }
        
        // Ongoing Projects
        if (stats.ongoingProjects.isNotEmpty()) {
            item {
                ClientOngoingProjectsSection(
                    projects = stats.ongoingProjects,
                    onProjectClick = { recentProject ->
                        val project = Project(
                            _id = recentProject._id,
                            title = recentProject.title,
                            status = recentProject.status,
                            description = "",
                            category = "",
                            overallProgress = recentProject.overallProgress,
                            timeline = recentProject.timeline,
                            phases = recentProject.phases
                        )
                        onProjectClick(project)
                    }
                )
            }
        }
    }
}

@Composable
private fun ClientProjectStatsSection(stats: List<ClientProjectStats>) {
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
                text = "Project Statistics",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MockelloDark
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(stats) { stat ->
                    ClientStatCard(
                        title = stat._id.replaceFirstChar { it.uppercase() },
                        value = stat.count.toString(),
                        subtitle = "${stat.avgProgress.toInt()}% Avg Progress",
                        color = when (stat._id) {
                            "ongoing" -> MockelloOrange
                            "past" -> Color.Green
                            "future" -> Color.Blue
                            else -> MockelloGray
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ClientRecentProjectsSection(
    projects: List<RecentProject>,
    onProjectClick: (RecentProject) -> Unit
) {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Projects",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MockelloDark
                    )
                )
                
                Text(
                    text = "${projects.size} projects",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MockelloGray
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyColumn(
                modifier = Modifier.height(300.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(projects) { project ->
                    ClientProjectCard(
                        project = project,
                        onClick = { onProjectClick(project) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ClientOngoingProjectsSection(
    projects: List<RecentProject>,
    onProjectClick: (RecentProject) -> Unit
) {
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
                text = "Ongoing Projects",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MockelloDark
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyColumn(
                modifier = Modifier.height(400.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(projects) { project ->
                    ClientOngoingProjectCard(
                        project = project,
                        onClick = { onProjectClick(project) }
                    )
                }
            }
        }
    }
}


@Composable
private fun ClientStatCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color
) {
    Card(
        modifier = Modifier.width(150.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        ),
        border = BorderStroke(1.dp, color)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = MockelloDark
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MockelloGray
                )
            )
        }
    }
}

@Composable
private fun ClientProjectCard(
    project: RecentProject,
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
        Row(
            modifier = Modifier.padding(16.dp),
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
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${project.overallProgress}% Complete",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MockelloGray
                        )
                    )
                    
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
            }
            
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = MockelloGray
            )
        }
    }
}

@Composable
private fun ClientOngoingProjectCard(
    project: RecentProject,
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
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MockelloDark
                    )
                )
                
                Text(
                    text = "${project.overallProgress}%",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MockelloOrange
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Progress bar
            LinearProgressIndicator(
                progress = { project.overallProgress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = MockelloOrange,
                trackColor = MockelloOrange.copy(alpha = 0.2f)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Phases overview
            Text(
                text = "Phases: ${project.phases.size}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MockelloGray
                )
            )
            
            if (project.timeline?.endDate?.isNotEmpty() == true) {
                Text(
                    text = "Due: ${project.timeline.endDate.split("T")[0]}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MockelloGray
                    )
                )
            }
        }
    }
}


// Additional screens for complete client portal
@Composable
private fun ClientProjectsScreen(
    onProjectClick: (Project) -> Unit
) {
    var projects by remember { mutableStateOf<List<Project>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(selectedStatus) {
        scope.launch {
            isLoading = true
            try {
                val response = if (selectedStatus != null) {
                    ClientApiService.getClientProjectsByStatus(selectedStatus!!)
                } else {
                    ClientApiService.getClientProjects()
                }
                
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
        Text(
            text = "All Projects",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MockelloDark
            )
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Status filter
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    onClick = { selectedStatus = null },
                    label = { Text("All") },
                    selected = selectedStatus == null
                )
            }
            
            items(listOf("ongoing", "future", "past", "cancelled")) { status ->
                FilterChip(
                    onClick = { selectedStatus = status },
                    label = { Text(status.replaceFirstChar { it.uppercase() }) },
                    selected = selectedStatus == status
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MockelloOrange)
                }
            }
            
            errorMessage.isNotEmpty() -> {
                Card(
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
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No projects found",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = MockelloGray
                        )
                    )
                }
            }
            
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(projects) { project ->
                        ClientFullProjectCard(
                            project = project,
                            onClick = { onProjectClick(project) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClientFullProjectCard(
    project: Project,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleLarge.copy(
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
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.bodyMedium.copy(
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
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Progress",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MockelloGray
                    )
                )
                
                Text(
                    text = "${project.overallProgress}%",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MockelloOrange
                    )
                )
            }
            
            LinearProgressIndicator(
                progress = { project.overallProgress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = MockelloOrange,
                trackColor = MockelloOrange.copy(alpha = 0.2f)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Additional info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Category: ${project.category.replace("-", " ").split(" ").joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MockelloGray
                    )
                )
                
                Text(
                    text = "Phases: ${project.phases.size}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MockelloGray
                    )
                )
            }
        }
    }
}

@Composable
private fun ClientProjectDetailScreen(
    project: Project,
    onBackClick: () -> Unit
) {
    var updates by remember { mutableStateOf<List<ProjectUpdate>>(emptyList()) }
    var isLoadingUpdates by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(project._id) {
        scope.launch {
            isLoadingUpdates = true
            try {
                val response = ClientApiService.getClientProjectUpdates(project._id)
                if (response.success && response.data != null) {
                    updates = response.data.updates
                }
            } catch (e: Exception) {
                // Handle error silently for now
            } finally {
                isLoadingUpdates = false
            }
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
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
                    contentDescription = "Back",
                    tint = MockelloOrange,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Text(
                text = project.title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MockelloDark
                )
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Project Details
            item {
                ClientProjectDetailCard(project)
            }
            
            // Project Phases
            if (project.phases.isNotEmpty()) {
                item {
                    ClientProjectPhasesCard(project.phases)
                }
            }
            
            // Project Updates
            item {
                ClientProjectUpdatesCard(
                    updates = updates,
                    isLoading = isLoadingUpdates
                )
            }
        }
    }
}

@Composable
private fun ClientProjectDetailCard(project: Project) {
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
                text = "Project Details",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MockelloDark
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (project.description.isNotEmpty()) {
                Text(
                    text = project.description,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = MockelloDark
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Overall Progress",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MockelloGray
                    )
                )
                
                Text(
                    text = "${project.overallProgress}%",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MockelloOrange
                    )
                )
            }
            
            LinearProgressIndicator(
                progress = { project.overallProgress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = MockelloOrange,
                trackColor = MockelloOrange.copy(alpha = 0.2f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Additional details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MockelloGray
                        )
                    )
                    Text(
                        text = project.category.replace("-", " ").split(" ")
                            .joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = MockelloDark
                        )
                    )
                }
                
                Column {
                    Text(
                        text = "Status",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MockelloGray
                        )
                    )
                    Text(
                        text = project.status.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodyMedium.copy(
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
                
                Column {
                    Text(
                        text = "Priority",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MockelloGray
                        )
                    )
                    Text(
                        text = project.priority.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = MockelloDark
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun ClientProjectPhasesCard(phases: List<Phase>) {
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
                text = "Project Phases (${phases.size})",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MockelloDark
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            phases.forEach { phase ->
                ClientPhaseCard(phase)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ClientPhaseCard(phase: Phase) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                            Text(
                text = phase.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MockelloDark
                    )
                )
                
                Text(
                    text = "${phase.progress}%",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MockelloOrange
                    )
                )
            }
            
            if (phase.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = phase.description,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MockelloGray
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LinearProgressIndicator(
                progress = { phase.progress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = MockelloOrange,
                trackColor = MockelloOrange.copy(alpha = 0.2f)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Status: ${phase.status.replace("-", " ").replaceFirstChar { it.uppercase() }}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MockelloGray
                    )
                )
                
                if (phase.estimatedDuration > 0) {
                    Text(
                        text = "Duration: ${phase.estimatedDuration} days",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MockelloGray
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun ClientProjectUpdatesCard(
    updates: List<ProjectUpdate>,
    isLoading: Boolean
) {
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
                text = "Recent Updates (${updates.size})",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MockelloDark
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MockelloOrange)
                    }
                }
                
                updates.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No updates yet",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = MockelloGray
                            )
                        )
                    }
                }
                
                else -> {
                    updates.forEach { update ->
                        ClientUpdateCard(update)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ClientUpdateCard(update: ProjectUpdate) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = update.message,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MockelloDark
                )
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "By ${update.createdBy?.name ?: "Unknown"}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MockelloGray
                    )
                )
                
                Text(
                    text = update.createdAt.split("T")[0],
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MockelloGray
                    )
                )
            }
        }
    }
}

@Composable
private fun ClientTimelineScreen() {
    // Placeholder for timeline view
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Timeline View Coming Soon",
            style = MaterialTheme.typography.headlineMedium.copy(
                color = MockelloGray
            )
        )
    }
}

@Composable
private fun ClientUpdatesScreen() {
    // Placeholder for updates view
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Updates View Coming Soon",
            style = MaterialTheme.typography.headlineMedium.copy(
                color = MockelloGray
            )
        )
    }
}

// Client Portal Landing Screen
@Composable
fun ClientPortalScreen(
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Build,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MockelloOrange
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Client Portal",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MockelloDark
            )
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Access your projects, view progress, and stay updated with the latest developments.",
            style = MaterialTheme.typography.bodyLarge.copy(
                color = MockelloGray
            ),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(40.dp))
        
        Button(
            onClick = onNavigateToLogin,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MockelloOrange
            )
        ) {
            Text(
                text = "Login to Client Portal",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Need help? Contact your project manager.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MockelloGray
            )
        )
    }
}

// Client Login Screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientLoginScreen(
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
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Logo
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MockelloOrange
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Client Login",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MockelloDark
            )
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Sign in to access your project dashboard",
            style = MaterialTheme.typography.bodyLarge.copy(
                color = MockelloGray
            ),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(40.dp))
        
        // Email Field
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            placeholder = { Text("Enter your email") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = MockelloOrange
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MockelloOrange,
                focusedLabelColor = MockelloOrange
            )
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Password Field
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            placeholder = { Text("Enter your password") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = MockelloOrange
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MockelloOrange,
                focusedLabelColor = MockelloOrange
            )
        )
        
        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Login Button
        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    errorMessage = ""
                    
                    try {
                        val response = ApiService.login(email.trim(), password)
                        println("Login response: success=${response.success}, token=${response.token}, user=${response.user}")
                        
                        if (response.success && response.user != null) {
                            // Set the auth token for client API
                            if (response.token.isNotEmpty()) {
                                println("Setting ClientApiService token: ${response.token}")
                                ClientApiService.setAuthToken(response.token)
                            } else {
                                println("Warning: No token received in login response")
                            }
                            onLoginSuccess(response.user)
                        } else {
                            errorMessage = response.message
                        }
                    } catch (e: Exception) {
                        errorMessage = "Login failed: ${e.message}"
                    } finally {
                        isLoading = false
                    }
                }
            },
            enabled = !isLoading && email.isNotBlank() && password.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MockelloOrange
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White
                )
            } else {
                Text(
                    text = "Sign In",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "For support, please contact your project manager",
            style = MaterialTheme.typography.bodySmall.copy(
                color = MockelloGray
            ),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

// Coming Soon Screen for other portals
@Composable
fun ComingSoonScreen(
    title: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Build,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MockelloOrange
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MockelloDark
                )
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Coming Soon",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MockelloGray
                )
            )
        }
    }
}