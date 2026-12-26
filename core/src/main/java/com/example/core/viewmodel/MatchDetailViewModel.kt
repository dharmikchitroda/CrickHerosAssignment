package com.example.core.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.MatchRepository
import com.example.core.model.response.MatchDetailResponse
import com.example.core.model.ui.BattingRowUi
import com.example.core.model.ui.BowlingRowUi
import com.example.core.model.ui.MatchDetailUi
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface MatchDetailUiState {
    data object Idle : MatchDetailUiState
    data object Loading : MatchDetailUiState
    data class Success(val detail: MatchDetailUi) : MatchDetailUiState
    data object Unavailable : MatchDetailUiState
    data class Error(val message: String) : MatchDetailUiState
}

class MatchDetailViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = MatchRepository(application.applicationContext)

    private val _uiState = MutableStateFlow<MatchDetailUiState>(MatchDetailUiState.Idle)
    val uiState: StateFlow<MatchDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var loadedMatchId: Int? = null

    fun loadMatchDetail(matchId: Int) {
        val sameMatch = loadedMatchId == matchId
        val hasError = _uiState.value is MatchDetailUiState.Error

        // Same match already loaded and no erro? No need to load again.
        if (sameMatch && !hasError) return

        loadedMatchId = matchId
        loadJob?.cancel() // old is runing so cancel it

        loadJob = viewModelScope.launch {
            _uiState.value = MatchDetailUiState.Loading

            try {
                delay(500L)

                val response = repository.getMatchDetail(matchId)

                if (response == null) {
                    _uiState.value = MatchDetailUiState.Unavailable
                } else {
                    val detail = response.toUiModel()
                    _uiState.value = MatchDetailUiState.Success(detail)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = MatchDetailUiState.Error(
                    e.message ?: "Failed to load match details"
                )
            }
        }
    }

    // for converting response data to UI data
    private fun MatchDetailResponse.toUiModel(): MatchDetailUi {

        val battingRows = batting.map { entry ->
            BattingRowUi(
                name = entry.name,
                runs = entry.runs,
                balls = entry.balls,
                strikeRate = calculateStrikeRate(entry.runs, entry.balls)
            )
        }

        val bowlingRows = bowling.map { entry ->
            BowlingRowUi(
                name = entry.name,
                overs = formatOvers(entry.overs),
                wickets = entry.wickets,
                economy = calculateEconomy(entry.runs, entry.overs)
            )
        }

        // final overall counted
        return MatchDetailUi(
            id = id,
            teamA = teamA,
            teamB = teamB,
            result = result,
            totalScore = totalScore,
            overs = overs,
            battingRows = battingRows,
            bowlingRows = bowlingRows
        )
    }

     fun calculateStrikeRate(runs: Int, balls: Int): String {

        if (balls <= 0) return "0.0"

        val sr = (runs.toDouble() / balls.toDouble()) * 100.0

        return String.format(Locale.US, "%.1f", sr) // after . point one take only
    }

     fun oversToBalls(overs: Double): Int {

         if (overs <= 0.0) return 0

         val wholeOvers = overs.toInt()
         val balls = ((overs - wholeOvers) * 10).roundToInt()

         return (wholeOvers * 6) + balls
    }

     fun calculateEconomy(runsConceded: Int, overs: Double): String {
        val totalBalls = oversToBalls(overs)
        if (totalBalls <= 0) return "0.00"
        val economy = (runsConceded.toDouble() * 6.0) / totalBalls.toDouble()

        return String.format(Locale.US, "%.2f", economy)
    }

    private fun formatOvers(overs: Double): String {

        val wholeOvers = overs.toInt()
        val balls = ((overs - wholeOvers) * 10).roundToInt()

        if (balls == 0) {
            return wholeOvers.toString()
        }

        return "$wholeOvers.$balls"
    }
}
