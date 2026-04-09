package com.skyzar.zar.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skyzar.zar.data.model.Flight
import com.skyzar.zar.data.model.UserProfile
import com.skyzar.zar.utils.generateQrCode
import com.skyzar.zar.utils.sendTicketEmail
import kotlinx.coroutines.launch

@Composable
fun TicketScreen(flight: Flight, profile: UserProfile, selectedSeat: String? = null, bookingId: String = "", onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    // Auto-send ticket email directly via SMTP as soon as the ticket screen opens
    LaunchedEffect(Unit) {
        val emailBody = """
            Hello ${profile.name},

            Your booking with ${flight.airline} is confirmed!

            FLIGHT DETAILS:
            From:      ${flight.fromAirport} (${flight.fromCode})
            To:        ${flight.toAirport} (${flight.toCode})
            Departure: ${flight.departureTime}
            Arrival:   ${flight.arrivalTime}
            Duration:  ${flight.duration}
            Stops:     ${if (flight.stops == 0) "Direct" else "${flight.stops} stop(s)"}

            PASSENGER INFO:
            Name:      ${profile.name}
            Passport:  ${profile.passportNumber}
            Gate:      B-12
            Seat:      ${selectedSeat ?: "Pending boarding check-in"}

            Please have this email or your in-app ticket ready at the airport.

            Safe travels!
            SkyZar Team
        """.trimIndent()

        sendTicketEmail(
            to      = profile.email,
            subject = "SkyZar Booking Confirmed: ${flight.fromCode} → ${flight.toCode}",
            body    = emailBody
        )
    }

    // Pre-generate QR content — stable, based on booking data
    val qrContent = remember(bookingId, flight, profile, selectedSeat) {
        "SKYZAR|${bookingId.ifBlank { "PENDING" }}|${flight.fromCode}>${flight.toCode}|DEP:${flight.departureTime}|ARR:${flight.arrivalTime}|PAX:${profile.name}|SEAT:${selectedSeat ?: "TBA"}"
    }
    val qrBitmap = remember(qrContent) { generateQrCode(qrContent) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Your Flight Ticket", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
            border = BorderStroke(1.dp, Color(0xFFC9A84C).copy(alpha = 0.4f))
        ) {
            Column(Modifier.padding(24.dp)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Column {
                        Text("FROM", fontSize = 11.sp, color = Color(0xFF8A9BB8), letterSpacing = 1.sp)
                        Text(flight.fromCode, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF0F2F8))
                        Text(flight.fromAirport.split(" ").take(2).joinToString(" "), fontSize = 12.sp, color = Color(0xFF8A9BB8))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.align(Alignment.CenterVertically)) {
                        Icon(Icons.Default.FlightTakeoff, null, Modifier.size(28.dp), tint = Color(0xFFC9A84C))
                        Text(flight.duration, fontSize = 10.sp, color = Color(0xFF8A9BB8), modifier = Modifier.padding(top = 4.dp))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("TO", fontSize = 11.sp, color = Color(0xFF8A9BB8), letterSpacing = 1.sp)
                        Text(flight.toCode, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF0F2F8))
                        Text(flight.toAirport.split(" ").take(2).joinToString(" "), fontSize = 12.sp, color = Color(0xFF8A9BB8))
                    }
                }

                HorizontalDivider(Modifier.padding(vertical = 20.dp), thickness = 1.dp, color = Color(0xFFC9A84C).copy(alpha = 0.3f))

                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Column {
                        Text("PASSENGER", fontSize = 11.sp, color = Color(0xFF8A9BB8), letterSpacing = 1.sp)
                        Text(profile.name, fontWeight = FontWeight.Bold, color = Color(0xFFF0F2F8))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("BOOKING", fontSize = 11.sp, color = Color(0xFF8A9BB8), letterSpacing = 1.sp)
                        Text(bookingId.ifBlank { "—" }, fontWeight = FontWeight.Bold, color = Color(0xFFF0F2F8), fontSize = 13.sp)
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Column {
                        Text("DATE", fontSize = 11.sp, color = Color(0xFF8A9BB8), letterSpacing = 1.sp)
                        Text("Dec 24, 2024", fontWeight = FontWeight.Bold, color = Color(0xFFF0F2F8))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("SEAT", fontSize = 11.sp, color = Color(0xFF8A9BB8), letterSpacing = 1.sp)
                        Text(
                            selectedSeat ?: "Pending",
                            fontWeight = FontWeight.Bold,
                            color = if (selectedSeat != null) Color(0xFFC9A84C) else Color(0xFF8A9BB8)
                        )
                    }
                }

                HorizontalDivider(Modifier.padding(vertical = 20.dp), thickness = 1.dp, color = Color(0xFFC9A84C).copy(alpha = 0.3f))

                // QR Code
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier
                            .size(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF0F2F8))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap,
                                contentDescription = "Boarding QR Code",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit,
                                filterQuality = FilterQuality.None
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        bookingId.ifBlank { "SKY-ZAR-${(flight.fromCode + flight.toCode + flight.departureTime).hashCode().and(0xFFFFF).toString(16).uppercase()}" },
                        fontSize = 10.sp,
                        letterSpacing = 4.sp,
                        color = Color(0xFF8A9BB8)
                    )
                    Text(
                        "Scan at the gate",
                        fontSize = 11.sp,
                        color = Color(0xFF8A9BB8)
                    )
                }
            }
        }

        Spacer(Modifier.height(48.dp))

        val scope = rememberCoroutineScope()
        var isSending by remember { mutableStateOf(false) }
        var sentSuccess by remember { mutableStateOf(false) }

        Button(
            onClick = {
                isSending = true
                val emailBody = """
                    Hello ${profile.name},

                    Your booking with ${flight.airline} is confirmed!

                    FLIGHT DETAILS:
                    From:      ${flight.fromAirport} (${flight.fromCode})
                    To:        ${flight.toAirport} (${flight.toCode})
                    Departure: ${flight.departureTime}
                    Arrival:   ${flight.arrivalTime}

                    PASSENGER INFO:
                    Name:      ${profile.name}
                    Passport:  ${profile.passportNumber}
                    Seat:      ${selectedSeat ?: "Pending boarding check-in"}

                    Please have this email or your in-app ticket ready at the airport.

                    Safe travels!
                    SkyZar Team
                """.trimIndent()
                scope.launch {
                    sendTicketEmail(
                        to      = profile.email,
                        subject = "SkyZar Flight Ticket: ${flight.fromCode} → ${flight.toCode}",
                        body    = emailBody
                    )
                    isSending = false
                    sentSuccess = true
                    Toast.makeText(context, "Ticket sent to ${profile.email}", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            enabled = !isSending
        ) {
            if (isSending) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Sending…")
            } else {
                Icon(if (sentSuccess) Icons.Default.CheckCircle else Icons.Default.Email, null)
                Spacer(Modifier.width(8.dp))
                Text(if (sentSuccess) "Ticket Sent!" else "Resend Ticket Email")
            }
        }

        TextButton(onClick = onBack, Modifier.padding(top = 16.dp)) {
            Text("Back to Home")
        }
    }
}
