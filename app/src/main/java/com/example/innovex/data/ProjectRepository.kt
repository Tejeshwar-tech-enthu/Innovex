package com.example.innovex.data

import android.content.Context
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

object ProjectRepository {
    private val _projects = MutableStateFlow<List<Project>>(emptyList())
    val projects: StateFlow<List<Project>> = _projects.asStateFlow()

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    private val db by lazy { com.google.firebase.firestore.FirebaseFirestore.getInstance() }
    private lateinit var persistence: LocalPersistence
    private val scope = CoroutineScope(Dispatchers.IO)

    fun init(context: Context) {
        persistence = LocalPersistence(context)
        
        // Sync projects from Firestore
        scope.launch {
            try {
                val snapshot = db.collection("projects").get().await()
                val projectList = snapshot.documents.mapNotNull { doc ->
                    try {
                        Project(
                            id = doc.id,
                            title = doc.getString("title") ?: "",
                            pitch = doc.getString("pitch") ?: "",
                            category = doc.getString("category") ?: "",
                            domain = doc.getString("domain") ?: "",
                            description = doc.getString("description") ?: "",
                            problem = doc.getString("problem") ?: "",
                            targetUsers = doc.getString("targetUsers") ?: "",
                            existingAlternatives = doc.getString("existingAlternatives") ?: "",
                            solution = doc.getString("solution") ?: "",
                            innovation = doc.getString("innovation") ?: "",
                            technologies = (doc.get("technologies") as? List<String>) ?: emptyList(),
                            stage = ProjectStage.valueOf(doc.getString("stage") ?: "IDEA"),
                            mvpProgress = doc.getDouble("mvpProgress")?.toFloat() ?: 0f,
                            mvpDescription = doc.getString("mvpDescription") ?: "",
                            studentId = doc.getString("studentId") ?: "",
                            mentorId = doc.getString("mentorId"),
                            isMentorshipAccepted = doc.getBoolean("isMentorshipAccepted") ?: false,
                            isMentorVerified = doc.getBoolean("isMentorVerified") ?: false,
                            isPublished = doc.getBoolean("isPublished") ?: false,
                            isPublishedByMentor = doc.getBoolean("isPublishedByMentor") ?: false,
                            fundingRequired = doc.getString("fundingRequired"),
                            views = doc.getLong("views")?.toInt() ?: 0,
                             industryInterests = doc.getLong("industryInterests")?.toInt() ?: 0,
                            saves = doc.getLong("saves")?.toInt() ?: 0,
                            demoLink = doc.getString("demoLink"),
                            milestones = (doc.get("milestones") as? List<Map<String, Any>>)?.map {
                                Milestone(
                                    id = it["id"] as? String ?: "",
                                    title = it["title"] as? String ?: "",
                                    description = it["description"] as? String ?: "",
                                    isCompleted = it["isCompleted"] as? Boolean ?: false,
                                    mentorApproved = it["mentorApproved"] as? Boolean ?: false,
                                    githubLink = it["githubLink"] as? String
                                )
                            } ?: emptyList(),
                            teamMembers = (doc.get("teamMembers") as? List<Map<String, Any>>)?.map {
                                TeamMember(
                                    name = it["name"] as? String ?: "",
                                    role = it["role"] as? String ?: "",
                                    skills = (it["skills"] as? List<String>) ?: emptyList()
                                )
                            } ?: emptyList(),
                            documents = (doc.get("documents") as? List<String>) ?: emptyList(),
                            receivedInterests = (doc.get("receivedInterests") as? List<Map<String, Any>>)?.map {
                                IndustryInterest(
                                    id = it["id"] as? String ?: "",
                                    industryExpertId = it["industryExpertId"] as? String ?: "",
                                    industryExpertName = it["industryExpertName"] as? String ?: "",
                                    companyName = it["companyName"] as? String ?: "",
                                    type = InterestType.valueOf(it["type"] as? String ?: "CONTACT"),
                                    message = it["message"] as? String,
                                    timestamp = it["timestamp"] as? Long ?: 0L
                                )
                            } ?: emptyList(),
                            reviewHistory = (doc.get("reviewHistory") as? List<Map<String, Any>>)?.map {
                                ReviewFeedback(
                                    id = it["id"] as? String ?: "",
                                    mentorId = it["mentorId"] as? String ?: "",
                                    mentorName = it["mentorName"] as? String ?: "",
                                    feedback = it["feedback"] as? String ?: "",
                                    status = ReviewStatus.valueOf(it["status"] as? String ?: "VALIDATED"),
                                    timestamp = it["timestamp"] as? Long ?: 0L
                                )
                            } ?: emptyList()
                        )
                    } catch (e: Exception) { null }
                }
                _projects.value = projectList
                persistence.saveList("projects_list", projectList)
            } catch (e: Exception) {
                // Fallback to local
                val savedProjects = persistence.loadList("projects_list", object : TypeToken<List<Project>>() {})
                _projects.value = savedProjects ?: emptyList()
            }
        }
        
        scope.launch {
            val savedNotifications = persistence.loadList("notifications_list", object : TypeToken<List<Notification>>() {})
            _notifications.value = savedNotifications ?: emptyList()
        }
    }

