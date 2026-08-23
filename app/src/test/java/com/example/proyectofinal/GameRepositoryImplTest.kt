package com.example.proyectofinal

import com.example.proyectofinal.data.GameRepositoryImpl
import com.example.proyectofinal.data.local.dao.GameDao
import com.example.proyectofinal.data.local.entities.GameEntity
import com.example.proyectofinal.data.preferences.SettingsDataSource
import com.example.proyectofinal.data.remote.api.GameApiService
import com.example.proyectofinal.data.remote.api.GameDetailDto
import com.example.proyectofinal.data.remote.api.GameDto
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameRepositoryImplTest {
    @Test
    fun refreshGames_preservesFavoriteAndReview() = runBlocking {
        val localGame = gameEntity(isFavorite = true, userNote = "Excelente")
        val dao = FakeGameDao(mutableListOf(localGame))
        val repository = GameRepositoryImpl(
            dao = dao,
            api = FakeGameApi(listOf(gameDto(title = "Título actualizado"))),
            settings = FakeSettings()
        )

        repository.refreshGames()

        val saved = dao.savedGames.single()
        assertEquals("Título actualizado", saved.title)
        assertTrue(saved.isFavorite)
        assertEquals("Excelente", saved.userNote)
    }

    @Test
    fun refreshGames_propagatesNetworkError() = runBlocking {
        val repository = GameRepositoryImpl(
            dao = FakeGameDao(),
            api = object : FakeGameApi() {
                override suspend fun getGames(): List<GameDto> = throw IOException("Sin conexión")
            },
            settings = FakeSettings()
        )

        val error = runCatching { repository.refreshGames() }.exceptionOrNull()

        assertTrue(error is IOException)
        assertEquals("Sin conexión", error?.message)
    }
}

private open class FakeGameApi(
    private val games: List<GameDto> = emptyList()
) : GameApiService {
    override suspend fun getGames(): List<GameDto> = games

    override suspend fun getGameDetails(id: Int): GameDetailDto =
        error("Detalle remoto no usado en esta prueba")
}

private class FakeSettings : SettingsDataSource {
    private val darkMode = MutableStateFlow(false)
    override val isDarkMode: Flow<Boolean> = darkMode

    override suspend fun setDarkMode(enabled: Boolean) {
        darkMode.value = enabled
    }
}

private class FakeGameDao(
    initialGames: MutableList<GameEntity> = mutableListOf()
) : GameDao {
    private val games = initialGames
    private val gamesFlow = MutableStateFlow(games.toList())
    val savedGames: List<GameEntity> get() = games.toList()

    override fun getAllGames(): Flow<List<GameEntity>> = gamesFlow
    override fun getFavoriteGames(): Flow<List<GameEntity>> =
        MutableStateFlow(games.filter { it.isFavorite })

    override suspend fun getGamesByIds(ids: List<Int>): List<GameEntity> =
        games.filter { it.id in ids }

    override suspend fun insertGames(games: List<GameEntity>) {
        games.forEach { incoming ->
            this.games.removeAll { it.id == incoming.id }
            this.games.add(incoming)
        }
        gamesFlow.value = this.games.toList()
    }

    override suspend fun updateGame(game: GameEntity) {
        games.removeAll { it.id == game.id }
        games.add(game)
        gamesFlow.value = games.toList()
    }

    override suspend fun deleteGame(game: GameEntity) {
        games.removeAll { it.id == game.id }
        gamesFlow.value = games.toList()
    }

    override suspend fun getGameById(id: Int): GameEntity? = games.find { it.id == id }
}

private fun gameEntity(
    isFavorite: Boolean = false,
    userNote: String? = null
) = GameEntity(
    id = 1,
    title = "Juego local",
    thumbnailUrl = "https://example.com/game.jpg",
    shortDescription = "Descripción local",
    genre = "RPG",
    platform = "PC",
    publisher = "Publisher",
    releaseDate = "2025-01-01",
    isFavorite = isFavorite,
    userNote = userNote
)

private fun gameDto(title: String) = GameDto(
    id = 1,
    title = title,
    thumbnail = "https://example.com/remote.jpg",
    short_description = "Descripción remota",
    genre = "Action",
    platform = "PC",
    publisher = "New publisher",
    release_date = "2026-01-01"
)
