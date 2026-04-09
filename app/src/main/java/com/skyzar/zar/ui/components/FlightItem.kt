package com.skyzar.zar.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skyzar.zar.data.model.Flight

@Composable
fun FlightItem(flight: Flight, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
        border = BorderStroke(1.dp, Color(0xFFC9A84C).copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .clickable { onClick() }
                .padding(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).background(flight.airlineColor, CircleShape))
                    Spacer(Modifier.width(8.dp))
                    Text(flight.airline, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFFF0F2F8))
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (flight.stops == 0) Color(0xFF1A3A2A) else Color(0xFF1A2236)
                ) {
                    Text(
                        if (flight.stops == 0) "Direct" else "${flight.stops} stop",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (flight.stops == 0) Color(0xFF4CAF50) else Color(0xFF8A9BB8)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(flight.fromCode, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF0F2F8))
                    Text(flight.departureTime, fontSize = 12.sp, color = Color(0xFF8A9BB8))
                    Text(
                        flight.fromAirport.split(" ").take(2).joinToString(" "),
                        fontSize = 11.sp, color = Color(0xFF8A9BB8)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Flight, null, Modifier.size(18.dp).graphicsLayer { rotationZ = 90f }, tint = Color(0xFFC9A84C))
                    Text(flight.duration, fontSize = 11.sp, color = Color(0xFF8A9BB8))
                    Text(
                        if (flight.stops == 0) "Direct" else "${flight.stops} stop",
                        fontSize = 11.sp,
                        color = if (flight.stops == 0) Color(0xFF4CAF50) else Color(0xFF8A9BB8)
                    )
                }
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                    Text(flight.toCode, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF0F2F8))
                    Text(flight.arrivalTime, fontSize = 12.sp, color = Color(0xFF8A9BB8))
                    Text(
                        flight.toAirport.split(" ").take(2).joinToString(" "),
                        fontSize = 11.sp, color = Color(0xFF8A9BB8)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), Arrangement.End) {
                Text("$${flight.price}", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFFC9A84C))
            }
        }
    }
}
