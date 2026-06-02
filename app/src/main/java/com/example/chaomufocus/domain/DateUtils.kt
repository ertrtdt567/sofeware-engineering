package com.example.chaomufocus

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

fun currentDateText(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
}

fun dateTextDaysBefore(daysBefore: Int): String {
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, -daysBefore)
    return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
}

fun daysBetweenDateText(startDateText: String, endDateText: String): Long? {
    if (startDateText.isBlank() || endDateText.isBlank()) return null

    return try {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val startDate = format.parse(startDateText) ?: return null
        val endDate = format.parse(endDateText) ?: return null
        TimeUnit.MILLISECONDS.toDays(endDate.time - startDate.time)
    } catch (exception: Exception) {
        null
    }
}

