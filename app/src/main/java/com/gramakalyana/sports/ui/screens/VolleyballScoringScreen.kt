package com.gramakalyana.sports.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.gramakalyana.sports.data.model.VolleyballScore
import com.gramakalyana.sports.viewmodel.SportsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VolleyballScoringScreen(
    navController: NavController,
    viewModel: SportsViewModel = hiltViewModel()
) {
    val matchId = navController.currentBackStackEntry?.arguments?.getString("matchId") ?: ""
    val score by viewModel.getVolleyballScore(matchId).collectAsState(initial = VolleyballScore(matchId = matchId))
    val match by viewModel.getMatchById(matchId).collectAsState(initial = null)

    Scaffold(
        topBar = { TopAppBar(title = { Text("Volleyball Scoring") }) }
    ) { padding ->
        score?.let { currentScore ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(text = "Set ${currentScore.currentSet}", style = MaterialTheme.typography.headlineMedium)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    TeamScoreColumn("Team A", currentScore.teamAScore)
                    Text("VS", modifier = Modifier.align(Alignment.CenterVertically))
                    TeamScoreColumn("Team B", currentScore.teamBScore)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Text("Sets: ${currentScore.teamASetsWon}")
                    Text("Sets: ${currentScore.teamBSetsWon}")
                }

                HorizontalDivider()

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ScoreButton("A Point +1", Modifier.weight(1f)) {
                        viewModel.updateVolleyballScore(currentScore.copy(teamAScore = currentScore.teamAScore + 1))
                    }
                    ScoreButton("B Point +1", Modifier.weight(1f)) {
                        viewModel.updateVolleyballScore(currentScore.copy(teamBScore = currentScore.teamBScore + 1))
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = {
                            // Logic to finish set and start next or finish match
                            if (currentScore.teamAScore > currentScore.teamBScore) {
                                viewModel.updateVolleyballScore(currentScore.copy(
                                    teamASetsWon = currentScore.teamASetsWon + 1,
                                    currentSet = currentScore.currentSet + 1,
                                    teamAScore = 0,
                                    teamBScore = 0
                                ))
                            } else {
                                viewModel.updateVolleyballScore(currentScore.copy(
                                    teamBSetsWon = currentScore.teamBSetsWon + 1,
                                    currentSet = currentScore.currentSet + 1,
                                    teamAScore = 0,
                                    teamBScore = 0
                                ))
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Finish Set")
                    }
                }
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedButton(onClick = { 
                        viewModel.updateVolleyballScore(currentScore.copy(teamATimeouts = currentScore.teamATimeouts + 1))
                    }, modifier = Modifier.weight(1f)) {
                        Text("T.O Team A (${currentScore.teamATimeouts})")
                    }
                    OutlinedButton(onClick = { 
                        viewModel.updateVolleyballScore(currentScore.copy(teamBTimeouts = currentScore.teamBTimeouts + 1))
                    }, modifier = Modifier.weight(1f)) {
                        Text("T.O Team B (${currentScore.teamBTimeouts})")
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        match?.let {
                            viewModel.generateMatchSummary(it, "Final Sets: ${currentScore.teamASetsWon} - ${currentScore.teamBSetsWon}")
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Finish Match & Generate AI Summary")
                }
            }
        }
    }
}
