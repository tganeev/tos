package com.tos.app.utils

import java.util.Calendar

object TimeCalculator {

    fun isTimeForEveningCheckup(): Boolean {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        return hour >= 21
    }

    fun shouldRegenerate(lastRegenDate: Long): Boolean {
        val now = Calendar.getInstance()
        val last = Calendar.getInstance().apply { timeInMillis = lastRegenDate }

        return now.get(Calendar.DAY_OF_YEAR) != last.get(Calendar.DAY_OF_YEAR) ||
                now.get(Calendar.YEAR) != last.get(Calendar.YEAR)
    }

    fun getFormattedTime(seconds: Int): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        return String.format("%02d:%02d:%02d", hours, minutes, secs)
    }
}