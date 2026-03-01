package com.example.ticketbhawan

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ticketbhawan.model.Movie
import com.example.ticketbhawan.model.Ticket
import com.example.ticketbhawan.ui.theme.TicketBhawanTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ViewMoviesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TicketBhawanTheme {
                ViewMoviesScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewMoviesScreen() {
    val context = LocalContext.current
    val database = FirebaseDatabase.getInstance()
    val moviesRef = database.getReference("movies")
    val ticketsRef = database.getReference("tickets")
    val auth = FirebaseAuth.getInstance()
    val scope = rememberCoroutineScope()

    var movies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedMovie by remember { mutableStateOf<Movie?>(null) }
    var showBookingDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        moviesRef.get()
            .addOnSuccessListener { snapshot ->
                val list = mutableListOf<Movie>()
                snapshot.children.forEach { child ->
                    val movie = child.getValue(Movie::class.java)
                    if (movie != null && movie.isActive) {
                        list.add(movie.copy(id = child.key ?: ""))
                    }
                }
                movies = list
                isLoading = false
            }
            .addOnFailureListener {
                isLoading = false
                Toast.makeText(context, "Failed to load movies", Toast.LENGTH_SHORT).show()
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Browse Movies", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { (context as? ComponentActivity)?.finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1a1a2e))
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFFe94560))
            }
        } else if (movies.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎬", fontSize = 60.sp)
                    Spacer(Modifier.height(16.dp))
                    Text("No movies available", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Check back later!", fontSize = 14.sp, color = Color.Gray)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(padding)
            ) {
                items(movies) { movie ->
                    MovieCard(
                        movie = movie,
                        onBookClick = {
                            selectedMovie = movie
                            showBookingDialog = true
                        }
                    )
                }
            }
        }
    }

    if (showBookingDialog && selectedMovie != null) {
        BookingDialog(
            movie = selectedMovie!!,
            onDismiss = { showBookingDialog = false },
            onConfirm = { numberOfTickets ->
                scope.launch {
                    try {
                        val currentUser = auth.currentUser
                        val ticket = Ticket(
                            movieId = selectedMovie!!.id,
                            movieTitle = selectedMovie!!.title,
                            moviePoster = selectedMovie!!.posterUrl,
                            userEmail = currentUser?.email ?: "",
                            numberOfTickets = numberOfTickets,
                            showTime = selectedMovie!!.showTimes.firstOrNull() ?: "TBA",
                            bookingDate = System.currentTimeMillis(),
                            totalPrice = selectedMovie!!.price * numberOfTickets,
                            status = "CONFIRMED"
                        )

                        // Save ticket with auto-generated key
                        val newTicketRef = ticketsRef.push()
                        val ticketWithId = ticket.copy(id = newTicketRef.key ?: "")
                        newTicketRef.setValue(ticketWithId).await()

                        // ✅ Update movie: decrement seats, increment booked count
                        val newSeats = selectedMovie!!.availableSeats - numberOfTickets
                        val newBooked = selectedMovie!!.totalBookedTickets + numberOfTickets
                        moviesRef.child(selectedMovie!!.id)
                            .updateChildren(
                                mapOf(
                                    "availableSeats" to newSeats,
                                    "totalBookedTickets" to newBooked
                                )
                            ).await()

                        // Refresh movie list so counter updates on screen
                        moviesRef.get().addOnSuccessListener { snapshot ->
                            val list = mutableListOf<Movie>()
                            snapshot.children.forEach { child ->
                                val movie = child.getValue(Movie::class.java)
                                if (movie != null && movie.isActive) {
                                    list.add(movie.copy(id = child.key ?: ""))
                                }
                            }
                            movies = list
                        }

                        Toast.makeText(context, "Booking confirmed! 🎉", Toast.LENGTH_SHORT).show()
                        showBookingDialog = false
                    } catch (e: Exception) {
                        Toast.makeText(context, "Booking failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
}

@Composable
fun MovieCard(movie: Movie, onBookClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().height(320.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            AsyncImage(
                model = movie.posterUrl.ifEmpty { "https://via.placeholder.com/300x450?text=${movie.title}" },
                contentDescription = movie.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(10.dp)) {
                Text(text = movie.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(text = "${movie.genre} • ${movie.duration}min", fontSize = 11.sp, color = Color.Gray)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "⭐ ${movie.rating}", fontSize = 11.sp, color = Color(0xFFFFD700))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "🎟 ${movie.totalBookedTickets} booked",
                        fontSize = 11.sp,
                        color = Color(0xFFe94560),
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(text = "Rs. ${movie.price}/ticket", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFe94560))
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = onBookClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFe94560)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(vertical = 6.dp),
                    enabled = movie.availableSeats > 0
                ) {
                    Text(if (movie.availableSeats > 0) "Book Now" else "Sold Out", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun BookingDialog(movie: Movie, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    var numberOfTickets by remember { mutableIntStateOf(1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Book: ${movie.title}", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Select number of tickets:")
                Spacer(Modifier.height(16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = { if (numberOfTickets > 1) numberOfTickets-- }) {
                        Icon(Icons.Default.KeyboardArrowDown, "Decrease")
                    }
                    Text(text = numberOfTickets.toString(), fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 24.dp))
                    IconButton(onClick = { if (numberOfTickets < movie.availableSeats && numberOfTickets < 10) numberOfTickets++ }) {
                        Icon(Icons.Default.KeyboardArrowUp, "Increase")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(text = "Total: Rs. ${movie.price * numberOfTickets}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFe94560))
                if (movie.showTimes.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(text = "Show Time: ${movie.showTimes.firstOrNull() ?: "TBA"}", fontSize = 14.sp, color = Color.Gray)
                }
                Spacer(Modifier.height(4.dp))
                Text(text = "Seats available: ${movie.availableSeats}", fontSize = 12.sp, color = Color.Gray)
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(numberOfTickets) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFe94560))) {
                Text("Confirm Booking")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}