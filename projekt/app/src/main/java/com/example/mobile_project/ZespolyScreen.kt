package com.example.mobile_project

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.mobile_project.data.RetrofitClient
import androidx.compose.ui.platform.LocalContext
import com.example.mobile_project.data.TeamCache
@Composable
fun ZespolyScreen(
    pendingTeamId: Int? = null,
    onRequestJoin: (Int) -> Unit = {},
    onCancelRequest: () -> Unit = {}
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf<String?>(null) }

    var teams by remember { mutableStateOf<List<Team>>(emptyList()) }

    var loadError by remember { mutableStateOf<String?>(null) }

    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            loadError = null
            val response = withContext(Dispatchers.IO) {
                RetrofitClient.teamApi.getTeams()
            }

            val downloadedTeams = response.data.mapNotNull { strapiTeam ->
                val teamName = strapiTeam.name

                if (teamName.isNullOrBlank()) {
                    android.util.Log.e("STRAPI", "Skipping team ${strapiTeam.id}: missing name")
                    return@mapNotNull null
                }

                Team(
                    id = strapiTeam.id,
                    name = teamName,
                    description = strapiTeam.description ?: "",
                    membersCount = strapiTeam.membersCount ?: 0,
                    maxMembers = strapiTeam.maxMembers ?: 0,
                    tags = strapiTeam.tags
                        ?.mapNotNull { it.name }
                        ?: emptyList()
                )
            }
            teams = downloadedTeams
            withContext(Dispatchers.IO) {
                TeamCache.saveTeams(context, downloadedTeams)
            }
            android.util.Log.d(
                "STRAPI",
                "Teams and tags saved: ${downloadedTeams.size}"
            )
        } catch (e: Exception) {

            android.util.Log.e("STRAPI", "Failed to load teams. Loading local cache.", e)
            val cachedTeams = withContext(Dispatchers.IO) { TeamCache.getTeams(context) }
            teams = cachedTeams
            loadError = if (cachedTeams.isNotEmpty()) { "Brak połączenia. Wyświetlam zapisane zespoły."
            } else {
                "Brak połączenia i zapisanych zespołów."
            }

        } finally {
            isLoading = false
        }
    }

    // Unikalne tagi ze wszystkich zespołów posortowane alfabetycznie
    val allTags = remember(teams) {
        teams.flatMap { it.tags }.distinct().sorted()
    }

    // Filtrowanie listy po nazwie zespołu lub tagach
    val filteredTeams = teams.filter { team ->
        val matchesSearch = team.name.contains(searchQuery, ignoreCase = true) ||
                            team.tags.any { tag -> tag.contains(searchQuery, ignoreCase = true) }
        val matchesTag = selectedTag == null || team.tags.contains(selectedTag)

        matchesSearch && matchesTag
    }

    // Jeśli wysłano prośbę, pokazujemy ekran oczekiwania. W przeciwnym razie pokazujemy główną listę.
    val pendingTeam = teams.find { it.id == pendingTeamId }

    if (pendingTeam != null) {
        PendingRequestView(
            team = pendingTeam,
            onCancelRequest = onCancelRequest
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            if (loadError != null) {
                Text(
                    text = "Error loading teams: $loadError",
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Keep your existing search field here {
            // Wyszukiwarka
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Szukaj zespołu lub technologii (np. Python)...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Szukaj") },
                shape = MaterialTheme.shapes.extraLarge,
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Poziome menu ze wszystkimi tagami
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(allTags) { tag ->
                    FilterChip(
                        selected = tag == selectedTag,
                        onClick = {
                            // Kliknięcie tego samego odznacza tag
                            selectedTag = if (selectedTag == tag) null else tag
                        },
                        label = { Text(tag) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Lista zespołów
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredTeams) { team ->
                    TeamCard(
                        team = team,
                        onTagClick = { clickedTag ->
                            selectedTag = if (selectedTag == clickedTag) null else clickedTag
                        },
                        onRequestJoin = {
                            onRequestJoin(team.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PendingRequestView(team: Team, onCancelRequest: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.HourglassEmpty,
            contentDescription = "Oczekiwanie",
            modifier = Modifier.size(100.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Prośba wysłana!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Twoja prośba o dołączenie do zespołu \"${team.name}\" oczekuje na weryfikację przez lidera.",
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(48.dp))

        OutlinedButton(
            onClick = onCancelRequest,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Anuluj prośbę")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeamCard(team: Team, onTagClick: (String) -> Unit, onRequestJoin: () -> Unit) {
    val availableSpots = team.maxMembers - team.membersCount

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color(0xFF222440)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Nazwa zespołu
            Text(
                text = team.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Opis
            Text(
                text = team.description,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Informacje o członkach
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Group,
                    contentDescription = "Członkowie",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${team.membersCount} / ${team.maxMembers} członków",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.weight(1f))

                // Ilość wolnych miejsc
                Text(
                    text = if (availableSpots > 0) "Wolnych: $availableSpots" else "Brak miejsc",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (availableSpots > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tagi technologii
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                team.tags.forEach { tag ->
                    SuggestionChip(
                        onClick = { onTagClick(tag) },
                        label = { Text(tag) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Przycisk "Dołącz"
            Button(
                onClick = onRequestJoin,
                modifier = Modifier.fillMaxWidth(),
                enabled = availableSpots > 0, // Wyłącz jeśli brak miejsc
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = if (availableSpots > 0) "Wyślij prośbę o dołączenie" else "Zespół pełny",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

data class Team(
    val id: Int,
    val name: String,
    val description: String,
    val membersCount: Int,
    val maxMembers: Int,
    val tags: List<String>
)

