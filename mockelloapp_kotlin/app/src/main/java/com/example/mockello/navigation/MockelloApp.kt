package com.example.mockello.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.launch
import com.example.mockello.ui.components.HamburgerMenu
import com.example.mockello.ui.screens.*
import com.example.mockello.ui.theme.MockelloOrange
import com.example.mockello.api.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MockelloApp() {
    var currentScreen by remember { mutableStateOf(Screen.HOME) }
    var isLoggedIn by remember { mutableStateOf(false) }
    var currentUser by remember { mutableStateOf("") }
    var currentUserObj by remember { mutableStateOf<com.example.mockello.api.User?>(null) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            HamburgerMenu(
                onNavigateToPortal = { screen ->
                    currentScreen = screen
                    scope.launch { drawerState.close() }
                },
                onNavigateHome = {
                    currentScreen = Screen.HOME
                    isLoggedIn = false
                    currentUser = ""
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                if (currentScreen != Screen.HOME) {
                    TopAppBar(
                        title = {
                            Text(
                                text = when (currentScreen) {
                                    Screen.CLIENT_PORTAL -> "Client Portal"
                                    Screen.CLIENT_LOGIN -> "Client Login"
                                    Screen.CLIENT_DASHBOARD -> "Dashboard - ${currentUserObj?.name ?: currentUser}"
                                    Screen.EMPLOYER_PORTAL -> "Employer Portal"
                                    Screen.PARTNER_PORTAL -> "Partner Portal"
                                    Screen.ADMIN_PORTAL -> "Admin Portal"
                                    Screen.ADMIN_LOGIN -> "Admin Login"
                                    else -> "Mockello"
                                },
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = {
                                    if (currentScreen == Screen.CLIENT_DASHBOARD || 
                                        currentScreen == Screen.CLIENT_LOGIN) {
                                        currentScreen = if (isLoggedIn) Screen.CLIENT_DASHBOARD else Screen.CLIENT_PORTAL
                                    } else {
                                        currentScreen = Screen.HOME
                                        isLoggedIn = false
                                        currentUser = ""
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MockelloOrange
                        )
                    )
                }
            }
        ) { paddingValues ->
            when (currentScreen) {
                Screen.HOME -> LandingPage(
                    onMenuClick = { scope.launch { drawerState.open() } },
                    modifier = Modifier.padding(paddingValues)
                )
                Screen.CLIENT_PORTAL -> ClientPortalScreen(
                    onNavigateToLogin = { currentScreen = Screen.CLIENT_LOGIN },
                    modifier = Modifier.padding(paddingValues)
                )
                Screen.CLIENT_LOGIN -> ClientLoginScreen(
                    onLoginSuccess = { user ->
                        currentUserObj = user
                        currentUser = user.name
                        isLoggedIn = true
                        currentScreen = Screen.CLIENT_DASHBOARD
                    },
                    modifier = Modifier.padding(paddingValues)
                )
                Screen.CLIENT_DASHBOARD -> currentUserObj?.let { user ->
                    ClientPortalScreens(
                        user = user,
                        onLogout = {
                            currentUserObj = null
                            currentUser = ""
                            isLoggedIn = false
                            currentScreen = Screen.CLIENT_PORTAL
                        },
                        modifier = Modifier.padding(paddingValues)
                    )
                } ?: run {
                    // Redirect to login if no user
                    currentScreen = Screen.CLIENT_LOGIN
                    ClientLoginScreen(
                        onLoginSuccess = { user ->
                            currentUserObj = user
                            currentUser = user.name
                            isLoggedIn = true
                            currentScreen = Screen.CLIENT_DASHBOARD
                        },
                        modifier = Modifier.padding(paddingValues)
                    )
                }
                Screen.EMPLOYER_PORTAL -> ComingSoonScreen(
                    title = "Employer Portal",
                    modifier = Modifier.padding(paddingValues)
                )
                Screen.PARTNER_PORTAL -> ComingSoonScreen(
                    title = "Partner Portal", 
                    modifier = Modifier.padding(paddingValues)
                )
                Screen.ADMIN_PORTAL -> {
                    if (currentUserObj?.role == "admin") {
                        AdminPortalScreen(
                            currentUser = currentUserObj,
                            modifier = Modifier.padding(paddingValues)
                        )
                    } else {
                        // Redirect to admin login if not authenticated as admin
                        currentScreen = Screen.ADMIN_LOGIN
                        AdminLoginScreen(
                            onLoginSuccess = { user ->
                                currentUserObj = user
                                currentScreen = Screen.ADMIN_PORTAL
                            },
                            modifier = Modifier.padding(paddingValues)
                        )
                    }
                }
                Screen.ADMIN_LOGIN -> AdminLoginScreen(
                    onLoginSuccess = { user ->
                        currentUserObj = user
                        currentScreen = Screen.ADMIN_PORTAL
                    },
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }
}
