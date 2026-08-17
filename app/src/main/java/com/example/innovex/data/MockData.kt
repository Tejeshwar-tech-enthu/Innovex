package com.example.innovex.data

object MockData {
    // These remain as fallback templates if absolutely needed for UI stability,
    // but the app should primarily use AuthRepository.currentUser
    val studentUser = User(
        id = "template_student",
        name = "Student User",
        email = "",
        role = UserRole.STUDENT
    )

    val mentorUser = User(
        id = "template_mentor",
        name = "Faculty Mentor",
        email = "",
        role = UserRole.MENTOR
    )

    val industryUser = User(
        id = "template_industry",
        name = "Industry Expert",
        email = "",
        role = UserRole.INDUSTRY
    )

    fun getCurrentUser(role: UserRole): User = when (role) {
        UserRole.STUDENT -> studentUser
        UserRole.MENTOR -> mentorUser
        UserRole.INDUSTRY -> industryUser
    }

    val students = emptyList<User>()
    val mentors = emptyList<User>()
    val industryExperts = emptyList<User>()
    val projects = emptyList<Project>()
    val notifications = emptyList<Notification>()
    val chats = emptyList<Chat>()
}
