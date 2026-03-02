package com.example.ticketbhawan.model

data class User(
    val email: String = "",
    val name: String = "",
    val phone: String = "",
    val profileImage: String = "",
    val isAdmin: Boolean = false,  // Added for admin access
    val createdAt: Long = 0L
) {
    constructor() : this(
        email = "",
        name = "",
        phone = "",
        profileImage = "",
        isAdmin = false,
        createdAt = 0L
    )
}
//test