package com.example.core.model.ui

data class BattingRowUi(
    val name: String,
    val runs: Int,
    val balls: Int,
    val strikeRate: String
)

data class BowlingRowUi(
    val name: String,
    val overs: String,
    val wickets: Int,
    val economy: String
)

data class MatchDetailUi(
    val id: Int,
    val teamA: String,
    val teamB: String,
    val result: String,
    val totalScore: String,
    val overs: String,
    val battingRows: List<BattingRowUi>,
    val bowlingRows: List<BowlingRowUi>
)
