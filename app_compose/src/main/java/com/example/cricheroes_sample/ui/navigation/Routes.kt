package com.example.cricheroes_sample.ui.navigation

import kotlinx.serialization.Serializable


sealed interface Routes {
    @Serializable
    data object Splash : Routes

    @Serializable
    data object Main : Routes

    @Serializable
    data class MatchDetail(val matchId: Int) : Routes
}