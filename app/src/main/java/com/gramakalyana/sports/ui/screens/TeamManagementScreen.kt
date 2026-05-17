package com.gramakalyana.sports.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.gramakalyana.sports.data.model.Team
import com.gramakalyana.sports.ui.navigation.NavRoute
import com.gramakalyana.sports.viewmodel.SportsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamManagementScreen(
    navController: NavController,
    viewModel: SportsViewModel = hiltViewModel()
) {
    val teams by viewModel.teams.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var teamName by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Team Management") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Team")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(teams) { team ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = team.teamName, style = MaterialTheme.typography.titleMedium)
                            Text(text = "${team.playerIds.size} Players", style = MaterialTheme.typography.bodySmall)
                        }
                        Row {
                            IconButton(onClick = { navController.navigate(NavRoute.PlayerManagement.createRoute(team.teamId)) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Players")
                            }
                            IconButton(onClick = { /* Delete logic */ }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Team")
                            }
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Add New Team") },
                text = {
                    TextField(
                        value = teamName,
                        onValueChange = { teamName = it },
                        label = { Text("Team Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(
                        enabled = teamName.isNotBlank(),
                        onClick = {
                            viewModel.addTeam(Team(teamName = teamName))
                            showAddDialog = false
                            teamName = ""
                        }
                    ) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
