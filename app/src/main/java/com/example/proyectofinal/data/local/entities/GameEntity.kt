package com.example.proyectofinal.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val thumbnailUrl: String,
    val shortDescription: String,
    val genre: String,
    val platform: String,
    val publisher: String,
    val releaseDate: String,
    val isFavorite: Boolean = false,
    val userNote: String? = null
)
