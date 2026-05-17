package com.gramakalyana.sports.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.gramakalyana.sports.data.model.UserRole
import com.gramakalyana.sports.ui.navigation.NavRoute
import com.gramakalyana.sports.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: AuthViewModel = hiltViewModel()) {
    val currentUser by viewModel.currentUser.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Grama-Kalyana Sports") },
                actions = {
                    if (currentUser != null) {
                        IconButton(onClick = { viewModel.logout() }) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                        }
                    } else {
                        IconButton(onClick = { navController.navigate(NavRoute.Login.route) }) {
                            Icon(Icons.Default.Person, contentDescription = "Login")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HomeButton(
                text = "Live Scores (Fan View)",
                icon = Icons.Default.PlayArrow,
                onClick = { navController.navigate(NavRoute.FanView.route) }
            )

            if (currentUser?.role == UserRole.ADMIN || currentUser?.role == UserRole.SCORER) {
                HomeButton(
                    text = "Manage Tournaments",
                    icon = Icons.Default.List,
                    onClick = { navController.navigate(NavRoute.TournamentList.route) }
                )
                HomeButton(
                    text = "Schedule Match",
                    icon = Icons.Default.DateRange,
                    onClick = { navController.navigate(NavRoute.MatchScheduling.route) }
                )
            }

            if (currentUser?.role == UserRole.ADMIN) {
                HomeButton(
                    text = "Team Management",
                    icon = Icons.Default.AccountBox,
                    onClick = { navController.navigate(NavRoute.TeamManagement.route) }
                )
            }
        }
    }
}

@Composable
fun HomeButton(text: String, icon: ImageVector, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(32.dp))
            Text(text = text, style = MaterialTheme.typography.titleLarge)
        }
    }
}
