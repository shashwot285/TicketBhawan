package com.example.ticketbhawan.repository

import com.example.ticketbhawan.model.User
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

class UserRepoImpl : UserRepo {
    private val database = FirebaseDatabase.getInstance()
    private val usersRef = database.getReference("users")

    override suspend fun saveUser(user: User): Result<Boolean> {
        return try {
            // Document ID = email with dots replaced (RTDB doesn't allow dots in keys)
            val key = user.email.replace(".", ",")
            usersRef.child(key).setValue(user).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUser(email: String): Result<User> {
        return try {
            val key = email.replace(".", ",")
            val snapshot = usersRef.child(key).get().await()
            val user = snapshot.getValue(User::class.java)
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("User not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
//test
    override suspend fun updateUser(user: User): Result<Boolean> {
        return try {
            val key = user.email.replace(".", ",")
            usersRef.child(key).setValue(user).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}