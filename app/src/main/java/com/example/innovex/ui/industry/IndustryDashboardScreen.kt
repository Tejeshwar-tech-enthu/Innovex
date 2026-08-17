package com.example.innovex.ui.industry

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.innovex.data.*
import com.example.innovex.ui.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndustryDashboardScreen(
    onNavigateToProject: (String) -> Unit,
    onNavigateToDiscover: () -> Unit,
    onNavigateToNotifications: () -> Unit
) {
    val currentUser by AuthRepository.currentUser.collectAsState()
    
    if (currentUser == null) {
        com.example.innovex.ui.components.LoadingState()
        return
    }
    
    val user = currentUser!!
    
    val allProjects by ProjectRepository.projects.collectAsState()
    
    // Filter projects saved by THIS user. In mock data, saves are just a count. 
    // For prototype, we'll show projects with saves > 0 only if this is the mock industry user,
    // otherwise show empty for a new user.
    val savedProjects = remember(allProjects, user.id) {
        allProjects.filter { it.saves > 0 }
    }
    
    val notifications by ProjectRepository.notifications.collectAsState()
    // Filter notifications for industry (mock logic: only interest and views related)
    val industryNotifications = notifications.filter { it.type == NotificationType.INDUSTRY_INTEREST }
    
    val meetings by MeetingRepository.meetings.collectAsState()
    val userMeetings = meetings.filter { it.participantId == user.id }
    
    // Count direct interests expressed
    val interestsCount = allProjects.count { project -> 
        project.receivedInterests.any { it.industryExpertId == user.id }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Industry Partner",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Hello, ${user.name.split(" ")[0]}",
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
                        val unreadCount = industryNotifications.count { !it.isRead }
                        BadgedBox(
                            badge = { if (unreadCount > 0) Badge { Text(unreadCount.toString()) } }
                        ) {
                            Icon(Icons.Default.NotificationsNone, contentDescription = "Notifications")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp),
            contentPadding = PaddingValues(vertical = 24.dp)
        ) {
            item {
                MarketOverviewCard(onNavigateToDiscover)
            }

            item {
                Column {
                    SectionHeader(title = "Your Pipeline", actionText = "Browse", onActionClick = onNavigateToDiscover)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PipelineStatCard("Saved", savedProjects.size.toString(), Icons.Default.BookmarkBorder, Modifier.weight(1f))
                        PipelineStatCard("Interests", interestsCount.toString(), Icons.Default.Handshake, Modifier.weight(1f))
                        PipelineStatCard("Meetings", userMeetings.size.toString(), Icons.Default.Event, Modifier.weight(1f))
                    }
                }
            }

            if (savedProjects.isNotEmpty()) {
                item {
                    SectionHeader(title = "Recently Bookmarked")
                }
                items(savedProjects.take(2)) { project ->
                    IndustryProjectCard(project = project, onClick = { onNavigateToProject(project.id) })
                    Spacer(modifier = Modifier.height(16.dp))
                }
            } else if (savedProjects.isEmpty()) {
                item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)) {
                        Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No saved innovations yet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }

            item {
                SectionHeader(title = "Trending Segments")
                TrendingSegments()
            }
            
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
fun MarketOverviewCard(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(modifier = Modifier.padding(28.dp)) {
            Text(
                text = "ECOSYSTEM INSIGHT",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.6f),
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
            Text(
                text = "12 New Projects Validated this week in HealthTech & Sustainability.",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp),
                lineHeight = 28.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Explore New Innovation", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun PipelineStatCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun TrendingSegments() {
    val segments = listOf(
        "HealthTech" to "+12%",
        "Clean Energy" to "+8%",
        "FinTech" to "+5%"
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        segments.forEach { (name, growth) ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(text = name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = growth, color = Color(0xFF10B981), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
