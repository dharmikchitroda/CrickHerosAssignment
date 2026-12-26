package com.example.core.model.response

import kotlinx.serialization.Serializable

@Serializable
data class MatchDetailResponse(
    val id: Int,
    val teamA: String,
    val teamB: String,
    val result: String,
    val totalScore: String,
    val overs: String,
    val batting: List<BattingEntry> = emptyList(),
    val bowling: List<BowlingEntry> = emptyList()
)

@Serializable
data class BattingEntry(
    val name: String,
    val runs: Int,
    val balls: Int,
    val fours: Int = 0,
    val sixes: Int = 0
)

@Serializable
data class BowlingEntry(
    val name: String,
    val overs: Double,
    val maidens: Int = 0,
    val runs: Int,
    val wickets: Int
)
