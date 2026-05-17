package com.gramakalyana.sports.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.gramakalyana.sports.data.model.Match
import com.gramakalyana.sports.data.model.SportType
import com.gramakalyana.sports.viewmodel.SportsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchSchedulingScreen(
    navController: NavController,
    viewModel: SportsViewModel = hiltViewModel()
) {
    val teams by viewModel.teams.collectAsState()
    val tournaments by viewModel.tournaments.collectAsState()

    var selectedTournament by remember { mutableStateOf("") }
    var selectedTournamentId by remember { mutableStateOf("") }
    var selectedTeamAName by remember { mutableStateOf("") }
    var selectedTeamAId by remember { mutableStateOf("") }
    var selectedTeamBName by remember { mutableStateOf("") }
    var selectedTeamBId by remember { mutableStateOf("") }
    var venue by remember { mutableStateOf("") }
    var sportType by remember { mutableStateOf(SportType.CRICKET) }

    var tournamentExpanded by remember { mutableStateOf(false) }
    var teamAExpanded by remember { mutableStateOf(false) }
    var teamBExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Schedule Match") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tournament Dropdown
            ExposedDropdownMenuBox(
                expanded = tournamentExpanded,
                onExpandedChange = { tournamentExpanded = !tournamentExpanded }
            ) {
                OutlinedTextField(
                    value = selectedTournament,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select Tournament") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tournamentExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = tournamentExpanded,
                    onDismissRequest = { tournamentExpanded = false }
                ) {
                    tournaments.forEach { tournament ->
                        DropdownMenuItem(
                            text = { Text(tournament.tournamentName) },
                            onClick = {
                                selectedTournament = tournament.tournamentName
                                selectedTournamentId = tournament.tournamentId
                                tournamentExpanded = false
                            }
                        )
                    }
                }
            }

            // Team A Dropdown
            ExposedDropdownMenuBox(
                expanded = teamAExpanded,
                onExpandedChange = { teamAExpanded = !teamAExpanded }
            ) {
                OutlinedTextField(
                    value = selectedTeamAName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Team A") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = teamAExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = teamAExpanded,
                    onDismissRequest = { teamAExpanded = false }
                ) {
                    teams.forEach { team ->
                        DropdownMenuItem(
                            text = { Text(team.teamName) },
                            onClick = {
                                selectedTeamAName = team.teamName
                                selectedTeamAId = team.teamId
                                teamAExpanded = false
                            }
                        )
                    }
                }
            }

            // Team B Dropdown
            ExposedDropdownMenuBox(
                expanded = teamBExpanded,
                onExpandedChange = { teamBExpanded = !teamBExpanded }
            ) {
                OutlinedTextField(
                    value = selectedTeamBName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Team B") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = teamBExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = teamBExpanded,
                    onDismissRequest = { teamBExpanded = false }
                ) {
                    teams.filter { it.teamId != selectedTeamAId }.forEach { team ->
                        DropdownMenuItem(
                            text = { Text(team.teamName) },
                            onClick = {
                                selectedTeamBName = team.teamName
                                selectedTeamBId = team.teamId
                                teamBExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = venue,
                onValueChange = { venue = it },
                label = { Text("Venue") },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Sport Type", style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SportType.entries.forEach { type ->
                    FilterChip(
                        selected = sportType == type,
                        onClick = { sportType = type },
                        label = { Text(type.name) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val newMatch = Match(
                        tournamentId = selectedTournamentId,
                        teamAId = selectedTeamAId,
                        teamBId = selectedTeamBId,
                        teamAName = selectedTeamAName,
                        teamBName = selectedTeamBName,
                        venue = venue,
                        sportType = sportType,
                        dateTime = System.currentTimeMillis()
                    )
                    viewModel.scheduleMatch(newMatch)
                    navController.popBackStack()
                },
                enabled = selectedTournamentId.isNotBlank() && selectedTeamAId.isNotBlank() && selectedTeamBId.isNotBlank() && venue.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Confirm Schedule")
            }
        }
    }
}
