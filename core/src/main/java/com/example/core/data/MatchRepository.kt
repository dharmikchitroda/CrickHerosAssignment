package com.example.core.data

import android.content.Context
import com.example.core.model.response.MatchDetailResponse
import com.example.core.model.response.MatchSummaryResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class MatchRepository(context: Context) {

    // here given json we have tp manualy parse json deserialization -> db obj , usuallly that works automate in Gson
    private val appContext = context.applicationContext
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getMatches(): List<MatchSummaryResponse> = withContext(Dispatchers.IO) {
        val rawJson = appContext.assets.open("match_list.json")
            .bufferedReader()
            .use { it.readText() } // auto close after use

        json.decodeFromString(rawJson) // final obj
    }

    // work only match id 1 other return null
    suspend fun getMatchDetail(matchId: Int): MatchDetailResponse? = withContext(Dispatchers.IO) {
        if (matchId != 1) return@withContext null

        val rawJson = appContext.assets.open("match_detail.json")
            .bufferedReader()
            .use { it.readText() }
        json.decodeFromString(rawJson)
    }
}
