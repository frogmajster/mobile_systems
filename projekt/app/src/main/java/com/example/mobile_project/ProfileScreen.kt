package com.example.mobile_project

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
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

enum class UserRole { STUDENT, ADMIN }

data class ProfileData(
    val name: String,
    val email: String,
    val roleBadge: String,
    val defaultTeamStatus: String,
    val totalMeetings: Int,
    val lecturesCount: Int,
    val talksCount: Int,
    val workshopsCount: Int
)

@Composable
fun ProfileScreen(pendingTeamId: Int? = null) {
    // Stan wyboru profilu do celów testowych
    var currentRole by remember { mutableStateOf(UserRole.STUDENT) }
    var showAttendanceDetails by remember { mutableStateOf(false) }

    // Gotowe profile danych
    val profile = when (currentRole) {
        UserRole.STUDENT -> ProfileData(
            name = "Jan Kowalski",
            email = "257290@edu.p.lodz.pl",
            roleBadge = "Konto Studenta",
            defaultTeamStatus = if (pendingTeamId != null) "Oczekiwanie na dołączenie" else "Zespół: Brak",
            totalMeetings = 13,
            lecturesCount = 7,
            talksCount = 4,
            workshopsCount = 2
        )
        UserRole.ADMIN -> ProfileData(
            name = "Dr inż. Marek Nowak",
            email = "admin.dns@edu.p.lodz.pl",
            roleBadge = "Administrator / Lider Koła DNS",
            defaultTeamStatus = "Zarząd Koła / Opiekun",
            totalMeetings = 35,
            lecturesCount = 18,
            talksCount = 10,
            workshopsCount = 7
        )
    }

    val statusColor = when {
        currentRole == UserRole.ADMIN -> MaterialTheme.colorScheme.primary
        pendingTeamId != null -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.outline
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Przełącznik profili (Student / Admin) do szybkiego testowania
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier.padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = currentRole == UserRole.STUDENT,
                    onClick = { currentRole = UserRole.STUDENT },
                    label = { Text("Student") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }
                )
                FilterChip(
                    selected = currentRole == UserRole.ADMIN,
                    onClick = { currentRole = UserRole.ADMIN },
                    label = { Text("Admin") },
                    leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null) }
                )
            }
        }

        // Awatar użytkownika z opcją edycji
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(
                        if (currentRole == UserRole.ADMIN) MaterialTheme.colorScheme.tertiaryContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (currentRole == UserRole.ADMIN) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                    contentDescription = "Awatar",
                    modifier = Modifier.size(80.dp),
                    tint = if (currentRole == UserRole.ADMIN) MaterialTheme.colorScheme.onTertiaryContainer
                           else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            // Przycisk edycji zdjęcia
            SmallFloatingActionButton(
                onClick = { /* TODO: Otwarcie galerii/aparatu */ },
                modifier = Modifier
                    .size(40.dp)
                    .offset(x = 8.dp, y = 8.dp),
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Zmień zdjęcie")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Imię, Nazwisko i Email
        Text(
            text = profile.name,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = profile.email,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Rola w systemie (Badge)
        Text(
            text = profile.roleBadge,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (currentRole == UserRole.ADMIN) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Zespół w kole DNS (Brak, Oczekiwanie, Należy / Admin)
        Surface(
            color = statusColor.copy(alpha = 0.1f),
            shape = MaterialTheme.shapes.medium,
            border = androidx.compose.foundation.BorderStroke(1.dp, statusColor)
        ) {
            Text(
                text = profile.defaultTeamStatus,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = statusColor,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Skonsolidowana sekcja Obecności z dynamicznymi danymi
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .clickable { showAttendanceDetails = !showAttendanceDetails },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Obecność: odbył ${profile.totalMeetings} spotkań",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = if (showAttendanceDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Szczegóły obecności",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AnimatedVisibility(visible = showAttendanceDetails) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Text(text = "• Wykłady: ${profile.lecturesCount}", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "• Prelekcje: ${profile.talksCount}", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "• Warsztaty: ${profile.workshopsCount}", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Sekcja Ustawień
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Ustawienia aplikacji",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            SettingItem(icon = Icons.Default.Notifications, text = "Powiadomienia")
            SettingItem(icon = Icons.Default.Settings, text = "Motyw i wygląd")

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            SettingItem(
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                text = "Wyloguj",
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun SettingItem(icon: ImageVector, text: String, color: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = color,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            fontSize = 18.sp,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}
