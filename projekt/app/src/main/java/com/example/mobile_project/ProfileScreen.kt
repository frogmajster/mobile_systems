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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobile_project.ui.admin.ButtonStyle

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
    var isLoggedIn by remember { mutableStateOf(true) }
    var isAdmin by remember { mutableStateOf(false) }

    if (!isLoggedIn) {
        // Widok okna logowania z weryfikacją loginu i hasła
        LoginView(
            onLoginSuccess = { loggedInAsAdmin ->
                isAdmin = loggedInAsAdmin
                isLoggedIn = true
            }
        )
    } else {
        // Widok właściwego profilu użytkownika
        ProfileContentView(
            pendingTeamId = pendingTeamId,
            isAdmin = isAdmin,
            onRoleChange = { isAdmin = it },
            onLogout = { isLoggedIn = false }
        )
    }
}

@Composable
fun LoginView(onLoginSuccess: (Boolean) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "Logowanie",
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Logowanie do systemu DNS",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                statusMessage = ""
            },
            label = { Text("Login / E-mail (np. jan)") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                statusMessage = ""
            },
            label = { Text("Hasło (np. 123)") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        ButtonStyle(
            text = "Zaloguj się",
            onClick = {
                val trimmedLogin = email.trim()
                val trimmedPassword = password.trim()

                when {
                    trimmedLogin.isBlank() || trimmedPassword.isBlank() -> {
                        statusMessage = "Podaj login i hasło!"
                    }
                    (trimmedLogin.equals("jan", ignoreCase = true) || trimmedLogin == "257290@edu.p.lodz.pl") && trimmedPassword == "123" -> {
                        statusMessage = ""
                        onLoginSuccess(false) // Logowanie jako Student
                    }
                    (trimmedLogin.equals("admin", ignoreCase = true) || trimmedLogin == "admin.dns@edu.p.lodz.pl") && trimmedPassword == "123" -> {
                        statusMessage = ""
                        onLoginSuccess(true) // Logowanie jako Admin
                    }
                    else -> {
                        statusMessage = "Nieprawidłowy login lub hasło!"
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        )

        if (statusMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = statusMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Szybkie uzupełnienie danych:",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                email = "jan"
                password = "123"
                statusMessage = ""
            }) {
                Text("jan / 123")
            }

            OutlinedButton(onClick = {
                email = "admin"
                password = "123"
                statusMessage = ""
            }) {
                Text("admin / 123")
            }
        }
    }
}

@Composable
fun ProfileContentView(
    pendingTeamId: Int?,
    isAdmin: Boolean,
    onRoleChange: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    // Dane profilowe w zależności od stanu przełącznika/konta
    val profile = if (isAdmin) {
        ProfileData(
            name = "Dr inż. Marek Nowak",
            email = "admin.dns@edu.p.lodz.pl",
            roleBadge = "Administrator / Lider Koła DNS",
            defaultTeamStatus = "Zarząd Koła / Opiekun",
            totalMeetings = 35,
            lecturesCount = 18,
            talksCount = 10,
            workshopsCount = 7
        )
    } else {
        ProfileData(
            name = "Jan Kowalski",
            email = "257290@edu.p.lodz.pl",
            roleBadge = "Konto Studenta",
            defaultTeamStatus = if (pendingTeamId != null) "Oczekiwanie na dołączenie" else "Zespół: Brak",
            totalMeetings = 13,
            lecturesCount = 7,
            talksCount = 4,
            workshopsCount = 2
        )
    }

    val statusColor = when {
        isAdmin -> MaterialTheme.colorScheme.primary
        pendingTeamId != null -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.outline
    }

    var showAttendanceDetails by remember { mutableStateOf(false) }

    // Stany dla nowych dialogów Ustawień
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Przełącznik trybu Admin / Student
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally)
        ) {
            ButtonStyle(
                text = "Admin",
                onClick = { onRoleChange(true) },
                modifier = Modifier.width(120.dp)
            )
            ButtonStyle(
                text = "Student",
                onClick = { onRoleChange(false) },
                modifier = Modifier.width(120.dp)
            )
        }

        // Awatar użytkownika z opcją edycji
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(
                        if (isAdmin) MaterialTheme.colorScheme.tertiaryContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isAdmin) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                    contentDescription = "Awatar",
                    modifier = Modifier.size(80.dp),
                    tint = if (isAdmin) MaterialTheme.colorScheme.onTertiaryContainer
                           else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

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
            color = if (isAdmin) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Zespół w kole DNS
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

        Spacer(modifier = Modifier.height(24.dp))

        // Skonsolidowana sekcja Obecności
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

        Spacer(modifier = Modifier.height(24.dp))

        // Sekcja Ustawień z podpiętymi interaktywnymi dialogami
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

            SettingItem(
                icon = Icons.Default.Notifications,
                text = "Powiadomienia",
                onClick = { showNotificationsDialog = true }
            )

            SettingItem(
                icon = Icons.Default.Settings,
                text = "Motyw i wygląd",
                onClick = { showThemeDialog = true }
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            SettingItem(
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                text = "Wyloguj",
                color = MaterialTheme.colorScheme.error,
                onClick = onLogout
            )
        }
    }

    // Interaktywny Dialog Powiadomień
    if (showNotificationsDialog) {
        var notifyMeetings by remember { mutableStateOf(true) }
        var notifyTeamStatus by remember { mutableStateOf(true) }
        var notifyAnnouncements by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            icon = { Icon(Icons.Default.Notifications, contentDescription = null, modifier = Modifier.size(32.dp)) },
            title = { Text("Powiadomienia", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Przypomnienia o spotkaniach", fontSize = 15.sp)
                        Switch(checked = notifyMeetings, onCheckedChange = { notifyMeetings = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Status prośby o dołączenie", fontSize = 15.sp)
                        Switch(checked = notifyTeamStatus, onCheckedChange = { notifyTeamStatus = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Ogłoszenia Zarządu Koła", fontSize = 15.sp)
                        Switch(checked = notifyAnnouncements, onCheckedChange = { notifyAnnouncements = it })
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showNotificationsDialog = false }) {
                    Text("Zapisz")
                }
            }
        )
    }

    // Interaktywny Dialog Motywu i Wyglądu
    if (showThemeDialog) {
        var selectedTheme by remember { mutableStateOf("Systemowy") }

        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            icon = { Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(32.dp)) },
            title = { Text("Motyw i wygląd", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    listOf("Jasny", "Ciemny", "Domyślny").forEach { theme ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedTheme = theme }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (selectedTheme == theme),
                                onClick = { selectedTheme = theme }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = theme, fontSize = 16.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showThemeDialog = false }) {
                    Text("Zastosuj")
                }
            }
        )
    }
}

@Composable
fun SettingItem(
    icon: ImageVector,
    text: String,
    color: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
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
