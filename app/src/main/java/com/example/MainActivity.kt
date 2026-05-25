package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.TaskDetailScreen
import com.example.ui.screens.TaskListScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.TaskViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Initialize the central app state ViewModel with the context-driven factory
                val viewModel: TaskViewModel = viewModel(
                    factory = TaskViewModel.Factory(applicationContext)
                )
                val navController = rememberNavController()
                val currentUser by viewModel.currentUser.collectAsState()

                // High-fidelity type-safe routing using key endpoints
                NavHost(
                    navController = navController,
                    startDestination = if (currentUser == null) "login" else "task_list",
                    modifier = Modifier.fillMaxSize()
                ) {
                    // 1. Authenticate Screen
                    composable("login") {
                        LoginScreen(
                            viewModel = viewModel,
                            onLoginSuccess = {
                                navController.navigate("task_list") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        )
                    }

                    // 2. Task Organizer Dashboard
                    composable("task_list") {
                        TaskListScreen(
                            viewModel = viewModel,
                            onNavigateToDetails = { taskId ->
                                navController.navigate("task_detail/$taskId")
                            },
                            onLogout = {
                                navController.navigate("login") {
                                    popUpTo("task_list") { inclusive = true }
                                }
                            }
                        )
                    }

                    // 3. Task Details & Inspector
                    composable(
                        route = "task_detail/{taskId}",
                        arguments = listOf(navArgument("taskId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val taskId = backStackEntry.arguments?.getInt("taskId") ?: -1
                        TaskDetailScreen(
                            taskId = taskId,
                            viewModel = viewModel,
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
