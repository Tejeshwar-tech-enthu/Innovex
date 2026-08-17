package com.example.innovex.data

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await

object AuthRepository {
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }
    
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()
    
    private val scope = CoroutineScope(Dispatchers.IO)

    fun init(context: Context) {
        val firebaseUser = auth.currentUser
        if (firebaseUser != null) {
            scope.launch {
                try {
                    fetchUserProfile(firebaseUser.uid)
                } catch (e: Exception) {
                    // If profile is missing, clear the session to allow fresh login/signup
                    logout()
                }
            }
        }
    }

    private suspend fun fetchUserProfile(uid: String) {
        val document = db.collection("users").document(uid).get().await()
        if (document.exists()) {
            val user = User(
                id = uid,
                name = document.getString("name") ?: "User",
                email = document.getString("email") ?: "",
                role = UserRole.valueOf(document.getString("role") ?: "STUDENT"),
                college = document.getString("college"),
                department = document.getString("department"),
                bio = document.getString("bio"),
                mentorDomain = document.getString("mentorDomain")
            )
            _currentUser.value = user
        } else {
            throw Exception("Account found but profile details are missing. Please sign up again.")
        }
    }

    fun signup(name: String, email: String, password: String, role: UserRole, mentorDomain: String? = null, onResult: (Boolean, String?) -> Unit) {
        scope.launch {
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val uid = result.user?.uid ?: throw Exception("User creation failed")
                
                val userMap = hashMapOf(
                    "name" to name,
                    "email" to email,
                    "role" to role.name,
                    "college" to "Not Set",
                    "department" to "Not Set",
                    "mentorDomain" to mentorDomain,
                    "id" to uid
                )
                
                db.collection("users").document(uid).set(userMap).await()
                
                _currentUser.value = User(
                    id = uid,
                    name = name,
                    email = email,
                    role = role,
                    mentorDomain = mentorDomain
                )
                withContext(Dispatchers.Main) {
                    onResult(true, null)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, e.message)
                }
            }
        }
    }

    fun login(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        scope.launch {
            try {
                val result = auth.signInWithEmailAndPassword(email, password).await()
                val uid = result.user?.uid ?: throw Exception("Login failed")
                fetchUserProfile(uid)
                withContext(Dispatchers.Main) {
                    onResult(true, null)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, e.message)
                }
            }
        }
    }

    fun logout() {
        auth.signOut()
        _currentUser.value = null
    }

    fun setRole(role: UserRole, mentorDomain: String? = null) {
        val uid = auth.currentUser?.uid ?: return
        _currentUser.value = _currentUser.value?.copy(role = role, mentorDomain = mentorDomain)
        scope.launch {
            val updates = hashMapOf<String, Any>(
                "role" to role.name
            )
            mentorDomain?.let { updates["mentorDomain"] = it }
            db.collection("users").document(uid).update(updates)
        }
    }

    fun fetchMentors(onResult: (List<User>) -> Unit) {
        scope.launch {
            try {
                val snapshot = db.collection("users")
                    .whereEqualTo("role", UserRole.MENTOR.name)
                    .get().await()
                val mentors = snapshot.documents.mapNotNull { doc ->
                    User(
                        id = doc.id,
                        name = doc.getString("name") ?: "User",
                        email = doc.getString("email") ?: "",
                        role = UserRole.MENTOR,
                        mentorDomain = doc.getString("mentorDomain")
                    )
                }
                onResult(mentors)
            } catch (e: Exception) {
                onResult(emptyList())
            }
        }
    }

    fun fetchStudents(onResult: (List<User>) -> Unit) {
        scope.launch {
            try {
                val snapshot = db.collection("users")
                    .whereEqualTo("role", UserRole.STUDENT.name)
                    .get().await()
                val students = snapshot.documents.mapNotNull { doc ->
                    User(
                        id = doc.id,
                        name = doc.getString("name") ?: "User",
                        email = doc.getString("email") ?: "",
                        role = UserRole.STUDENT,
                        college = doc.getString("college"),
                        department = doc.getString("department"),
                        bio = doc.getString("bio")
                    )
                }
                onResult(students)
            } catch (e: Exception) {
                onResult(emptyList())
            }
        }
    }
}
