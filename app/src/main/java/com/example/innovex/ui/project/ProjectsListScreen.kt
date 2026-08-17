package com.example.innovex.ui.project

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FolderOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.innovex.data.*
import com.example.innovex.ui.components.EmptyState
import com.example.innovex.ui.industry.IndustryProjectCard
import com.example.innovex.ui.mentor.MentorProjectCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsListScreen(
    role: UserRole,
    onNavigateToProject: (String) -> Unit,
    onNavigateToCreate: () -> Unit,
    showSavedOnly: Boolean = false
) {
    var searchQuery by remember { mutableStateOf("") }
    val allProjects by ProjectRepository.projects.collectAsState()
    val currentUser by AuthRepository.currentUser.collectAsState()
    val currentUserId = currentUser?.id ?: ""
    
    val projects = remember(role, searchQuery, showSavedOnly, allProjects, currentUserId) {
        val baseList = when (role) {
            UserRole.STUDENT -> allProjects.filter { it.studentId == currentUserId }
            UserRole.MENTOR -> allProjects.filter { it.mentorId == currentUserId }
            UserRole.INDUSTRY -> {
                if (showSavedOnly) allProjects.filter { it.saves > 0 }
                else allProjects.filter { it.isPublishedByMentor }
            }
        }
        if (searchQuery.isEmpty()) baseList
        else baseList.filter { it.title.contains(searchQuery, ignoreCase = true) || it.pitch.contains(searchQuery, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = when {
                            showSavedOnly -> "Saved Projects"
                            role == UserRole.STUDENT -> "My Projects"
                            role == UserRole.MENTOR -> "Assigned Projects"
                            else -> "Marketplace"
                        }, 
                        fontWeight = FontWeight.Bold 
                    ) 
                },
                actions = {
                    if (role == UserRole.STUDENT) {
                        IconButton(onClick = onNavigateToCreate) {
                            Icon(Icons.Default.Add, contentDescription = "Create Project", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            if (role == UserRole.STUDENT && (projects.isNotEmpty() || searchQuery.isNotEmpty())) {
                FloatingActionButton(
                    onClick = onNavigateToCreate,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "New Project")
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            if (projects.isNotEmpty() || searchQuery.isNotEmpty()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    placeholder = { Text("Search by name or pitch...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    singleLine = true,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }

            if (projects.isEmpty()) {
                EmptyState(
                    title = if (showSavedOnly) "No Saved Projects" else "No Projects Found",
                    description = if (showSavedOnly) "Explore the discovery feed to find and bookmark innovative student projects."
                                  else if (role == UserRole.STUDENT) "You haven't started any projects yet. Turn your idea into a startup today!"
                                  else "There are no projects matching your criteria at the moment.",
                    icon = Icons.Default.FolderOff,
                    actionText = if (role == UserRole.STUDENT) "Create Your First Project" else if (showSavedOnly) "Browse Marketplace" else null,
                    onActionClick = if (role == UserRole.STUDENT) onNavigateToCreate else null
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(projects) { project ->
                        when (role) {
                            UserRole.INDUSTRY -> IndustryProjectCard(project = project, onClick = { onNavigateToProject(project.id) })
                            UserRole.MENTOR -> MentorProjectCard(project = project, onClick = { onNavigateToProject(project.id) })
                            UserRole.STUDENT -> StudentProjectCard(project = project, onClick = { onNavigateToProject(project.id) })
                        }
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
fun StudentProjectCard(project: Project, onClick: () -> Unit) {
    MentorProjectCard(project = project, onClick = onClick)
}
