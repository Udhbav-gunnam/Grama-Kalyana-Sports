package com.gramakalyana.sports.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.gramakalyana.sports.data.model.SportType
import com.gramakalyana.sports.data.model.Tournament
import com.gramakalyana.sports.ui.navigation.NavRoute
import com.gramakalyana.sports.viewmodel.SportsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentListScreen(
    navController: NavController,
    viewModel: SportsViewModel = hiltViewModel()
) {
    val tournaments by viewModel.tournaments.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Tournaments") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Tournament")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tournaments) { tournament ->
                TournamentItem(
                    tournament = tournament,
                    onClick = {
                        navController.navigate(NavRoute.TournamentDetails.createRoute(tournament.tournamentId))
                    },
                    onDelete = {
                        viewModel.deleteTournament(tournament.tournamentId)
                    }
                )
            }
        }

        if (showAddDialog) {
            AddTournamentDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { name, type, venue ->
                    viewModel.createTournament(
                        Tournament(
                            tournamentName = name,
                            sportType = type,
                            venue = venue
                        )
                    )
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun TournamentItem(tournament: Tournament, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = tournament.tournamentName, style = MaterialTheme.typography.titleMedium)
                Text(text = "Sport: ${tournament.sportType}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Venue: ${tournament.venue}", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete Tournament")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTournamentDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, SportType, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var venue by remember { mutableStateOf("") }
    var sportType by remember { mutableStateOf(SportType.CRICKET) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Tournament") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                TextField(value = venue, onValueChange = { venue = it }, label = { Text("Venue") })
                
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    TextField(
                        value = sportType.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Sport Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        SportType.entries.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.name) },
                                onClick = {
                                    sportType = type
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && venue.isNotBlank(),
                onClick = { onConfirm(name, sportType, venue) }
            ) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
