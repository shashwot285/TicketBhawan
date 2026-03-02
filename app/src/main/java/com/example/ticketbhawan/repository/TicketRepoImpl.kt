package com.example.ticketbhawan.repository

import com.example.ticketbhawan.model.Ticket
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

class TicketRepoImpl : TicketRepo {
    private val database = FirebaseDatabase.getInstance()
    private val ticketsRef = database.getReference("tickets")

    override suspend fun bookTicket(ticket: Ticket): Result<String> {
        return try {
            val newRef = ticketsRef.push()
            val ticketWithId = ticket.copy(id = newRef.key ?: "")
            newRef.setValue(ticketWithId).await()
            Result.success(newRef.key ?: "")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMyTickets(userEmail: String): Result<List<Ticket>> {
        return try {
            val snapshot = ticketsRef.get().await()
            val tickets = mutableListOf<Ticket>()
            snapshot.children.forEach { child ->
                val ticket = child.getValue(Ticket::class.java)
                if (ticket != null && ticket.userEmail == userEmail) {
                    tickets.add(ticket.copy(id = child.key ?: ""))
                }
            }
            // Sort by bookingDate descending
            tickets.sortByDescending { it.bookingDate }
            Result.success(tickets)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTicketById(id: String): Result<Ticket> {
        return try {
            val snapshot = ticketsRef.child(id).get().await()
            val ticket = snapshot.getValue(Ticket::class.java)?.copy(id = snapshot.key ?: "")
            if (ticket != null) {
                Result.success(ticket)
            } else {
                Result.failure(Exception("Ticket not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
//test
    override suspend fun cancelTicket(id: String): Result<Boolean> {
        return try {
            ticketsRef.child(id).child("status").setValue("CANCELLED").await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}