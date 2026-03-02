package com.example.ticketbhawan.repository

import com.example.ticketbhawan.model.Ticket

interface TicketRepo {
    suspend fun bookTicket(ticket: Ticket): Result<String>
    suspend fun getMyTickets(userEmail: String): Result<List<Ticket>>
    suspend fun getTicketById(id: String): Result<Ticket>
    suspend fun cancelTicket(id: String): Result<Boolean>
}
//test