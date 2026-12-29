package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PercentilePredictor
import com.example.data.ProfileRepository
import com.example.data.ResultRepository
import com.example.data.TestRepository
import com.example.data.db.AppDatabase
import com.example.data.db.TestAttemptEntity
import com.example.model.AppScreen
import com.example.model.MockTest
import com.example.model.Question
import com.example.model.QuestionResponse
import com.example.model.QuestionReviewItem
import com.example.model.QuestionStatus
import com.example.model.QuestionType
import com.example.model.Subject
import com.example.model.SubjectResult
import com.example.model.TestResultSummary
import com.example.model.UserProfile
import com.example.util.FormatUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExamSessionState(
    val test: MockTest,
    val currentQuestionNumber: Int = 1,
    val currentSubject: Subject = Subject.MATHEMATICS,
    val responses: Map<Int, QuestionResponse> = mapOf(1 to QuestionResponse(visited = true)),
    val remainingSeconds: Int = test.totalSeconds,
    val subjectTimeSeconds: Map<Subject, Int> = mapOf(
        Subject.MATHEMATICS to 0,
        Subject.PHYSICS to 0,
        Subject.CHEMISTRY to 0
    ),
    val draftNumerical: String = ""
) {
    val currentQuestion: Question
        get() = test.questions.first { it.number == currentQuestionNumber }

    val sectionQuestions: List<Question>
        get() = test.questions.filter { it.subject == currentSubject }

    val elapsedSeconds: Int
        get() = (test.totalSeconds - remainingSeconds).coerceAtLeast(0)

    fun responseFor(number: Int): QuestionResponse = responses[number] ?: QuestionResponse()

    fun statusCount(status: QuestionStatus): Int =
        test.questions.count { responseFor(it.number).status == status }

    fun sectionAnsweredCount(subject: Subject): Int =
        test.questions.count { it.subject == subject && !responseFor(it.number).answer.isNullOrBlank() }

    val totalAnsweredCount: Int
        get() = test.questions.count { !responseFor(it.number).answer.isNullOrBlank() }
}

