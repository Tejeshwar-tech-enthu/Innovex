package com.example.innovex.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.innovex.data.UserRole
import com.example.innovex.ui.components.InnovexButton

@Composable
fun RoleSelectionScreen(
    onRoleSelected: (UserRole, String?) -> Unit
) {
    var selectedRole by remember { mutableStateOf<UserRole?>(null) }
    var mentorDomain by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome to Innovex",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Text(
            text = "Select your role to continue",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 48.dp)
        )

        RoleCard(
            role = UserRole.STUDENT,
            title = "Student",
            description = "I have an innovative project idea and want to build a startup.",
            icon = Icons.Default.School,
            isSelected = selectedRole == UserRole.STUDENT,
            onClick = { selectedRole = UserRole.STUDENT }
        )

        Spacer(modifier = Modifier.height(16.dp))

        RoleCard(
            role = UserRole.MENTOR,
            title = "College Mentor",
            description = "I want to guide and validate student projects.",
            icon = Icons.Default.Person,
            isSelected = selectedRole == UserRole.MENTOR,
            onClick = { selectedRole = UserRole.MENTOR }
        )

        AnimatedVisibility(visible = selectedRole == UserRole.MENTOR) {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                OutlinedTextField(
                    value = mentorDomain,
                    onValueChange = { mentorDomain = it },
                    label = { Text("Your Expertise Domain") },
                    placeholder = { Text("e.g. Healthcare, FinTech, IoT") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        RoleCard(
            role = UserRole.INDUSTRY,
            title = "Industry Expert / Investor",
            description = "I want to discover and support promising student startups.",
            icon = Icons.Default.Business,
            isSelected = selectedRole == UserRole.INDUSTRY,
            onClick = { selectedRole = UserRole.INDUSTRY }
        )

        Spacer(modifier = Modifier.height(48.dp))

        InnovexButton(
            text = "Get Started",
            onClick = { 
                if (selectedRole == UserRole.MENTOR && mentorDomain.isBlank()) return@InnovexButton
                selectedRole?.let { onRoleSelected(it, if (it == UserRole.MENTOR) mentorDomain else null) } 
            },
            enabled = selectedRole != null && (selectedRole != UserRole.MENTOR || mentorDomain.isNotBlank()),
            modifier = Modifier.fillMaxWidth(),
            containerColor = if (selectedRole != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (selectedRole != null) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun RoleCard(
    role: UserRole,
    title: String,
    description: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
