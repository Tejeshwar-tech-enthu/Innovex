package com.example.innovex.ui.mentor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.innovex.data.*
import com.example.innovex.ui.components.ProgressBar
import com.example.innovex.ui.components.SectionHeader
import com.example.innovex.ui.components.StatusBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MentorHomeScreen(
    onNavigateToProject: (String) -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToRequests: () -> Unit
) {
    val currentUser by AuthRepository.currentUser.collectAsState()
    
    if (currentUser == null) {
        com.example.innovex.ui.components.LoadingState()
        return
    }
    
    val mentor = currentUser!!
    
    val allProjects by ProjectRepository.projects.collectAsState()
    val assignedProjects = remember(allProjects, mentor.id) { 
        allProjects.filter { it.mentorId == mentor.id && it.isMentorshipAccepted } 
    }
    val projectsNeedingReview = remember(allProjects, mentor.id) {
        ProjectRepository.getProjectsNeedingReview(mentor.id)
    }
    
    val notifications by ProjectRepository.notifications.collectAsState()
    // Filter notifications for mentor (simplified mock logic)
    val mentorNotifications = notifications.filter { it.type == NotificationType.MENTOR_UPDATE }
    
    val requests = remember(allProjects, mentor.id) {
        allProjects.filter { it.mentorId == mentor.id && !it.isMentorshipAccepted }
    }
    
    val meetings by MeetingRepository.meetings.collectAsState()
    val mentorMeetings = meetings.filter { m -> assignedProjects.any { it.id == m.projectId } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Mentor Dashboard",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Welcome, ${mentor.name.split(" ").last()}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onNavigateToNotifications,
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    ) {
                        val unreadCount = mentorNotifications.count { !it.isRead }
                        BadgedBox(
                            badge = { if (unreadCount > 0) Badge { Text(unreadCount.toString()) } }
                        ) {
                            Icon(Icons.Default.NotificationsNone, contentDescription = "Notifications")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp),
            contentPadding = PaddingValues(vertical = 24.dp)
        ) {
            if (projectsNeedingReview.isNotEmpty() || requests.isNotEmpty()) {
                item {
                    Column {
                        SectionHeader(title = "Action Required")
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            if (projectsNeedingReview.isNotEmpty()) {
                                PendingReviewsSection(projectsNeedingReview, onNavigateToProject)
                            }
                            if (requests.isNotEmpty()) {
                                MentoringRequestsActionCard(requests.size, onClick = onNavigateToRequests)
                            }
                        }
                    }
                }
            }

            if (mentorMeetings.isNotEmpty()) {
                item {
                    Column {
                        SectionHeader(title = "Upcoming Sessions")
                        mentorMeetings.forEach { meeting ->
                            UpcomingMeetingCard(meeting)
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "Active Projects", actionText = "See All")
            }

            if (assignedProjects.isEmpty() && projectsNeedingReview.isEmpty() && requests.isEmpty()) {
                item {
                    val suggestedProjects = allProjects.filter { it.mentorId == null && it.domain.contains(mentor.mentorDomain ?: "", ignoreCase = true) }
                    if (suggestedProjects.isNotEmpty()) {
                        Column {
                            SectionHeader(title = "New Ideas in ${mentor.mentorDomain ?: "your domain"}")
                            suggestedProjects.forEach { project ->
                                SuggestedProjectCard(project, onNavigateToProject)
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    } else {
                        Text("No projects currently assigned.", color = MaterialTheme.colorScheme.outline)
                    }
                }
            } else {
                items(assignedProjects) { project ->
                    MentorProjectCard(project = project, onClick = { onNavigateToProject(project.id) })
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            item {
                SectionHeader(title = "Industry Context")
                IndustryRecommendedSection()
            }
            
            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun UpcomingMeetingCard(meeting: Meeting) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(meeting.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text("Team ${meeting.projectName} • ${meeting.dateTime}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
            }
            Button(
                onClick = {}, 
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("Join Call", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MentoringRequestsActionCard(count: Int, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    BadgedBox(badge = { Badge { Text(count.toString()) } }) {
                        Icon(Icons.Default.GroupAdd, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text("View Mentoring Requests", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.primary)
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
fun PendingReviewsSection(projects: List<Project>, onNavigateToProject: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PendingActions, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("MILESTONES AWAITING REVIEW", fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            projects.take(2).forEach { project ->
                Text(
                    text = "• ${project.title}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (projects.size > 2) {
                Text("+ ${projects.size - 2} more", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(start = 12.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { onNavigateToProject(projects.first().id) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text("Begin Review", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun IndustryRecommendedSection() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.2f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f),
                shape = CircleShape,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                "Several projects you mentor match current Industry Interests in HealthTech.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun SuggestedProjectCard(project: Project, onClick: (String) -> Unit) {
    Card(
        onClick = { onClick(project.id) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(48.dp), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(project.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(project.pitch, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
fun MentorProjectCard(project: Project, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = project.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                StatusBadge(stage = project.stage)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = project.pitch, 
                style = MaterialTheme.typography.bodyMedium, 
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(24.dp))
            ProgressBar(progress = project.mvpProgress, label = "Milestone Progress")
            Spacer(modifier = Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${project.teamMembers.size} Team Members",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.outline,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}
