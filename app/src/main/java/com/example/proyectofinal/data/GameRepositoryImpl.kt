package com.example.proyectofinal.data

import com.example.proyectofinal.data.local.dao.GameDao
import com.example.proyectofinal.data.local.entities.GameEntity
import com.example.proyectofinal.data.preferences.SettingsDataSource
import com.example.proyectofinal.data.remote.api.GameApiService
import com.example.proyectofinal.domain.GameRepository
import com.example.proyectofinal.domain.model.Game
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepositoryImpl(
    private val dao: GameDao,
    private val api: GameApiService,
    private val settings: SettingsDataSource
) : GameRepository {

    override fun getGames(): Flow<List<Game>> = dao.getAllGames().map { entities ->
        entities.map { it.toDomain() }
    }

    override fun getFavoriteGames(): Flow<List<Game>> = dao.getFavoriteGames().map { entities ->
        entities.map { it.toDomain() }
    }

    override fun observeDarkMode(): Flow<Boolean> = settings.isDarkMode

    override suspend fun refreshGames() {
        val remoteGames = api.getGames()
        val localGames = dao.getGamesByIds(remoteGames.map { it.id }).associateBy { it.id }
        dao.insertGames(remoteGames.map { dto ->
                val local = localGames[dto.id]
                GameEntity(
                    id = dto.id,
                    title = dto.title,
                    thumbnailUrl = dto.thumbnail,
                    shortDescription = dto.short_description,
                    genre = dto.genre,
                    platform = dto.platform,
                    publisher = dto.publisher,
                    releaseDate = dto.release_date,
                    isFavorite = local?.isFavorite ?: false,
                    userNote = local?.userNote
                )
            })
    }

    override suspend fun toggleFavorite(game: Game) {
        dao.updateGame(game.toEntity().copy(isFavorite = !game.isFavorite))
    }

    override suspend fun getGameById(id: Int): Game? {
        return dao.getGameById(id)?.toDomain()
    }

    override suspend fun updateGameNote(gameId: Int, note: String) {
        val game = dao.getGameById(gameId)
        game?.let {
            dao.updateGame(it.copy(userNote = note.trim().ifBlank { null }))
        }
    }

    override suspend fun setDarkMode(enabled: Boolean) {
        settings.setDarkMode(enabled)
    }
}

// Mappers
fun GameEntity.toDomain() = Game(
    id = id,
    title = title,
    thumbnailUrl = thumbnailUrl,
    shortDescription = shortDescription,
    genre = genre,
    platform = platform,
    publisher = publisher,
    releaseDate = releaseDate,
    isFavorite = isFavorite,
    userNote = userNote
)

fun Game.toEntity() = GameEntity(
    id = id,
    title = title,
    thumbnailUrl = thumbnailUrl,
    shortDescription = shortDescription,
    genre = genre,
    platform = platform,
    publisher = publisher,
    releaseDate = releaseDate,
    isFavorite = isFavorite,
    userNote = userNote
)
