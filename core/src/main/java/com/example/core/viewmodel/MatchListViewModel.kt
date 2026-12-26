package com.example.core.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.MatchRepository
import com.example.core.model.response.MatchSummaryResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// here i didnt made reusable uistate becuase small code , usaully we can make resuble uistate with genric type
sealed interface MatchListUiState {
    data object Idle : MatchListUiState
    data object Loading : MatchListUiState
    data class Success(val matches: List<MatchSummaryResponse>) : MatchListUiState
    data object Empty : MatchListUiState // load sucess fully return empty
    data class Error(val message: String) : MatchListUiState
}

class MatchListViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = MatchRepository(application.applicationContext)

    private val _uiState = MutableStateFlow<MatchListUiState>(MatchListUiState.Idle)
    val uiState: StateFlow<MatchListUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadMatches()
    }

    fun loadMatches() {
        if (loadJob?.isActive == true) return // also working return prevent double api calling (here sample)

        // start a coruotine just return job
        loadJob = viewModelScope.launch {
            _uiState.value = MatchListUiState.Loading
            try {
                delay(500L) // fake api calling
                val matches = repository.getMatches()
                _uiState.value = if (matches.isEmpty()) {
                    MatchListUiState.Empty
                } else {
                    MatchListUiState.Success(matches)
                }
            } catch (e: CancellationException) {  // must be call always silent canel croutine any time so we throw erro
                throw e
            } catch (e: Exception) {
                _uiState.value = MatchListUiState.Error(e.message ?: "Failed to load data")
            }
        }
    }

    fun retry() {
        loadMatches()
    }

    // just set for testing forcfuly setup emty
    fun showEmptyState() {
        loadJob?.cancel()
        _uiState.value = MatchListUiState.Empty
    }
    // just set for testing forcfuly setup Error
    fun showErrorState() {
        loadJob?.cancel()
        _uiState.value = MatchListUiState.Error("Failed to load data")
    }
}