    private fun saveProjectToFirestore(project: Project) {
        scope.launch {
            try {
                db.collection("projects").document(project.id).set(project).await()
            } catch (e: Exception) { /* Handle error */ }
        }
    }

    private fun saveAll() {
        scope.launch {
            persistence.saveList("projects_list", _projects.value)
            persistence.saveList("notifications_list", _notifications.value)
        }
    }

    fun addProject(project: Project) {
        _projects.update { it + project }
        saveAll()
        saveProjectToFirestore(project)
    }

    fun updateProject(updatedProject: Project) {
        _projects.update { list ->
            list.map { if (it.id == updatedProject.id) updatedProject else it }
        }
        saveAll()
        saveProjectToFirestore(updatedProject)
    }

    fun updateProjectStage(projectId: String, newStage: ProjectStage) {
        _projects.update { list ->
            list.map { project ->
                if (project.id == projectId) {
                    project.copy(
                        stage = newStage,
                        isPublishedByMentor = project.isPublishedByMentor || newStage == ProjectStage.INDUSTRY_DISCOVERY || newStage == ProjectStage.INDUSTRY_INTEREST || newStage == ProjectStage.FUNDING_COLLABORATION
                    ).also { saveProjectToFirestore(it) }
                } else project
            }
        }
        saveAll()
    }

    fun publishToIndustry(projectId: String) {
        _projects.update { list ->
            list.map { project ->
                if (project.id == projectId) {
                    project.copy(
                        isPublishedByMentor = true,
                        stage = ProjectStage.INDUSTRY_DISCOVERY
                    ).also { saveProjectToFirestore(it) }
                } else project
            }
        }
        saveAll()
    }

    fun incrementViews(projectId: String, role: UserRole) {
        _projects.update { list ->
            list.map { project ->
                if (project.id == projectId) {
                    project.copy(
                        views = project.views + 1,
                        industryViews = if (role == UserRole.INDUSTRY) project.industryViews + 1 else project.industryViews
                    )
                } else project
            }
        }
        saveAll()
    }

    fun validateProject(projectId: String, mentorId: String, mentorName: String, feedbackText: String, isApproved: Boolean) {
        _projects.update { list ->
            list.map { project ->
                if (project.id == projectId) {
                    val feedback = ReviewFeedback(
                        id = UUID.randomUUID().toString(),
                        mentorId = mentorId,
                        mentorName = mentorName,
                        feedback = feedbackText,
                        status = if (isApproved) ReviewStatus.VALIDATED else ReviewStatus.CHANGES_REQUESTED,
                        timestamp = System.currentTimeMillis()
                    )
                    project.copy(
                        isMentorVerified = isApproved,
                        stage = if (isApproved) ProjectStage.VALIDATED else ProjectStage.MENTOR_REVIEW,
                        reviewHistory = project.reviewHistory + feedback
                    ).also { saveProjectToFirestore(it) }
                } else project
            }
        }
        
        val project = _projects.value.find { it.id == projectId }
        project?.let {
            addNotification(
                Notification(
                    id = UUID.randomUUID().toString(),
                    targetUserId = it.studentId,
                    title = if (isApproved) "Innovation Validated" else "Changes Requested",
                    message = "Mentor $mentorName reviewed '${it.title}'.",
                    timestamp = System.currentTimeMillis(),
                    type = NotificationType.MENTOR_UPDATE
                )
            )
        }
        saveAll()
    }

