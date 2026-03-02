package com.example.ticketbhawan

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.ticketbhawan.model.Movie
import com.example.ticketbhawan.ui.theme.TicketBhawanTheme
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AdminActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TicketBhawanTheme {
                AdminScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen() {
    val context = LocalContext.current
    val database = FirebaseDatabase.getInstance()
    val moviesRef = database.getReference("movies")
    val scope = rememberCoroutineScope()

    var movies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showAddDialog by remember { mutableStateOf(false) }
    var movieToEdit by remember { mutableStateOf<Movie?>(null) }
    var showDeleteConfirm by remember { mutableStateOf<Movie?>(null) }
// test
    fun loadMovies() {
        moviesRef.get()
            .addOnSuccessListener { snapshot ->
                val list = mutableListOf<Movie>()
                snapshot.children.forEach { child ->
                    val movie = child.getValue(Movie::class.java)
                    if (movie != null) {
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

    LaunchedEffect(Unit) { loadMovies() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Admin Panel",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF0EAD8)
                        )
                        Text(
                            "Manage Movies",
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            color = Color(0xFFF0EAD8).copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { (context as? ComponentActivity)?.finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color(0xFFF0EAD8))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2A1F0A))
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFF2A1F0A),
                contentColor = Color(0xFFF0EAD8)
            ) {
                Icon(Icons.Default.Add, "Add Movie")
            }
        },
        containerColor = Color(0xFFF0EAD8)
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF8B6914))
            }
        } else if (movies.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎬", fontSize = 60.sp)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "No movies yet",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = Color(0xFF2A1F0A)
                    )
                    Text(
                        "Tap + to add a movie",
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
                items(movies) { movie ->
                    AdminMovieCard(
                        movie = movie,
                        onEditClick = { movieToEdit = movie },
                        onDeleteClick = { showDeleteConfirm = movie }
                    )
                }
            }
        }
    }

    // Add Movie Dialog
    if (showAddDialog) {
        MovieFormDialog(
            title = "Add New Movie",
            initialMovie = null,
            onDismiss = { showAddDialog = false },
            onConfirm = { movie ->
                scope.launch {
                    try {
                        // push() creates a unique key automatically
                        val newRef = moviesRef.push()
                        val movieWithId = movie.copy(id = newRef.key ?: "")
                        newRef.setValue(movieWithId).await()
                        Toast.makeText(context, "Movie added successfully!", Toast.LENGTH_SHORT).show()
                        showAddDialog = false
                        loadMovies()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Failed to add movie: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    // Edit Movie Dialog
    if (movieToEdit != null) {
        MovieFormDialog(
            title = "Edit Movie",
            initialMovie = movieToEdit,
            onDismiss = { movieToEdit = null },
            onConfirm = { updatedMovie ->
                scope.launch {
                    try {
                        moviesRef.child(movieToEdit!!.id).setValue(updatedMovie).await()
                        Toast.makeText(context, "Movie updated successfully!", Toast.LENGTH_SHORT).show()
                        movieToEdit = null
                        loadMovies()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Failed to update: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    // Delete Confirmation Dialog
    if (showDeleteConfirm != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            containerColor = Color(0xFFF8F3E6),
            title = {
                Text(
                    "Delete Movie",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2A1F0A)
                )
            },
            text = {
                Text(
                    "Are you sure you want to delete \"${showDeleteConfirm?.title}\"? This cannot be undone.",
                    fontFamily = FontFamily.Serif,
                    color = Color(0xFF2A1F0A)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                moviesRef.child(showDeleteConfirm!!.id).removeValue().await()
                                Toast.makeText(context, "Movie deleted!", Toast.LENGTH_SHORT).show()
                                showDeleteConfirm = null
                                loadMovies()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Failed to delete: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B1A1A)),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text("Delete", fontFamily = FontFamily.Serif)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) {
                    Text("Cancel", fontFamily = FontFamily.Serif, color = Color(0xFF8B6914))
                }
            }
        )
    }
}

@Composable
fun AdminMovieCard(
    movie: Movie,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F3E6))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = movie.posterUrl.ifEmpty { "https://via.placeholder.com/80x120?text=No+Image" },
                contentDescription = movie.title,
                modifier = Modifier.width(70.dp).height(100.dp).clip(RoundedCornerShape(2.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = movie.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = Color(0xFF2A1F0A),
                    maxLines = 2
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = movie.genre,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    color = Color(0xFF2A1F0A).copy(alpha = 0.5f)
                )
                Text(
                    text = "Seats: ${movie.availableSeats} • Rs.${movie.price}",
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Serif,
                    color = Color(0xFF2A1F0A).copy(alpha = 0.5f)
                )
                Text(
                    text = "Booked: ${movie.totalBookedTickets}",
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Serif,
                    color = Color(0xFF8B6914),
                    fontWeight = FontWeight.SemiBold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                if (movie.isActive) Color(0xFF2A5C2A) else Color(0xFF8B1A1A),
                                shape = RoundedCornerShape(50)
                            )
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (movie.isActive) "Active" else "Inactive",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Serif,
                        color = if (movie.isActive) Color(0xFF2A5C2A) else Color(0xFF8B1A1A)
                    )
                }
            }

            Column {
                IconButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, "Edit", tint = Color(0xFF5C4A1E))
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.Delete, "Delete", tint = Color(0xFF8B1A1A))
                }
            }
        }
    }
}

