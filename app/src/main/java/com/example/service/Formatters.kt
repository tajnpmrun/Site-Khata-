package com.example.service

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*

object Formatters {

    /**
     * Formats amount into Indian numbering system: ₹12,40,500.00 or ₹12,40,500
     */
    fun formatCurrency(amount: Double, showDecimals: Boolean = false): String {
        val isNegative = amount < 0
        val absAmount = Math.abs(amount)
        val intPart = absAmount.toLong()
        val decimalPart = Math.round((absAmount - intPart) * 100)

        val intStr = intPart.toString()
        val formattedInt = StringBuilder()

        if (intStr.length <= 3) {
            formattedInt.append(intStr)
        } else {
            val lastThree = intStr.substring(intStr.length - 3)
            val remaining = intStr.substring(0, intStr.length - 3)
            val groups = mutableListOf<String>()
            var idx = remaining.length
            while (idx > 0) {
                val start = Math.max(0, idx - 2)
                groups.add(0, remaining.substring(start, idx))
                idx -= 2
            }
            formattedInt.append(groups.joinToString(",")).append(",").append(lastThree)
        }

        val prefix = if (isNegative) "-₹" else "₹"
        return if (showDecimals && decimalPart > 0) {
            "$prefix$formattedInt.${String.format(Locale.ENGLISH, "%02d", decimalPart)}"
        } else {
            "$prefix$formattedInt"
        }
    }

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
        return sdf.format(Date(timestamp))
    }

    fun formatDateShort(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yy", Locale.ENGLISH)
        return sdf.format(Date(timestamp))
    }

    fun formatDateTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH)
        return sdf.format(Date(timestamp))
    }

    fun formatRelativeDate(timestamp: Long): String {
        val calendar = Calendar.getInstance()
        val today = calendar.get(Calendar.DAY_OF_YEAR)
        val todayYear = calendar.get(Calendar.YEAR)

        calendar.timeInMillis = timestamp
        val targetDay = calendar.get(Calendar.DAY_OF_YEAR)
        val targetYear = calendar.get(Calendar.YEAR)

        return if (todayYear == targetYear) {
            when (today - targetDay) {
                0 -> "Today"
                1 -> "Yesterday"
                -1 -> "Tomorrow"
                else -> formatDate(timestamp)
            }
        } else {
            formatDate(timestamp)
        }
    }

    fun getStartOfDay(timestamp: Long = System.currentTimeMillis()): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}
