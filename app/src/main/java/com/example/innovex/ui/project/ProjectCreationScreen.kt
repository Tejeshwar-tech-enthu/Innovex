package com.example.innovex.ui.project

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.innovex.data.*
import com.example.innovex.ui.components.InnovexButton
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectCreationScreen(
    projectId: String? = null,
    onProjectCreated: () -> Unit,
    onBack: () -> Unit
) {
    var currentStep by remember { mutableIntStateOf(1) }
    val totalSteps = 7
    
    val currentUser by AuthRepository.currentUser.collectAsState()
    
    if (currentUser == null) {
        com.example.innovex.ui.components.LoadingState()
        return
    }
    
    val user = currentUser!!

    val projectToEdit = remember(projectId) {
        projectId?.let { id -> ProjectRepository.projects.value.find { it.id == id } }
    }

    // Form State
    var title by remember { mutableStateOf(projectToEdit?.title ?: "") }
    var pitch by remember { mutableStateOf(projectToEdit?.pitch ?: "") }
    var category by remember { mutableStateOf(projectToEdit?.category ?: "") }
    var domain by remember { mutableStateOf(projectToEdit?.domain ?: "") }
    var problem by remember { mutableStateOf(projectToEdit?.problem ?: "") }
    var targetUsers by remember { mutableStateOf(projectToEdit?.targetUsers ?: "") }
    var existingAlternatives by remember { mutableStateOf(projectToEdit?.existingAlternatives ?: "") }
    var solution by remember { mutableStateOf(projectToEdit?.solution ?: "") }
    var innovation by remember { mutableStateOf(projectToEdit?.innovation ?: "") }
    var mvpDesc by remember { mutableStateOf(projectToEdit?.mvpDescription ?: "") }
    var mvpGoalsStr by remember { mutableStateOf(projectToEdit?.mvpGoals?.joinToString("\n") ?: "") }
    var progressStr by remember { mutableStateOf(projectToEdit?.mvpProgress?.let { (it * 100).toInt().toString() } ?: "0") }
    var funding by remember { mutableStateOf(projectToEdit?.fundingRequired ?: "") }
    var selectedMentorId by remember { mutableStateOf(projectToEdit?.mentorId) }
    var isPublished by remember { mutableStateOf(projectToEdit?.isPublished ?: true) }
    
    // Complex state
    var technologies by remember { mutableStateOf(projectToEdit?.technologies?.joinToString(", ") ?: "") }
    var teamMembers by remember { 
        mutableStateOf(projectToEdit?.teamMembers ?: listOf(TeamMember(user.name, "Product Lead", listOf("Management")))) 
    }
    var demoLink by remember { mutableStateOf(projectToEdit?.demoLink ?: "") }

    fun handleLaunch() {
        if (projectId != null) {
            val updated = projectToEdit?.copy(
                title = title,
                pitch = pitch,
                category = category,
                domain = domain,
                problem = problem,
                targetUsers = targetUsers,
                existingAlternatives = existingAlternatives,
                solution = solution,
                innovation = innovation,
                mvpDescription = mvpDesc,
                mvpGoals = mvpGoalsStr.split("\n").filter { it.isNotBlank() },
                mvpProgress = (progressStr.toFloatOrNull() ?: 0f) / 100f,
                fundingRequired = funding,
                mentorId = selectedMentorId,
                isPublished = isPublished,
                technologies = technologies.split(",").map { it.trim() }.filter { it.isNotBlank() },
                teamMembers = teamMembers,
                demoLink = demoLink.ifBlank { null }
            )
            updated?.let { ProjectRepository.updateProject(it) }
            onProjectCreated()
        } else {
            val newProject = Project(
                id = UUID.randomUUID().toString(),
                title = title,
                pitch = pitch,
                category = category,
                domain = domain,
                description = solution, 
                problem = problem,
                targetUsers = targetUsers,
                existingAlternatives = existingAlternatives,
                solution = solution,
                innovation = innovation,
                technologies = technologies.split(",").map { it.trim() }.filter { it.isNotBlank() },
                stage = ProjectStage.IDEA,
                mvpProgress = (progressStr.toFloatOrNull() ?: 0f) / 100f,
                mvpDescription = mvpDesc,
                mvpGoals = mvpGoalsStr.split("\n").filter { it.isNotBlank() },
                studentId = user.id,
                mentorId = selectedMentorId,
                isPublished = isPublished, 
                fundingRequired = funding,
                teamMembers = teamMembers,
                demoLink = demoLink.ifBlank { null }
            )
            ProjectRepository.addProject(newProject)
            onProjectCreated()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (projectId == null) "New Innovation" else "Edit Innovation", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (currentStep > 1) currentStep-- else onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STEP $currentStep OF $totalSteps",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.secondary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = getStepTitle(currentStep),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            LinearProgressIndicator(
                progress = { currentStep.toFloat() / totalSteps },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .height(6.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Box(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    when (currentStep) {
                        1 -> StepIdea(title, pitch, category, domain, { title = it }, { pitch = it }, { category = it }, { domain = it })
                        2 -> StepProblem(problem, targetUsers, existingAlternatives, { problem = it }, { targetUsers = it }, { existingAlternatives = it })
                        3 -> StepSolution(solution, innovation, technologies, { solution = it }, { innovation = it }, { technologies = it })
                        4 -> StepMVP(mvpGoalsStr, progressStr, mvpDesc, demoLink, { mvpGoalsStr = it }, { progressStr = it }, { mvpDesc = it }, { demoLink = it })
                        5 -> StepTeam(teamMembers) { teamMembers = it }
                        6 -> StepMentor(selectedMentorId) { selectedMentorId = it }
                        7 -> StepIndustry(funding, isPublished, { funding = it }, { isPublished = it })
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp, top = 16.dp),
                color = MaterialTheme.colorScheme.background
            ) {
                Column {
                    InnovexButton(
                        text = if (currentStep < totalSteps) "Continue" else "Launch Project",
                        onClick = {
                            if (currentStep < totalSteps) currentStep++ else handleLaunch()
                        }
                    )
                    
                    if (currentStep == totalSteps) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            TextButton(onClick = { handleLaunch() }) {
                                Text("Preview Innovation", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            TextButton(onClick = { handleLaunch() }) {
                                Text("Save Draft", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StepIdea(
    title: String, pitch: String, cat: String, dom: String,
    onTitle: (String) -> Unit, onPitch: (String) -> Unit, onCat: (String) -> Unit, onDom: (String) -> Unit
) {
    Column {
        CreationTextField(label = "Project Name", placeholder = "Enter project name", initialValue = title, onValueChange = onTitle)
        CreationTextField(label = "One-line Pitch", placeholder = "Clear value proposition in one sentence", initialValue = pitch, onValueChange = onPitch)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                CreationTextField(label = "Category", placeholder = "Healthcare", initialValue = cat, onValueChange = onCat)
            }
            Box(modifier = Modifier.weight(1f)) {
                CreationTextField(label = "Domain", placeholder = "Deep Learning", initialValue = dom, onValueChange = onDom)
            }
        }
    }
}

@Composable
fun StepProblem(
    problem: String, users: String, alt: String,
    onProb: (String) -> Unit, onUsers: (String) -> Unit, onAlt: (String) -> Unit
) {
    Column {
        CreationTextField(label = "Problem Statement", placeholder = "What is the critical pain point?", minLines = 4, initialValue = problem, onValueChange = onProb)
        CreationTextField(label = "Target Users", placeholder = "Who experiences this problem?", initialValue = users, onValueChange = onUsers)
        CreationTextField(label = "Existing Alternatives", placeholder = "How is this solved today?", initialValue = alt, onValueChange = onAlt)
    }
}

@Composable
fun StepSolution(
    solution: String, innovation: String, tech: String,
    onSol: (String) -> Unit, onInn: (String) -> Unit, onTech: (String) -> Unit
) {
    Column {
        CreationTextField(label = "Proposed Solution", placeholder = "How does your technology solve it?", minLines = 4, initialValue = solution, onValueChange = onSol)
        CreationTextField(label = "Innovation / USP", placeholder = "What is your unfair advantage?", initialValue = innovation, onValueChange = onInn)
        CreationTextField(label = "Technologies", placeholder = "Enter technologies (e.g. Kotlin, Python)", initialValue = tech, onValueChange = onTech)
    }
}

@Composable
fun StepMVP(
    goals: String, progress: String, desc: String, demo: String,
    onGoals: (String) -> Unit, onProgress: (String) -> Unit, onDesc: (String) -> Unit, onDemo: (String) -> Unit
) {
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        // In a real app, you'd upload this to Firebase Storage
    }

    Column {
        CreationTextField(label = "MVP Goals", placeholder = "What are you validating first? (Enter one per line)", initialValue = goals, onValueChange = onGoals, minLines = 2)
        CreationTextField(label = "Current Progress (%)", placeholder = "Enter percentage (0-100)", initialValue = progress, onValueChange = onProgress)
        CreationTextField(label = "MVP Description", placeholder = "Describe your Minimum Viable Product", initialValue = desc, onValueChange = onDesc, minLines = 3)
        CreationTextField(label = "Demo/Video Link", placeholder = "https://demo.example.com", initialValue = demo, onValueChange = onDemo)
        
        Text("Assets & Screenshots", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 8.dp))
        Surface(
            onClick = { filePicker.launch("image/*") },
            modifier = Modifier.fillMaxWidth().height(120.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.CloudUpload, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Text("Upload Pitch Deck or Screenshots", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
fun StepTeam(members: List<TeamMember>, onUpdate: (List<TeamMember>) -> Unit) {
    var showAddDialog by remember { mutableStateOf(false) }
    
    if (showAddDialog) {
        AddTeamMemberDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, role ->
                onUpdate(members + TeamMember(name, role, emptyList()))
                showAddDialog = false
            }
        )
    }

    Column {
        Text("Founding Team", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 12.dp))
        members.forEachIndexed { index, member ->
            OutlinedCard(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(member.name.take(1), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(member.name, fontWeight = FontWeight.Bold)
                        Text(member.role, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (index > 0) {
                        IconButton(onClick = { onUpdate(members.filterIndexed { i, _ -> i != index }) }) {
                            Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
        
        OutlinedButton(
            onClick = { showAddDialog = true },
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add Team Member", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AddTeamMemberDialog(onDismiss: () -> Unit, onAdd: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Team Member", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role") }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onAdd(name, role) }, enabled = name.isNotBlank()) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun StepMentor(selectedId: String?, onSelect: (String) -> Unit) {
    var mentors by remember { mutableStateOf<List<User>>(emptyList()) }
    
    LaunchedEffect(Unit) {
        AuthRepository.fetchMentors { mentors = it }
    }

    Column {
        Text("Expert Guidance", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 12.dp))
        mentors.forEach { mentor ->
            Surface(
                onClick = { onSelect(mentor.id) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                color = if (selectedId == mentor.id) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (selectedId == mentor.id) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(modifier = Modifier.size(44.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.padding(8.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mentor.name, fontWeight = FontWeight.Bold)
                        Text(mentor.department ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (selectedId == mentor.id) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
    }
}

@Composable
fun StepIndustry(funding: String, isPublished: Boolean, onFunding: (String) -> Unit, onPublished: (Boolean) -> Unit) {
    Column {
        CreationTextField(label = "Target Industries", placeholder = "Enter target industries")
        CreationTextField(label = "Funding Requirement", placeholder = "₹ Amount (Optional)", initialValue = funding, onValueChange = onFunding)
        CreationTextField(label = "Collaboration Needs", placeholder = "Enter collaboration needs")
        
        Spacer(modifier = Modifier.height(16.dp))
        Surface(
            onClick = { onPublished(!isPublished) },
            color = if (isPublished) MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, if (isPublished) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isPublished, onCheckedChange = { onPublished(it) })
                Text(
                    "Enable Industry Discovery for this innovation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isPublished) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CreationTextField(
    label: String, 
    placeholder: String, 
    minLines: Int = 1,
    initialValue: String = "",
    onValueChange: (String) -> Unit = {}
) {
    Column(modifier = Modifier.padding(bottom = 20.dp)) {
        Text(
            text = label.uppercase(), 
            style = MaterialTheme.typography.labelSmall, 
            fontWeight = FontWeight.Black, 
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = initialValue,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            minLines = minLines,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
        )
    }
}

fun getStepTitle(step: Int) = when (step) {
    1 -> "CORE IDEA"
    2 -> "PROBLEM SPACE"
    3 -> "SOLUTION"
    4 -> "MVP & ASSETS"
    5 -> "TEAM"
    6 -> "MENTORSHIP"
    7 -> "INDUSTRY"
    else -> ""
}
