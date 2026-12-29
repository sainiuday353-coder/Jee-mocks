package com.example.model

import com.squareup.moshi.JsonClass

enum class Subject(val displayName: String, val shortLabel: String) {
    MATHEMATICS("Mathematics", "Maths"),
    PHYSICS("Physics", "Physics"),
    CHEMISTRY("Chemistry", "Chem")
}

enum class QuestionType(val label: String) {
    MCQ("Single Choice MCQ"),
    NUMERICAL("Numerical Value")
}

enum class QuestionStatus {
    NOT_VISITED,
    NOT_ANSWERED,
    ANSWERED,
    MARKED_FOR_REVIEW,
    ANSWERED_AND_MARKED
}

@JsonClass(generateAdapter = true)
data class QuestionDto(
    val number: Int,
    val subject: String,
    val type: String,
    val questionText: String,
    val options: List<String> = emptyList(),
    val correctAnswer: String,
    val solution: String = "",
    val diagramAsset: String? = null,
    val questionImageAsset: String? = null,
    val tableHeaders: List<String>? = null,
    val tableRows: List<List<String>>? = null
)

@JsonClass(generateAdapter = true)
data class MockTestDto(
    val id: String,
    val title: String,
    val sourceLabel: String,
    val durationMinutes: Int,
    val questions: List<QuestionDto>
)

data class Question(
    val number: Int,
    val subject: Subject,
    val type: QuestionType,
    val questionText: String,
    val options: List<String>,
    val correctAnswer: String,
    val solution: String,
    val diagramAsset: String?,
    val questionImageAsset: String?,
    val tableHeaders: List<String>?,
    val tableRows: List<List<String>>?
)

data class MockTest(
    val id: String,
    val title: String,
    val sourceLabel: String,
    val durationMinutes: Int,
    val questions: List<Question>
) {
    val totalMarks: Int get() = questions.size * 4
    val totalSeconds: Int get() = durationMinutes * 60
}

data class QuestionResponse(
    val answer: String? = null,
    val visited: Boolean = false,
    val markedForReview: Boolean = false
) {
    val status: QuestionStatus
        get() = when {
            !answer.isNullOrBlank() && markedForReview -> QuestionStatus.ANSWERED_AND_MARKED
            markedForReview -> QuestionStatus.MARKED_FOR_REVIEW
            !answer.isNullOrBlank() -> QuestionStatus.ANSWERED
            visited -> QuestionStatus.NOT_ANSWERED
            else -> QuestionStatus.NOT_VISITED
        }
}

data class SubjectResult(
    val subject: Subject,
    val totalQuestions: Int,
    val attempted: Int,
    val correct: Int,
    val incorrect: Int,
    val unattempted: Int,
    val positiveMarks: Int,
    val negativeMarks: Int,
    val netMarks: Int,
    val maxMarks: Int,
    val timeSpentSeconds: Int,
    val percentile: Double = 0.0
) {
    val accuracyPercent: Double
        get() = if (attempted == 0) 0.0 else (correct.toDouble() / attempted) * 100.0
}

data class QuestionReviewItem(
    val question: Question,
    val userAnswer: String?,
    val isCorrect: Boolean,
    val isAttempted: Boolean,
    val marksAwarded: Int
)

data class TestResultSummary(
    val attemptId: Long,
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
    val subjectResults: List<SubjectResult>,
    val reviewItems: List<QuestionReviewItem>,
    val completedAtMillis: Long
) {
    val attemptedCount: Int get() = correctCount + incorrectCount
    val accuracyPercent: Double
        get() = if (attemptedCount == 0) 0.0 else (correctCount.toDouble() / attemptedCount) * 100.0
}

data class UserProfile(
    val name: String = "",
    val photoPath: String? = null,
    val studentClass: String = "Class 12",
    val dob: String = "",
    val isSaved: Boolean = false
)

sealed interface AppScreen {
    data object Welcome : AppScreen
    data class Profile(val isOnboarding: Boolean) : AppScreen
    data object Dashboard : AppScreen
    data object MockTests : AppScreen
    data object RevisionNotes : AppScreen
    data object NcertBooks : AppScreen
    data object MindMaps : AppScreen
    data object Pyqs : AppScreen
    data class Exam(val testId: String) : AppScreen
    data class Result(val attemptId: Long? = null) : AppScreen
}
