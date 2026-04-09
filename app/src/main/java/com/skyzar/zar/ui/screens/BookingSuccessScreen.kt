package com.skyzar.zar.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skyzar.zar.data.model.Flight

@Composable
fun BookingSuccessScreen(flight: Flight, onDone: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), Arrangement.Center, Alignment.CenterHorizontally) {
        Icon(Icons.Default.CheckCircle, null, Modifier.size(100.dp), Color(0xFF4CAF50))
        Spacer(Modifier.height(24.dp))
        Text("Booking Confirmed!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Your flight to ${flight.toAirport} is booked.", color = Color.Gray)
        Text("+100 Reward Points!", color = Color(0xFFFFC107), fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Spacer(Modifier.height(48.dp))
        Button(onDone, Modifier.fillMaxWidth().height(56.dp)) { Text("View Ticket") }
    }
}