data class MainUiState(
    val isLoading: Boolean = true,
    val tests: List<MockTest> = emptyList(),
    val userProfile: UserProfile = UserProfile(),
    val currentScreen: AppScreen = AppScreen.Welcome,
    val examSession: ExamSessionState? = null,
    val currentResult: TestResultSummary? = null,
    val errorMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val testRepository = TestRepository(application)
    private val profileRepository = ProfileRepository(application)
    private val resultRepository = ResultRepository(
        AppDatabase.getInstance(application).testAttemptDao()
    )

    private val _uiState = MutableStateFlow(
        MainUiState(userProfile = profileRepository.loadProfile())
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val pastAttempts: StateFlow<List<TestAttemptEntity>> = resultRepository.allAttempts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            val tests = testRepository.loadAllTests()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    tests = tests,
                    errorMessage = if (tests.isEmpty()) "Unable to load mock test papers." else null
                )
            }
        }
    }

    fun onGetStartedClicked() {
        val profile = _uiState.value.userProfile
        val next = if (profile.isSaved) AppScreen.Dashboard else AppScreen.Profile(isOnboarding = true)
        _uiState.update { it.copy(currentScreen = next) }
    }

    fun openProfileEditor() {
        _uiState.update { it.copy(currentScreen = AppScreen.Profile(isOnboarding = false)) }
    }

    fun saveProfile(name: String, studentClass: String, dob: String, newPhotoUri: Uri?) {
        viewModelScope.launch {
            val saved = profileRepository.saveProfile(name, studentClass, dob, newPhotoUri)
            _uiState.update {
                it.copy(
                    userProfile = saved,
                    currentScreen = AppScreen.Dashboard
                )
            }
        }
    }

    fun openDashboard() {
        stopTimer()
        _uiState.update { it.copy(currentScreen = AppScreen.Dashboard, examSession = null) }
    }

    fun openMockTests() {
        _uiState.update { it.copy(currentScreen = AppScreen.MockTests) }
    }

    fun openRevisionNotes() {
        _uiState.update { it.copy(currentScreen = AppScreen.RevisionNotes) }
    }

    fun openNcertBooks() {
        _uiState.update { it.copy(currentScreen = AppScreen.NcertBooks) }
    }

    fun openMindMaps() {
        _uiState.update { it.copy(currentScreen = AppScreen.MindMaps) }
    }

    fun openPyqs() {
        _uiState.update { it.copy(currentScreen = AppScreen.Pyqs) }
    }

    fun startExam(testId: String) {
        val test = _uiState.value.tests.firstOrNull { it.id == testId } ?: return
        stopTimer()
        val firstQ = test.questions.first()
        val session = ExamSessionState(
            test = test,
            currentQuestionNumber = firstQ.number,
            currentSubject = firstQ.subject,
            responses = mapOf(firstQ.number to QuestionResponse(visited = true)),
            remainingSeconds = test.totalSeconds,
            draftNumerical = ""
        )
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.Exam(testId),
                examSession = session,
                currentResult = null
            )
        }
        startTimer()
    }

    private fun startTimer() {
        stopTimer()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                var shouldAutoSubmit = false
                _uiState.update { state ->
                    val s = state.examSession ?: return@update state
                    if (state.currentScreen !is AppScreen.Exam) return@update state
                    val nextRemaining = (s.remainingSeconds - 1).coerceAtLeast(0)
                    val updatedSubjectTimes = s.subjectTimeSeconds.toMutableMap()
                    updatedSubjectTimes[s.currentSubject] =
                        (updatedSubjectTimes[s.currentSubject] ?: 0) + 1
                    if (nextRemaining == 0) shouldAutoSubmit = true
                    state.copy(
                        examSession = s.copy(
                            remainingSeconds = nextRemaining,
                            subjectTimeSeconds = updatedSubjectTimes
                        )
                    )
                }
                if (shouldAutoSubmit) {
                    submitExam()
                    break
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    fun switchSection(subject: Subject) {
        _uiState.update { state ->
            val s = state.examSession ?: return@update state
            val synced = syncNumericalDraft(s)
            val firstInSection = synced.test.questions.firstOrNull { it.subject == subject }
                ?: return@update state
            state.copy(examSession = moveSessionToQuestion(synced, firstInSection.number))
        }
    }

    fun goToQuestion(questionNumber: Int) {
        _uiState.update { state ->
            val s = state.examSession ?: return@update state
            val synced = syncNumericalDraft(s)
            state.copy(examSession = moveSessionToQuestion(synced, questionNumber))
        }
    }

    fun selectMcqOption(optionLetter: String) {
        _uiState.update { state ->
            val s = state.examSession ?: return@update state
            val qNum = s.currentQuestionNumber
            val current = s.responseFor(qNum)
            val updated = current.copy(answer = optionLetter, visited = true)
            state.copy(
                examSession = s.copy(
                    responses = s.responses + (qNum to updated)
                )
            )
        }
    }

    fun updateNumericalDraft(input: String) {
        val cleaned = input.filter { it.isDigit() || it == '.' || it == '-' }.take(10)
        _uiState.update { state ->
            val s = state.examSession ?: return@update state
            val qNum = s.currentQuestionNumber
            val current = s.responseFor(qNum)
            val updated = current.copy(
                answer = cleaned.ifBlank { null },
                visited = true
            )
            state.copy(
                examSession = s.copy(
                    draftNumerical = cleaned,
                    responses = s.responses + (qNum to updated)
                )
            )
        }
    }

    fun clearCurrentResponse() {
        _uiState.update { state ->
            val s = state.examSession ?: return@update state
            val qNum = s.currentQuestionNumber
            val current = s.responseFor(qNum)
            val updated = current.copy(answer = null, visited = true)
            state.copy(
                examSession = s.copy(
                    draftNumerical = "",
                    responses = s.responses + (qNum to updated)
                )
            )
        }
    }

    fun saveAndNext() {
        _uiState.update { state ->
            val s = state.examSession ?: return@update state
            val synced = syncNumericalDraft(s)
            val qNum = synced.currentQuestionNumber
            val current = synced.responseFor(qNum)
            val updatedMap = synced.responses + (qNum to current.copy(visited = true))
            val nextNumber = if (qNum < synced.test.questions.size) qNum + 1 else qNum
            state.copy(
                examSession = moveSessionToQuestion(synced.copy(responses = updatedMap), nextNumber)
            )
        }
    }

    fun markForReviewAndNext() {
        _uiState.update { state ->
            val s = state.examSession ?: return@update state
            val synced = syncNumericalDraft(s)
            val qNum = synced.currentQuestionNumber
            val current = synced.responseFor(qNum)
            val updatedMap = synced.responses + (
                qNum to current.copy(visited = true, markedForReview = true)
                )
            val nextNumber = if (qNum < synced.test.questions.size) qNum + 1 else qNum
            state.copy(
                examSession = moveSessionToQuestion(synced.copy(responses = updatedMap), nextNumber)
            )
        }
    }

    fun toggleMarkForReview() {
        _uiState.update { state ->
            val s = state.examSession ?: return@update state
            val qNum = s.currentQuestionNumber
            val current = s.responseFor(qNum)
            val updatedMap = s.responses + (
                qNum to current.copy(visited = true, markedForReview = !current.markedForReview)
                )
            state.copy(examSession = s.copy(responses = updatedMap))
        }
    }

    fun goPrevious() {
        _uiState.update { state ->
            val s = state.examSession ?: return@update state
            val synced = syncNumericalDraft(s)
            val prevNumber = if (synced.currentQuestionNumber > 1) synced.currentQuestionNumber - 1 else 1
            state.copy(examSession = moveSessionToQuestion(synced, prevNumber))
        }
    }

    private fun syncNumericalDraft(s: ExamSessionState): ExamSessionState {
        val q = s.currentQuestion
        if (q.type != QuestionType.NUMERICAL) return s
        val current = s.responseFor(q.number)
        val updated = current.copy(
            answer = s.draftNumerical.trim().ifBlank { null },
            visited = true
        )
        return s.copy(responses = s.responses + (q.number to updated))
    }

    private fun moveSessionToQuestion(s: ExamSessionState, targetNumber: Int): ExamSessionState {
        val targetQ = s.test.questions.firstOrNull { it.number == targetNumber } ?: return s
        val existing = s.responseFor(targetNumber)
        val updatedResponses = s.responses + (targetNumber to existing.copy(visited = true))
        return s.copy(
            currentQuestionNumber = targetNumber,
            currentSubject = targetQ.subject,
            responses = updatedResponses,
            draftNumerical = if (targetQ.type == QuestionType.NUMERICAL) existing.answer.orEmpty() else ""
        )
    }

    fun submitExam() {
        val rawSession = _uiState.value.examSession ?: return
        stopTimer()
        val session = syncNumericalDraft(rawSession)
        val answersMap: Map<Int, String> = session.responses
            .mapNotNull { (qNum, resp) ->
                resp.answer?.trim()?.takeIf { it.isNotEmpty() }?.let { qNum to it }
            }
            .toMap()

        val summary = computeSummary(
            attemptId = 0L,
            test = session.test,
            answersMap = answersMap,
            timeTakenSeconds = session.elapsedSeconds,
            subjectTimes = session.subjectTimeSeconds,
            completedAtMillis = System.currentTimeMillis()
        )

        _uiState.update {
            it.copy(
                currentScreen = AppScreen.Result(null),
                examSession = null,
                currentResult = summary
            )
        }

        viewModelScope.launch {
            val savedId = resultRepository.saveAttempt(
                TestAttemptEntity(
                    testId = summary.testId,
                    testTitle = summary.testTitle,
                    sourceLabel = summary.sourceLabel,
                    score = summary.score,
                    maxMarks = summary.maxMarks,
                    positiveMarks = summary.positiveMarks,
                    negativeMarks = summary.negativeMarks,
                    correctCount = summary.correctCount,
                    incorrectCount = summary.incorrectCount,
                    unattemptedCount = summary.unattemptedCount,
                    timeTakenSeconds = summary.timeTakenSeconds,
                    totalDurationSeconds = summary.totalDurationSeconds,
                    percentile = summary.percentile,
                    rankEstimate = summary.rankEstimate,
                    mathTimeSeconds = session.subjectTimeSeconds[Subject.MATHEMATICS] ?: 0,
                    physicsTimeSeconds = session.subjectTimeSeconds[Subject.PHYSICS] ?: 0,
                    chemistryTimeSeconds = session.subjectTimeSeconds[Subject.CHEMISTRY] ?: 0,
                    responsesJson = testRepository.encodeResponses(answersMap),
                    completedAtMillis = summary.completedAtMillis
                )
            )
            _uiState.update { st ->
                val res = st.currentResult
                if (res != null && res.attemptId == 0L) {
                    st.copy(
                        currentResult = res.copy(attemptId = savedId),
                        currentScreen = AppScreen.Result(savedId)
                    )
                } else {
                    st
                }
            }
        }
    }

    fun openPastResult(attemptId: Long) {
        viewModelScope.launch {
            val entity = resultRepository.getAttemptById(attemptId) ?: return@launch
            val test = _uiState.value.tests.firstOrNull { it.id == entity.testId } ?: return@launch
            val answersMap = testRepository.decodeResponses(entity.responsesJson)
            val summary = computeSummary(
                attemptId = entity.id,
                test = test,
                answersMap = answersMap,
                timeTakenSeconds = entity.timeTakenSeconds,
                subjectTimes = mapOf(
                    Subject.MATHEMATICS to entity.mathTimeSeconds,
                    Subject.PHYSICS to entity.physicsTimeSeconds,
                    Subject.CHEMISTRY to entity.chemistryTimeSeconds
                ),
                completedAtMillis = entity.completedAtMillis
            )
            _uiState.update {
                it.copy(
                    currentScreen = AppScreen.Result(entity.id),
                    currentResult = summary
                )
            }
        }
    }

    fun backToHome() {
        stopTimer()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.MockTests,
                examSession = null
            )
        }
    }

    private fun computeSummary(
        attemptId: Long,
        test: MockTest,
        answersMap: Map<Int, String>,
        timeTakenSeconds: Int,
        subjectTimes: Map<Subject, Int>,
        completedAtMillis: Long
    ): TestResultSummary {
        val reviewItems = test.questions.map { q ->
            val userAns = answersMap[q.number]?.trim()?.takeIf { it.isNotEmpty() }
            val attempted = userAns != null
            val correct = attempted && FormatUtils.answersMatch(
                userAnswer = userAns!!,
                correctAnswer = q.correctAnswer,
                isNumerical = q.type == QuestionType.NUMERICAL
            )
            val marks = when {
                !attempted -> 0
                correct -> 4
                else -> -1
            }
            QuestionReviewItem(
                question = q,
                userAnswer = userAns,
                isCorrect = correct,
                isAttempted = attempted,
                marksAwarded = marks
            )
        }

        val subjectResults = Subject.entries.map { subj ->
            val items = reviewItems.filter { it.question.subject == subj }
            val correct = items.count { it.isCorrect }
            val incorrect = items.count { it.isAttempted && !it.isCorrect }
            val unattempted = items.size - correct - incorrect
            val positive = correct * 4
            val negative = incorrect
            val netMarks = positive - negative
            val maxMarks = items.size * 4
            val subjectPercentile = PercentilePredictor.predictSubjectPercentile(
                subject = subj,
                marks = netMarks,
                maxMarks = maxMarks
            )
            SubjectResult(
                subject = subj,
                totalQuestions = items.size,
                attempted = correct + incorrect,
                correct = correct,
                incorrect = incorrect,
                unattempted = unattempted,
                positiveMarks = positive,
                negativeMarks = negative,
                netMarks = netMarks,
                maxMarks = maxMarks,
                timeSpentSeconds = subjectTimes[subj] ?: 0,
                percentile = subjectPercentile
            )
        }

        val totalCorrect = reviewItems.count { it.isCorrect }
        val totalIncorrect = reviewItems.count { it.isAttempted && !it.isCorrect }
        val totalUnattempted = reviewItems.size - totalCorrect - totalIncorrect
        val positiveMarks = totalCorrect * 4
        val negativeMarks = totalIncorrect
        val netScore = positiveMarks - negativeMarks
        val percentile = PercentilePredictor.predictPercentile(netScore)
        val rankBand = PercentilePredictor.estimateRankRange(percentile)

        return TestResultSummary(
            attemptId = attemptId,
            testId = test.id,
            testTitle = test.title,
            sourceLabel = test.sourceLabel,
            score = netScore,
            maxMarks = test.totalMarks,
            positiveMarks = positiveMarks,
            negativeMarks = negativeMarks,
            correctCount = totalCorrect,
            incorrectCount = totalIncorrect,
            unattemptedCount = totalUnattempted,
            timeTakenSeconds = timeTakenSeconds,
            totalDurationSeconds = test.totalSeconds,
            percentile = percentile,
            rankEstimate = rankBand,
            subjectResults = subjectResults,
            reviewItems = reviewItems,
            completedAtMillis = completedAtMillis
        )
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
    }
}
