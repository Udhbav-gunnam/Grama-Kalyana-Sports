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
import com.gramakalyana.sports.data.model.CricketScore
import com.gramakalyana.sports.ui.theme.Orange
import com.gramakalyana.sports.viewmodel.SportsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CricketScoringScreen(
    navController: NavController,
    viewModel: SportsViewModel = hiltViewModel()
) {
    val matchId = navController.currentBackStackEntry?.arguments?.getString("matchId") ?: ""
    val score by viewModel.getCricketScore(matchId).collectAsState(initial = CricketScore(matchId = matchId))
    val match by viewModel.getMatchById(matchId).collectAsState(initial = null)

    Scaffold(
        topBar = { TopAppBar(title = { Text("Cricket Scoring") }) }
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
                // Score Display
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${currentScore.runs} / ${currentScore.wickets}",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Overs: ${currentScore.overs}",
                            fontSize = 20.sp
                        )
                    }
                }

                // Control Buttons - Grid layout
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScoreButton("0", Modifier.weight(1f)) { viewModel.updateCricketScore(currentScore.copy(balls = currentScore.balls + 1)) }
                    ScoreButton("1", Modifier.weight(1f)) { viewModel.updateCricketScore(currentScore.copy(runs = currentScore.runs + 1, balls = currentScore.balls + 1)) }
                    ScoreButton("2", Modifier.weight(1f)) { viewModel.updateCricketScore(currentScore.copy(runs = currentScore.runs + 2, balls = currentScore.balls + 1)) }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScoreButton("3", Modifier.weight(1f)) { viewModel.updateCricketScore(currentScore.copy(runs = currentScore.runs + 3, balls = currentScore.balls + 1)) }
                    ScoreButton("4", Modifier.weight(1f), color = Color(0xFF4CAF50)) { viewModel.updateCricketScore(currentScore.copy(runs = currentScore.runs + 4, balls = currentScore.balls + 1)) }
                    ScoreButton("6", Modifier.weight(1f), color = Color(0xFF2E7D32)) { viewModel.updateCricketScore(currentScore.copy(runs = currentScore.runs + 6, balls = currentScore.balls + 1)) }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScoreButton("WD", Modifier.weight(1f), color = Orange) { viewModel.updateCricketScore(currentScore.copy(runs = currentScore.runs + 1, wideBalls = currentScore.wideBalls + 1)) }
                    ScoreButton("NB", Modifier.weight(1f), color = Orange) { viewModel.updateCricketScore(currentScore.copy(runs = currentScore.runs + 1, noBalls = currentScore.noBalls + 1)) }
                    ScoreButton("WKT", Modifier.weight(1f), color = Color.Red) { viewModel.updateCricketScore(currentScore.copy(wickets = currentScore.wickets + 1, balls = currentScore.balls + 1)) }
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                Button(
                    onClick = {
                        match?.let {
                            viewModel.generateMatchSummary(it, "${currentScore.runs}/${currentScore.wickets} in ${currentScore.overs} overs")
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Finish Match & Generate AI Summary")
                }

                Button(
                    onClick = { /* Undo logic placeholder */ },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text("Undo Last Ball")
                }
            }
        }
    }
}

@Composable
fun ScoreButton(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(70.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = MaterialTheme.shapes.medium
    ) {
        Text(text = text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}
