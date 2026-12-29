package com.example.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object FormatUtils {
    fun formatCountdown(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val h = safe / 3600
        val m = (safe % 3600) / 60
        val s = safe % 60
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    fun formatDurationReadable(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val h = safe / 3600
        val m = (safe % 3600) / 60
        val s = safe % 60
        return when {
            h > 0 -> "${h}h ${m}m ${s}s"
            m > 0 -> "${m}m ${s}s"
            else -> "${s}s"
        }
    }

    fun formatDateTime(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.US)
        return sdf.format(Date(millis))
    }

    fun optionLetter(index: Int): String = when (index) {
        0 -> "A"
        1 -> "B"
        2 -> "C"
        3 -> "D"
        else -> ""
    }

    fun answersMatch(userAnswer: String, correctAnswer: String, isNumerical: Boolean): Boolean {
        val u = userAnswer.trim()
        val c = correctAnswer.trim()
        if (u.isEmpty()) return false
        return if (isNumerical) {
            val ud = u.toDoubleOrNull()
            val cd = c.toDoubleOrNull()
            if (ud != null && cd != null) abs(ud - cd) < 0.01 else u.equals(c, ignoreCase = true)
        } else {
            u.equals(c, ignoreCase = true)
        }
    }
}
