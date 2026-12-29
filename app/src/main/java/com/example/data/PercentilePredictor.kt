package com.example.data

import com.example.model.Subject
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Predicts NTA JEE Mains overall and subject-wise percentiles & estimated AIR
 * based on recent (2024-2026) moderate-shift marks-vs-percentile trends
 * (300 marks overall; 100 marks per subject; ~14.5 lakh candidates).
 */
object PercentilePredictor {

    data class TrendPoint(val marks: Int, val percentile: Double, val label: String)

    val curvePoints: List<TrendPoint> = listOf(
        TrendPoint(-25, 0.5, "Min"),
        TrendPoint(0, 8.0, "0"),
        TrendPoint(20, 38.0, "20"),
        TrendPoint(40, 62.0, "40"),
        TrendPoint(60, 77.5, "60"),
        TrendPoint(80, 86.2, "80"),
        TrendPoint(100, 91.6, "100"),
        TrendPoint(120, 94.8, "120"),
        TrendPoint(140, 96.7, "140"),
        TrendPoint(160, 97.9, "160"),
        TrendPoint(180, 98.75, "180"),
        TrendPoint(200, 99.28, "200"),
        TrendPoint(220, 99.60, "220"),
        TrendPoint(240, 99.80, "240"),
        TrendPoint(260, 99.92, "260"),
        TrendPoint(280, 99.98, "280"),
        TrendPoint(300, 100.0, "300")
    )

    // Moderate-shift NTA JEE Mains subject-wise trends (out of 100 marks each)
    private val mathematicsCurvePoints: List<TrendPoint> = listOf(
        TrendPoint(-25, 0.2, "Min"),
        TrendPoint(-10, 1.5, "-10"),
        TrendPoint(0, 15.0, "0"),
        TrendPoint(5, 38.0, "5"),
        TrendPoint(10, 58.0, "10"),
        TrendPoint(15, 73.0, "15"),
        TrendPoint(20, 82.5, "20"),
        TrendPoint(25, 89.0, "25"),
        TrendPoint(30, 93.2, "30"),
        TrendPoint(35, 95.8, "35"),
        TrendPoint(40, 97.3, "40"),
        TrendPoint(45, 98.3, "45"),
        TrendPoint(50, 98.95, "50"),
        TrendPoint(55, 99.32, "55"),
        TrendPoint(60, 99.58, "60"),
        TrendPoint(68, 99.80, "68"),
        TrendPoint(76, 99.91, "76"),
        TrendPoint(84, 99.96, "84"),
        TrendPoint(92, 99.99, "92"),
        TrendPoint(100, 100.0, "100")
    )

    private val physicsCurvePoints: List<TrendPoint> = listOf(
        TrendPoint(-25, 0.2, "Min"),
        TrendPoint(-10, 1.2, "-10"),
        TrendPoint(0, 9.0, "0"),
        TrendPoint(10, 26.0, "10"),
        TrendPoint(20, 48.0, "20"),
        TrendPoint(30, 68.0, "30"),
        TrendPoint(40, 81.5, "40"),
        TrendPoint(50, 89.5, "50"),
        TrendPoint(60, 94.2, "60"),
        TrendPoint(68, 96.5, "68"),
        TrendPoint(75, 97.85, "75"),
        TrendPoint(80, 98.60, "80"),
        TrendPoint(85, 99.18, "85"),
        TrendPoint(90, 99.60, "90"),
        TrendPoint(95, 99.86, "95"),
        TrendPoint(100, 100.0, "100")
    )

    private val chemistryCurvePoints: List<TrendPoint> = listOf(
        TrendPoint(-25, 0.2, "Min"),
        TrendPoint(-10, 1.5, "-10"),
        TrendPoint(0, 11.0, "0"),
        TrendPoint(10, 32.0, "10"),
        TrendPoint(20, 56.0, "20"),
        TrendPoint(30, 74.5, "30"),
        TrendPoint(40, 85.5, "40"),
        TrendPoint(50, 92.2, "50"),
        TrendPoint(58, 95.5, "58"),
        TrendPoint(65, 97.35, "65"),
        TrendPoint(72, 98.55, "72"),
        TrendPoint(78, 99.20, "78"),
        TrendPoint(84, 99.62, "84"),
        TrendPoint(90, 99.85, "90"),
        TrendPoint(95, 99.95, "95"),
        TrendPoint(100, 100.0, "100")
    )

