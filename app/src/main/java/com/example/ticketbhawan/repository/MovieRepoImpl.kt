package com.example.ticketbhawan.repository

import com.example.ticketbhawan.model.Movie
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

class MovieRepoImpl : MovieRepo {
    private val database = FirebaseDatabase.getInstance()
    private val moviesRef = database.getReference("movies")

    override suspend fun getAllMovies(): Result<List<Movie>> {
        return try {
            val snapshot = moviesRef.get().await()
            val movies = mutableListOf<Movie>()
            snapshot.children.forEach { child ->
                val movie = child.getValue(Movie::class.java)
                if (movie != null && movie.isActive) {
                    movies.add(movie.copy(id = child.key ?: ""))
                }
            }
            Result.success(movies)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMovieById(id: String): Result<Movie> {
        return try {
            val snapshot = moviesRef.child(id).get().await()
            val movie = snapshot.getValue(Movie::class.java)?.copy(id = snapshot.key ?: "")
            if (movie != null) {
                Result.success(movie)
            } else {
                Result.failure(Exception("Movie not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMoviesByGenre(genre: String): Result<List<Movie>> {
        return try {
            val snapshot = moviesRef.get().await()
            val movies = mutableListOf<Movie>()
            snapshot.children.forEach { child ->
                val movie = child.getValue(Movie::class.java)
                if (movie != null && movie.genre == genre && movie.isActive) {
                    movies.add(movie.copy(id = child.key ?: ""))
                }
            }
            Result.success(movies)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun searchMovies(query: String): Result<List<Movie>> {
        return try {
            val snapshot = moviesRef.get().await()
            val movies = mutableListOf<Movie>()
            snapshot.children.forEach { child ->
                val movie = child.getValue(Movie::class.java)
                if (movie != null && movie.isActive &&
                    (movie.title.contains(query, ignoreCase = true) ||
                            movie.genre.contains(query, ignoreCase = true))
                ) {
                    movies.add(movie.copy(id = child.key ?: ""))
                }
            }
            Result.success(movies)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
//test