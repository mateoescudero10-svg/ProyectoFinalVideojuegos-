package com.example.proyectofinal.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectofinal.domain.GameRepository
import com.example.proyectofinal.domain.model.Game
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GameViewModel(
    private val repository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    val isDarkMode: StateFlow<Boolean> = repository.observeDarkMode()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val favoriteGames: StateFlow<List<Game>> = repository.getFavoriteGames()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        observeGames()
        refreshGames()
    }

    private fun observeGames() {
        viewModelScope.launch {
            repository.getGames().collect { games ->
                _uiState.update { it.copy(games = games) }
            }
        }
    }

    fun refreshGames() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                repository.refreshGames()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = e.message ?: "No se pudo conectar con el servidor")
                }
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
            repository.setDarkMode(enabled)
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
