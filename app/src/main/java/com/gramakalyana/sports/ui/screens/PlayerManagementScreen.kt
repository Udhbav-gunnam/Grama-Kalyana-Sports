package com.gramakalyana.sports.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.gramakalyana.sports.data.model.Player
import com.gramakalyana.sports.ui.navigation.NavRoute
import com.gramakalyana.sports.viewmodel.SportsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerManagementScreen(
    navController: NavController,
    teamId: String,
    viewModel: SportsViewModel = hiltViewModel()
) {
    val players by viewModel.getPlayersByTeam(teamId).collectAsState(initial = emptyList())
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Manage Players") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Player")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(players) { player ->
                ListItem(
                    headlineContent = { Text(player.playerName) },
                    supportingContent = { Text("Jersey: ${player.jerseyNumber} | Role: ${player.role}") },
                    leadingContent = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier.clickable {
                        navController.navigate(NavRoute.PlayerStats.createRoute(player.playerId))
                    }
                )
            }
        }

        if (showAddDialog) {
            AddPlayerDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { name, number, role ->
                    viewModel.addPlayer(
                        Player(
                            teamId = teamId,
                            playerName = name,
                            jerseyNumber = number.toIntOrNull() ?: 0,
                            role = role
                        )
                    )
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun AddPlayerDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Player") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextField(value = name, onValueChange = { name = it }, label = { Text("Player Name") })
                TextField(value = number, onValueChange = { number = it }, label = { Text("Jersey Number") })
                TextField(value = role, onValueChange = { role = it }, label = { Text("Role (e.g. Batsman, Defender)") })
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && number.isNotBlank(),
                onClick = { onConfirm(name, number, role) }
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
