package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "test_attempts")
data class TestAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val testId: String,
    val testTitle: String,
    val sourceLabel: String,
    val score: Int,
    val maxMarks: Int,
    val positiveMarks: Int,
    val negativeMarks: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val unattemptedCount: Int,
    val timeTakenSeconds: Int,
    val totalDurationSeconds: Int,
    val percentile: Double,
    val rankEstimate: String,
    val mathTimeSeconds: Int,
    val physicsTimeSeconds: Int,
    val chemistryTimeSeconds: Int,
    val responsesJson: String,
    val completedAtMillis: Long = System.currentTimeMillis()
)
