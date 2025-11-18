package com.crikstats.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crikstats.data.Player
import com.crikstats.data.PlayerRepository
import com.crikstats.data.PlayerUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PlayerStatsViewModel (
    private val repository: PlayerRepository
): ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState

    init {
        fetchPlayer()
    }

    private fun fetchPlayer() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)
            try {
                val p: Player = repository.getPlayer()
                _uiState.value = PlayerUiState(
                    name = p.name,
                    matches = p.matches,
                    average = p.average,
                    loading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    loading = false,
                    error = e.localizedMessage ?: "Unknown error"
                )
            }
        }
    }
}