package com.gramakalyana.sports.data.repository

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import com.gramakalyana.sports.data.model.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SportsRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val realtimeDb: FirebaseDatabase
) : SportsRepository {

    override fun getTournaments(): Flow<List<Tournament>> = callbackFlow {
        val subscription = firestore.collection("tournaments")
            .addSnapshotListener { snapshot, _ ->
                snapshot?.let {
                    trySend(it.toObjects(Tournament::class.java))
                }
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun createTournament(tournament: Tournament): Result<String> {
        return try {
            val docRef = firestore.collection("tournaments").add(tournament).await()
            val id = docRef.id
            firestore.collection("tournaments").document(id).update("tournamentId", id).await()
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateTournament(tournament: Tournament): Result<Unit> {
        return try {
            firestore.collection("tournaments").document(tournament.tournamentId).set(tournament).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteTournament(tournamentId: String): Result<Unit> {
        return try {
            firestore.collection("tournaments").document(tournamentId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getTeams(): Flow<List<Team>> = callbackFlow {
        val subscription = firestore.collection("teams")
            .addSnapshotListener { snapshot, _ ->
                snapshot?.let { trySend(it.toObjects(Team::class.java)) }
            }
        awaitClose { subscription.remove() }
    }

    override fun getTeamById(teamId: String): Flow<Team?> = callbackFlow {
        val subscription = firestore.collection("teams").document(teamId)
            .addSnapshotListener { snapshot, _ ->
                trySend(snapshot?.toObject(Team::class.java))
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun addTeam(team: Team): Result<String> {
        return try {
            val docRef = firestore.collection("teams").add(team).await()
            val id = docRef.id
            firestore.collection("teams").document(id).update("teamId", id).await()
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateTeam(team: Team): Result<Unit> {
        return try {
            firestore.collection("teams").document(team.teamId).set(team).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getPlayersByTeam(teamId: String): Flow<List<Player>> = callbackFlow {
        val subscription = firestore.collection("players")
            .whereEqualTo("teamId", teamId)
            .addSnapshotListener { snapshot, _ ->
                snapshot?.let { trySend(it.toObjects(Player::class.java)) }
            }
        awaitClose { subscription.remove() }
    }

    override fun getPlayerById(playerId: String): Flow<Player?> = callbackFlow {
        val subscription = firestore.collection("players").document(playerId)
            .addSnapshotListener { snapshot, _ ->
                trySend(snapshot?.toObject(Player::class.java))
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun addPlayer(player: Player): Result<String> {
        return try {
            val docRef = firestore.collection("players").add(player).await()
            val id = docRef.id
            firestore.collection("players").document(id).update("playerId", id).await()
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePlayer(player: Player): Result<Unit> {
        return try {
            firestore.collection("players").document(player.playerId).set(player).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getMatches(): Flow<List<Match>> = callbackFlow {
        val subscription = firestore.collection("matches")
            .addSnapshotListener { snapshot, _ ->
                snapshot?.let { trySend(it.toObjects(Match::class.java)) }
            }
        awaitClose { subscription.remove() }
    }

    override fun getMatchById(matchId: String): Flow<Match?> = callbackFlow {
        val subscription = firestore.collection("matches").document(matchId)
            .addSnapshotListener { snapshot, _ ->
                trySend(snapshot?.toObject(Match::class.java))
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun scheduleMatch(match: Match): Result<String> {
        return try {
            val docRef = firestore.collection("matches").add(match).await()
            val id = docRef.id
            firestore.collection("matches").document(id).update("matchId", id).await()
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateMatchStatus(matchId: String, status: MatchStatus): Result<Unit> {
        return try {
            firestore.collection("matches").document(matchId).update("status", status).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateMatch(match: Match): Result<Unit> {
        return try {
            firestore.collection("matches").document(match.matchId).set(match).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCricketScore(matchId: String): Flow<CricketScore?> = callbackFlow {
        val ref = realtimeDb.getReference("scores/cricket/$matchId")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.getValue(CricketScore::class.java))
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    override fun getKabaddiScore(matchId: String): Flow<KabaddiScore?> = callbackFlow {
        val ref = realtimeDb.getReference("scores/kabaddi/$matchId")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.getValue(KabaddiScore::class.java))
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    override fun getVolleyballScore(matchId: String): Flow<VolleyballScore?> = callbackFlow {
        val ref = realtimeDb.getReference("scores/volleyball/$matchId")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.getValue(VolleyballScore::class.java))
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    override suspend fun updateCricketScore(score: CricketScore): Result<Unit> {
        return try {
            realtimeDb.getReference("scores/cricket/${score.matchId}").setValue(score).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateKabaddiScore(score: KabaddiScore): Result<Unit> {
        return try {
            realtimeDb.getReference("scores/kabaddi/${score.matchId}").setValue(score).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateVolleyballScore(score: VolleyballScore): Result<Unit> {
        return try {
            realtimeDb.getReference("scores/volleyball/${score.matchId}").setValue(score).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
