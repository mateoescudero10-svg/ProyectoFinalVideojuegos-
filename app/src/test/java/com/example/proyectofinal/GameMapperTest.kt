package com.example.proyectofinal

import com.example.proyectofinal.data.local.entities.GameEntity
import com.example.proyectofinal.data.toDomain
import com.example.proyectofinal.data.toEntity
import com.example.proyectofinal.domain.model.Game
import org.junit.Assert.assertEquals
import org.junit.Test

class GameMapperTest {
    @Test
    fun entityToDomain_preservesUserData() {
        val entity = GameEntity(
            id = 7,
            title = "Test Game",
            thumbnailUrl = "https://example.com/game.jpg",
            shortDescription = "Description",
            genre = "RPG",
            platform = "PC",
            publisher = "Publisher",
            releaseDate = "2026-01-01",
            isFavorite = true,
            userNote = "My review"
        )

        assertEquals(entity, entity.toDomain().toEntity())
    }

    @Test
    fun domainToEntity_preservesCatalogData() {
        val game = Game(
            id = 12,
            title = "Another Game",
            thumbnailUrl = "https://example.com/another.jpg",
            shortDescription = "Description",
            genre = "Strategy",
            platform = "Web",
            publisher = "Studio",
            releaseDate = "2025-05-10"
        )

        assertEquals(game, game.toEntity().toDomain())
    }
}
