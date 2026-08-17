package com.example.innovex.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.innovex.data.UserRole
import com.example.innovex.ui.student.StudentHomeScreen
import com.example.innovex.ui.mentor.MentorHomeScreen
import com.example.innovex.ui.industry.IndustryHomeScreen
import com.example.innovex.ui.industry.IndustryDashboardScreen
import com.example.innovex.ui.messages.MessagesScreen
import com.example.innovex.ui.profile.ProfileScreen
import com.example.innovex.ui.project.ProjectsListScreen
import com.example.innovex.ui.mentor.StudentsListScreen

@Composable
fun MainScreen(
    role: UserRole,
    onNavigateToProject: (String) -> Unit,
    onNavigateToCreate: () -> Unit,
    onNavigateToChat: (String) -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToRequests: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedItem by remember { mutableIntStateOf(0) }
    
    val navItems = remember(role) {
        when (role) {
            UserRole.STUDENT -> listOf(
                NavItem("Home", Icons.Default.Dashboard),
                NavItem("Projects", Icons.Default.FolderOpen),
                NavItem("Discover", Icons.Default.Explore),
                NavItem("Messages", Icons.AutoMirrored.Filled.Message),
                NavItem("Profile", Icons.Default.PersonOutline)
            )
            UserRole.MENTOR -> listOf(
                NavItem("Home", Icons.Default.Dashboard),
                NavItem("Projects", Icons.Default.FolderOpen),
                NavItem("Students", Icons.Default.Groups),
                NavItem("Messages", Icons.AutoMirrored.Filled.Message),
                NavItem("Profile", Icons.Default.PersonOutline)
            )
            UserRole.INDUSTRY -> listOf(
                NavItem("Home", Icons.Default.Dashboard),
                NavItem("Discover", Icons.Default.Explore),
                NavItem("Saved", Icons.Default.BookmarkBorder),
                NavItem("Messages", Icons.AutoMirrored.Filled.Message),
                NavItem("Profile", Icons.Default.PersonOutline)
            )
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { 
                            Icon(
                                if (selectedItem == index) getFilledIcon(item.icon) else item.icon, 
                                contentDescription = item.title 
                            ) 
                        },
                        label = { Text(item.title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                        selected = selectedItem == index,
                        onClick = { selectedItem = index },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.outline,
                            unselectedTextColor = MaterialTheme.colorScheme.outline,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Surface(modifier = Modifier.padding(padding)) {
            when (selectedItem) {
                0 -> {
                    when (role) {
                        UserRole.STUDENT -> StudentHomeScreen(
                            onNavigateToProject = onNavigateToProject,
                            onNavigateToCreate = onNavigateToCreate,
                            onNavigateToNotifications = onNavigateToNotifications
                        )
                        UserRole.MENTOR -> MentorHomeScreen(
                            onNavigateToProject = onNavigateToProject,
                            onNavigateToNotifications = onNavigateToNotifications,
                            onNavigateToRequests = onNavigateToRequests
                        )
                        UserRole.INDUSTRY -> IndustryDashboardScreen(
                            onNavigateToProject = onNavigateToProject,
                            onNavigateToDiscover = { selectedItem = 1 },
                            onNavigateToNotifications = onNavigateToNotifications
                        )
                    }
                }
                1 -> {
                    when (role) {
                        UserRole.STUDENT -> ProjectsListScreen(role, onNavigateToProject, onNavigateToCreate)
                        UserRole.MENTOR -> ProjectsListScreen(role, onNavigateToProject, onNavigateToCreate)
                        UserRole.INDUSTRY -> IndustryHomeScreen(onNavigateToProject)
                    }
                }
                2 -> {
                    when (role) {
                        UserRole.STUDENT -> IndustryHomeScreen(onNavigateToProject)
                        UserRole.MENTOR -> StudentsListScreen(onNavigateToProject = onNavigateToProject, onNavigateToChat = onNavigateToChat)
                        UserRole.INDUSTRY -> ProjectsListScreen(role, onNavigateToProject, onNavigateToCreate, showSavedOnly = true)
                    }
                }
                3 -> MessagesScreen(onChatClick = onNavigateToChat)
                4 -> ProfileScreen(role = role, onLogout = onLogout)
                else -> Box(modifier = Modifier.padding(16.dp)) { Text("${navItems[selectedItem].title} Screen") }
            }
        }
    }
}

private fun getFilledIcon(icon: ImageVector): ImageVector {
    return when(icon) {
        Icons.Default.Dashboard -> Icons.Default.Dashboard
        Icons.Default.FolderOpen -> Icons.Default.Folder
        Icons.Default.Explore -> Icons.Default.Explore
        Icons.AutoMirrored.Filled.Message -> Icons.AutoMirrored.Filled.Message
        Icons.Default.PersonOutline -> Icons.Default.Person
        Icons.Default.Groups -> Icons.Default.Groups
        Icons.Default.BookmarkBorder -> Icons.Default.Bookmark
        else -> icon
    }
}

data class NavItem(val title: String, val icon: ImageVector)
