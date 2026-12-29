package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Question
import com.example.model.QuestionStatus
import com.example.model.QuestionType
import com.example.model.Subject
import com.example.ui.components.ExamPaletteSheet
import com.example.ui.components.QuestionDiagramView
import com.example.ui.components.QuestionImageCard
import com.example.ui.components.QuestionTableView
import com.example.ui.components.statusBubbleColors
import com.example.ui.components.subjectAccentColor
import com.example.ui.components.subjectSoftBackground
import com.example.ui.theme.CobaltSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusAnswered
import com.example.ui.theme.StatusAnsweredBg
import com.example.ui.theme.StatusMarked
import com.example.ui.theme.StatusMarkedBg
import com.example.ui.theme.StatusNotAnswered
import com.example.ui.theme.StatusNotAnsweredBg
import com.example.ui.theme.SurfaceWhite
import com.example.util.FormatUtils
import com.example.viewmodel.ExamSessionState

@Composable
fun ExamScreen(
    session: ExamSessionState,
    onSwitchSection: (Subject) -> Unit,
    onSelectQuestion: (Int) -> Unit,
    onSelectMcqOption: (String) -> Unit,
    onUpdateNumericalDraft: (String) -> Unit,
    onClearResponse: () -> Unit,
    onToggleMarkForReview: () -> Unit,
    onMarkForReviewAndNext: () -> Unit,
    onSaveAndNext: () -> Unit,
    onPrevious: () -> Unit,
    onSubmitExam: () -> Unit,
    onExitToHome: () -> Unit
) {
    var showPaletteSheet by remember { mutableStateOf(false) }
    var showSubmitDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    BackHandler { showExitDialog = true }

    val activeQuestion = session.currentQuestion
    val activeResponse = session.responseFor(activeQuestion.number)
    val sectionQuestions = session.sectionQuestions
    val stripState = rememberLazyListState()
    val scrollState = rememberScrollState()

    // Auto-scroll question strip to active question & reset question scroll on switch
    LaunchedEffect(activeQuestion.number) {
        val idx = sectionQuestions.indexOfFirst { it.number == activeQuestion.number }
        if (idx >= 0) stripState.animateScrollToItem(idx.coerceAtLeast(0))
        scrollState.scrollTo(0)
    }

    val isLowTime = session.remainingSeconds <= 600

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 1. Top CBT Header Bar
        Surface(
            color = NavyPrimary,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { showExitDialog = true },
                    modifier = Modifier.testTag("exam_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Exit test",
                        tint = Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.test.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Remaining time",
                            tint = if (isLowTime) Color(0xFFFCA5A5) else Color(0xFF93C5FD),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = FormatUtils.formatCountdown(session.remainingSeconds),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = if (isLowTime) Color(0xFFFCA5A5) else Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Palette button
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .testTag("open_palette_button")
                        .clickable { showPaletteSheet = true }
                ) {
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.GridView,
                            contentDescription = "Question palette",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${session.totalAnsweredCount}/${session.test.questions.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Button(
                    onClick = { showSubmitDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusAnswered),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("submit_exam_button")
                ) {
                    Text(
                        text = "Submit",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
            }
        }

        // 2. Section Switcher Tabs (Free Movement across Maths / Physics / Chemistry)
        Surface(
            color = SurfaceWhite,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Subject.entries.forEach { subject ->
                    val isSelected = session.currentSubject == subject
                    val accent = subjectAccentColor(subject)
                    val answered = session.sectionAnsweredCount(subject)
                    val total = session.test.questions.count { it.subject == subject }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) accent else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("section_tab_${subject.name.lowercase()}")
                            .clickable { onSwitchSection(subject) }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = subject.shortLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = "$answered/$total",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (isSelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 3. Quick Question Number Strip for Active Section
        Surface(
            color = SurfaceWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            LazyRow(
                state = stripState,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sectionQuestions, key = { it.number }) { q ->
                    val status = session.responseFor(q.number).status
                    val (bg, fg) = statusBubbleColors(status)
                    val isCurrent = q.number == session.currentQuestionNumber
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bg)
                            .then(
                                if (isCurrent) Modifier.border(
                                    2.5.dp,
                                    NavyPrimary,
                                    RoundedCornerShape(10.dp)
                                ) else Modifier
                            )
                            .testTag("strip_q_${q.number}")
                            .clickable { onSelectQuestion(q.number) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${q.number}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = fg,
                            fontWeight = FontWeight.Bold
                        )
                        if (status == QuestionStatus.ANSWERED_AND_MARKED) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(StatusAnswered)
                                    .border(1.dp, Color.White, CircleShape)
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

        // 4. STRICT SINGLE-QUESTION VIEWPORT
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .align(Alignment.TopCenter)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SingleQuestionCard(
                    question = activeQuestion,
                    selectedAnswer = activeResponse.answer,
                    numericalDraft = session.draftNumerical,
                    isMarked = activeResponse.markedForReview,
                    onSelectMcqOption = onSelectMcqOption,
                    onUpdateNumericalDraft = onUpdateNumericalDraft,
                    onToggleMark = onToggleMarkForReview
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        // 5. Sticky Bottom Action Bar
        Surface(
            color = SurfaceWhite,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.navigationBarsPadding()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Previous
                    OutlinedButton(
                        onClick = onPrevious,
                        enabled = session.currentQuestionNumber > 1,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("exam_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous question",
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Clear
                    OutlinedButton(
                        onClick = onClearResponse,
                        enabled = !activeResponse.answer.isNullOrBlank() || session.draftNumerical.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("exam_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear response",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Clear", style = MaterialTheme.typography.labelMedium)
                    }

                    // Mark & Next
                    OutlinedButton(
                        onClick = onMarkForReviewAndNext,
                        border = BorderStroke(1.dp, StatusMarked),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusMarked),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("exam_mark_next_button")
                    ) {
                        Text(
                            text = "Review",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Save & Next
                    Button(
                        onClick = onSaveAndNext,
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(48.dp)
                            .testTag("exam_save_next_button")
                    ) {
                        Text(
                            text = if (session.currentQuestionNumber < session.test.questions.size) "Save & Next" else "Save",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (session.currentQuestionNumber < session.test.questions.size) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPaletteSheet) {
        ExamPaletteSheet(
            session = session,
            onSelectQuestion = onSelectQuestion,
            onDismiss = { showPaletteSheet = false },
            onSubmitClick = { showSubmitDialog = true }
        )
    }

    if (showSubmitDialog) {
        SubmitConfirmationDialog(
            session = session,
            onDismiss = { showSubmitDialog = false },
            onConfirmSubmit = {
                showSubmitDialog = false
                onSubmitExam()
            }
        )
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Exit Mock Test?", color = NavyPrimary) },
            text = {
                Text(
                    "If you leave now, this unsubmitted attempt will be discarded. You can also submit now to see your result and percentile analysis.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { showExitDialog = false },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Resume")
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            showExitDialog = false
                            onExitToHome()
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Discard", color = StatusNotAnswered)
                    }
                    Button(
                        onClick = {
                            showExitDialog = false
                            showSubmitDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = StatusAnswered),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Submit")
                    }
                }
            }
        )
    }
}

@Composable
private fun SingleQuestionCard(
    question: Question,
    selectedAnswer: String?,
    numericalDraft: String,
    isMarked: Boolean,
    onSelectMcqOption: (String) -> Unit,
    onUpdateNumericalDraft: (String) -> Unit,
    onToggleMark: () -> Unit
) {
    val accent = subjectAccentColor(question.subject)
    val softBg = subjectSoftBackground(question.subject)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("question_card_${question.number}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Question Header Metadata
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NavyPrimary
                    ) {
                        Text(
                            text = "Q.${question.number}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = softBg) {
                        Text(
                            text = question.subject.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = StatusAnsweredBg
                    ) {
                        Text(
                            text = "+4 / −1",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusAnswered,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleMark,
                    modifier = Modifier.testTag("toggle_mark_button")
                ) {
                    Icon(
                        imageVector = if (isMarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isMarked) "Remove review mark" else "Mark for review",
                        tint = if (isMarked) StatusMarked else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Question Type tag
            Text(
                text = question.type.label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val hasQuestionImage = !question.questionImageAsset.isNullOrBlank()
            val usesNumericPdfOptions = remember(question.questionImageAsset) {
                val asset = question.questionImageAsset.orEmpty()
                NUMERIC_OPTION_ASSET_REGEX.containsMatchIn(asset)
            }

            if (hasQuestionImage) {
                // Full-width natural-aspect cropped PDF question (includes diagrams, graphs, structures & tables)
                QuestionImageCard(
                    imageAsset = question.questionImageAsset!!,
                    questionNumber = question.number
                )
            } else {
                // Text fallback when no question image asset exists
                Text(
                    text = question.questionText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 16.sp,
                        lineHeight = 25.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (!question.tableHeaders.isNullOrEmpty() && !question.tableRows.isNullOrEmpty()) {
                    QuestionTableView(
                        headers = question.tableHeaders,
                        rows = question.tableRows
                    )
                }

                if (!question.diagramAsset.isNullOrBlank()) {
                    QuestionDiagramView(
                        diagramAsset = question.diagramAsset,
                        questionNumber = question.number
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            // Strict Respective Options (MCQ A/B/C/D or Numerical Input)
            if (question.type == QuestionType.MCQ) {
                if (hasQuestionImage) {
                    Text(
                        text = if (usesNumericPdfOptions) "Select your option (1–4):" else "Select your option:",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    val optionCount = question.options.size.coerceAtLeast(4)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (rowStart in 0 until optionCount step 2) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                for (idx in rowStart until (rowStart + 2).coerceAtMost(optionCount)) {
                                    val letter = FormatUtils.optionLetter(idx)
                                    val isSelected = selectedAnswer.equals(letter, ignoreCase = true)
                                    val label = if (usesNumericPdfOptions) "$letter (${idx + 1})" else letter
                                    CompactOptionSelectorCard(
                                        letter = letter,
                                        label = label,
                                        isSelected = isSelected,
                                        onClick = { onSelectMcqOption(letter) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        question.options.forEachIndexed { idx, optText ->
                            val letter = FormatUtils.optionLetter(idx)
                            val isSelected = selectedAnswer.equals(letter, ignoreCase = true)
                            OptionChoiceCard(
                                letter = letter,
                                text = optText,
                                isSelected = isSelected,
                                onClick = { onSelectMcqOption(letter) }
                            )
                        }
                    }
                }
            } else {
                NumericalAnswerBox(
                    value = numericalDraft,
                    onValueChange = onUpdateNumericalDraft
                )
            }
        }
    }
}

private val NUMERIC_OPTION_ASSET_REGEX = Regex("m([5-9]|1[0-4])_")

@Composable
private fun CompactOptionSelectorCard(
    letter: String,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else SurfaceWhite,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.2.dp,
            color = if (isSelected) CobaltSecondary else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .height(54.dp)
            .testTag("option_card_$letter")
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) CobaltSecondary else MaterialTheme.colorScheme.surfaceVariant)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) CobaltSecondary else MaterialTheme.colorScheme.outline,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected option $letter",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text(
                        text = letter,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily
                ),
                color = if (isSelected) NavyPrimary else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun OptionChoiceCard(
    letter: String,
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else SurfaceWhite,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) CobaltSecondary else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("option_card_$letter")
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) CobaltSecondary else MaterialTheme.colorScheme.surfaceVariant)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) CobaltSecondary else MaterialTheme.colorScheme.outline,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected option $letter",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text(
                        text = letter,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                color = if (isSelected) NavyPrimary else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NumericalAnswerBox(
    value: String,
    onValueChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Enter your numerical answer:",
            style = MaterialTheme.typography.titleSmall,
            color = NavyPrimary
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            placeholder = { Text("e.g. 42 or -3.5") },
            textStyle = MaterialTheme.typography.titleLarge.copy(
                fontFamily = JetBrainsMonoFontFamily,
                color = NavyPrimary
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CobaltSecondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("numerical_input_field")
        )
        Text(
            text = "Marking: +4 for exact match, −1 for incorrect entry.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SubmitConfirmationDialog(
    session: ExamSessionState,
    onDismiss: () -> Unit,
    onConfirmSubmit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        title = {
            Text(
                text = "Submit ${session.test.title}?",
                style = MaterialTheme.typography.headlineSmall,
                color = NavyPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Time remaining: ${FormatUtils.formatCountdown(session.remainingSeconds)}",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = CobaltSecondary
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Subject", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.3f))
                            Text("Ans", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = StatusAnswered, modifier = Modifier.weight(0.6f))
                            Text("Skip", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = StatusNotAnswered, modifier = Modifier.weight(0.6f))
                            Text("Rev", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = StatusMarked, modifier = Modifier.weight(0.6f))
                        }
                        Subject.entries.forEach { subj ->
                            val qs = session.test.questions.filter { it.subject == subj }
                            val ans = qs.count { !session.responseFor(it.number).answer.isNullOrBlank() }
                            val rev = qs.count { session.responseFor(it.number).markedForReview }
                            val skip = qs.size - ans
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(subj.shortLabel, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.3f))
                                Text("$ans", style = MaterialTheme.typography.bodySmall, color = StatusAnswered, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.6f))
                                Text("$skip", style = MaterialTheme.typography.bodySmall, color = StatusNotAnswered, modifier = Modifier.weight(0.6f))
                                Text("$rev", style = MaterialTheme.typography.bodySmall, color = StatusMarked, modifier = Modifier.weight(0.6f))
                            }
                        }
                    }
                }
                Text(
                    text = "After submitting, you will see your full scorecard, negative marks, time taken, and NTA JEE Mains percentile analysis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Go Back")
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = StatusAnswered),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("confirm_submit_exam_button")
            ) {
                Text("Submit & See Result")
            }
        }
    )
}