    val referenceMilestones: List<Pair<String, String>> = listOf(
        "99.5+ %ile" to "215 – 230 marks",
        "99.0+ %ile" to "190 – 205 marks",
        "98.0+ %ile" to "160 – 175 marks",
        "95.0+ %ile" to "122 – 135 marks",
        "90.0+ %ile" to "92 – 102 marks",
        "85.0+ %ile" to "75 – 84 marks"
    )

    fun predictPercentile(marks: Int): Double {
        return interpolateCurve(marks.toDouble(), curvePoints)
    }

    fun predictSubjectPercentile(subject: Subject, marks: Int, maxMarks: Int = 100): Double {
        val scaledMarks = if (maxMarks > 0 && maxMarks != 100) {
            (marks.toDouble() / maxMarks.toDouble()) * 100.0
        } else {
            marks.toDouble()
        }
        val points = when (subject) {
            Subject.MATHEMATICS -> mathematicsCurvePoints
            Subject.PHYSICS -> physicsCurvePoints
            Subject.CHEMISTRY -> chemistryCurvePoints
        }
        return interpolateCurve(scaledMarks, points)
    }

    private fun interpolateCurve(value: Double, points: List<TrendPoint>): Double {
        val minMarks = points.first().marks.toDouble()
        val maxMarks = points.last().marks.toDouble()
        val clamped = max(minMarks, min(maxMarks, value))
        for (i in 0 until points.lastIndex) {
            val p1 = points[i]
            val p2 = points[i + 1]
            if (clamped >= p1.marks && clamped <= p2.marks) {
                val fraction = (clamped - p1.marks) / (p2.marks - p1.marks).toDouble()
                val raw = p1.percentile + fraction * (p2.percentile - p1.percentile)
                return (raw * 100.0).roundToInt() / 100.0
            }
        }
        return if (clamped >= maxMarks) 100.0 else points.first().percentile
    }

    fun estimateRankRange(percentile: Double): String {
        val totalCandidates = 1_450_000.0
        val centerRank = max(1, ((100.0 - percentile) / 100.0 * totalCandidates).roundToInt())
        val low = max(1, (centerRank * 0.88).roundToInt())
        val high = max(low + 50, (centerRank * 1.12).roundToInt())
        return when {
            percentile >= 99.95 -> "Top 1,000"
            percentile >= 99.0 -> "AIR ${formatIndian(low)} – ${formatIndian(high)}"
            else -> "AIR ~${formatIndian(low)} – ${formatIndian(high)}"
        }
    }

    fun performanceRemark(percentile: Double): String = when {
        percentile >= 99.5 -> "Top NIT / IIIT-H Tier Score — Keep Polishing!"
        percentile >= 99.0 -> "Excellent! Strong Top NIT CSE Territory."
        percentile >= 97.5 -> "Great Score! Solid NIT / Good Branch Chance."
        percentile >= 95.0 -> "Good Momentum! Focus on Accuracy to Hit 99+."
        percentile >= 90.0 -> "Qualifying Comfortably — Cut Negative Marks."
        percentile >= 75.0 -> "Decent Base — Revise High-Weightage Chapters."
        else -> "Every Mock Counts — Analyze Mistakes & Bounce Back!"
    }

    private fun formatIndian(num: Int): String {
        val s = num.toString()
        if (s.length <= 3) return s
        val lastThree = s.takeLast(3)
        val rest = s.dropLast(3)
        val grouped = rest.reversed().chunked(2).joinToString(",").reversed()
        return "$grouped,$lastThree"
    }
}
