package com.gramakalyana.sports.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.gramakalyana.sports.data.model.KabaddiScore
import com.gramakalyana.sports.viewmodel.SportsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KabaddiScoringScreen(
    navController: NavController,
    viewModel: SportsViewModel = hiltViewModel()
) {
    val matchId = navController.currentBackStackEntry?.arguments?.getString("matchId") ?: ""
    val score by viewModel.getKabaddiScore(matchId).collectAsState(initial = KabaddiScore(matchId = matchId))
    val match by viewModel.getMatchById(matchId).collectAsState(initial = null)

    var timeText by remember { mutableStateOf("20:00") }

    LaunchedEffect(score?.timeRemainingMillis) {
        score?.let {
            val mins = (it.timeRemainingMillis / 1000) / 60
            val secs = (it.timeRemainingMillis / 1000) % 60
            timeText = String.format("%02d:%02d", mins, secs)
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Kabaddi Scoring") }) }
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
                // Timer and Half
                Text(
                    text = if (currentScore.isFirstHalf) "1st Half" else "2nd Half",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = timeText,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Red
                )

                // Scores Row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    TeamScoreColumn("Team A", currentScore.teamAScore)
                    Text("VS", fontSize = 24.sp, modifier = Modifier.align(Alignment.CenterVertically))
                    TeamScoreColumn("Team B", currentScore.teamBScore)
                }

                HorizontalDivider()

                // Scoring Controls for Team A
                Text("Team A Controls", fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScoreButton("Raid +1", Modifier.weight(1f)) {
                        viewModel.updateKabaddiScore(currentScore.copy(teamAScore = currentScore.teamAScore + 1, raidPointsA = currentScore.raidPointsA + 1))
                    }
                    ScoreButton("Bonus +1", Modifier.weight(1f)) {
                        viewModel.updateKabaddiScore(currentScore.copy(teamAScore = currentScore.teamAScore + 1, bonusPointsA = currentScore.bonusPointsA + 1))
                    }
                    ScoreButton("Tackle +1", Modifier.weight(1f)) {
                        viewModel.updateKabaddiScore(currentScore.copy(teamAScore = currentScore.teamAScore + 1, tacklePointsA = currentScore.tacklePointsA + 1))
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScoreButton("All Out +2", Modifier.weight(1f), color = Color.Magenta) {
                        viewModel.updateKabaddiScore(currentScore.copy(teamAScore = currentScore.teamAScore + 2, allOutsA = currentScore.allOutsA + 1))
                    }
                    ScoreButton("Super Tackle +2", Modifier.weight(1f), color = Color.Blue) {
                        viewModel.updateKabaddiScore(currentScore.copy(teamAScore = currentScore.teamAScore + 2, superTacklesA = currentScore.superTacklesA + 1))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Team B Controls
                Text("Team B Controls", fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScoreButton("Raid +1", Modifier.weight(1f)) {
                        viewModel.updateKabaddiScore(currentScore.copy(teamBScore = currentScore.teamBScore + 1, raidPointsB = currentScore.raidPointsB + 1))
                    }
                    ScoreButton("Bonus +1", Modifier.weight(1f)) {
                        viewModel.updateKabaddiScore(currentScore.copy(teamBScore = currentScore.teamBScore + 1, bonusPointsB = currentScore.bonusPointsB + 1))
                    }
                    ScoreButton("Tackle +1", Modifier.weight(1f)) {
                        viewModel.updateKabaddiScore(currentScore.copy(teamBScore = currentScore.teamBScore + 1, tacklePointsB = currentScore.tacklePointsB + 1))
                    }
                }
                
                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        match?.let {
                            viewModel.generateMatchSummary(it, "Final Score: ${currentScore.teamAScore} - ${currentScore.teamBScore}")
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

@Composable
fun TeamScoreColumn(name: String, score: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = name, style = MaterialTheme.typography.titleMedium)
        Text(text = score.toString(), fontSize = 40.sp, fontWeight = FontWeight.Bold)
    }
}
