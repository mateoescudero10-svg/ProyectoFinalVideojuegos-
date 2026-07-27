package com.example.proyectofinal.data.remote.api

import retrofit2.http.GET
import retrofit2.http.Query

interface GameApiService {
    @GET("games")
    suspend fun getGames(): List<GameDto>

    @GET("game")
    suspend fun getGameDetails(@Query("id") id: Int): GameDetailDto
}

data class GameDto(
    val id: Int,
    val title: String,
    val thumbnail: String,
    val short_description: String,
    val genre: String,
    val platform: String,
    val publisher: String,
    val release_date: String
)

data class GameDetailDto(
    val id: Int,
    val title: String,
    val thumbnail: String,
    val status: String,
    val short_description: String,
    val description: String,
    val game_url: String,
    val genre: String,
    val platform: String,
    val publisher: String,
    val developer: String,
    val release_date: String,
    val minimum_system_requirements: SystemRequirementsDto?
)

data class SystemRequirementsDto(
    val os: String?,
    val processor: String?,
    val memory: String?,
    val graphics: String?,
    val storage: String?
)
