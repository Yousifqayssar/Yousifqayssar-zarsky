package com.skyzar.zar.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skyzar.zar.data.model.BookedFlight
import com.skyzar.zar.ui.components.AnimatedButton
import com.skyzar.zar.ui.components.LegendDot
import com.skyzar.zar.utils.isWithinBoardingWindow
import com.skyzar.zar.utils.minutesUntilBoardingOpens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoardingScreen(
    bookedFlight: BookedFlight,
    onBack: () -> Unit,
    onSeatConfirmed: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    // Guard: only allow access within the boarding window
    if (!isWithinBoardingWindow(bookedFlight.flight.departureTime)) {
        val minsLeft  = minutesUntilBoardingOpens(bookedFlight.flight.departureTime)
        val hoursLeft = minsLeft / 60
        val minsRem   = minsLeft % 60
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Boarding Pass", fontWeight = FontWeight.Bold) },
                    navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier.padding(padding).fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.AirplanemodeActive, null, tint = Color(0xFFC9A84C), modifier = Modifier.size(72.dp))
                Spacer(Modifier.height(24.dp))
                Text("Boarding Not Open Yet", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF0F2F8))
                Spacer(Modifier.height(8.dp))
                Text(
                    "Seat selection opens 3 hours before departure.",
                    fontSize = 14.sp, color = Color(0xFF8A9BB8),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
                if (minsLeft > 0 && minsLeft != Int.MAX_VALUE) {
                    Spacer(Modifier.height(16.dp))
                    Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF1A2236)) {
                        Text(
                            "Opens in ${if (hoursLeft > 0) "${hoursLeft}h " else ""}${minsRem}m",
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                            fontWeight = FontWeight.SemiBold, color = Color(0xFFC9A84C)
                        )
                    }
                }
                Spacer(Modifier.height(32.dp))
                OutlinedButton(onClick = onBack) { Text("Go Back") }
            }
        }
        return
    }

    val columns   = listOf("A", "B", "C", "D", "E", "F")
    val totalRows = 30

    val occupiedSeats = remember(bookedFlight.bookingId) {
        val rand     = kotlin.random.Random(bookedFlight.bookingId.hashCode().toLong())
        val occupied = mutableSetOf<String>()
        for (row in 1..totalRows) {
            for (col in columns) {
                val seatId = "$row$col"
                if (seatId != bookedFlight.selectedSeat && rand.nextFloat() < 0.55f) occupied.add(seatId)
            }
        }
        occupied
    }

    var pendingSeat by remember { mutableStateOf(bookedFlight.selectedSeat) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Boarding Pass", fontWeight = FontWeight.Bold)
                        Text(
                            "${bookedFlight.flight.fromCode} → ${bookedFlight.flight.toCode}  •  ${bookedFlight.flight.departureTime}",
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        },
        bottomBar = {
            Surface(
                color = Color(0xFF0D1527),
                border = BorderStroke(1.dp, Color(0xFFC9A84C).copy(alpha = 0.3f))
            ) {
                Column(Modifier.padding(16.dp)) {
                    if (pendingSeat != null) {
                        Text(
                            "Selected: $pendingSeat  •  ${if (pendingSeat!!.dropLast(1).toInt() <= 4) "Business Class" else "Economy Class"}",
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFC9A84C),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    AnimatedButton(
                        onClick = { pendingSeat?.let { onSeatConfirmed(it) } },
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text(if (pendingSeat != null) "Confirm Seat $pendingSeat" else "Select a seat to continue")
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            // ── Boarding Pass Ticket ──────────────────────────
            item {
                BoardingPassTicket(
                    bookedFlight = bookedFlight,
                    selectedSeat = pendingSeat
                )
                Spacer(Modifier.height(20.dp))
                Text(
                    "SELECT YOUR SEAT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF8A9BB8),
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                )
            }

            // Legend
            item {
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    Arrangement.spacedBy(16.dp),
                    Alignment.CenterVertically
                ) {
                    LegendDot(Color(0xFF1A2236), "Available")
                    LegendDot(Color(0xFF3A3A3A), "Occupied")
                    LegendDot(Color(0xFFC9A84C), "Selected")
                    LegendDot(Color(0xFF1A3A2A), "Business")
                }
            }

            // Column header
            item {
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(4.dp)) {
                    Spacer(Modifier.width(32.dp))
                    columns.forEach { col ->
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Text(col, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF8A9BB8))
                        }
                    }
                }
            }

            // Seat rows
            items(totalRows) { rowIndex ->
                val row            = rowIndex + 1
                val isBusinessClass = row <= 4
                val isExitRow      = row == 15

                if (isExitRow) {
                    Box(Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
                        Text("— EMERGENCY EXIT —", fontSize = 10.sp, color = Color(0xFFFF9800), letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("$row", modifier = Modifier.width(28.dp), fontSize = 11.sp, color = Color(0xFF8A9BB8), fontWeight = FontWeight.Medium)
                    columns.forEachIndexed { colIndex, col ->
                        val seatId    = "$row$col"
                        val isOccupied = seatId in occupiedSeats
                        val isSelected = seatId == pendingSeat

                        if (colIndex == 3) Spacer(Modifier.width(8.dp))

                        val bgColor = when {
                            isSelected -> Color(0xFFC9A84C)
                            isOccupied -> Color(0xFF2A2A2A)
                            isBusinessClass -> Color(0xFF1A3A2A)
                            else -> Color(0xFF1A2236)
                        }
                        val borderColor = when {
                            isSelected -> Color(0xFFF5D98A)
                            isOccupied -> Color(0xFF3A3A3A)
                            isBusinessClass -> Color(0xFF2A6A4A).copy(alpha = 0.8f)
                            else -> Color(0xFF2A3A55)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.75f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(bgColor)
                                .border(1.dp, borderColor, RoundedCornerShape(6.dp))
                                .then(
                                    if (!isOccupied) Modifier.clickable { pendingSeat = if (isSelected) null else seatId }
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(Icons.Default.Person, null, Modifier.size(14.dp), Color(0xFF0A0E1A))
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

// ── Boarding Pass Ticket Card ─────────────────────────────────
@Composable
private fun BoardingPassTicket(bookedFlight: BookedFlight, selectedSeat: String?) {
    val flight   = bookedFlight.flight
    val seatLabel = selectedSeat ?: "—"
    val seatClass = if (selectedSeat != null && selectedSeat.dropLast(1).toInt() <= 4) "Business" else "Economy"
    val accent   = Color(0xFFC9A84C)
    val cardBg   = Color(0xFF0D1527)
    val divider  = Color(0xFF1E2A3A)

    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cardBg)
            .border(1.dp, accent.copy(0.35f), RoundedCornerShape(20.dp))
    ) {
        Column {
            // ── Top strip: airline + flight number ────────────
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(accent.copy(0.12f))
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                Arrangement.SpaceBetween,
                Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(32.dp)
                            .background(accent.copy(0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Flight, null,
                            Modifier.size(18.dp).graphicsLayer { rotationZ = -45f },
                            tint = accent
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(flight.airline, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color(0xFFF0F2F8))
                        Text("BOARDING PASS", fontSize = 9.sp, color = Color(0xFF8A9BB8), letterSpacing = 2.sp)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("GATE", fontSize = 9.sp, color = Color(0xFF8A9BB8), letterSpacing = 1.sp)
                    Text("B-12", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = accent)
                }
            }

            // ── Route row ─────────────────────────────────────
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                Arrangement.SpaceBetween,
                Alignment.CenterVertically
            ) {
                Column {
                    Text(flight.fromCode, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF0F2F8), lineHeight = 40.sp)
                    Text(flight.fromAirport.split(" ").take(2).joinToString(" "), fontSize = 11.sp, color = Color(0xFF8A9BB8))
                    Spacer(Modifier.height(4.dp))
                    Text(flight.departureTime, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = accent)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward, null,
                        Modifier.size(20.dp), tint = accent
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(flight.duration, fontSize = 10.sp, color = Color(0xFF8A9BB8))
                    Text(
                        if (flight.stops == 0) "Direct" else "${flight.stops} stop",
                        fontSize = 10.sp, color = Color(0xFF8A9BB8)
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(flight.toCode, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF0F2F8), lineHeight = 40.sp)
                    Text(flight.toAirport.split(" ").take(2).joinToString(" "), fontSize = 11.sp, color = Color(0xFF8A9BB8), textAlign = TextAlign.End)
                    Spacer(Modifier.height(4.dp))
                    Text(flight.arrivalTime, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8A9BB8))
                }
            }

            // ── Tear line ──────────────────────────────────────
            TearLine(divider)

            // ── Passenger details row ─────────────────────────
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                Arrangement.SpaceBetween
            ) {
                TicketField("PASSENGER", bookedFlight.passengerName.ifEmpty { "—" })
                TicketField("BOOKING", bookedFlight.bookingId.ifEmpty { "—" }, center = true)
                TicketField("CLASS", seatClass, end = true, valueColor = accent)
            }

            // Divider
            Box(Modifier.fillMaxWidth().height(1.dp).background(divider))

            // ── Seat row ──────────────────────────────────────
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                Arrangement.SpaceBetween,
                Alignment.CenterVertically
            ) {
                TicketField("SEAT", seatLabel, valueColor = if (selectedSeat != null) accent else Color(0xFF8A9BB8), valueFontSize = 28)
                TicketField("STATUS", if (selectedSeat != null) "CONFIRMED" else "SELECT SEAT", center = true,
                    valueColor = if (selectedSeat != null) Color(0xFF4CAF50) else Color(0xFFFF9800), valueFontSize = 12)
                TicketField(
                    label = "BARCODE",
                    value = bookedFlight.bookingId.takeLast(8).ifEmpty { "SKY-ZAR" },
                    end = true,
                    valueColor = Color(0xFF8A9BB8),
                    valueFontSize = 11,
                    mono = true
                )
            }

            // ── Barcode strip ──────────────────────────────────
            BarcodeStrip(Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 20.dp, vertical = 4.dp))
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TicketField(
    label: String,
    value: String,
    center: Boolean = false,
    end: Boolean = false,
    valueColor: Color = Color(0xFFF0F2F8),
    valueFontSize: Int = 15,
    mono: Boolean = false
) {
    val align = when {
        end    -> Alignment.End
        center -> Alignment.CenterHorizontally
        else   -> Alignment.Start
    }
    val textAlign = when {
        end    -> TextAlign.End
        center -> TextAlign.Center
        else   -> TextAlign.Start
    }
    Column(horizontalAlignment = align) {
        Text(label, fontSize = 9.sp, color = Color(0xFF8A9BB8), letterSpacing = 1.5.sp, textAlign = textAlign)
        Spacer(Modifier.height(2.dp))
        Text(
            value,
            fontSize = valueFontSize.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            textAlign = textAlign,
            fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default
        )
    }
}

@Composable
private fun TearLine(color: Color) {
    val dashColor = color
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left notch
        Box(
            Modifier
                .size(20.dp)
                .offset(x = (-10).dp)
                .background(Color(0xFF080E1A), CircleShape)
        )
        // Dashed line
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .drawBehind { drawDashedLine(dashColor) }
        )
        // Right notch
        Box(
            Modifier
                .size(20.dp)
                .offset(x = 10.dp)
                .background(Color(0xFF080E1A), CircleShape)
        )
    }
}

private fun DrawScope.drawDashedLine(color: Color) {
    drawLine(
        color = color,
        start = Offset(0f, size.height / 2),
        end = Offset(size.width, size.height / 2),
        strokeWidth = 2f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
    )
}

@Composable
private fun BarcodeStrip(modifier: Modifier = Modifier) {
    // Decorative barcode-style stripes
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        val pattern = listOf(3, 1, 4, 1, 5, 2, 3, 1, 2, 4, 1, 3, 2, 5, 1, 2, 3, 4, 1, 2, 1, 3, 5, 2, 1, 4, 2, 3, 1)
        pattern.forEach { weight ->
            Box(
                Modifier
                    .weight(weight.toFloat())
                    .fillMaxSize()
                    .background(Color(0xFF8A9BB8).copy(alpha = if (weight % 2 == 0) 0.6f else 0.25f))
            )
        }
    }
}