    fun saveMilestones(projectId: String, newMilestones: List<Milestone>) {
        _projects.update { list ->
            list.map { project ->
                if (project.id == projectId) {
                    val completedCount = newMilestones.count { it.isCompleted && it.mentorApproved }
                    val totalCount = newMilestones.size
                    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f
                    
                    var nextStage = project.stage
                    
                    if (newMilestones.isNotEmpty() && nextStage == ProjectStage.IDEA) {
                        nextStage = ProjectStage.MENTOR_REVIEW
                    }
                    
                    if (progress >= 1.0f && nextStage == ProjectStage.MVP_DEVELOPMENT) {
                        nextStage = ProjectStage.MVP_READY
                    }
                    
                    project.copy(
                        milestones = newMilestones, 
                        mvpProgress = progress,
                        stage = nextStage
                    ).also { saveProjectToFirestore(it) }
                } else project
            }
        }
        saveAll()
    }

    fun submitMilestoneWork(projectId: String, milestoneId: String, githubLink: String) {
        _projects.update { list ->
            list.map { project ->
                if (project.id == projectId) {
                    val updatedMilestones = project.milestones.map {
                        if (it.id == milestoneId) it.copy(githubLink = githubLink, isCompleted = true) else it
                    }
                    project.copy(milestones = updatedMilestones).also { saveProjectToFirestore(it) }
                } else project
            }
        }
        
        val project = _projects.value.find { it.id == projectId }
        project?.let {
            it.mentorId?.let { mentorId ->
                addNotification(
                    Notification(
                        id = UUID.randomUUID().toString(),
                        targetUserId = mentorId,
                        title = "Work Submitted",
                        message = "Student submitted work for milestone in '${it.title}'.",
                        timestamp = System.currentTimeMillis(),
                        type = NotificationType.MILESTONE_UPDATE
                    )
                )
            }
        }
        saveAll()
    }

    fun assignMilestone(projectId: String, title: String, description: String) {
        _projects.update { list ->
            list.map { project ->
                if (project.id == projectId) {
                    val newMilestone = Milestone(
                        id = UUID.randomUUID().toString(),
                        title = title,
                        description = description
                    )
                    project.copy(milestones = project.milestones + newMilestone)
                } else project
            }
        }
        saveAll()
    }

    fun requestMentorship(projectId: String, mentorId: String) {
        _projects.update { list ->
            list.map { project ->
                if (project.id == projectId) {
                    project.copy(
                        mentorId = mentorId,
                        isMentorshipAccepted = false,
                        stage = ProjectStage.MENTOR_REVIEW
                    ).also { saveProjectToFirestore(it) }
                } else project
            }
        }
        val project = _projects.value.find { it.id == projectId }
        project?.let {
            addNotification(
                Notification(
                    id = UUID.randomUUID().toString(),
                    targetUserId = mentorId,
                    title = "Mentorship Requested",
                    message = "A student requested you for '${it.title}'.",
                    timestamp = System.currentTimeMillis(),
                    type = NotificationType.MENTOR_UPDATE
                )
            )
        }
        saveAll()
    }

    fun acceptMentorship(projectId: String) {
        _projects.update { list ->
            list.map { project ->
                if (project.id == projectId) {
                    project.copy(isMentorshipAccepted = true, stage = ProjectStage.MENTOR_REVIEW).also { saveProjectToFirestore(it) }
                } else project
            }
        }
        val project = _projects.value.find { it.id == projectId }
        project?.let {
            addNotification(
                Notification(
                    id = UUID.randomUUID().toString(),
                    targetUserId = it.studentId,
                    title = "Mentorship Accepted",
                    message = "A mentor accepted your request for '${it.title}'.",
                    timestamp = System.currentTimeMillis(),
                    type = NotificationType.MENTOR_UPDATE
                )
            )
        }
        saveAll()
    }

