package com.babyfood.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
        isLenient = false
    }
    private val displayFormat = SimpleDateFormat("MM月dd日", Locale.getDefault())
    private val monthFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())

    fun formatDate(date: Date): String = dateFormat.format(date)

    fun formatDisplayDate(date: Date): String = displayFormat.format(date)

    fun formatMonth(date: Date): String = monthFormat.format(date)

    fun parseDate(dateString: String): Date? {
        return try {
            dateFormat.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }

    fun getCurrentDate(): String = dateFormat.format(Date())

    fun calculateMonths(birthDateString: String): Int {
        val birthDate = parseDate(birthDateString) ?: return 0
        val today = Date()
        
        val birthCalendar = Calendar.getInstance().apply { time = birthDate }
        val todayCalendar = Calendar.getInstance().apply { time = today }
        
        var months = (todayCalendar.get(Calendar.YEAR) - birthCalendar.get(Calendar.YEAR)) * 12
        months += todayCalendar.get(Calendar.MONTH) - birthCalendar.get(Calendar.MONTH)
        
        if (todayCalendar.get(Calendar.DAY_OF_MONTH) < birthCalendar.get(Calendar.DAY_OF_MONTH)) {
            months--
        }
        
        return maxOf(0, months)
    }

    fun getMonthRange(months: Int): Pair<Int, Int> {
        return when {
            months < 6 -> 6 to 8
            months < 8 -> 8 to 10
            months < 10 -> 10 to 12
            months < 12 -> 12 to 15
            months < 15 -> 15 to 18
            months < 18 -> 18 to 24
            else -> 24 to 36
        }
    }
}
