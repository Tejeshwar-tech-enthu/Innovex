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
import java.util.UUID

object MeetingRepository {
    private val _meetings = MutableStateFlow<List<Meeting>>(emptyList())
    val meetings: StateFlow<List<Meeting>> = _meetings.asStateFlow()

    private lateinit var persistence: LocalPersistence
    private val scope = CoroutineScope(Dispatchers.IO)

    fun init(context: Context) {
        persistence = LocalPersistence(context)
        scope.launch {
            val savedMeetings = persistence.loadList("meetings_list", object : TypeToken<List<Meeting>>() {})
            _meetings.value = savedMeetings ?: emptyList()
        }
    }

    private fun saveAll() {
        scope.launch {
            persistence.saveList("meetings_list", _meetings.value)
        }
    }

    fun requestMeeting(
        projectId: String,
        projectName: String,
        participantId: String,
        participantName: String,
        role: UserRole,
        agenda: String,
        dateTime: String = "Tomorrow, 2:00 PM"
    ) {
        val newMeeting = Meeting(
            id = UUID.randomUUID().toString(),
            projectId = projectId,
            projectName = projectName,
            title = "Industry Discussion",
            dateTime = dateTime,
            participantId = participantId,
            participantName = participantName,
            participantRole = role,
            agenda = agenda,
            status = MeetingStatus.UPCOMING
        )
        _meetings.update { listOf(newMeeting) + it }
        
        // Also notify the student
        val project = ProjectRepository.projects.value.find { it.id == projectId }
        project?.let {
            ProjectRepository.addNotification(
                Notification(
                    id = UUID.randomUUID().toString(),
                    targetUserId = it.studentId,
                    title = "Meeting Requested",
                    message = "$participantName requested a meeting for '$projectName'.",
                    timestamp = System.currentTimeMillis(),
                    type = NotificationType.INDUSTRY_INTEREST
                )
            )
        }
        saveAll()
    }

    fun getMeetingsForUser(userId: String): List<Meeting> {
        return _meetings.value.filter { it.participantId == userId }
    }
    
    fun getMeetingsForMentor(mentorId: String): List<Meeting> {
        val mentoredProjectIds = ProjectRepository.projects.value
            .filter { it.mentorId == mentorId }
            .map { it.id }
        return _meetings.value.filter { mentoredProjectIds.contains(it.projectId) }
    }
}
