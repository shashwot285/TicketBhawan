package com.example.ticketbhawan.model

data class Movie(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val genre: String = "",
    val duration: Int = 0,
    val rating: Double = 0.0,
    val releaseDate: String = "",
    val posterUrl: String = "",
    val price: Double = 0.0,
    val availableSeats: Int = 0,
    val showTimes: List<String> = emptyList(),
    val isActive: Boolean = true,
    val totalBookedTickets: Int = 0   // ✅ tracks total bookings shown on home
) {
    constructor() : this(
        id = "",
        title = "",
        description = "",
        genre = "",
        duration = 0,
        rating = 0.0,
        releaseDate = "",
        posterUrl = "",
        price = 0.0,
        availableSeats = 0,
        showTimes = emptyList(),
        isActive = true,
        totalBookedTickets = 0
    )
}
//test