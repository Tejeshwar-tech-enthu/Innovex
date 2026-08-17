package com.example.innovex.ui.mentor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.innovex.data.MockData
import com.example.innovex.data.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentsListScreen(
    onNavigateToProject: (String) -> Unit,
    onNavigateToChat: (String) -> Unit
) {
    val projects by com.example.innovex.data.ProjectRepository.projects.collectAsState()
    val currentUser by com.example.innovex.data.AuthRepository.currentUser.collectAsState()
    
    var allStudents by remember { mutableStateOf<List<User>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    
    LaunchedEffect(Unit) {
        com.example.innovex.data.AuthRepository.fetchStudents { allStudents = it }
    }

    // Filter students based on search query, remove duplicates, and exclude self
    val filteredStudents = allStudents.filter {
        it.id != currentUser?.id && it.name.contains(searchQuery, ignoreCase = true)
    }.distinctBy { it.id }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search Students", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                placeholder = { Text("Enter student name...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredStudents) { student ->
                    val studentProject = projects.find { it.studentId == student.id }
                    val isMyStudent = studentProject?.mentorId == currentUser?.id && studentProject?.isMentorshipAccepted == true
                    
                    StudentProjectCard(
                        studentName = student.name,
                        studentEmail = student.email,
                        projectName = studentProject?.title ?: "No project posted yet",
                        isMyStudent = isMyStudent,
                        onClick = {
                            studentProject?.let { onNavigateToProject(it.id) }
                        },
                        onMessageClick = { 
                            if (isMyStudent) {
                                val chatId = com.example.innovex.data.ChatRepository.getOrCreateChat(student.id, student.name)
                                onNavigateToChat(chatId) 
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun StudentProjectCard(
    studentName: String, 
    studentEmail: String,
    projectName: String, 
    isMyStudent: Boolean,
    onClick: () -> Unit,
    onMessageClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = if (isMyStudent) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = studentName.take(1),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = studentName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (studentEmail.isNotEmpty()) {
                    Text(text = studentEmail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                }
                Text(
                    text = if (projectName.isNotEmpty()) "Project: $projectName" else "No active project",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isMyStudent) {
                    Text(
                        text = "YOUR MENTEE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            if (isMyStudent) {
                IconButton(onClick = onMessageClick) {
                    Icon(Icons.AutoMirrored.Filled.Message, contentDescription = "Message", tint = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}
