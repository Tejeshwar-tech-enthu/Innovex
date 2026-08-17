package com.example.innovex.data

import androidx.compose.ui.graphics.Color
import com.example.innovex.ui.theme.*

enum class UserRole {
    STUDENT, MENTOR, INDUSTRY
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole,
    val avatarUrl: String? = null,
    val college: String? = null,
    val department: String? = null,
    val bio: String? = null,
    val expertise: List<String> = emptyList(),
    val company: String? = null,
    val industryRole: String? = null,
    val achievements: List<String> = emptyList(),
    val experience: String? = null,
    val interests: List<String> = emptyList(),
    val mentorDomain: String? = null // For Mentors to match with Student Project domains
)

enum class ProjectStage(val displayName: String, val color: Color) {
    IDEA("Idea", StatusIdea),
    MENTOR_REVIEW("Mentor Review", StatusMentorReview),
    VALIDATED("Validated", StatusValidated),
    MVP_DEVELOPMENT("MVP Development", StatusMVP),
    MVP_READY("MVP Ready", StatusMVP),
    INDUSTRY_DISCOVERY("Industry Discovery", StatusDiscovery),
    INDUSTRY_INTEREST("Industry Interest", StatusInterest),
    FUNDING_COLLABORATION("Funding & Collaboration", StatusFunding)
}

data class Project(
    val id: String,
    val title: String,
    val pitch: String,
    val category: String,
    val domain: String,
    val description: String,
    val problem: String,
    val targetUsers: String,
    val existingAlternatives: String = "",
    val solution: String,
    val keyFeatures: List<String> = emptyList(),
    val innovation: String,
    val technologies: List<String>,
    val stage: ProjectStage,
    val mvpProgress: Float, // 0.0 to 1.0
    val mvpDescription: String = "",
    val mvpGoals: List<String> = emptyList(),
    val studentId: String,
    val mentorId: String? = null,
    val isMentorshipAccepted: Boolean = false,
    val teamMembers: List<TeamMember> = emptyList(),
    val milestones: List<Milestone> = emptyList(),
    val isMentorVerified: Boolean = false,
    val isPublished: Boolean = false,
    val isPublishedByMentor: Boolean = false, // Mentor must approve for Industry to see
    val fundingRequired: String? = null,
    val useOfFunding: String? = null,
    val targetIndustries: List<String> = emptyList(),
    val collaborationRequirements: String? = null,
    val views: Int = 0,
    val industryViews: Int = 0,
    val industryInterests: Int = 0,
    val saves: Int = 0,
    val screenshots: List<String> = emptyList(),
    val demoLink: String? = null,
    val documents: List<String> = emptyList(),
    val receivedInterests: List<IndustryInterest> = emptyList(),
    val reviewHistory: List<ReviewFeedback> = emptyList()
)

data class ReviewFeedback(
    val id: String,
    val mentorId: String,
    val mentorName: String,
    val feedback: String,
    val status: ReviewStatus,
    val timestamp: Long
)

enum class ReviewStatus {
    APPROVED, CHANGES_REQUESTED, VALIDATED
}

data class IndustryInterest(
    val id: String,
    val industryExpertId: String,
    val industryExpertName: String,
    val companyName: String,
    val type: InterestType,
    val message: String? = null,
    val timestamp: Long
)

enum class InterestType {
    FUNDING, COLLABORATION, MENTORSHIP, PILOT, CONTACT
}

data class TeamMember(
    val name: String,
    val role: String,
    val skills: List<String>
)

data class Milestone(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val mentorApproved: Boolean = false,
    val githubLink: String? = null
)

data class Notification(
    val id: String,
    val targetUserId: String,
    val title: String,
    val message: String,
    val timestamp: Long,
    val isRead: Boolean = false,
    val type: NotificationType
)

enum class NotificationType {
    MENTOR_UPDATE, INDUSTRY_INTEREST, MESSAGE, MILESTONE_UPDATE
}

data class Message(
    val id: String,
    val senderId: String,
    val receiverId: String,
    val content: String,
    val timestamp: Long,
    val isRead: Boolean = false
)

data class Chat(
    val id: String,
    val participantId: String,
    val participantName: String,
    val lastMessage: String,
    val timestamp: Long,
    val unreadCount: Int = 0
)

data class Meeting(
    val id: String,
    val projectId: String,
    val projectName: String,
    val title: String,
    val dateTime: String,
    val participantId: String,
    val participantName: String,
    val participantRole: UserRole,
    val agenda: String,
    val status: MeetingStatus = MeetingStatus.UPCOMING
)

enum class MeetingStatus {
    UPCOMING, COMPLETED, CANCELLED
}
