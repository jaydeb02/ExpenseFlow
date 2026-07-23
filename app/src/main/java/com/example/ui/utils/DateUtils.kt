package com.example.ui.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {

    fun getStartOfWeek(timeMs: Long, firstDayOfWeek: Int = Calendar.SUNDAY): Long {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = firstDayOfWeek
        cal.timeInMillis = timeMs
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)

        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        var diff = dayOfWeek - firstDayOfWeek
        if (diff < 0) diff += 7
        cal.add(Calendar.DAY_OF_MONTH, -diff)
        return cal.timeInMillis
    }

    fun getPeriodBoundaries(
        timeMs: Long,
        period: String,
        firstDayOfWeek: Int = Calendar.SUNDAY
    ): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = firstDayOfWeek
        cal.timeInMillis = timeMs

        return when (period.uppercase()) {
            "DAILY" -> {
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val start = cal.timeInMillis
                cal.add(Calendar.DAY_OF_YEAR, 1)
                val end = cal.timeInMillis
                Pair(start, end)
            }
            "WEEKLY" -> {
                val start = getStartOfWeek(timeMs, firstDayOfWeek)
                cal.timeInMillis = start
                cal.add(Calendar.DAY_OF_MONTH, 7)
                val end = cal.timeInMillis
                Pair(start, end)
            }
            "MONTHLY" -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val start = cal.timeInMillis
                cal.add(Calendar.MONTH, 1)
                val end = cal.timeInMillis
                Pair(start, end)
            }
            else -> { // YEARLY
                cal.set(Calendar.DAY_OF_YEAR, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val start = cal.timeInMillis
                cal.add(Calendar.YEAR, 1)
                val end = cal.timeInMillis
                Pair(start, end)
            }
        }
    }

    fun navigatePeriod(
        timeMs: Long,
        period: String,
        delta: Int,
        firstDayOfWeek: Int = Calendar.SUNDAY
    ): Long {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = firstDayOfWeek
        cal.timeInMillis = timeMs
        when (period.uppercase()) {
            "DAILY" -> cal.add(Calendar.DAY_OF_YEAR, delta)
            "WEEKLY" -> cal.add(Calendar.WEEK_OF_YEAR, delta)
            "MONTHLY" -> cal.add(Calendar.MONTH, delta)
            "YEARLY" -> cal.add(Calendar.YEAR, delta)
        }
        return cal.timeInMillis
    }

    fun formatPeriodHeaderLabel(
        timeMs: Long,
        period: String,
        firstDayOfWeek: Int = Calendar.SUNDAY
    ): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timeMs
        val now = Calendar.getInstance()

        return when (period.uppercase()) {
            "DAILY" -> {
                val isToday = cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                        cal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
                val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
                val isYesterday = cal.get(Calendar.YEAR) == yesterdayCal.get(Calendar.YEAR) &&
                        cal.get(Calendar.DAY_OF_YEAR) == yesterdayCal.get(Calendar.DAY_OF_YEAR)

                if (isToday) "Today (${SimpleDateFormat("MMM d", Locale.getDefault()).format(cal.time)})"
                else if (isYesterday) "Yesterday (${SimpleDateFormat("MMM d", Locale.getDefault()).format(cal.time)})"
                else SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault()).format(cal.time)
            }
            "WEEKLY" -> {
                val startMs = getStartOfWeek(timeMs, firstDayOfWeek)
                val endCal = Calendar.getInstance().apply {
                    timeInMillis = startMs
                    add(Calendar.DAY_OF_MONTH, 6)
                }
                val startStr = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(startMs))
                val endStr = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(endCal.time)
                "$startStr - $endStr"
            }
            "MONTHLY" -> {
                SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
            }
            else -> {
                SimpleDateFormat("yyyy", Locale.getDefault()).format(cal.time)
            }
        }
    }

    fun isCurrentPeriod(
        timeMs: Long,
        period: String,
        firstDayOfWeek: Int = Calendar.SUNDAY
    ): Boolean {
        val nowMs = System.currentTimeMillis()
        val (curStart, curEnd) = getPeriodBoundaries(nowMs, period, firstDayOfWeek)
        return timeMs in curStart until curEnd
    }

    // Ledger Grouping Key Helpers
    data class GroupKeyInfo(
        val key: String,
        val title: String,
        val sortOrderMs: Long
    )

    fun getGroupKeyForDay(timeMs: Long): GroupKeyInfo {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timeMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayStartMs = cal.timeInMillis

        val now = Calendar.getInstance()
        val isToday = cal.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val isYesterday = cal.get(Calendar.YEAR) == yesterdayCal.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == yesterdayCal.get(Calendar.DAY_OF_YEAR)

        val title = when {
            isToday -> "Today (${SimpleDateFormat("MMM d", Locale.getDefault()).format(cal.time)})"
            isYesterday -> "Yesterday (${SimpleDateFormat("MMM d", Locale.getDefault()).format(cal.time)})"
            else -> SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault()).format(cal.time)
        }

        return GroupKeyInfo(
            key = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time),
            title = title,
            sortOrderMs = dayStartMs
        )
    }

    fun getGroupKeyForWeek(timeMs: Long, firstDayOfWeek: Int = Calendar.SUNDAY): GroupKeyInfo {
        val startMs = getStartOfWeek(timeMs, firstDayOfWeek)
        val endCal = Calendar.getInstance().apply {
            timeInMillis = startMs
            add(Calendar.DAY_OF_MONTH, 6)
        }
        val startStr = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(startMs))
        val endStr = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(endCal.time)

        return GroupKeyInfo(
            key = "week_$startMs",
            title = "Week ($startStr - $endStr)",
            sortOrderMs = startMs
        )
    }

    fun getGroupKeyForMonth(timeMs: Long): GroupKeyInfo {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timeMs
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val monthStartMs = cal.timeInMillis

        return GroupKeyInfo(
            key = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(cal.time),
            title = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time),
            sortOrderMs = monthStartMs
        )
    }
}
