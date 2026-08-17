package com.example.innovex.ui.project

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.innovex.data.*
import com.example.innovex.ui.components.InnovexButton
import com.example.innovex.ui.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MilestoneManagementScreen(
    projectId: String,
    onBack: () -> Unit
) {
    val projects by ProjectRepository.projects.collectAsState()
    val project = remember(projects) { projects.find { it.id == projectId } ?: projects.first() }
    val currentUser by AuthRepository.currentUser.collectAsState()
    val role = currentUser?.role ?: UserRole.STUDENT
    
    var milestones by remember { mutableStateOf(project.milestones) }
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        AddMilestoneDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { title, desc ->
                val newMilestone = Milestone(
                    id = "m${System.currentTimeMillis()}",
                    title = title,
                    description = desc,
                    isCompleted = false,
                    mentorApproved = false
                )
                milestones = milestones + newMilestone
                showAddDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Project Milestones", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (role == UserRole.MENTOR) {
                        IconButton(onClick = { showAddDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add Milestone", tint = MaterialTheme.colorScheme.secondary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = project.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (role == UserRole.MENTOR) "Set clear goals and track development progress for your mentee."
                       else "Your roadmap to MVP. Complete assigned milestones to move forward.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(milestones.size) { index ->
                    val milestone = milestones[index]
                    val isUnlocked = index == 0 || milestones[index - 1].mentorApproved
                    
                    MilestoneManageItem(
                        milestone = milestone,
                        isUnlocked = isUnlocked,
                        canEdit = role == UserRole.MENTOR,
                        onToggle = { 
                            if (role == UserRole.STUDENT && isUnlocked) {
                                milestones = milestones.map { 
                                    if (it.id == milestone.id) it.copy(isCompleted = !it.isCompleted) else it 
                                }
                            }
                        },
                        onDelete = {
                            if (role == UserRole.MENTOR) {
                                milestones = milestones.filter { it.id != milestone.id }
                            }
                        }
                    )
                }
                
                if (milestones.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = if (role == UserRole.MENTOR) "No milestones defined yet. Click + to add one."
                                       else "Your mentor hasn't assigned any milestones yet.",
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            if (role == UserRole.MENTOR) {
                InnovexButton(
                    text = "Save & Assign Milestones",
                    onClick = {
                        ProjectRepository.saveMilestones(project.id, milestones)
                        onBack()
                    },
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            } else {
                InnovexButton(
                    text = "Update Status",
                    onClick = {
                        ProjectRepository.saveMilestones(project.id, milestones)
                        onBack()
                    },
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }
        }
    }
}

@Composable
fun MilestoneManageItem(
    milestone: Milestone,
    isUnlocked: Boolean,
    canEdit: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val alpha = if (isUnlocked || canEdit) 1f else 0.5f
    
    Surface(
        modifier = Modifier.fillMaxWidth().graphicsLayer(alpha = alpha),
        shape = RoundedCornerShape(20.dp),
        color = if (milestone.isCompleted) MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp, 
            if (milestone.isCompleted) MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.Top
        ) {
            IconButton(
                onClick = onToggle,
                enabled = isUnlocked || canEdit,
                modifier = Modifier.size(28.dp).padding(top = 2.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = CircleShape,
                    color = if (milestone.isCompleted) MaterialTheme.colorScheme.secondary else Color.Transparent,
                    border = if (milestone.isCompleted) null else androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
                ) {
                    if (milestone.isCompleted) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = milestone.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isUnlocked || canEdit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                )
                Text(
                    text = milestone.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
                
                if (milestone.mentorApproved) {
                    Surface(
                        modifier = Modifier.padding(top = 8.dp),
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "VALIDATED BY MENTOR",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
            
            if (canEdit && !milestone.mentorApproved) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.outline)
                }
            }
        }
    }
}

@Composable
fun AddMilestoneDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Milestone", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Milestone Title") },
                    placeholder = { Text("Enter milestone title") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description") },
                    placeholder = { Text("What exactly needs to be achieved?") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onAdd(title, desc) },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(8.dp)
            ) { Text("Add Milestone") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
