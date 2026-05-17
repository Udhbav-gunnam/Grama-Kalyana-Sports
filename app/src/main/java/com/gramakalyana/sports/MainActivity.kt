package com.gramakalyana.sports

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gramakalyana.sports.ui.navigation.NavRoute
import com.gramakalyana.sports.ui.screens.*
import com.gramakalyana.sports.ui.theme.GramaKalyanaSportsTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GramaKalyanaSportsTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = NavRoute.Splash.route) {
        composable(NavRoute.Splash.route) {
            SplashScreen(onNavigateToHome = {
                navController.navigate(NavRoute.Home.route) {
                    popUpTo(NavRoute.Splash.route) { inclusive = true }
                }
            })
        }
        composable(NavRoute.Home.route) {
            HomeScreen(navController)
        }
        composable(NavRoute.Login.route) {
            LoginScreen(onLoginSuccess = {
                navController.navigate(NavRoute.Home.route) {
                    popUpTo(NavRoute.Login.route) { inclusive = true }
                }
            })
        }
        composable(NavRoute.TournamentList.route) {
            TournamentListScreen(navController)
        }
        composable(
            route = NavRoute.TournamentDetails.route,
            arguments = listOf(navArgument("tournamentId") { type = NavType.StringType })
        ) {
            TournamentDetailsScreen(navController)
        }
        composable(NavRoute.TeamManagement.route) {
            TeamManagementScreen(navController)
        }
        composable(
            route = NavRoute.PlayerManagement.route,
            arguments = listOf(navArgument("teamId") { type = NavType.StringType })
        ) { backStackEntry ->
            val teamId = backStackEntry.arguments?.getString("teamId") ?: ""
            PlayerManagementScreen(navController, teamId)
        }
        composable(
            route = NavRoute.PlayerStats.route,
            arguments = listOf(navArgument("playerId") { type = NavType.StringType })
        ) { backStackEntry ->
            val playerId = backStackEntry.arguments?.getString("playerId") ?: ""
            PlayerStatsScreen(playerId)
        }
        composable(NavRoute.MatchScheduling.route) {
            MatchSchedulingScreen(navController)
        }
        composable(
            route = NavRoute.CricketScoring.route,
            arguments = listOf(navArgument("matchId") { type = NavType.StringType })
        ) {
            CricketScoringScreen(navController)
        }
        composable(
            route = NavRoute.KabaddiScoring.route,
            arguments = listOf(navArgument("matchId") { type = NavType.StringType })
        ) {
            KabaddiScoringScreen(navController)
        }
        composable(
            route = NavRoute.VolleyballScoring.route,
            arguments = listOf(navArgument("matchId") { type = NavType.StringType })
        ) {
            VolleyballScoringScreen(navController)
        }
        composable(NavRoute.FanView.route) {
            FanViewScreen(navController)
        }
    }
}
