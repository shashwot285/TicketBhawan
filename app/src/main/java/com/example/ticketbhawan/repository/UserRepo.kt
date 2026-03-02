package com.example.ticketbhawan.repository

import com.example.ticketbhawan.model.User

interface UserRepo {
    suspend fun saveUser(user: User): Result<Boolean>
    suspend fun getUser(email: String): Result<User>
    suspend fun updateUser(user: User): Result<Boolean>
}
//test