package com.example.proyectofinal.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectofinal.data.preferences.SettingsManager
import com.example.proyectofinal.domain.GameRepository
import com.example.proyectofinal.domain.model.Game
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GameViewModel(
    private val repository: GameRepository,
    private val settingsManager: SettingsManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    val isDarkMode: StateFlow<Boolean> = settingsManager.isDarkMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val favoriteGames: StateFlow<List<Game>> = repository.getFavoriteGames()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadGames()
    }

    private fun loadGames() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.getGames().collect { games ->
                if (games.isEmpty()) {
                    refreshGames()
                } else {
                    _uiState.update { 
                        it.copy(
                            games = games,
                            isLoading = false
                        ) 
                    }
                }
            }
        }
    }

    fun refreshGames() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                repository.refreshGames()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun toggleFavorite(game: Game) {
        viewModelScope.launch {
            repository.toggleFavorite(game)
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setDarkMode(enabled)
        }
    }

    fun updateGameNote(gameId: Int, note: String) {
        viewModelScope.launch {
            repository.updateGameNote(gameId, note)
        }
    }
}

data class GameUiState(
    val games: List<Game> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
