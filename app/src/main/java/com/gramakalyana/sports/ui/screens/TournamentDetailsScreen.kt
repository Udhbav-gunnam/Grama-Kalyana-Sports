package com.gramakalyana.sports.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.gramakalyana.sports.data.model.Match
import com.gramakalyana.sports.data.model.MatchStatus
import com.gramakalyana.sports.ui.navigation.NavRoute
import com.gramakalyana.sports.viewmodel.SportsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentDetailsScreen(
    navController: NavController,
    viewModel: SportsViewModel = hiltViewModel()
) {
    val tournamentId = navController.currentBackStackEntry?.arguments?.getString("tournamentId") ?: ""
    val matches by viewModel.matches.collectAsState()
    val tournamentMatches = matches.filter { it.tournamentId == tournamentId }
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Tournament Matches") })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Text(text = "Scheduled & Live Matches", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))
            
            if (tournamentMatches.isEmpty()) {
                Text("No matches scheduled for this tournament yet.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tournamentMatches) { match ->
                        MatchItem(match) {
                            if (match.status == MatchStatus.SCHEDULED) {
                                viewModel.updateMatchStatus(match.matchId, MatchStatus.LIVE)
                            }
                            
                            val route = when (match.sportType.name) {
                                "CRICKET" -> NavRoute.CricketScoring.createRoute(match.matchId)
                                "KABADDI" -> NavRoute.KabaddiScoring.createRoute(match.matchId)
                                else -> NavRoute.VolleyballScoring.createRoute(match.matchId)
                            }
                            navController.navigate(route)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MatchItem(match: Match, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(text = match.teamAName, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                Text(text = "vs")
                Text(text = match.teamBName, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Status: ${match.status}",
                color = if (match.status == MatchStatus.LIVE) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
            Text(text = "Venue: ${match.venue}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
