package com.example.proyectofinal.domain

import com.example.proyectofinal.domain.model.Game
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    fun getGames(): Flow<List<Game>>
    fun getFavoriteGames(): Flow<List<Game>>
    fun observeDarkMode(): Flow<Boolean>
    suspend fun refreshGames()
    suspend fun toggleFavorite(game: Game)
    suspend fun getGameById(id: Int): Game?
    suspend fun updateGameNote(gameId: Int, note: String)
    suspend fun setDarkMode(enabled: Boolean)
}
