package com.example.proyectofinal.data

import com.example.proyectofinal.data.local.dao.GameDao
import com.example.proyectofinal.data.local.entities.GameEntity
import com.example.proyectofinal.data.remote.api.GameApiService
import com.example.proyectofinal.domain.GameRepository
import com.example.proyectofinal.domain.model.Game
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepositoryImpl(
    private val dao: GameDao,
    private val api: GameApiService
) : GameRepository {

    override fun getGames(): Flow<List<Game>> = dao.getAllGames().map { entities ->
        entities.map { it.toDomain() }
    }

    override fun getFavoriteGames(): Flow<List<Game>> = dao.getFavoriteGames().map { entities ->
        entities.map { it.toDomain() }
    }

    override suspend fun refreshGames() {
        try {
            val remoteGames = api.getGames()
            dao.insertGames(remoteGames.map { dto ->
                GameEntity(
                    id = dto.id,
                    title = dto.title,
                    thumbnailUrl = dto.thumbnail,
                    shortDescription = dto.short_description,
                    genre = dto.genre,
                    platform = dto.platform,
                    publisher = dto.publisher,
                    releaseDate = dto.release_date
                    // isFavorite will default to false or we'd need to preserve it
                )
            })
        } catch (e: Exception) {
            // Handle error
        }
    }

    override suspend fun toggleFavorite(game: Game) {
        dao.updateGame(game.toEntity().copy(isFavorite = !game.isFavorite))
    }

    override suspend fun getGameById(id: Int): Game? {
        return dao.getGameById(id)?.toDomain()
    }

    suspend fun updateGameNote(gameId: Int, note: String) {
        val game = dao.getGameById(gameId)
        game?.let {
            dao.updateGame(it.copy(userNote = note))
        }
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
