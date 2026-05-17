package com.gramakalyana.sports.data.repository

import com.google.ai.client.generativeai.GenerativeModel
import com.gramakalyana.sports.data.model.Match
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiRepository @Inject constructor() {
    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = "YOUR_GEMINI_API_KEY" // User should replace this
    )

    suspend fun generateMatchSummary(match: Match, scoreInfo: String): String {
        val prompt = "Generate a short, exciting sports commentary summary for a ${match.sportType} match between ${match.teamAName} and ${match.teamBName}. Score details: $scoreInfo. Keep it under 100 words."
        return try {
            val response = generativeModel.generateContent(prompt)
            response.text ?: "Match completed! Great performance by both teams."
        } catch (e: Exception) {
            "Match concluded with ${match.result}"
        }
    }
}