    fun rejectMentorship(projectId: String) {
        _projects.update { list ->
            list.map { project ->
                if (project.id == projectId) {
                    project.copy(mentorId = null, isMentorshipAccepted = false, stage = ProjectStage.IDEA).also { saveProjectToFirestore(it) }
                } else project
            }
        }
        saveAll()
    }

    fun requestMeeting(projectId: String, requesterId: String, requesterName: String, role: UserRole, agenda: String) {
        val project = _projects.value.find { it.id == projectId }
        
        MeetingRepository.requestMeeting(
            projectId = projectId,
            projectName = project?.title ?: "Innovation",
            participantId = requesterId,
            participantName = requesterName,
            role = role,
            agenda = agenda
        )

        project?.let {
            addNotification(
                Notification(
                    id = UUID.randomUUID().toString(),
                    targetUserId = it.studentId,
                    title = if (role == UserRole.MENTOR) "Mentoring Session Requested" else "Investor Meeting Request",
                    message = "$requesterName wants to discuss '${it.title}'.",
                    timestamp = System.currentTimeMillis(),
                    type = if (role == UserRole.MENTOR) NotificationType.MENTOR_UPDATE else NotificationType.INDUSTRY_INTEREST
                )
            )
        }
        saveAll()
    }

    fun approveMilestone(projectId: String, milestoneId: String) {
        _projects.update { list ->
            list.map { project ->
                if (project.id == projectId) {
                    val updatedMilestones = project.milestones.map {
                        if (it.id == milestoneId) it.copy(mentorApproved = true) else it
                    }
                    project.copy(milestones = updatedMilestones)
                } else project
            }
        }
        val project = _projects.value.find { it.id == projectId }
        project?.let {
            addNotification(
                Notification(
                    id = UUID.randomUUID().toString(),
                    targetUserId = it.studentId,
                    title = "Milestone Verified",
                    message = "Your mentor approved a milestone in '${it.title}'.",
                    timestamp = System.currentTimeMillis(),
                    type = NotificationType.MENTOR_UPDATE
                )
            )
        }
        saveAll()
    }

    fun addIndustryInterest(projectId: String, interest: IndustryInterest) {
        _projects.update { list ->
            list.map { project ->
                if (project.id == projectId) {
                    project.copy(
                        receivedInterests = project.receivedInterests + interest,
                        industryInterests = project.industryInterests + 1,
                        stage = ProjectStage.INDUSTRY_INTEREST
                    )
                } else project
            }
        }
        val project = _projects.value.find { it.id == projectId }
        project?.let {
            addNotification(
                Notification(
                    id = UUID.randomUUID().toString(),
                    targetUserId = it.studentId,
                    title = "New Industry Interest",
                    message = "${interest.industryExpertName} (${interest.companyName}) is interested in your innovation.",
                    timestamp = System.currentTimeMillis(),
                    type = NotificationType.INDUSTRY_INTEREST
                )
            )
        }
        saveAll()
    }

    fun toggleBookmark(projectId: String) {
        _projects.update { list ->
            list.map { project ->
                 if (project.id == projectId) {
                     val newSaves = if (project.saves > 0) 0 else 1
                     project.copy(saves = newSaves)
                 } else project
            }
        }
        saveAll()
    }

    fun addNotification(notification: Notification) {
        _notifications.update { listOf(notification) + it }
        saveAll()
    }

    fun markNotificationAsRead(notificationId: String) {
        _notifications.update { list ->
            list.map { if (it.id == notificationId) it.copy(isRead = true) else it }
        }
        saveAll()
    }

    fun getProjectsNeedingReview(mentorId: String): List<Project> {
        return _projects.value.filter { project ->
            project.mentorId == mentorId && project.isMentorshipAccepted && project.milestones.any { it.isCompleted && !it.mentorApproved }
        }
    }
}
