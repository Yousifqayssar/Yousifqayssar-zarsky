package com.skyzar.zar.navigation

import com.skyzar.zar.data.model.BookedFlight
import com.skyzar.zar.data.model.Flight
import com.skyzar.zar.data.model.UserProfile

sealed class Screen {
    object Login : Screen()
    object Home : Screen()
    data class FlightDetails(val flight: Flight) : Screen()
    data class Payment(val flight: Flight) : Screen()
    data class PassengerInfo(val flight: Flight) : Screen()
    object Trending : Screen()
    object Profile : Screen()
    object History : Screen()
    object Settings : Screen()
    data class Boarding(val bookedFlight: BookedFlight) : Screen()
    data class BookingSuccess(val flight: Flight, val bookingId: String = "") : Screen()
    data class Ticket(val flight: Flight, val profile: UserProfile, val selectedSeat: String? = null, val bookingId: String = "") : Screen()
}
