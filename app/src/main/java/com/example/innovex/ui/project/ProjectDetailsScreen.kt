@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.example.innovex.ui.project

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.innovex.data.*
import com.example.innovex.ui.components.*

@Composable
fun ProjectDetailsScreen(
    projectId: String,
    role: UserRole,
    onBack: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToMilestones: () -> Unit,
    onNavigateToChat: (String) -> Unit,
    onEditProject: (String) -> Unit
) {
    val projects by ProjectRepository.projects.collectAsState()
    val project = projects.find { it.id == projectId } ?: projects.firstOrNull() ?: return
    val currentUser by AuthRepository.currentUser.collectAsState()
    
    val isAssignedMentor = role == UserRole.MENTOR && project.mentorId == currentUser?.id && project.isMentorshipAccepted
    
    var selectedTab by remember { mutableIntStateOf(0) }
    var showInterestDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var showMeetingDialog by remember { mutableStateOf(false) }
    
    val tabs = listOf("Overview", "Product", "Team", "Validation", "Industry")

    LaunchedEffect(projectId) {
        ProjectRepository.incrementViews(projectId, role)
    }

    if (showInterestDialog) {
        InterestDialog(
            onDismiss = { showInterestDialog = false },
            onConfirm = { type, message ->
                val currentUser = AuthRepository.currentUser.value
                ProjectRepository.addIndustryInterest(
                    projectId = project.id,
                    interest = IndustryInterest(
                        id = "i${System.currentTimeMillis()}",
                        industryExpertId = currentUser?.id ?: "expert_1",
                        industryExpertName = currentUser?.name ?: "Industry Expert",
                        companyName = currentUser?.company ?: "Independent",
                        type = type,
                        message = message,
                        timestamp = System.currentTimeMillis()
                    )
                )
                showInterestDialog = false
            }
        )
    }
    
    if (showReviewDialog) {
        ReviewDialog(
            onDismiss = { showReviewDialog = false },
            onConfirm = { feedback, isApproved ->
                val currentUser = AuthRepository.currentUser.value
                ProjectRepository.validateProject(
                    projectId = project.id,
                    mentorId = currentUser?.id ?: "mentor_1",
                    mentorName = currentUser?.name ?: "Faculty Mentor",
                    feedbackText = feedback,
                    isApproved = isApproved
                )
                showReviewDialog = false
            }
        )
    }

    if (showMeetingDialog) {
        ScheduleMeetingDialog(
            onDismiss = { showMeetingDialog = false },
            onConfirm = { agenda ->
                val currentUser = AuthRepository.currentUser.value
                ProjectRepository.requestMeeting(
                    projectId = project.id,
                    requesterId = currentUser?.id ?: "requester_1",
                    requesterName = currentUser?.name ?: "User",
                    role = role,
                    agenda = agenda
                )
                showMeetingDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Project Showcase", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Share */ }) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                    if (role == UserRole.STUDENT) {
                        IconButton(onClick = { onEditProject(project.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                    }
                    if (project.isPublished && (role == UserRole.STUDENT || role == UserRole.MENTOR)) {
                        IconButton(onClick = onNavigateToAnalytics) {
                            Icon(Icons.Default.BarChart, contentDescription = "Analytics")
                        }
                    }
                    if (role == UserRole.INDUSTRY) {
                        val isSaved = project.saves > 0
                        IconButton(onClick = { ProjectRepository.toggleBookmark(project.id) }) {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = if (isSaved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            if (role == UserRole.INDUSTRY || role == UserRole.MENTOR || role == UserRole.STUDENT) {
                Surface(tonalElevation = 8.dp, shadowElevation = 16.dp) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                            .navigationBarsPadding(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (role) {
                            UserRole.INDUSTRY -> {
                                IconButton(
                                    onClick = { 
                                        val chatId = ChatRepository.getOrCreateChat(project.studentId, "Project Founder")
                                        onNavigateToChat(chatId)
                                    },
                                    modifier = Modifier.size(56.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                ) {
                                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = "Contact Team")
                                }
                                OutlinedButton(
                                    onClick = { showMeetingDialog = true },
                                    modifier = Modifier.weight(1f).height(56.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Meet Team", fontWeight = FontWeight.Bold)
                                }
                                InnovexButton(
                                    text = "Express Interest",
                                    onClick = { showInterestDialog = true },
                                    modifier = Modifier.weight(1.2f)
                                )
                            }
                            UserRole.MENTOR -> {
                                if (isAssignedMentor) {
                                    if (project.stage == ProjectStage.MVP_READY && !project.isPublishedByMentor) {
                                        InnovexButton(
                                            text = "Publish to Industry Ecosystem",
                                            onClick = { ProjectRepository.publishToIndustry(project.id) },
                                            containerColor = MaterialTheme.colorScheme.secondary
                                        )
                                    } else {
                                        InnovexButton(
                                            text = "Review & Validate Project",
                                            onClick = { showReviewDialog = true }
                                        )
                                    }
                                } else {
                                    // Non-assigned mentor view
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            "Viewing Project details. You can only interact with students you are actively mentoring.",
                                            modifier = Modifier.padding(16.dp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            UserRole.STUDENT -> {
                                if (project.stage == ProjectStage.MVP_READY && !project.isPublished) {
                                    InnovexButton(
                                        text = "Publish for Industry",
                                        onClick = { ProjectRepository.updateProjectStage(project.id, ProjectStage.INDUSTRY_DISCOVERY) },
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.weight(1.5f)
                                    )
                                } else {
                                    OutlinedButton(
                                        onClick = onNavigateToMilestones,
                                        modifier = Modifier.fillMaxWidth().height(56.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Milestones", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary,
                edgePadding = 20.dp,
                divider = {}
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = PaddingValues(top = 20.dp, bottom = 40.dp)
            ) {
                item {
                    ProjectHeader(project)
                }
                
                item {
                    LifecycleIndicator(currentStage = project.stage)
                }

                when (selectedTab) {
                    0 -> overviewSection(project)
                    1 -> productSection(project, isAssignedMentor)
                    2 -> teamSection(project)
                    3 -> validationSection(project)
                    4 -> industrySection(project, role, onNavigateToChat)
                }

                item {
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
    }
}

@Composable
fun ProjectHeader(project: Project) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusBadge(stage = project.stage)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (project.isMentorVerified) {
                    TrustBadge(text = "Mentor Verified")
                }
                if (project.mvpProgress >= 1.0f) {
                    TrustBadge(text = "MVP Ready", icon = Icons.Default.RocketLaunch)
                }
                if (project.industryInterests > 0) {
                    TrustBadge(text = "Industry Traction", icon = Icons.AutoMirrored.Filled.TrendingUp)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = project.title,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            lineHeight = 40.sp
        )
        Text(
            text = project.pitch,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            project.technologies.forEach { tech ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = tech,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.overviewSection(project: Project) {
    item {
        InfoCard(title = "Problem Statement", content = project.problem, icon = Icons.Default.ErrorOutline)
    }
    item {
        InfoCard(title = "Target Users", content = project.targetUsers, icon = Icons.Default.Groups)
    }
    if (project.existingAlternatives.isNotBlank()) {
        item {
            InfoCard(title = "Existing Alternatives", content = project.existingAlternatives, icon = Icons.Default.History)
        }
    }
    item {
        InfoCard(title = "Innovation / USP", content = project.innovation, icon = Icons.Default.AutoAwesome)
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.productSection(project: Project, isAssignedMentor: Boolean) {
    item {
        InfoCard(title = "Proposed Solution", content = project.solution, icon = Icons.Default.Psychology)
    }
    item {
        ProgressBar(progress = project.mvpProgress, label = "MVP Development Status")
    }
    if (project.mvpDescription.isNotBlank()) {
        item {
            InfoCard(title = "MVP Goals", content = project.mvpDescription, icon = Icons.Default.Flag)
        }
    }
    if (project.demoLink != null) {
        item {
            Card(
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.PlayCircleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Interactive Product Demo", fontWeight = FontWeight.Bold)
                        Text("Watch the current MVP in action", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
    
    item {
        SectionHeader(title = "Visual Showcase")
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            items(5) { index ->
                Card(
                    modifier = Modifier.size(160.dp, 240.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(Icons.Default.Image, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(48.dp))
                    }
                }
            }
        }
    }

    item {
        Text(text = "Project Milestones", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
    items(project.milestones.size) { index ->
        val milestone = project.milestones[index]
        val isUnlocked = index == 0 || project.milestones[index - 1].mentorApproved
        
        MilestoneItem(
            milestone = milestone,
            isUnlocked = isUnlocked,
            showApprove = isAssignedMentor && milestone.isCompleted && !milestone.mentorApproved,
            onApprove = { ProjectRepository.approveMilestone(project.id, milestone.id) },
            onUploadWork = { link -> ProjectRepository.submitMilestoneWork(project.id, milestone.id, link) }
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.teamSection(project: Project) {
    items(project.teamMembers) { member ->
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = member.name.take(1),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = member.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(text = member.role, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    member.skills.take(2).forEach { skill ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(text = skill, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.validationSection(project: Project) {
    item {
        InfoCard(
            title = "Academic Validation",
            content = if (project.isMentorVerified) "Verified and endorsed by college faculty. Technical architecture and market viability validated."
            else "Currently undergoing faculty review and validation.",
            icon = Icons.Default.VerifiedUser
        )
    }
    
    if (project.reviewHistory.isNotEmpty()) {
        item {
            Text(text = "Validation History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        items(project.reviewHistory) { feedback ->
            ReviewHistoryItem(feedback)
        }
    }

    item {
        Text(text = "Documentation", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
    items(project.documents) { doc ->
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = doc, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                IconButton(onClick = {}) {
                    Icon(Icons.Default.FileDownload, contentDescription = "Download", modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun ReviewHistoryItem(feedback: ReviewFeedback) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (feedback.status == ReviewStatus.VALIDATED) Icons.Default.CheckCircle else Icons.Default.Error,
                    contentDescription = null,
                    tint = if (feedback.status == ReviewStatus.VALIDATED) Color(0xFF10B981) else Color(0xFFEF4444),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = feedback.status.name,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Black,
                    color = if (feedback.status == ReviewStatus.VALIDATED) Color(0xFF10B981) else Color(0xFFEF4444)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = feedback.feedback, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "By ${feedback.mentorName}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.industrySection(project: Project, role: UserRole, onNavigateToChat: (String) -> Unit) {
    item {
        InfoCard(
            title = "Funding Requirement",
            content = project.fundingRequired ?: "Bootstrap / Not currently seeking funding",
            icon = Icons.Default.Payments
        )
    }
    item {
        InfoCard(
            title = "Intended Use of Funds",
            content = project.useOfFunding ?: "Product development and initial market pilot.",
            icon = Icons.Default.AccountBalanceWallet
        )
    }
    item {
        InfoCard(
            title = "Opportunities",
            content = project.collaborationRequirements ?: "Seeking strategic partners for technical mentorship and pilot implementation.",
            icon = Icons.Default.Handshake
        )
    }

    if (role == UserRole.STUDENT && project.receivedInterests.isNotEmpty()) {
        item {
            Text(text = "Received Industry Interests", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        items(project.receivedInterests) { interest ->
            InterestItem(interest, onReply = { 
                val chatId = ChatRepository.getOrCreateChat(interest.industryExpertId, interest.industryExpertName)
                onNavigateToChat(chatId) 
            })
        }
    }
}

@Composable
fun InterestItem(interest: IndustryInterest, onReply: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = when(interest.type) {
                        InterestType.FUNDING -> Icons.AutoMirrored.Filled.TrendingUp
                        InterestType.COLLABORATION -> Icons.Default.Handshake
                        InterestType.MENTORSHIP -> Icons.Default.School
                        InterestType.PILOT -> Icons.Default.Science
                        InterestType.CONTACT -> Icons.Default.Email
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = interest.type.name,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = interest.industryExpertName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(text = interest.companyName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (interest.message != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = interest.message, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onReply,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Reply to Interest")
            }
        }
    }
}

@Composable
fun InfoCard(title: String, content: String, icon: ImageVector) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = content,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 26.sp
        )
    }
}

@Composable
fun MilestoneItem(
    milestone: Milestone, 
    isUnlocked: Boolean,
    showApprove: Boolean = false, 
    onApprove: () -> Unit = {},
    onUploadWork: (String) -> Unit = {}
) {
    var showUploadDialog by remember { mutableStateOf(false) }
    
    if (showUploadDialog) {
        UploadWorkDialog(onDismiss = { showUploadDialog = false }, onConfirm = onUploadWork)
    }

    val alpha = if (isUnlocked) 1f else 0.5f
    
    Row(
        modifier = Modifier.fillMaxWidth().graphicsLayer(alpha = alpha),
        verticalAlignment = Alignment.Top
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = if (milestone.mentorApproved) Icons.Default.CheckCircle 
                            else if (milestone.isCompleted) Icons.Default.CloudDone
                            else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (milestone.mentorApproved) MaterialTheme.colorScheme.secondary 
                       else if (milestone.isCompleted) MaterialTheme.colorScheme.primary
                       else MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.size(24.dp)
            )
            if (isUnlocked && !milestone.mentorApproved) {
                Box(modifier = Modifier.width(2.dp).height(40.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)))
            }
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = milestone.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
            )
            Text(
                text = milestone.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            if (milestone.githubLink != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Github: ${milestone.githubLink}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (milestone.mentorApproved) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Faculty Approved",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        
        if (isUnlocked && !milestone.isCompleted) {
            Button(
                onClick = { showUploadDialog = true },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("Upload", style = MaterialTheme.typography.labelSmall)
            }
        }
        
        if (showApprove) {
            TextButton(onClick = onApprove) {
                Text("Approve", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

@Composable
fun UploadWorkDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var link by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Submit Milestone Work") },
        text = {
            OutlinedTextField(
                value = link,
                onValueChange = { link = it },
                label = { Text("Github Repository Link") },
                placeholder = { Text("https://github.com/...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(link); onDismiss() }, enabled = link.startsWith("http")) { Text("Submit") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun InterestDialog(onDismiss: () -> Unit, onConfirm: (InterestType, String) -> Unit) {
    var selectedType by remember { mutableStateOf(InterestType.FUNDING) }
    var message by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Express Interest", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Select your level of interest for this innovation:", style = MaterialTheme.typography.bodyMedium)
                
                InterestType.entries.forEach { type ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { selectedType = type },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selectedType == type, onClick = { selectedType = type })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(type.name.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() })
                    }
                }
                
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    placeholder = { Text("Add a message for the founders...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(selectedType, message) }, shape = RoundedCornerShape(10.dp)) { Text("Submit Interest") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ReviewDialog(onDismiss: () -> Unit, onConfirm: (String, Boolean) -> Unit) {
    var feedbackText by remember { mutableStateOf("") }
    var endorseForDiscovery by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Faculty Review", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Technical assessment and validation feedback:")
                OutlinedTextField(
                    value = feedbackText,
                    onValueChange = { feedbackText = it },
                    placeholder = { Text("Technical depth, implementation quality...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { endorseForDiscovery = !endorseForDiscovery }) {
                    Checkbox(checked = endorseForDiscovery, onCheckedChange = { endorseForDiscovery = it })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Endorse for Industry Discovery")
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(feedbackText, endorseForDiscovery) }, shape = RoundedCornerShape(10.dp), enabled = feedbackText.isNotBlank()) { 
                Text(if (endorseForDiscovery) "Approve & Endorse" else "Request Changes") 
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ScheduleMeetingDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var agenda by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Request Meeting", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Select a preferred time slot for a discussion with the student team.")
                
                OutlinedTextField(
                    value = "Tomorrow, 2:00 PM",
                    onValueChange = {},
                    label = { Text("Date & Time") },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = { Icon(Icons.Default.Event, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp)
                )
                
                OutlinedTextField(
                    value = agenda,
                    onValueChange = { agenda = it },
                    label = { Text("Meeting Agenda") },
                    placeholder = { Text("Enter meeting agenda") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(agenda) }, shape = RoundedCornerShape(10.dp)) { Text("Send Request") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
