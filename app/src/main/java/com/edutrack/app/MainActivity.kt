package com.edutrack.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.edutrack.app.ui.navigation.Screen
import com.edutrack.app.ui.screens.DashboardScreen
import com.edutrack.app.ui.screens.HistoryScreen
import com.edutrack.app.ui.screens.SessionDetailScreen
import com.edutrack.app.ui.screens.SessionFormScreen
import com.edutrack.app.ui.screens.StatsScreen
import com.edutrack.app.ui.screens.SubjectManagerScreen
import com.edutrack.app.ui.theme.EduTrackTheme
import com.edutrack.app.viewmodel.EduTrackViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EduTrackTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    EduTrackApp()
                }
            }
        }
    }
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard.route, "Home", Icons.Filled.Home),
    BottomNavItem(Screen.History.route, "History", Icons.Filled.DateRange),
    BottomNavItem(Screen.Subjects.route, "Subjects", Icons.AutoMirrored.Filled.List),
    BottomNavItem(Screen.Stats.route, "Progress", Icons.Filled.Star)
)

/**
 * Hosts the whole app. One [EduTrackViewModel] is shared by every destination
 * so Room-backed data stays consistent while the user navigates. The Snackbar
 * host also lives here, which lets a confirmation survive the navigation that
 * follows a save or delete.
 */
@Composable
fun EduTrackApp() {
    val navController = rememberNavController()
    val viewModel: EduTrackViewModel = viewModel()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val historySessions by viewModel.historySessions.collectAsStateWithLifecycle()
    val historyFilter by viewModel.historyFilter.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in Screen.bottomBarRoutes

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) navigateToTab(item.route)
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    uiState = uiState,
                    onLogSession = {
                        navController.navigate(Screen.SessionForm.createRoute())
                    },
                    onManageSubjects = { navigateToTab(Screen.Subjects.route) },
                    onSeeHistory = { navigateToTab(Screen.History.route) },
                    onOpenSession = { id ->
                        navController.navigate(Screen.SessionDetail.createRoute(id))
                    },
                    onAddSubject = { navigateToTab(Screen.Subjects.route) }
                )
            }

            composable(Screen.History.route) {
                HistoryScreen(
                    sessions = historySessions,
                    subjects = uiState.subjects,
                    filter = historyFilter,
                    onRangeSelected = viewModel::selectHistoryRange,
                    onSubjectSelected = viewModel::selectHistorySubject,
                    onOpenSession = { id ->
                        navController.navigate(Screen.SessionDetail.createRoute(id))
                    },
                    onLogSession = {
                        navController.navigate(Screen.SessionForm.createRoute())
                    }
                )
            }

            composable(Screen.Subjects.route) {
                SubjectManagerScreen(
                    subjects = uiState.subjects,
                    progress = uiState.subjectProgress,
                    isNameTaken = viewModel::isSubjectNameTaken,
                    onSaveSubject = viewModel::saveSubject,
                    onDeleteSubject = viewModel::deleteSubject
                )
            }

            composable(Screen.Stats.route) {
                StatsScreen(uiState = uiState)
            }

            composable(
                route = Screen.SessionDetail.route,
                arguments = listOf(
                    navArgument(Screen.SessionDetail.ARG_SESSION_ID) {
                        type = NavType.LongType
                    }
                )
            ) { entry ->
                val sessionId = entry.arguments
                    ?.getLong(Screen.SessionDetail.ARG_SESSION_ID) ?: 0L
                val session = uiState.sessions.firstOrNull {
                    it.session.id == sessionId
                }
                SessionDetailScreen(
                    session = session,
                    isLoading = uiState.isLoading,
                    onBack = { navController.popBackStack() },
                    onEdit = {
                        navController.navigate(Screen.SessionForm.createRoute(sessionId))
                    },
                    onDelete = {
                        session?.let { viewModel.deleteSession(it.session) }
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = Screen.SessionForm.route,
                arguments = listOf(
                    navArgument(Screen.SessionForm.ARG_SESSION_ID) {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { entry ->
                val rawId = entry.arguments
                    ?.getLong(Screen.SessionForm.ARG_SESSION_ID) ?: -1L
                val sessionId = if (rawId > 0L) rawId else 0L
                val existing = if (sessionId != 0L) {
                    uiState.sessions.firstOrNull { it.session.id == sessionId }
                } else null
                SessionFormScreen(
                    sessionId = sessionId,
                    existing = existing,
                    subjects = uiState.subjects,
                    isLoading = uiState.isLoading,
                    onBack = { navController.popBackStack() },
                    onSave = viewModel::saveSession,
                    onManageSubjects = {
                        navController.navigate(Screen.Subjects.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
