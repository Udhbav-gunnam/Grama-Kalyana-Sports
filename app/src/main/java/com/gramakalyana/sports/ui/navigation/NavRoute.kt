package com.gramakalyana.sports.ui.navigation

sealed class NavRoute(val route: String) {
    object Splash : NavRoute("splash")
    object Login : NavRoute("login")
    object Home : NavRoute("home")
    object TournamentList : NavRoute("tournaments")
    object TournamentDetails : NavRoute("tournament/{tournamentId}") {
        fun createRoute(tournamentId: String) = "tournament/$tournamentId"
    }
    object TeamManagement : NavRoute("teams")
    object PlayerManagement : NavRoute("players/{teamId}") {
        fun createRoute(teamId: String) = "players/$teamId"
    }
    object MatchScheduling : NavRoute("schedule_match")
    object LiveScore : NavRoute("live_score/{matchId}/{sportType}") {
        fun createRoute(matchId: String, sportType: String) = "live_score/$matchId/$sportType"
    }
    object CricketScoring : NavRoute("scoring_cricket/{matchId}") {
        fun createRoute(matchId: String) = "scoring_cricket/$matchId"
    }
    object KabaddiScoring : NavRoute("scoring_kabaddi/{matchId}") {
        fun createRoute(matchId: String) = "scoring_kabaddi/$matchId"
    }
    object VolleyballScoring : NavRoute("scoring_volleyball/{matchId}") {
        fun createRoute(matchId: String) = "scoring_volleyball/$matchId"
    }
    object FanView : NavRoute("fan_view")
    object PlayerStats : NavRoute("player_stats/{playerId}") {
        fun createRoute(playerId: String) = "player_stats/$playerId"
    }
    object MatchHistory : NavRoute("match_history")
    object Notifications : NavRoute("notifications")
    object Profile : NavRoute("profile")
    object Settings : NavRoute("settings")
}
