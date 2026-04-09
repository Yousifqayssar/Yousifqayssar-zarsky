package com.skyzar.zar.data.model

data class BookedFlight(
    val flight: Flight,
    val passengerName: String,
    val bookingDate: String,
    val bookingId: String,
    val selectedSeat: String? = null
)
