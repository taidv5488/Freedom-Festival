package com.example.ticketsave.data.repository

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class CalendarDayModel(
    val dayNumber: Int,
    val year: Int,
    val month: Int, // 0-based (0 = January)
    val dateString: String, // format "yyyy-MM-dd"
    val isCurrentMonth: Boolean,
    val bookedTitles: List<String> = emptyList(),
    val favoriteTitles: List<String> = emptyList()
)

object CalendarHelper {

    fun parseDateToStandardString(dateStr: String): String {
        if (dateStr.isBlank()) return ""
        val cleaned = dateStr.trim()
        // Try various common formats
        val formats = listOf(
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()),
            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()),
            SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()),
            SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        )
        for (fmt in formats) {
            try {
                fmt.isLenient = false
                val date = fmt.parse(cleaned)
                if (date != null) {
                    val outFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    return outFmt.format(date)
                }
            } catch (_: Exception) {
            }
        }
        return cleaned
    }

    fun getMonthDays(year: Int, month: Int): List<CalendarDayModel> {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }

        val days = mutableListOf<CalendarDayModel>()
        val maxDaysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        
        // Find day of week for 1st of month (Sunday = 1, Monday = 2, ...)
        // Convert to Monday start: Monday = 0, Tuesday = 1, ..., Sunday = 6
        val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val offset = if (firstDayOfWeek == Calendar.SUNDAY) 6 else firstDayOfWeek - Calendar.SUNDAY - 1

        // Previous month trailing days
        val prevCalendar = calendar.clone() as Calendar
        prevCalendar.add(Calendar.MONTH, -1)
        val maxDaysInPrevMonth = prevCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        for (i in offset - 1 downTo 0) {
            val dayNum = maxDaysInPrevMonth - i
            val pYear = prevCalendar.get(Calendar.YEAR)
            val pMonth = prevCalendar.get(Calendar.MONTH)
            val dateStr = String.format(Locale.getDefault(), "%04d-%02d-%02d", pYear, pMonth + 1, dayNum)
            days.add(CalendarDayModel(dayNum, pYear, pMonth, dateStr, false))
        }

        // Current month days
        val outFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        for (day in 1..maxDaysInMonth) {
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, day)
            val dateStr = outFmt.format(calendar.time)
            days.add(CalendarDayModel(day, year, month, dateStr, true))
        }

        // Next month leading days to complete grid (multiple of 7, usually 35 or 42 cells)
        val remainingCells = (7 - (days.size % 7)) % 7
        val nextCalendar = calendar.clone() as Calendar
        nextCalendar.add(Calendar.MONTH, 1)
        val nYear = nextCalendar.get(Calendar.YEAR)
        val nMonth = nextCalendar.get(Calendar.MONTH)
        for (day in 1..remainingCells) {
            val dateStr = String.format(Locale.getDefault(), "%04d-%02d-%02d", nYear, nMonth + 1, day)
            days.add(CalendarDayModel(day, nYear, nMonth, dateStr, false))
        }

        return days
    }

    val monthNames = listOf(
        "Tháng 1", "Tháng 2", "Tháng 3", "Tháng 4", "Tháng 5", "Tháng 6",
        "Tháng 7", "Tháng 8", "Tháng 9", "Tháng 10", "Tháng 11", "Tháng 12"
    )
}
