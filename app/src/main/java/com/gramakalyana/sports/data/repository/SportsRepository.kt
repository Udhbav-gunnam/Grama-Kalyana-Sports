package com.gramakalyana.sports.data.repository

import com.gramakalyana.sports.data.model.*
import kotlinx.coroutines.flow.Flow

interface SportsRepository {
    // Tournament
    fun getTournaments(): Flow<List<Tournament>>
    suspend fun createTournament(tournament: Tournament): Result<String>
    suspend fun updateTournament(tournament: Tournament): Result<Unit>
    suspend fun deleteTournament(tournamentId: String): Result<Unit>

    // Teams
    fun getTeams(): Flow<List<Team>>
    fun getTeamById(teamId: String): Flow<Team?>
    suspend fun addTeam(team: Team): Result<String>
    suspend fun updateTeam(team: Team): Result<Unit>

    // Players
    fun getPlayersByTeam(teamId: String): Flow<List<Player>>
    fun getPlayerById(playerId: String): Flow<Player?>
    suspend fun addPlayer(player: Player): Result<String>
    suspend fun updatePlayer(player: Player): Result<Unit>

    // Matches
    fun getMatches(): Flow<List<Match>>
    fun getMatchById(matchId: String): Flow<Match?>
    suspend fun scheduleMatch(match: Match): Result<String>
    suspend fun updateMatchStatus(matchId: String, status: MatchStatus): Result<Unit>
    suspend fun updateMatch(match: Match): Result<Unit>

    // Scoring (Realtime)
    fun getCricketScore(matchId: String): Flow<CricketScore?>
    fun getKabaddiScore(matchId: String): Flow<KabaddiScore?>
    fun getVolleyballScore(matchId: String): Flow<VolleyballScore?>

    suspend fun updateCricketScore(score: CricketScore): Result<Unit>
    suspend fun updateKabaddiScore(score: KabaddiScore): Result<Unit>
    suspend fun updateVolleyballScore(score: VolleyballScore): Result<Unit>
}
