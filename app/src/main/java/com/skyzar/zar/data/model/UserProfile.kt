package com.skyzar.zar.data.model

data class UserProfile(
    val name: String = "",
    val passportNumber: String = "",
    val points: Int = 0,
    val lastAirline: String = "None",
    val email: String = "",
    val profilePicUri: String? = null,
    val walletBalance: Int = 0
)
