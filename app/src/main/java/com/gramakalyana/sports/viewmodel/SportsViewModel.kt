package com.gramakalyana.sports.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gramakalyana.sports.data.model.*
import com.gramakalyana.sports.data.repository.GeminiRepository
import com.gramakalyana.sports.data.repository.SportsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SportsViewModel @Inject constructor(
    private val repository: SportsRepository,
    private val geminiRepository: GeminiRepository
) : ViewModel() {

    val tournaments: StateFlow<List<Tournament>> = repository.getTournaments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val teams: StateFlow<List<Team>> = repository.getTeams()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val matches: StateFlow<List<Match>> = repository.getMatches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getPlayersByTeam(teamId: String): Flow<List<Player>> = repository.getPlayersByTeam(teamId)

    fun getPlayerById(playerId: String): Flow<Player?> = repository.getPlayerById(playerId)
    
    fun getTeamById(teamId: String): Flow<Team?> = repository.getTeamById(teamId)

    fun getMatchById(matchId: String): Flow<Match?> = repository.getMatchById(matchId)

    fun getCricketScore(matchId: String): Flow<CricketScore?> = repository.getCricketScore(matchId)
    fun getKabaddiScore(matchId: String): Flow<KabaddiScore?> = repository.getKabaddiScore(matchId)
    fun getVolleyballScore(matchId: String): Flow<VolleyballScore?> = repository.getVolleyballScore(matchId)

    fun createTournament(tournament: Tournament) {
        viewModelScope.launch { repository.createTournament(tournament) }
    }

    fun deleteTournament(tournamentId: String) {
        viewModelScope.launch { repository.deleteTournament(tournamentId) }
    }

    fun addTeam(team: Team) {
        viewModelScope.launch { repository.addTeam(team) }
    }

    fun addPlayer(player: Player) {
        viewModelScope.launch { repository.addPlayer(player) }
    }

    fun scheduleMatch(match: Match) {
        viewModelScope.launch { repository.scheduleMatch(match) }
    }

    fun updateCricketScore(score: CricketScore) {
        viewModelScope.launch { repository.updateCricketScore(score) }
    }

    fun updateKabaddiScore(score: KabaddiScore) {
        viewModelScope.launch { repository.updateKabaddiScore(score) }
    }

    fun updateVolleyballScore(score: VolleyballScore) {
        viewModelScope.launch { repository.updateVolleyballScore(score) }
    }
    
    fun updateMatchStatus(matchId: String, status: MatchStatus) {
        viewModelScope.launch { repository.updateMatchStatus(matchId, status) }
    }

    fun generateMatchSummary(match: Match, scoreInfo: String) {
        viewModelScope.launch {
            val summary = geminiRepository.generateMatchSummary(match, scoreInfo)
            val updatedMatch = match.copy(
                status = MatchStatus.COMPLETED,
                matchSummary = summary
            )
            repository.updateMatch(updatedMatch)
        }
    }
}
