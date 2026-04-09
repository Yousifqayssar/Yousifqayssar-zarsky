package com.skyzar.zar.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skyzar.zar.data.model.Flight
import com.skyzar.zar.ui.components.AnimatedButton
import com.skyzar.zar.ui.components.FlightItem
import com.skyzar.zar.ui.components.GlowingEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date
import java.util.Locale
import androidx.compose.material.icons.filled.Flight

// --- Airport Data ---

data class Airport(val city: String, val name: String, val code: String)

val airportData = mapOf(
    "USA" to listOf(
        Airport("New York", "John F. Kennedy International Airport", "JFK"),
        Airport("Los Angeles", "Los Angeles International Airport", "LAX"),
        Airport("Chicago", "O'Hare International Airport", "ORD")
    ),
    "UK" to listOf(
        Airport("London", "Heathrow Airport", "LHR"),
        Airport("London", "Gatwick Airport", "LGW"),
        Airport("Manchester", "Manchester Airport", "MAN")
    ),
    "France" to listOf(
        Airport("Paris", "Charles de Gaulle Airport", "CDG"),
        Airport("Paris", "Orly Airport", "ORY"),
        Airport("Nice", "Nice Côte d'Azur Airport", "NCE")
    ),
    "Germany" to listOf(
        Airport("Frankfurt", "Frankfurt Airport", "FRA"),
        Airport("Munich", "Munich Airport", "MUC"),
        Airport("Berlin", "Berlin Brandenburg Airport", "BER")
    ),
    "Japan" to listOf(
        Airport("Tokyo", "Narita International Airport", "NRT"),
        Airport("Tokyo", "Haneda Airport", "HND"),
        Airport("Osaka", "Kansai International Airport", "KIX")
    ),
    "Turkey" to listOf(
        Airport("Istanbul", "Istanbul Airport", "IST"),
        Airport("Istanbul", "Sabiha Gökçen International Airport", "SAW"),
        Airport("Ankara", "Esenboğa Airport", "ESB"),
        Airport("Antalya", "Antalya Airport", "AYT")
    ),
    "Canada" to listOf(
        Airport("Toronto", "Toronto Pearson International Airport", "YYZ"),
        Airport("Vancouver", "Vancouver International Airport", "YVR"),
        Airport("Montreal", "Montréal-Pierre Elliott Trudeau International Airport", "YUL")
    ),
    "Australia" to listOf(
        Airport("Sydney", "Sydney Kingsford Smith Airport", "SYD"),
        Airport("Melbourne", "Melbourne Airport", "MEL"),
        Airport("Brisbane", "Brisbane Airport", "BNE")
    ),
    "UAE" to listOf(
        Airport("Dubai", "Dubai International Airport", "DXB"),
        Airport("Abu Dhabi", "Zayed International Airport", "AUH")
    ),
    "Singapore" to listOf(
        Airport("Singapore", "Changi Airport", "SIN")
    )
)

// --- Flight Deal ---

data class FlightDeal(
    val route: String,
    val originalPrice: Int,
    val discountedPrice: Int,
    val startTime: Long = System.currentTimeMillis()
)

fun FlightDeal.toFlight(): Flight {
    val cities = route.split(" -> ")
    val from = cities.getOrNull(0) ?: "Unknown"
    val to = cities.getOrNull(1) ?: "Unknown"
    return Flight(
        airline = "Zar Special Deal",
        airlineColor = Color(0xFFC9A84C),
        fromCode = from.take(3).uppercase(),
        toCode = to.take(3).uppercase(),
        fromAirport = "$from International Airport",
        toAirport = "$to International Airport",
        departureTime = "09:00",
        arrivalTime = "17:45",
        duration = "8h 45m",
        stops = 0,
        price = discountedPrice
    )
}

val featuredDeals = listOf(
    FlightDeal("Paris -> Tokyo", 1200, 850),
    FlightDeal("London -> New York", 900, 620),
    FlightDeal("Istanbul -> Dubai", 500, 350)
)

