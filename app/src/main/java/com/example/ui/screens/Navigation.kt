package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.remember
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assistant
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.LockPerson
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.MainViewModel

sealed class AppRoute(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : AppRoute("DASHBOARD", "Dashboard", Icons.Default.Dashboard)
    object Storage : AppRoute("STORAGE", "Cloud Files", Icons.Default.CloudQueue)
    object Learning : AppRoute("LEARNING", "Lessons", Icons.Default.Book)
    object Laboratory : AppRoute("LABORATORY", "EC2 Lab", Icons.Default.Terminal)
    object Quiz : AppRoute("QUIZ", "Quiz", Icons.Default.Quiz)
    object Tutor : AppRoute("TUTOR", "AI Tutor", Icons.Default.Assistant)
    object Admin : AppRoute("ADMIN", "Admin", Icons.Default.LockPerson)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigationWrapper(
    viewModel: MainViewModel,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppRoute.Dashboard.route

    val currentUser by viewModel.currentUser.collectAsState()
    val isAdmin = currentUser?.role == "ADMIN"

    // Responsive configuration check
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp > 600

    val menuItems = remember(isAdmin) {
        mutableListOf(
            AppRoute.Dashboard,
            AppRoute.Storage,
            AppRoute.Learning,
            AppRoute.Laboratory,
            AppRoute.Quiz,
            AppRoute.Tutor
        ).apply {
            if (isAdmin) {
                add(AppRoute.Admin)
            }
        }
    }

    if (isTablet) {
        // Wide/Tablet Navigation Rail layout
        Row(modifier = Modifier.fillMaxSize()) {
            NavigationRail(
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxHeight(),
                header = {
                    Icon(
                        imageVector = Icons.Default.CloudQueue,
                        contentDescription = "Logo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(48.dp)
                            .padding(vertical = 12.dp)
                    )
                }
            ) {
                Spacer(modifier = Modifier.weight(1f))

                menuItems.forEach { item ->
                    val active = currentRoute == item.route
                    NavigationRailItem(
                        selected = active,
                        onClick = {
                            if (currentRoute != item.route) {
                                navController.navigate(item.route) {
                                    popUpTo(AppRoute.Dashboard.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title, fontSize = 10.sp) },
                        modifier = Modifier.testTag("rail_item_" + item.route)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Logout button in rail
                IconButton(
                    onClick = { viewModel.logout(onLogout) },
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Logout",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                topBar = {
                    val activeTitle = menuItems.firstOrNull { it.route == currentRoute }?.title ?: "Cloud Storage Learn"
                    Column {
                        TopAppBar(
                            title = {
                                Text(
                                    text = activeTitle,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    NavHostContainer(navController, viewModel)
                }
            }
        }
    } else {
        // Compact/Phone Bottom Navigation layout
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                val activeTitle = menuItems.firstOrNull { it.route == currentRoute }?.title ?: "Cloud Storage Learn"
                Column {
                    TopAppBar(
                        title = {
                            Text(
                                text = activeTitle,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        actions = {
                            IconButton(onClick = { viewModel.logout(onLogout) }) {
                                Icon(
                                    imageVector = Icons.Default.ExitToApp,
                                    contentDescription = "Logout",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            },
            bottomBar = {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        menuItems.forEach { item ->
                            val active = currentRoute == item.route
                            NavigationBarItem(
                                selected = active,
                                onClick = {
                                    if (currentRoute != item.route) {
                                        navController.navigate(item.route) {
                                            popUpTo(AppRoute.Dashboard.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = { Icon(item.icon, contentDescription = item.title) },
                                label = { Text(item.title, fontSize = 10.sp) },
                                modifier = Modifier.testTag("nav_item_" + item.route)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                NavHostContainer(navController, viewModel)
            }
        }
    }
}

@Composable
fun NavHostContainer(
    navController: NavHostController,
    viewModel: MainViewModel
) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.Dashboard.route,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(AppRoute.Dashboard.route) {
            DashboardScreen(viewModel) { targetRoute ->
                navController.navigate(targetRoute) {
                    popUpTo(AppRoute.Dashboard.route) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
        composable(AppRoute.Storage.route) {
            CloudStorageScreen(viewModel)
        }
        composable(AppRoute.Learning.route) {
            LearningScreen()
        }
        composable(AppRoute.Laboratory.route) {
            LaboratoryScreen(viewModel)
        }
        composable(AppRoute.Quiz.route) {
            QuizScreen(viewModel)
        }
        composable(AppRoute.Tutor.route) {
            AITutorScreen(viewModel)
        }
        composable(AppRoute.Admin.route) {
            AdminScreen(viewModel)
        }
    }
}
