package com.example.ticketbhawan.model

data class Ticket(
    val id: String = "",
    val movieId: String = "",
    val movieTitle: String = "",
    val moviePoster: String = "",
    val userEmail: String = "",
    val numberOfTickets: Int = 0,
    val showTime: String = "",
    val bookingDate: Long = 0L,
    val totalPrice: Double = 0.0,
    val status: String = "CONFIRMED"
) {
    constructor() : this(
        id = "",
        movieId = "",
        movieTitle = "",
        moviePoster = "",
        userEmail = "",
        numberOfTickets = 0,
        showTime = "",
        bookingDate = 0L,
        totalPrice = 0.0,
        status = "CONFIRMED"
    )
}
//test