// --- generateFlightResults ---

// Common connecting airports used for layovers
private val layoverAirports = listOf(
    Triple("DXB", "Dubai International Airport", "Dubai"),
    Triple("DOH", "Hamad International Airport", "Doha"),
    Triple("FRA", "Frankfurt Airport", "Frankfurt"),
    Triple("AMS", "Amsterdam Schiphol Airport", "Amsterdam"),
    Triple("VIE", "Vienna International Airport", "Vienna"),
    Triple("ZRH", "Zurich Airport", "Zurich"),
    Triple("CDG", "Charles de Gaulle Airport", "Paris"),
    Triple("MUC", "Munich Airport", "Munich")
)

fun generateFlightResults(from: String, to: String, dateMillis: Long, passengers: Int): List<Flight> {
    val res = mutableListOf<Flight>()
    val rand = java.util.Random()
    val fromAirports = airportData[from] ?: listOf(Airport(from, "$from Airport", from.take(3).uppercase()))
    val toAirports = airportData[to] ?: airportData["Turkey"]!!

    val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val priceMult = if (currentHour in 18..23) 1.2 else 1.0

    val airlines = listOf(
        Pair("Emirates", Color(0xFFD4001A)),
        Pair("Turkish Airlines", Color(0xFFC8102E)),
        Pair("British Airways", Color(0xFF075AAA)),
        Pair("Lufthansa", Color(0xFF05164D)),
        Pair("Zar Air", Color(0xFFC9A84C))
    )
    val durations = listOf("3h 15m", "4h 30m", "5h 00m", "6h 45m", "7h 20m")
    val stopCounts = listOf(0, 0, 0, 1, 1)

    for (i in 0..4) {
        val fA = fromAirports[rand.nextInt(fromAirports.size)]
        val tA = toAirports[rand.nextInt(toAirports.size)]
        val (airlineName, airlineColor) = airlines[i]
        val stops = stopCounts[i]
        val depHour = 6 + i * 2
        val arrHour = depHour + 4 + stops
        val basePrice = 350 + rand.nextInt(300) + (stops * 80)
        val depMin = if (i % 2 == 0) "00" else "30"
        val arrMin = if (i % 2 == 0) "30" else "00"

        // Build layover info for 1-stop flights
        val stopDetails = if (stops > 0) {
            val layover = layoverAirports[i % layoverAirports.size]
            val layoverArrHour = depHour + 2
            val layoverDepHour = layoverArrHour + 1 + (i % 2)  // 1h or 2h layover
            val layoverDuration = if (i % 2 == 0) "1h 30m" else "2h 15m"
            listOf(
                com.skyzar.zar.data.model.StopInfo(
                    airportCode     = layover.first,
                    airportName     = layover.second,
                    city            = layover.third,
                    layoverDuration = layoverDuration,
                    arrivalTime     = "${"$layoverArrHour".padStart(2,'0')}:$depMin",
                    departureTime   = "${"$layoverDepHour".padStart(2,'0')}:$depMin"
                )
            )
        } else emptyList()

        res.add(Flight(
            airlineName, airlineColor, fA.code, tA.code, fA.name, tA.name,
            "${"$depHour".padStart(2, '0')}:$depMin",
            "${"$arrHour".padStart(2, '0')}:$arrMin",
            durations[i], stops,
            (basePrice * passengers * priceMult).toInt(),
            stopDetails
        ))
    }
    return res
}

// --- FlightBookingScreen (Home) ---

