package com.example.innovex.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.innovex.data.AuthRepository
import com.example.innovex.data.UserRole
import com.example.innovex.ui.MainScreen
import com.example.innovex.ui.auth.RoleSelectionScreen
import com.example.innovex.ui.auth.WelcomeScreen
import com.example.innovex.ui.auth.LoginScreen
import com.example.innovex.ui.auth.SignUpScreen
import com.example.innovex.ui.project.ProjectDetailsScreen
import com.example.innovex.ui.project.ProjectCreationScreen
import com.example.innovex.ui.project.ProjectAnalyticsScreen
import com.example.innovex.ui.project.MilestoneManagementScreen
import com.example.innovex.ui.messages.ChatDetailScreen
import com.example.innovex.ui.notifications.NotificationsScreen
import com.example.innovex.ui.mentor.MentoringRequestsScreen

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object RoleSelection : Screen("role_selection")
    object Main : Screen("main/{role}") {
        fun createRoute(role: UserRole) = "main/${role.name}"
    }
    object ProjectCreation : Screen("project_creation?projectId={projectId}") {
        fun createRoute(projectId: String? = null) = if (projectId != null) "project_creation?projectId=$projectId" else "project_creation"
    }
    object ProjectDetails : Screen("project_details/{projectId}/{role}") {
        fun createRoute(projectId: String, role: UserRole) = "project_details/$projectId/${role.name}"
    }
    object ProjectAnalytics : Screen("project_analytics/{projectId}") {
        fun createRoute(projectId: String) = "project_analytics/$projectId"
    }
    object MilestoneManagement : Screen("milestone_management/{projectId}") {
        fun createRoute(projectId: String) = "milestone_management/$projectId"
    }
    object ChatDetail : Screen("chat_detail/{chatId}") {
        fun createRoute(chatId: String) = "chat_detail/$chatId"
    }
    object Notifications : Screen("notifications")
    object MentoringRequests : Screen("mentoring_requests")
}

@Composable
fun InnovexNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Welcome.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Welcome.route) {
            val currentUser by AuthRepository.currentUser.collectAsState()
            
            WelcomeScreen(
                onGetStarted = {
                    navController.navigate(Screen.SignUp.route)
                },
                onLogin = {
                    if (currentUser != null) {
                        navController.navigate(Screen.Main.createRoute(currentUser!!.role)) {
                            popUpTo(Screen.Welcome.route) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Screen.Login.route)
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onBack = { navController.popBackStack() },
                onLoginSuccess = { role ->
                    navController.navigate(Screen.Main.createRoute(role)) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onNavigateToSignUp = {
                    navController.navigate(Screen.SignUp.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.SignUp.route) {
            SignUpScreen(
                onBack = { navController.popBackStack() },
                onSignUpSuccess = {
                    navController.navigate(Screen.RoleSelection.route)
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.RoleSelection.route) {
            RoleSelectionScreen(
                onRoleSelected = { role, domain ->
                    AuthRepository.setRole(role, domain)
                    navController.navigate(Screen.Main.createRoute(role)) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(
            route = Screen.Main.route,
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { backStackEntry ->
            val roleName = backStackEntry.arguments?.getString("role") ?: UserRole.STUDENT.name
            val role = UserRole.valueOf(roleName)
            MainScreen(
                role = role,
                onNavigateToProject = { projectId ->
                    navController.navigate(Screen.ProjectDetails.createRoute(projectId, role))
                },
                onNavigateToCreate = {
                    navController.navigate(Screen.ProjectCreation.createRoute())
                },
                onNavigateToChat = { chatId ->
                    navController.navigate(Screen.ChatDetail.createRoute(chatId))
                },
                onNavigateToNotifications = {
                    navController.navigate(Screen.Notifications.route)
                },
                onNavigateToRequests = {
                    navController.navigate(Screen.MentoringRequests.route)
                },
                onLogout = {
                    AuthRepository.logout()
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.ProjectCreation.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId")
            ProjectCreationScreen(
                projectId = projectId,
                onProjectCreated = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
        
        composable(
            route = Screen.ProjectDetails.route,
            arguments = listOf(
                navArgument("projectId") { type = NavType.StringType },
                navArgument("role") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId") ?: ""
            val roleName = backStackEntry.arguments?.getString("role") ?: UserRole.STUDENT.name
            val role = UserRole.valueOf(roleName)
            ProjectDetailsScreen(
                projectId = projectId,
                role = role,
                onBack = { navController.popBackStack() },
                onNavigateToAnalytics = {
                    navController.navigate(Screen.ProjectAnalytics.createRoute(projectId))
                },
                onNavigateToMilestones = {
                    navController.navigate(Screen.MilestoneManagement.createRoute(projectId))
                },
                onNavigateToChat = { chatId ->
                    navController.navigate(Screen.ChatDetail.createRoute(chatId))
                },
                onEditProject = { id ->
                    navController.navigate(Screen.ProjectCreation.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.ProjectAnalytics.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId") ?: ""
            ProjectAnalyticsScreen(
                projectId = projectId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.MilestoneManagement.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId") ?: ""
            MilestoneManagementScreen(
                projectId = projectId,
                onBack = { navController.popBackStack() }
            )
        }
        
        composable(
            route = Screen.ChatDetail.route,
            arguments = listOf(navArgument("chatId") { type = NavType.StringType })
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId") ?: ""
            ChatDetailScreen(
                chatId = chatId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Notifications.route) {
            NotificationsScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.MentoringRequests.route) {
            MentoringRequestsScreen(
                onBack = { navController.popBackStack() },
                onNavigateToProject = { projectId ->
                    navController.navigate(Screen.ProjectDetails.createRoute(projectId, UserRole.MENTOR))
                }
            )
        }
    }
}
