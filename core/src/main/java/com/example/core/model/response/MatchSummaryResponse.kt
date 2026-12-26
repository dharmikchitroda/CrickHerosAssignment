package com.example.core.model.response

import kotlinx.serialization.Serializable

@Serializable
data class MatchSummaryResponse(
    val id: Int,
    val teamA: String,
    val teamB: String,
    val score: String,
    val overs: String,
    val status: String
)
