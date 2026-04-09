package com.skyzar.zar.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skyzar.zar.data.model.Flight
import com.skyzar.zar.data.model.StopInfo
import com.skyzar.zar.ui.components.AnimatedButton
import java.util.Calendar
import kotlinx.coroutines.delay

@Composable
fun FlightDetailScreen(flight: Flight, onBack: () -> Unit, onProceedToPayment: (Flight) -> Unit) {
    BackHandler(onBack = onBack)

    var selectedClass by remember { mutableStateOf("Economy") }

    val displayPrice = when (selectedClass) {
        "Business" -> (flight.price * 1.5).toInt()
        else -> flight.price
    }

    val classColor = when (selectedClass) {
        "Business" -> Color(0xFF4A8FA4)
        else -> Color(0xFF4CAF50)
    }

    // Live countdown to departure
    var countdownSecs by remember {
        mutableIntStateOf(run {
            val parts = flight.departureTime.split(":")
            val depH = parts.getOrNull(0)?.toIntOrNull() ?: 0
            val depM = parts.getOrNull(1)?.toIntOrNull() ?: 0
            val cal = Calendar.getInstance()
            val nowSecs = cal.get(Calendar.HOUR_OF_DAY) * 3600 + cal.get(Calendar.MINUTE) * 60 + cal.get(Calendar.SECOND)
            val depSecs = depH * 3600 + depM * 60
            (depSecs - nowSecs).coerceAtLeast(0)
        })
    }
    LaunchedEffect(Unit) { while (countdownSecs > 0) { delay(1000); countdownSecs-- } }
    val cdH = countdownSecs / 3600
    val cdM = (countdownSecs % 3600) / 60
    val cdS = countdownSecs % 60

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // ── Hero ──────────────────────────────────────────────
        Box(
            Modifier
                .fillMaxWidth()
                .height(310.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            flight.airlineColor.copy(alpha = 0.9f),
                            Color(0xFF0A0E1A)
                        )
                    )
                )
        ) {
            // Single Column filling the hero — back button at top, flight info at bottom
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
            ) {
                // ── Back button (clearly separated at top) ────
                Spacer(Modifier.height(44.dp))
                Box(
                    Modifier
                        .size(40.dp)
                        .background(Color.Black.copy(0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onBack, Modifier.size(40.dp)) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(20.dp),
                            tint = Color.White
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                // ── Airline name + class badge ─────────────────
                Row(
                    Modifier.fillMaxWidth(),
                    Arrangement.SpaceBetween,
                    Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).background(flight.airlineColor, CircleShape))
                        Spacer(Modifier.width(8.dp))
                        Text(flight.airline, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                    }
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(classColor.copy(alpha = 0.2f))
                            .border(1.dp, classColor.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(selectedClass, fontSize = 11.sp, color = classColor, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(16.dp))

                // ── FROM ──✈── TO ─────────────────────────────
                Row(
                    Modifier.fillMaxWidth(),
                    Arrangement.SpaceBetween,
                    Alignment.CenterVertically
                ) {
                    Column {
                        Text(flight.fromCode, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text(flight.departureTime, fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Flight, null,
                            Modifier.size(22.dp).graphicsLayer { rotationZ = 90f },
                            tint = Color(0xFFC9A84C)
                        )
                        Text(flight.duration, fontSize = 11.sp, color = Color.White.copy(0.6f))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(flight.toCode, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text(flight.arrivalTime, fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
                    }
                }

                Spacer(Modifier.height(14.dp))

                // ── Stats row: duration • stops • countdown ───
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.35f))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    Arrangement.SpaceBetween,
                    Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("DURATION", fontSize = 9.sp, color = Color.White.copy(0.5f), letterSpacing = 1.sp)
                        Text(flight.duration, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Box(Modifier.width(1.dp).height(28.dp).background(Color.White.copy(0.2f)))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("STOPS", fontSize = 9.sp, color = Color.White.copy(0.5f), letterSpacing = 1.sp)
                        Text(
                            if (flight.stops == 0) "Direct" else "${flight.stops} Stop",
                            fontSize = 13.sp, fontWeight = FontWeight.Bold,
                            color = if (flight.stops == 0) Color(0xFF4CAF50) else Color(0xFFFFB74D)
                        )
                    }
                    Box(Modifier.width(1.dp).height(28.dp).background(Color.White.copy(0.2f)))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("DEPARTS IN", fontSize = 9.sp, color = Color.White.copy(0.5f), letterSpacing = 1.sp)
                        if (countdownSecs > 0) {
                            Text(
                                "%02d:%02d:%02d".format(cdH, cdM, cdS),
                                fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC9A84C)
                            )
                        } else {
                            Text("Departed", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF6B6B))
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
            }
        }

        Column(Modifier.padding(20.dp)) {
            FlightOverviewCard(flight)

            // Stop details section — only shown for flights with stops
            if (flight.stopDetails.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                Text("Route & Layovers", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFF0F2F8))
                Spacer(Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF111827))
                        .border(1.dp, Color(0xFF2A3A55), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    RouteNode(code = flight.fromCode, name = flight.fromAirport, time = flight.departureTime, isOrigin = true)
                    flight.stopDetails.forEach { stop ->
                        StopConnector(stop)
                        RouteNode(code = stop.airportCode, name = stop.airportName, time = stop.arrivalTime, isOrigin = false, isStop = true)
                        Row(
                            Modifier
                                .padding(start = 28.dp, top = 6.dp, bottom = 6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF2A2010))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Timer, null, Modifier.size(14.dp), tint = Color(0xFFC9A84C))
                            Spacer(Modifier.width(6.dp))
                            Text("Layover: ${stop.layoverDuration}  •  Departs ${stop.departureTime}", fontSize = 12.sp, color = Color(0xFFC9A84C), fontWeight = FontWeight.Medium)
                        }
                        StopConnector(stop)
                    }
                    RouteNode(code = flight.toCode, name = flight.toAirport, time = flight.arrivalTime, isOrigin = false)
                }
            }

            // ── Class Selector ────────────────────────────────
            Spacer(Modifier.height(24.dp))
            Text("Select Class", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFF0F2F8))
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF111827))
                    .border(1.dp, Color(0xFF2A3A55), RoundedCornerShape(14.dp))
                    .padding(4.dp)
            ) {
                listOf("Economy", "Business").forEach { cls ->
                    val isSelected = selectedClass == cls
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) Color(0xFFC9A84C) else Color.Transparent)
                            .clickable { selectedClass = cls }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            cls,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) Color(0xFF0A0E1A) else Color(0xFF8A9BB8)
                        )
                    }
                }
            }
            // ─────────────────────────────────────────────────

            Spacer(Modifier.height(24.dp))
            Text("Price Breakdown", fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text("Total Price", color = Color.Gray)
                Text("$$displayPrice", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(24.dp))
            Text("Payment Methods", fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), Arrangement.spacedBy(16.dp)) {
                PaymentIcon(Icons.Default.CreditCard, "Card")
                PaymentIcon(Icons.Default.AccountBalanceWallet, "Wallet")
            }
            AnimatedButton(
                { onProceedToPayment(flight.copy(price = displayPrice)) },
                Modifier.fillMaxWidth().height(56.dp)
            ) { Text("Proceed to Payment") }
        }
    }
}

@Composable
private fun RouteNode(code: String, name: String, time: String, isOrigin: Boolean, isStop: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(if (isStop) 10.dp else 14.dp)
                .background(
                    if (isOrigin) Color(0xFFC9A84C)
                    else if (isStop) Color(0xFF4A8FA4)
                    else Color(0xFF4CAF50),
                    CircleShape
                )
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(code, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color(0xFFF0F2F8))
                Spacer(Modifier.width(8.dp))
                Text(time, fontSize = 13.sp, color = Color(0xFFC9A84C), fontWeight = FontWeight.SemiBold)
            }
            Text(name.split(" ").take(3).joinToString(" "), fontSize = 11.sp, color = Color(0xFF8A9BB8))
        }
    }
}

@Composable
private fun StopConnector(stop: StopInfo) {
    Row {
        Box(Modifier.width(14.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.width(2.dp).height(28.dp).background(Color(0xFF2A3A55)))
        }
    }
}

@Composable
fun PaymentIcon(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary.copy(0.1f)),
            Alignment.Center
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        }
        Text(label, fontSize = 12.sp)
    }
}
