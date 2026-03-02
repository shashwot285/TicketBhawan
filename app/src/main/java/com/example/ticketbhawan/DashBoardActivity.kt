package com.example.ticketbhawan

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ticketbhawan.ui.theme.TicketBhawanTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class DashBoardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TicketBhawanTheme {
                DashboardScreen()
            }
        }
    }
}

@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance()
    val currentUser = auth.currentUser
    val userEmail = currentUser?.email ?: "User"
    val userName = currentUser?.displayName ?: userEmail.substringBefore("@")
    var isAdmin by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser) {
        currentUser?.email?.let { email ->
            // Replace dots with commas — RTDB keys cannot contain dots
            val key = email.replace(".", ",")
            database.getReference("users").child(key).get()
                .addOnSuccessListener { snapshot ->
                    isAdmin = snapshot.child("isAdmin").getValue(Boolean::class.java) ?: false
                }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF0EAD8)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "🎬", fontSize = 80.sp, modifier = Modifier.padding(bottom = 16.dp))

            Text(
                text = "Welcome to",
                fontSize = 20.sp,
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                color = Color(0xFF2A1F0A).copy(alpha = 0.5f),
                fontWeight = FontWeight.Light
            )
            Text(
                text = "TICKET BHAWAN",
                fontSize = 32.sp,
                fontFamily = FontFamily.Serif,
                color = Color(0xFF2A1F0A),
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "Hello, $userName!",
                fontSize = 18.sp,
                fontFamily = FontFamily.Serif,
                color = Color(0xFF2A1F0A).copy(alpha = 0.7f),
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (isAdmin) {
                Text(
                    text = "⚡ Admin Access",
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Serif,
                    color = Color(0xFF8B6914),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 32.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(32.dp))
            }
            // test

            DashboardCard(
                title = "🎟️ Book Tickets",
                description = "Browse movies and book tickets",
                onClick = {
                    context.startActivity(Intent(context, ViewMoviesActivity::class.java))
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            DashboardCard(
                title = "📋 My Bookings",
                description = "View your ticket history",
                onClick = {
                    context.startActivity(Intent(context, MyBookingsActivity::class.java))
                }
            )

            if (isAdmin) {
                Spacer(modifier = Modifier.height(16.dp))
                DashboardCard(
                    title = "👨‍💼 Admin Panel",
                    description = "Add, edit and delete movies",
                    onClick = {
                        context.startActivity(Intent(context, AdminActivity::class.java))
                    }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            OutlinedButton(
                onClick = {
                    auth.signOut()
                    val intent = Intent(context, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    context.startActivity(intent)
                    (context as? ComponentActivity)?.finish()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 24.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF2A1F0A))
            ) {
                Text(
                    "Logout",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

@Composable
fun DashboardCard(title: String, description: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F3E6)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = Color(0xFF2A1F0A)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                fontSize = 14.sp,
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                color = Color(0xFF2A1F0A).copy(alpha = 0.5f)
            )
        }
    }
}