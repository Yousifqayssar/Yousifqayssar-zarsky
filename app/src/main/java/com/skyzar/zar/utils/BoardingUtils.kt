package com.skyzar.zar.utils

import java.util.Calendar

// Returns true if current time is within 3 hours before the flight's departure
fun isWithinBoardingWindow(departureTime: String): Boolean {
    val parts = departureTime.split(":")
    val depHour = parts.getOrNull(0)?.toIntOrNull() ?: return false
    val depMin  = parts.getOrNull(1)?.toIntOrNull() ?: 0
    val cal = Calendar.getInstance()
    val nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    val depMinutes = depHour * 60 + depMin
    val diff = depMinutes - nowMinutes
    return diff in 0..180
}

// Returns how many minutes remain until the boarding window opens (negative = already open)
fun minutesUntilBoardingOpens(departureTime: String): Int {
    val parts = departureTime.split(":")
    val depHour = parts.getOrNull(0)?.toIntOrNull() ?: return Int.MAX_VALUE
    val depMin  = parts.getOrNull(1)?.toIntOrNull() ?: 0
    val cal = Calendar.getInstance()
    val nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    val depMinutes = depHour * 60 + depMin
    return (depMinutes - 180) - nowMinutes
}
