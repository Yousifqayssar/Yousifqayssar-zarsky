package com.skyzar.zar.data.model

import androidx.compose.ui.graphics.Color

data class StopInfo(
    val airportCode: String,
    val airportName: String,
    val city: String,
    val layoverDuration: String,
    val arrivalTime: String,
    val departureTime: String
)

data class Flight(
    val airline: String,
    val airlineColor: Color,
    val fromCode: String,
    val toCode: String,
    val fromAirport: String,
    val toAirport: String,
    val departureTime: String,
    val arrivalTime: String,
    val duration: String,
    val stops: Int,
    val price: Int,
    val stopDetails: List<StopInfo> = emptyList()
)