@Composable
fun FlightBookingScreen(
    modifier: Modifier,
    userEmail: String,
    onFlightClick: (Flight) -> Unit,
    onDealClick: (FlightDeal) -> Unit
) {
    val scope = rememberCoroutineScope()
    var searchResults by remember { mutableStateOf<List<Flight>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var hasSearched by remember { mutableStateOf(false) }
    var sortOrder by remember { mutableStateOf("price_asc") }
    var stopsFilter by remember { mutableStateOf("all") }

    val filteredResults = remember(searchResults, sortOrder, stopsFilter) {
        var list = if (stopsFilter == "direct") searchResults.filter { it.stops == 0 } else searchResults
        list = when (sortOrder) {
            "price_desc" -> list.sortedByDescending { it.price }
            else -> list.sortedBy { it.price }
        }
        list
    }

    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Column {
                Text("SkyZar", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                Text("Where will we go today?", color = Color.Gray)
            }
        }
        item {
            BookingCard { from, to, date, passengers ->
                isSearching = true
                hasSearched = true
                sortOrder = "price_asc"
                stopsFilter = "all"
                scope.launch {
                    delay(1500)
                    searchResults = generateFlightResults(from, to, date, passengers)
                    isSearching = false
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text(
                    if (isSearching) "Searching..." else if (hasSearched) "Available Flights" else "Recommended for You",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (hasSearched && !isSearching) {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = sortOrder == "price_asc",
                        onClick = { sortOrder = "price_asc" },
                        label = { Text("Price ↑", fontSize = 12.sp) },
                        leadingIcon = if (sortOrder == "price_asc") {{ Icon(Icons.Default.Check, null, Modifier.size(14.dp)) }} else null
                    )
                    FilterChip(
                        selected = sortOrder == "price_desc",
                        onClick = { sortOrder = "price_desc" },
                        label = { Text("Price ↓", fontSize = 12.sp) },
                        leadingIcon = if (sortOrder == "price_desc") {{ Icon(Icons.Default.Check, null, Modifier.size(14.dp)) }} else null
                    )
                    FilterChip(
                        selected = stopsFilter == "direct",
                        onClick = { stopsFilter = if (stopsFilter == "direct") "all" else "direct" },
                        label = { Text("Direct only", fontSize = 12.sp) },
                        leadingIcon = if (stopsFilter == "direct") {{ Icon(Icons.Default.Check, null, Modifier.size(14.dp)) }} else null
                    )
                }
            }
        }
        if (isSearching) {
            item { Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) { CircularProgressIndicator() } }
        } else {
            if (hasSearched) {
                if (filteredResults.isEmpty()) {
                    item { EmptyResultsView() }
                } else {
                    items(filteredResults) { flight ->
                        FlightItem(flight) { onFlightClick(flight) }
                    }
                }
            } else {
                items(featuredDeals) { deal ->
                    DealItem(deal) { onDealClick(deal) }
                }
            }
        }
    }
}

