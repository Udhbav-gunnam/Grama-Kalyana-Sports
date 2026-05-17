package com.gramakalyana.sports.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.gramakalyana.sports.data.model.Match
import com.gramakalyana.sports.data.model.MatchStatus
import com.gramakalyana.sports.data.model.SportType
import com.gramakalyana.sports.viewmodel.SportsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FanViewScreen(
    navController: NavController,
    viewModel: SportsViewModel = hiltViewModel()
) {
    val matches by viewModel.matches.collectAsState()
    val liveMatches = matches.filter { it.status == MatchStatus.LIVE }
    val scheduledMatches = matches.filter { it.status == MatchStatus.SCHEDULED }
    val completedMatches = matches.filter { it.status == MatchStatus.COMPLETED }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Live Sports Hub") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (liveMatches.isNotEmpty()) {
                item { Text("LIVE NOW", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary) }
                items(liveMatches) { match ->
                    LiveMatchCard(match)
                }
            }

            if (scheduledMatches.isNotEmpty()) {
                item { Text("UPCOMING", style = MaterialTheme.typography.titleLarge) }
                items(scheduledMatches) { match ->
                    MatchItem(match) {}
                }
            }

            if (completedMatches.isNotEmpty()) {
                item { Text("RECENT RESULTS", style = MaterialTheme.typography.titleLarge) }
                items(completedMatches) { match ->
                    CompletedMatchCard(match)
                }
            }
        }
    }
}

@Composable
fun LiveMatchCard(match: Match, viewModel: SportsViewModel = hiltViewModel()) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(text = match.sportType.name, style = MaterialTheme.typography.labelLarge)
                Surface(color = MaterialTheme.colorScheme.error, shape = MaterialTheme.shapes.small) {
                    Text(" LIVE ", color = androidx.compose.ui.graphics.Color.White, modifier = Modifier.padding(2.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(match.teamAName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("vs", style = MaterialTheme.typography.titleMedium)
                Text(match.teamBName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Real-time score snippet based on sport
            when (match.sportType) {
                SportType.CRICKET -> {
                    val score by viewModel.getCricketScore(match.matchId).collectAsState(null)
                    score?.let {
                        Text(
                            text = "${it.runs}/${it.wickets} (${it.overs} ov)",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
                SportType.KABADDI -> {
                    val score by viewModel.getKabaddiScore(match.matchId).collectAsState(null)
                    score?.let {
                        Text(
                            text = "${it.teamAScore} - ${it.teamBScore}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
                SportType.VOLLEYBALL -> {
                    val score by viewModel.getVolleyballScore(match.matchId).collectAsState(null)
                    score?.let {
                        Text(
                            text = "Sets: ${it.teamASetsWon} - ${it.teamBSetsWon}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CompletedMatchCard(match: Match) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(text = match.sportType.name, style = MaterialTheme.typography.labelSmall)
                Text(text = "Final", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            }
            Text(text = "${match.teamAName} vs ${match.teamBName}", style = MaterialTheme.typography.titleMedium)
            
            if (match.matchSummary.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "AI Summary:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = match.matchSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
        }
    }
}
