package com.example.ticketbhawan

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ticketbhawan.model.Ticket
import com.example.ticketbhawan.ui.theme.TicketBhawanTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

class MyBookingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TicketBhawanTheme {
                MyBookingsScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyBookingsScreen() {
    val context = LocalContext.current
    val database = FirebaseDatabase.getInstance()
    val ticketsRef = database.getReference("tickets")
    val auth = FirebaseAuth.getInstance()
    val scope = rememberCoroutineScope()

    var bookings by remember { mutableStateOf<List<Ticket>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val currentUserEmail = auth.currentUser?.email ?: ""

    fun loadBookings() {
        ticketsRef.get()
            .addOnSuccessListener { snapshot ->
                val list = mutableListOf<Ticket>()
                snapshot.children.forEach { child ->
                    val ticket = child.getValue(Ticket::class.java)
                    // Only show CONFIRMED bookings — cancelled ones are deleted from DB anyway
                    if (ticket != null && ticket.userEmail == currentUserEmail && ticket.status != "CANCELLED") {
                        list.add(ticket.copy(id = child.key ?: ""))
                    }
                }
                bookings = list.sortedByDescending { it.bookingDate }
                isLoading = false
            }
            .addOnFailureListener {
                isLoading = false
                Toast.makeText(context, "Failed to load bookings", Toast.LENGTH_SHORT).show()
            }
    }

    LaunchedEffect(Unit) {
        if (currentUserEmail.isNotEmpty()) loadBookings()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "My Bookings",
                        fontFamily = FontFamily.Serif,
                        color = Color(0xFFF0EAD8)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { (context as? ComponentActivity)?.finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color(0xFFF0EAD8))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2A1F0A))
            )
        },
        containerColor = Color(0xFFF0EAD8)
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF8B6914))
            }
        } else if (bookings.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎫", fontSize = 60.sp)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "No bookings yet",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = Color(0xFF2A1F0A)
                    )
                    Text(
                        "Book a movie to see it here!",
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        color = Color(0xFF2A1F0A).copy(alpha = 0.5f)
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(padding)
            ) {
                items(bookings) { booking ->
                    BookingCard(
                        booking = booking,
                        onCancelClick = {
                            scope.launch {
                                try {
                                    // Step 1: Delete ticket completely from database
                                    ticketsRef.child(booking.id).removeValue().await()

                                    // Step 2: Restore seats and decrease booked count on the movie
                                    val moviesRef = database.getReference("movies")
                                    val movieSnapshot = moviesRef.child(booking.movieId).get().await()
                                    val currentSeats = movieSnapshot.child("availableSeats").getValue(Int::class.java) ?: 0
                                    val currentBooked = movieSnapshot.child("totalBookedTickets").getValue(Int::class.java) ?: 0

                                    moviesRef.child(booking.movieId).updateChildren(
                                        mapOf(
                                            "availableSeats" to (currentSeats + booking.numberOfTickets),
                                            "totalBookedTickets" to maxOf(0, currentBooked - booking.numberOfTickets)
                                        )
                                    ).await()

                                    Toast.makeText(context, "Booking cancelled", Toast.LENGTH_SHORT).show()
                                    loadBookings()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Failed to cancel: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BookingCard(booking: Ticket, onCancelClick: () -> Unit) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    val bookingDateStr = dateFormat.format(Date(booking.bookingDate))
//test
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F3E6))
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            AsyncImage(
                model = booking.moviePoster.ifEmpty { "https://via.placeholder.com/100x150?text=Movie" },
                contentDescription = booking.movieTitle,
                modifier = Modifier.width(80.dp).height(120.dp).clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = booking.movieTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = Color(0xFF2A1F0A),
                    maxLines = 2
                )
                Spacer(Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ConfirmationNumber,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color(0xFF2A1F0A).copy(alpha = 0.5f)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${booking.numberOfTickets} ticket(s)",
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Serif,
                        color = Color(0xFF2A1F0A).copy(alpha = 0.6f)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color(0xFF2A1F0A).copy(alpha = 0.5f)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = booking.showTime,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Serif,
                        color = Color(0xFF2A1F0A).copy(alpha = 0.6f)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = bookingDateStr,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    color = Color(0xFF2A1F0A).copy(alpha = 0.45f)
                )
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rs. ${booking.totalPrice}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = Color(0xFF8B6914)
                    )
                    TextButton(
                        onClick = onCancelClick,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF8B1A1A))
                    ) {
                        Text("Cancel", fontSize = 12.sp, fontFamily = FontFamily.Serif)
                    }
                }
            }
        }
    }
}