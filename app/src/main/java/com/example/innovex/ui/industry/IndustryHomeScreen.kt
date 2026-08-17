package com.example.innovex.ui.industry

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.innovex.data.MockData
import com.example.innovex.data.Project
import com.example.innovex.data.ProjectRepository
import com.example.innovex.data.ProjectStage
import com.example.innovex.ui.components.ProgressBar
import com.example.innovex.ui.components.StatusBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndustryHomeScreen(
    onNavigateToProject: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showFilterDialog by remember { mutableStateOf(false) }
    
    // Filter State
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedStage by remember { mutableStateOf<ProjectStage?>(null) }
    
    val allProjects by ProjectRepository.projects.collectAsState()
    
    val filteredProjects = remember(allProjects, searchQuery, selectedCategory, selectedStage) {
        allProjects.filter { project ->
            // Visibility Rules:
            // 1. Student gave permission (isPublished)
            // 2. Mentor published it (isPublishedByMentor)
            // 3. All milestones are finished (implicit in isPublishedByMentor logic)
            val isVisible = project.isPublished && project.isPublishedByMentor
            
            val matchesSearch = isVisible && (project.title.contains(searchQuery, ignoreCase = true) || 
                                project.pitch.contains(searchQuery, ignoreCase = true) ||
                                project.technologies.any { it.contains(searchQuery, ignoreCase = true) })
            
            val matchesCategory = selectedCategory == null || project.category == selectedCategory
            val matchesStage = selectedStage == null || project.stage == selectedStage
            
            matchesSearch && matchesCategory && matchesStage
        }
    }

    if (showFilterDialog) {
        FilterDialog(
            currentCategory = selectedCategory,
            currentStage = selectedStage,
            onDismiss = { showFilterDialog = false },
            onApply = { cat, stage ->
                selectedCategory = cat
                selectedStage = stage
                showFilterDialog = false
            },
            onClear = {
                selectedCategory = null
                selectedStage = null
                showFilterDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Discover Innovation",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                actions = {
                    Box {
                        Surface(
                            modifier = Modifier.padding(end = 12.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedCategory != null || selectedStage != null) 
                                     MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f) 
                                     else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            IconButton(onClick = { showFilterDialog = true }) {
                                Icon(
                                    Icons.Default.FilterList, 
                                    contentDescription = "Filter",
                                    tint = if (selectedCategory != null || selectedStage != null) 
                                           MaterialTheme.colorScheme.secondary 
                                           else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        if (selectedCategory != null || selectedStage != null) {
                            Surface(
                                modifier = Modifier.size(10.dp).align(Alignment.TopEnd).padding(end = 10.dp, top = 2.dp),
                                shape = androidx.compose.foundation.shape.CircleShape,
                                color = MaterialTheme.colorScheme.secondary
                            ) {}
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
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                placeholder = { Text("Search AI, Healthcare, ClimateTech...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                item {
                    Text(
                        text = if (filteredProjects.isEmpty()) "NO MATCHES FOUND" else "FEATURED OPPORTUNITIES (${filteredProjects.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }

                items(filteredProjects) { project ->
                    IndustryProjectCard(project = project, onClick = { onNavigateToProject(project.id) })
                }
                
                if (filteredProjects.isEmpty()) {
                    item {
                        com.example.innovex.ui.components.EmptyState(
                            title = "No innovations match your criteria",
                            description = "Try adjusting your filters or search query to explore other promising student projects.",
                            icon = Icons.Default.Search,
                            actionText = "Clear All Filters",
                            onActionClick = {
                                selectedCategory = null
                                selectedStage = null
                                searchQuery = ""
                            }
                        )
                    }
                }
                
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
fun IndustryProjectCard(project: Project, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = project.pitch,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                        maxLines = 1
                    )
                }
                if (project.isMentorVerified) {
                    Icon(Icons.Default.Verified, contentDescription = "Verified", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(24.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SuggestionChip(
                    onClick = {},
                    label = { Text(project.category) },
                    shape = RoundedCornerShape(8.dp)
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "${project.teamMembers.size} Founders", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            ProgressBar(progress = project.mvpProgress, label = "MVP Readiness")
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Seeking: ${project.fundingRequired ?: "Strategic Partnership"}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = project.stage.displayName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = project.stage.color,
                        fontWeight = FontWeight.Black
                    )
                }
                
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text("Analyze Project", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDialog(
    currentCategory: String?,
    currentStage: ProjectStage?,
    onDismiss: () -> Unit,
    onApply: (String?, ProjectStage?) -> Unit,
    onClear: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(currentCategory) }
    var selectedStage by remember { mutableStateOf(currentStage) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Filter Innovation", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                FilterSection(
                    title = "Industry Segment", 
                    options = listOf("Healthcare", "ClimateTech", "FinTech", "Agriculture", "Cybersecurity", "Education"),
                    selectedOption = selectedCategory,
                    onOptionSelected = { selectedCategory = if (selectedCategory == it) null else it }
                )
                FilterSection(
                    title = "Project Lifecycle", 
                    options = ProjectStage.entries.map { it.displayName },
                    selectedOption = selectedStage?.displayName,
                    onOptionSelected = { name -> 
                        selectedStage = if (selectedStage?.displayName == name) null 
                                       else ProjectStage.entries.find { it.displayName == name } 
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onApply(selectedCategory, selectedStage) }, 
                shape = RoundedCornerShape(10.dp)
            ) { Text("Apply Filters") }
        },
        dismissButton = {
            TextButton(onClick = onClear) { Text("Clear All") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterSection(
    title: String, 
    options: List<String>,
    selectedOption: String?,
    onOptionSelected: (String) -> Unit
) {
    Column {
        Text(
            text = title.uppercase(), 
            style = MaterialTheme.typography.labelLarge, 
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = selectedOption == option,
                    onClick = { onOptionSelected(option) },
                    label = { Text(option) },
                    shape = RoundedCornerShape(8.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                        selectedLabelColor = MaterialTheme.colorScheme.secondary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.secondary
                    )
                )
            }
        }
    }
}