// --- BookingCard ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountryPickerDialog(
    title: String,
    countries: List<String>,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(search) { countries.filter { it.contains(search, true) } }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF111827),
        title = { Text(title, color = Color(0xFFF0F2F8), fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Search country") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFFF0F2F8),
                        unfocusedTextColor = Color(0xFFF0F2F8),
                        focusedBorderColor = Color(0xFFC9A84C),
                        unfocusedBorderColor = Color(0xFF2A3A55),
                        focusedLabelColor = Color(0xFF8A9BB8),
                        unfocusedLabelColor = Color(0xFF8A9BB8),
                        cursorColor = Color(0xFFC9A84C)
                    ),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(filtered) { country ->
                        Text(
                            text = country,
                            color = Color(0xFFF0F2F8),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(country); onDismiss() }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            fontSize = 15.sp
                        )
                        HorizontalDivider(color = Color(0xFF2A3A55))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onDismiss) { Text("Cancel", color = Color(0xFFC9A84C)) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingCard(onSearch: (String, String, Long, Int) -> Unit) {
    val countries = airportData.keys.sorted()

    var isRoundTrip by remember { mutableStateOf(false) }

    var showFromCountryDialog by remember { mutableStateOf(false) }
    var selectedFromCountry by remember { mutableStateOf("USA") }

    var fromAirportExpanded by remember { mutableStateOf(false) }
    val fromAirports = airportData[selectedFromCountry] ?: emptyList()
    var selectedFromAirport by remember { mutableStateOf(fromAirports.firstOrNull()?.name ?: "") }

    var showToCountryDialog by remember { mutableStateOf(false) }
    var selectedToCountry by remember { mutableStateOf("Turkey") }

    var toAirportExpanded by remember { mutableStateOf(false) }
    val toAirports = airportData[selectedToCountry] ?: emptyList()
    var selectedToAirport by remember { mutableStateOf(toAirports.firstOrNull()?.name ?: "") }

    var showDeparturePicker by remember { mutableStateOf(false) }
    val departureDateState = rememberDatePickerState(System.currentTimeMillis())

    var showReturnPicker by remember { mutableStateOf(false) }
    val returnDateState = rememberDatePickerState(System.currentTimeMillis() + 86400000L * 7)

    var passengerCount by remember { mutableIntStateOf(1) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor        = Color(0xFFF0F2F8),
        unfocusedTextColor      = Color(0xFFF0F2F8),
        disabledTextColor       = Color(0xFFF0F2F8),
        focusedContainerColor   = Color(0xFF1A2236),
        unfocusedContainerColor = Color(0xFF1A2236),
        disabledContainerColor  = Color(0xFF1A2236),
        focusedBorderColor      = Color(0xFFC9A84C),
        unfocusedBorderColor    = Color(0xFF2A3A55),
        disabledBorderColor     = Color(0xFF2A3A55),
        focusedLabelColor       = Color(0xFF8A9BB8),
        unfocusedLabelColor     = Color(0xFF8A9BB8),
        disabledLabelColor      = Color(0xFF8A9BB8),
        focusedTrailingIconColor   = Color(0xFF8A9BB8),
        unfocusedTrailingIconColor = Color(0xFF8A9BB8),
        focusedLeadingIconColor    = Color(0xFF8A9BB8),
        unfocusedLeadingIconColor  = Color(0xFF8A9BB8),
        disabledLeadingIconColor   = Color(0xFF8A9BB8),
    )

    // Country picker dialogs
    if (showFromCountryDialog) {
        CountryPickerDialog(
            title = "Select Departure Country",
            countries = countries,
            onDismiss = { showFromCountryDialog = false },
            onSelect = { c ->
                selectedFromCountry = c
                selectedFromAirport = airportData[c]?.firstOrNull()?.name ?: ""
            }
        )
    }
    if (showToCountryDialog) {
        CountryPickerDialog(
            title = "Select Destination Country",
            countries = countries,
            onDismiss = { showToCountryDialog = false },
            onSelect = { c ->
                selectedToCountry = c
                selectedToAirport = airportData[c]?.firstOrNull()?.name ?: ""
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2A3A55))
    ) {
        Column(Modifier.padding(20.dp)) {
            // Round Trip Toggle
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text("Search Flights", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFFF0F2F8))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Round Trip", fontSize = 12.sp, color = Color(0xFF8A9BB8))
                    Switch(
                        checked = isRoundTrip,
                        onCheckedChange = { isRoundTrip = it },
                        modifier = Modifier.graphicsLayer { scaleX = 0.7f; scaleY = 0.7f }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // From Section
            Text("From", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF8A9BB8))
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f).clickable { showFromCountryDialog = true }) {
                    OutlinedTextField(
                        value = selectedFromCountry,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Country") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = false,
                        colors = fieldColors
                    )
                }
                ExposedDropdownMenuBox(fromAirportExpanded, { fromAirportExpanded = !fromAirportExpanded }, Modifier.weight(1.5f)) {
                    OutlinedTextField(selectedFromAirport, {}, readOnly = true, label = { Text("City/Airport") }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true), trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(fromAirportExpanded) }, colors = fieldColors)
                    ExposedDropdownMenu(fromAirportExpanded, { fromAirportExpanded = false }, containerColor = Color(0xFF1A2236)) {
                        fromAirports.forEach { a ->
                            DropdownMenuItem(text = { Text("${a.city} (${a.code})", color = Color(0xFFF0F2F8)) }, onClick = { selectedFromAirport = a.name; fromAirportExpanded = false })
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // To Section
            Text("To", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF8A9BB8))
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f).clickable { showToCountryDialog = true }) {
                    OutlinedTextField(
                        value = selectedToCountry,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Country") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = false,
                        colors = fieldColors
                    )
                }
                ExposedDropdownMenuBox(toAirportExpanded, { toAirportExpanded = !toAirportExpanded }, Modifier.weight(1.5f)) {
                    OutlinedTextField(selectedToAirport, {}, readOnly = true, label = { Text("City/Airport") }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, true), trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(toAirportExpanded) }, colors = fieldColors)
                    ExposedDropdownMenu(toAirportExpanded, { toAirportExpanded = false }, containerColor = Color(0xFF1A2236)) {
                        toAirports.forEach { a ->
                            DropdownMenuItem(text = { Text("${a.city} (${a.code})", color = Color(0xFFF0F2F8)) }, onClick = { selectedToAirport = a.name; toAirportExpanded = false })
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Passengers row
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text("Passengers", fontSize = 14.sp, color = Color(0xFF8A9BB8))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconButton(onClick = { if (passengerCount > 1) passengerCount-- }, modifier = Modifier.size(32.dp)) {
                        Text("−", fontSize = 20.sp, color = Color(0xFFC9A84C), fontWeight = FontWeight.Bold)
                    }
                    Text("$passengerCount", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF0F2F8))
                    IconButton(onClick = { if (passengerCount < 9) passengerCount++ }, modifier = Modifier.size(32.dp)) {
                        Text("+", fontSize = 20.sp, color = Color(0xFFC9A84C), fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Dates Section
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f).clickable { showDeparturePicker = true }) {
                    OutlinedTextField(
                        value = departureDateState.selectedDateMillis?.let {
                            java.text.SimpleDateFormat("EEE MMM dd", Locale.getDefault()).format(Date(it))
                        } ?: "Select Date",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Departure") },
                        leadingIcon = { Icon(Icons.Default.DateRange, null, Modifier.size(18.dp)) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = false,
                        colors = fieldColors
                    )
                }
                if (isRoundTrip) {
                    Box(modifier = Modifier.weight(1f).clickable { showReturnPicker = true }) {
                        OutlinedTextField(
                            value = returnDateState.selectedDateMillis?.let {
                                java.text.SimpleDateFormat("EEE MMM dd", Locale.getDefault()).format(Date(it))
                            } ?: "Select Date",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Return") },
                            leadingIcon = { Icon(Icons.Default.DateRange, null, Modifier.size(18.dp)) },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = false,
                            colors = fieldColors
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            AnimatedButton(
                { onSearch(selectedFromCountry, selectedToCountry, departureDateState.selectedDateMillis ?: 0, passengerCount) },
                Modifier.fillMaxWidth().height(56.dp)
            ) {
                Icon(Icons.Default.Search, null)
                Spacer(Modifier.width(8.dp))
                Text("Search Flights")
            }
        }
    }

    if (showDeparturePicker) {
        DatePickerDialog(
            onDismissRequest = { showDeparturePicker = false },
            confirmButton = { TextButton({ showDeparturePicker = false }) { Text("OK") } },
            dismissButton = { TextButton({ showDeparturePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = departureDateState) }
    }

    if (showReturnPicker) {
        DatePickerDialog(
            onDismissRequest = { showReturnPicker = false },
            confirmButton = { TextButton({ showReturnPicker = false }) { Text("OK") } },
            dismissButton = { TextButton({ showReturnPicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = returnDateState) }
    }
}

// --- FlightOverviewCard ---

@Composable
fun FlightOverviewCard(flight: Flight) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
        Row(Modifier.padding(20.dp).fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Column { Text(flight.departureTime, fontSize = 24.sp, fontWeight = FontWeight.Bold); Text(flight.fromCode, fontWeight = FontWeight.Bold) }
            Icon(Icons.Default.Flight, null, Modifier.graphicsLayer { rotationZ = 90f })
            Column(horizontalAlignment = Alignment.End) { Text(flight.arrivalTime, fontSize = 24.sp, fontWeight = FontWeight.Bold); Text(flight.toCode, fontWeight = FontWeight.Bold) }
        }
    }
}

// --- DealItem ---

@Composable
fun DealItem(deal: FlightDeal, onClick: () -> Unit) {
    var timeLeft by remember { mutableIntStateOf(30 * 60) }

    LaunchedEffect(key1 = deal) {
        val elapsed = (System.currentTimeMillis() - deal.startTime) / 1000
        timeLeft = (30 * 60 - elapsed).toInt().coerceAtLeast(0)
        while (timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
    }

    val isExpired = timeLeft <= 0
    val flight = deal.toFlight()

    androidx.compose.foundation.BorderStroke(1.dp, if (isExpired) Color(0xFF2A3A55) else Color(0xFFC9A84C).copy(alpha = 0.5f)).let { border ->
        Card(
            modifier = Modifier.fillMaxWidth().clickable { onClick() },
            shape = RoundedCornerShape(16.dp),
            colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color(0xFF111827)),
            border = border
        ) {
            Column(Modifier.padding(16.dp)) {
                // Header row: route label + timer/expired tag
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text(deal.route, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFF0F2F8))
                    if (!isExpired) {
                        androidx.compose.material3.Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF3A1A1A)
                        ) {
                            Text(
                                String.format(Locale.getDefault(), "%02d:%02d", timeLeft / 60, timeLeft % 60),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                fontSize = 12.sp,
                                color = Color(0xFFFF6B6B),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Text("Offer expired", fontSize = 12.sp, color = Color(0xFF8A9BB8))
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Flight route row
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Column {
                        Text(flight.fromCode, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF0F2F8))
                        Text(flight.departureTime, fontSize = 12.sp, color = Color(0xFF8A9BB8))
                        Text(flight.fromAirport.split(" ").take(2).joinToString(" "), fontSize = 11.sp, color = Color(0xFF8A9BB8))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Flight,
                            null,
                            Modifier.size(18.dp).graphicsLayer { rotationZ = 90f },
                            tint = if (isExpired) Color(0xFF8A9BB8) else Color(0xFFC9A84C)
                        )
                        Text(flight.duration, fontSize = 11.sp, color = Color(0xFF8A9BB8))
                        Text("Direct", fontSize = 11.sp, color = Color(0xFF4CAF50))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(flight.toCode, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF0F2F8))
                        Text(flight.arrivalTime, fontSize = 12.sp, color = Color(0xFF8A9BB8))
                        Text(flight.toAirport.split(" ").take(2).joinToString(" "), fontSize = 11.sp, color = Color(0xFF8A9BB8))
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Price row
                Row(Modifier.fillMaxWidth(), Arrangement.End, Alignment.CenterVertically) {
                    if (!isExpired) {
                        Text(
                            "$${deal.originalPrice}",
                            style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough),
                            fontSize = 13.sp,
                            color = Color(0xFF8A9BB8)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        "$${if (isExpired) deal.originalPrice else deal.discountedPrice}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = if (isExpired) Color(0xFF8A9BB8) else Color(0xFFC9A84C)
                    )
                }
            }
        }
    }
}

// --- EmptyResultsView ---

@Composable
fun EmptyResultsView() {
    Column(Modifier.fillMaxWidth().padding(48.dp), Arrangement.Center, Alignment.CenterHorizontally) {
        Icon(Icons.Default.SentimentVeryDissatisfied, null, Modifier.size(64.dp), Color.Gray)
        Text("No flights found.", color = Color.Gray)
    }
}
