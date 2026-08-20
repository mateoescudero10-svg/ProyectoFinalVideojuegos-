package com.example.proyectofinal.domain.model

data class Game(
    val id: Int,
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