@Composable
fun MovieFormDialog(
    title: String,
    initialMovie: Movie?,
    onDismiss: () -> Unit,
    onConfirm: (Movie) -> Unit
) {
    var movieTitle by remember { mutableStateOf(initialMovie?.title ?: "") }
    var description by remember { mutableStateOf(initialMovie?.description ?: "") }
    var genre by remember { mutableStateOf(initialMovie?.genre ?: "") }
    var duration by remember { mutableStateOf(initialMovie?.duration?.toString() ?: "") }
    var rating by remember { mutableStateOf(initialMovie?.rating?.toString() ?: "") }
    var posterUrl by remember { mutableStateOf(initialMovie?.posterUrl ?: "") }
    var price by remember { mutableStateOf(initialMovie?.price?.toString() ?: "") }
    var availableSeats by remember { mutableStateOf(initialMovie?.availableSeats?.toString() ?: "") }
    var showTimes by remember { mutableStateOf(initialMovie?.showTimes?.joinToString(", ") ?: "") }
    var isActive by remember { mutableStateOf(initialMovie?.isActive ?: true) }
    val scrollState = rememberScrollState()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.9f),
            shape = RoundedCornerShape(4.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F3E6))
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp).verticalScroll(scrollState)
            ) {
                Text(
                    title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = Color(0xFF2A1F0A),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (posterUrl.isNotEmpty()) {
                    AsyncImage(
                        model = posterUrl,
                        contentDescription = "Poster preview",
                        modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(4.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(12.dp))
                }

                AdminTextField("Movie Title *", movieTitle) { movieTitle = it }
                Spacer(Modifier.height(10.dp))
                AdminTextField("Description *", description) { description = it }
                Spacer(Modifier.height(10.dp))
                AdminTextField("Cloudinary Image URL *", posterUrl) { posterUrl = it }
                Spacer(Modifier.height(10.dp))
                AdminTextField("Genre (e.g. Action, Drama)", genre) { genre = it }
                Spacer(Modifier.height(10.dp))
                AdminTextField("Duration (minutes)", duration, KeyboardType.Number) { duration = it }
                Spacer(Modifier.height(10.dp))
                AdminTextField("Rating (0.0 - 10.0)", rating, KeyboardType.Decimal) { rating = it }
                Spacer(Modifier.height(10.dp))
                AdminTextField("Price per ticket (Rs.)", price, KeyboardType.Decimal) { price = it }
                Spacer(Modifier.height(10.dp))
                AdminTextField("Available Seats", availableSeats, KeyboardType.Number) { availableSeats = it }
                Spacer(Modifier.height(10.dp))
                AdminTextField("Show Times (comma separated, e.g. 10:00 AM, 2:00 PM)", showTimes) { showTimes = it }
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Show on Home Screen (Active)",
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Serif,
                        color = Color(0xFF2A1F0A)
                    )
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF2A1F0A),
                            checkedTrackColor = Color(0xFF2A1F0A).copy(alpha = 0.4f)
                        )
                    )
                }

                Spacer(Modifier.height(20.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF2A1F0A))
                    ) {
                        Text("Cancel", fontFamily = FontFamily.Serif)
                    }
                    Button(
                        onClick = {
                            if (movieTitle.isEmpty()) return@Button
                            val showTimesList = showTimes.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                            val movie = Movie(
                                id = initialMovie?.id ?: "",
                                title = movieTitle.trim(),
                                description = description.trim(),
                                genre = genre.trim(),
                                duration = duration.toIntOrNull() ?: 0,
                                rating = rating.toDoubleOrNull() ?: 0.0,
                                releaseDate = initialMovie?.releaseDate ?: "",
                                posterUrl = posterUrl.trim(),
                                price = price.toDoubleOrNull() ?: 0.0,
                                availableSeats = availableSeats.toIntOrNull() ?: 0,
                                showTimes = showTimesList,
                                isActive = isActive,
                                totalBookedTickets = initialMovie?.totalBookedTickets ?: 0
                            )
                            onConfirm(movie)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A1F0A))
                    ) {
                        Text("Save", fontFamily = FontFamily.Serif, color = Color(0xFFF0EAD8))
                    }
                }
            }
        }
    }
}

@Composable
fun AdminTextField(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                label,
                fontSize = 12.sp,
                fontFamily = FontFamily.Serif
            )
        },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(4.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF2A1F0A),
            unfocusedBorderColor = Color(0xFF2A1F0A).copy(alpha = 0.3f),
            focusedContainerColor = Color(0xFFF0EAD8),
            unfocusedContainerColor = Color(0xFFF0EAD8),
            focusedLabelColor = Color(0xFF2A1F0A),
            unfocusedLabelColor = Color(0xFF2A1F0A).copy(alpha = 0.5f),
            cursorColor = Color(0xFF2A1F0A),
            focusedTextColor = Color(0xFF2A1F0A),
            unfocusedTextColor = Color(0xFF2A1F0A)
        ),
        singleLine = label != "Description *"
    )
}