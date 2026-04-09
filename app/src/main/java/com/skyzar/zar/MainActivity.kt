package com.skyzar.zar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.skyzar.zar.data.model.BookedFlight
import com.skyzar.zar.data.model.Flight
import com.skyzar.zar.data.model.UserProfile
import com.skyzar.zar.navigation.Screen
import com.skyzar.zar.ui.components.AnimeNavBar
import com.skyzar.zar.ui.screens.BoardingScreen
import com.skyzar.zar.ui.screens.BookingHistoryScreen
import com.skyzar.zar.ui.screens.BookingSuccessScreen
import com.skyzar.zar.ui.screens.FlightBookingScreen
import com.skyzar.zar.ui.screens.FlightDetailScreen
import com.skyzar.zar.ui.screens.LoginScreen
import com.skyzar.zar.ui.screens.PassengerInfoScreen
import com.skyzar.zar.ui.screens.PaymentScreen
import com.skyzar.zar.ui.screens.ProfileScreen
import com.skyzar.zar.ui.screens.TicketScreen
import com.skyzar.zar.ui.screens.SettingsScreen
import com.skyzar.zar.ui.screens.TrendingScreen
import com.skyzar.zar.ui.screens.toFlight
import com.skyzar.zar.ui.theme.ZarTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = Firebase.auth
        enableEdgeToEdge()
        setContent {
            ZarTheme {
                val startScreen = if (auth.currentUser != null) Screen.Home else Screen.Login
                var currentScreen by remember { mutableStateOf<Screen>(startScreen) }
                var userProfile by remember {
                    mutableStateOf(
                        UserProfile(
                            email = auth.currentUser?.email ?: "",
                            name = auth.currentUser?.email?.substringBefore("@") ?: ""
                        )
                    )
                }
                var bookedFlights by remember { mutableStateOf<List<BookedFlight>>(emptyList()) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(400)) togetherWith
                            fadeOut(animationSpec = tween(400))
                        },
                        label = "ScreenTransition"
                    ) { screen ->
                        when (screen) {
                            is Screen.Login -> LoginScreen(onLoginSuccess = { email, name, phone ->
                                userProfile = userProfile.copy(
                                    email = email,
                                    name = name.ifEmpty { email.substringBefore("@") }
                                )
                                currentScreen = Screen.Home
                            })
                            is Screen.Boarding -> BoardingScreen(
                                bookedFlight = screen.bookedFlight,
                                onBack = { currentScreen = Screen.History },
                                onSeatConfirmed = { seat ->
                                    bookedFlights = bookedFlights.map {
                                        if (it.bookingId == screen.bookedFlight.bookingId) it.copy(selectedSeat = seat)
                                        else it
                                    }
                                    currentScreen = Screen.History
                                }
                            )
                            is Screen.Home, is Screen.Profile, is Screen.Trending, is Screen.History, is Screen.Settings -> Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                bottomBar = {
                                    AnimeNavBar(
                                        currentScreen = screen,
                                        onItemSelected = { currentScreen = it }
                                    )
                                }
                            ) { innerPadding ->
                                when (screen) {
                                    is Screen.Home -> FlightBookingScreen(
                                        modifier = Modifier.padding(innerPadding),
                                        userEmail = userProfile.email,
                                        onFlightClick = { currentScreen = Screen.FlightDetails(it) },
                                        onDealClick = { deal ->
                                            currentScreen = Screen.FlightDetails(deal.toFlight())
                                        }
                                    )
                                    is Screen.Profile -> ProfileScreen(
                                        modifier = Modifier.padding(innerPadding),
                                        profile = userProfile,
                                        onUpdateProfile = { userProfile = it },
                                        onLogout = {
                                            auth.signOut()
                                            currentScreen = Screen.Login
                                        }
                                    )
                                    is Screen.Trending -> TrendingScreen(
                                        modifier = Modifier.padding(innerPadding),
                                        onBack = { currentScreen = Screen.Home },
                                        onFlightClick = { currentScreen = Screen.FlightDetails(it) }
                                    )
                                    is Screen.History -> BookingHistoryScreen(
                                        modifier = Modifier.padding(innerPadding),
                                        bookedFlights = bookedFlights,
                                        onTicketClick = { booked ->
                                            currentScreen = Screen.Ticket(booked.flight, userProfile, booked.selectedSeat, booked.bookingId)
                                        },
                                        onBoardClick = { booked -> currentScreen = Screen.Boarding(booked) }
                                    )
                                    is Screen.Settings -> SettingsScreen(
                                        modifier = Modifier.padding(innerPadding),
                                        profile = userProfile,
                                        onLogout = {
                                            auth.signOut()
                                            currentScreen = Screen.Login
                                        }
                                    )
                                    else -> {}
                                }
                            }
                            is Screen.FlightDetails -> FlightDetailScreen(
                                flight = screen.flight,
                                onBack = { currentScreen = Screen.Home },
                                onProceedToPayment = { modifiedFlight -> currentScreen = Screen.Payment(modifiedFlight) }
                            )
                            is Screen.Payment -> PaymentScreen(
                                flight = screen.flight,
                                walletBalance = userProfile.walletBalance,
                                onBack = { currentScreen = Screen.FlightDetails(screen.flight) },
                                onPaySuccess = { isWallet ->
                                    if (isWallet) {
                                        userProfile = userProfile.copy(walletBalance = userProfile.walletBalance - screen.flight.price)
                                    }
                                    currentScreen = Screen.PassengerInfo(screen.flight)
                                }
                            )
                            is Screen.PassengerInfo -> PassengerInfoScreen(
                                onBack = { currentScreen = Screen.Payment(screen.flight) },
                                onComplete = { fullName, passport ->
                                    val bookingId = "SKY-${(10000..99999).random()}"
                                    val dateStr = java.text.SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
                                    bookedFlights = bookedFlights + BookedFlight(
                                        flight = screen.flight,
                                        passengerName = fullName,
                                        bookingDate = dateStr,
                                        bookingId = bookingId
                                    )
                                    userProfile = userProfile.copy(
                                        name = fullName,
                                        passportNumber = passport,
                                        points = userProfile.points + 100,
                                        lastAirline = screen.flight.airline
                                    )
                                    currentScreen = Screen.BookingSuccess(screen.flight, bookingId)
                                }
                            )
                            is Screen.BookingSuccess -> BookingSuccessScreen(
                                flight = screen.flight,
                                onDone = { currentScreen = Screen.Ticket(screen.flight, userProfile, bookingId = screen.bookingId) }
                            )
                            is Screen.Ticket -> TicketScreen(
                                flight = screen.flight,
                                profile = userProfile,
                                selectedSeat = screen.selectedSeat,
                                bookingId = screen.bookingId,
                                onBack = { currentScreen = Screen.Home }
                            )
                        }
                    }
                }
            }
        }
    }
}
