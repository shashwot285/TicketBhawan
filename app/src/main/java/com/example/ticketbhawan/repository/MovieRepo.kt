package com.example.ticketbhawan.repository

import com.example.ticketbhawan.model.Movie

interface MovieRepo {
    suspend fun getAllMovies(): Result<List<Movie>>
    suspend fun getMovieById(id: String): Result<Movie>
    suspend fun getMoviesByGenre(genre: String): Result<List<Movie>>
    suspend fun searchMovies(query: String): Result<List<Movie>>
}
//test