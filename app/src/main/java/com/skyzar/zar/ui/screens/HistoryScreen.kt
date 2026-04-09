package com.skyzar.zar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirlineSeatReclineNormal
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import com.skyzar.zar.data.model.BookedFlight
import com.skyzar.zar.utils.isWithinBoardingWindow
import com.skyzar.zar.utils.minutesUntilBoardingOpens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingHistoryScreen(
    modifier: Modifier = Modifier,
    bookedFlights: List<BookedFlight>,
    onTicketClick: (BookedFlight) -> Unit,
    onBoardClick: (BookedFlight) -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                "My Bookings",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (bookedFlights.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.FlightTakeoff,
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("No bookings yet", style = MaterialTheme.typography.titleMedium, color = Color.Gray)
                    Text("Book a flight to see your history here", fontSize = 13.sp, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(bookedFlights.reversed()) { booked ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTicketClick(booked) },
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        Modifier
                                            .size(10.dp)
                                            .background(booked.flight.airlineColor, CircleShape)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(booked.flight.airline, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF4CAF50).copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        "Confirmed",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontSize = 11.sp,
                                        color = Color(0xFF4CAF50),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                                Column {
                                    Text(booked.flight.fromCode, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(booked.flight.departureTime, fontSize = 12.sp, color = Color.Gray)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Flight, null, Modifier.size(20.dp).graphicsLayer { rotationZ = 90f }, tint = Color.Gray)
                                    Text(booked.flight.duration, fontSize = 11.sp, color = Color.Gray)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(booked.flight.toCode, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(booked.flight.arrivalTime, fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                            HorizontalDivider(Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                Column {
                                    Text("Passenger", fontSize = 11.sp, color = Color.Gray)
                                    Text(booked.passengerName, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Date", fontSize = 11.sp, color = Color.Gray)
                                    Text(booked.bookingDate, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Total", fontSize = 11.sp, color = Color.Gray)
                                    Text("$${booked.flight.price}", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                Arrangement.SpaceBetween,
                                Alignment.CenterVertically
                            ) {
                                Text(
                                    booked.bookingId,
                                    fontSize = 10.sp,
                                    color = Color.Gray,
                                    letterSpacing = 2.sp
                                )
                                val boardingOpen = isWithinBoardingWindow(booked.flight.departureTime)
                                val minsUntil = minutesUntilBoardingOpens(booked.flight.departureTime)
                                if (boardingOpen) {
                                    Button(
                                        onClick = { onBoardClick(booked) },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(Icons.Default.AirlineSeatReclineNormal, null, Modifier.size(14.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            if (booked.selectedSeat != null) "Seat: ${booked.selectedSeat}" else "Board Now",
                                            fontSize = 12.sp
                                        )
                                    }
                                } else if (minsUntil > 0) {
                                    val hoursLeft = minsUntil / 60
                                    val minsLeft  = minsUntil % 60
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            "Boarding in ${if (hoursLeft > 0) "${hoursLeft}h " else ""}${minsLeft}m",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            "Flight departed",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
