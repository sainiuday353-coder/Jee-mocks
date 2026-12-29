package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PercentilePredictor
import com.example.model.QuestionReviewItem
import com.example.model.QuestionType
import com.example.model.Subject
import com.example.model.SubjectResult
import com.example.model.TestResultSummary
import com.example.ui.components.PercentileTrendCard
import com.example.ui.components.QuestionDiagramView
import com.example.ui.components.QuestionImageCard
import com.example.ui.components.QuestionTableView
import com.example.ui.components.subjectAccentColor
import com.example.ui.components.subjectSoftBackground
import com.example.ui.theme.CobaltSecondary
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusAnswered
import com.example.ui.theme.StatusAnsweredBg
import com.example.ui.theme.StatusNotAnswered
import com.example.ui.theme.StatusNotAnsweredBg
import com.example.ui.theme.SurfaceWhite
import com.example.util.FormatUtils
import java.util.Locale

private enum class ReviewFilter(val label: String) {
    ALL("All"),
    CORRECT("Correct"),
    WRONG("Incorrect"),
    SKIPPED("Skipped")
}

@Composable
fun ResultScreen(
    result: TestResultSummary,
    onRetakeTest: (String) -> Unit,
    onBackToHome: () -> Unit
) {
    BackHandler(onBack = onBackToHome)

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Analysis, 1 = Solutions
    var reviewSubjectFilter by remember { mutableStateOf<Subject?>(null) }
    var reviewStatusFilter by remember { mutableStateOf(ReviewFilter.ALL) }

    val filteredReview = remember(result.reviewItems, reviewSubjectFilter, reviewStatusFilter) {
        result.reviewItems.filter { item ->
            val matchSubj = reviewSubjectFilter == null || item.question.subject == reviewSubjectFilter
            val matchStatus = when (reviewStatusFilter) {
                ReviewFilter.ALL -> true
                ReviewFilter.CORRECT -> item.isCorrect
                ReviewFilter.WRONG -> item.isAttempted && !item.isCorrect
                ReviewFilter.SKIPPED -> !item.isAttempted
            }
            matchSubj && matchStatus
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Bar
        Surface(color = NavyPrimary, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackToHome,
                    modifier = Modifier.testTag("result_back_home_icon")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to home",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${result.testTitle} — Result",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "${result.sourceLabel} • NTA Score Analysis",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }
        }

        // Two-Tab Switcher: Overview | Solutions & Key
        Surface(color = SurfaceWhite, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ResultTabPill(
                    label = "Score & Analysis",
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("result_tab_analysis")
                )
                ResultTabPill(
                    label = "Solutions (${result.reviewItems.size})",
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("result_tab_solutions")
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (selectedTab == 0) {
                    // Hero Score & Percentile Card
                    item { HeroScoreCard(result = result) }

                    // Overall Summary Grid (Positive, Negative, Time, Accuracy)
                    item { OverallStatsGrid(result = result) }

                    // Subject-wise Breakdown Title
                    item {
                        Text(
                            text = "Subject-wise Breakdown",
                            style = MaterialTheme.typography.headlineSmall,
                            color = NavyPrimary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    // Subject Cards
                    items(result.subjectResults, key = { it.subject.name }) { subjectResult ->
                        SubjectBreakdownCard(subjectResult = subjectResult)
                    }

                    // NTA Percentile Trend Chart
                    item {
                        PercentileTrendCard(
                            userMarks = result.score,
                            userPercentile = result.percentile,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                } else {
                    // Solutions Filter Row
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChipPill(
                                        label = "All Subjects",
                                        selected = reviewSubjectFilter == null,
                                        onClick = { reviewSubjectFilter = null }
                                    )
                                }
                                items(Subject.entries) { subj ->
                                    FilterChipPill(
                                        label = subj.shortLabel,
                                        selected = reviewSubjectFilter == subj,
                                        onClick = { reviewSubjectFilter = subj }
                                    )
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ReviewFilter.entries) { filter ->
                                    FilterChipPill(
                                        label = filter.label,
                                        selected = reviewStatusFilter == filter,
                                        onClick = { reviewStatusFilter = filter }
                                    )
                                }
                            }
                        }
                    }

                    if (filteredReview.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SurfaceWhite,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No questions match this filter.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(24.dp)
                                )
                            }
                        }
                    } else {
                        items(filteredReview, key = { it.question.number }) { item ->
                            QuestionSolutionCard(item = item)
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }

        // Bottom Action Bar
        Surface(color = SurfaceWhite, shadowElevation = 8.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { onRetakeTest(result.testId) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("result_retake_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Retake Test")
                }
                Button(
                    onClick = onBackToHome,
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("result_home_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("All Tests")
                }
            }
        }
    }
}

@Composable
private fun ResultTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) NavyPrimary else MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) CobaltSecondary else SurfaceWhite,
        border = BorderStroke(
            1.dp,
            if (selected) CobaltSecondary else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .height(48.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun HeroScoreCard(result: TestResultSummary) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = NavyPrimary,
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("result_hero_score_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(listOf(NavyDark, NavyPrimary, Color(0xFF1E3A8A)))
                )
                .padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "TOTAL MARKS",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${result.score}",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 44.sp,
                                lineHeight = 46.sp
                            ),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = " / ${result.maxMarks}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }

                // Percentile Badge
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = GoldBright.copy(alpha = 0.2f),
                    border = BorderStroke(1.2.dp, GoldBright.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "EST. PERCENTILE",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = GoldSoft
                            )
                        }
                        Text(
                            text = "${String.format(Locale.US, "%.2f", result.percentile)}%",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = GoldSoft,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.12f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = result.rankEstimate,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = GoldSoft,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Time: ${FormatUtils.formatDurationReadable(result.timeTakenSeconds)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Subject-wise NTA Percentiles Quick Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                result.subjectResults.forEach { subjResult ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hero_subject_percentile_${subjResult.subject.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = subjResult.subject.shortLabel.uppercase(Locale.US),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.White.copy(alpha = 0.72f),
                                letterSpacing = 0.6.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${String.format(Locale.US, "%.2f", subjResult.percentile)}%",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = GoldSoft,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = PercentilePredictor.performanceRemark(result.percentile),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
private fun OverallStatsGrid(result: TestResultSummary) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricMiniCard(
                title = "Correct",
                value = "${result.correctCount} (+${result.positiveMarks})",
                icon = Icons.Default.CheckCircle,
                accent = StatusAnswered,
                bg = StatusAnsweredBg,
                modifier = Modifier.weight(1f)
            )
            MetricMiniCard(
                title = "Negative Marks",
                value = "${result.incorrectCount} (−${result.negativeMarks})",
                icon = Icons.Default.Cancel,
                accent = StatusNotAnswered,
                bg = StatusNotAnsweredBg,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricMiniCard(
                title = "Time Taken",
                value = FormatUtils.formatDurationReadable(result.timeTakenSeconds),
                icon = Icons.Default.AccessTime,
                accent = CobaltSecondary,
                bg = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.weight(1f)
            )
            MetricMiniCard(
                title = "Accuracy",
                value = "${String.format(Locale.US, "%.1f", result.accuracyPercent)}%",
                icon = Icons.Default.TrackChanges,
                accent = NavyPrimary,
                bg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MetricMiniCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily
                    ),
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SubjectBreakdownCard(subjectResult: SubjectResult) {
    val accent = subjectAccentColor(subjectResult.subject)
    val softBg = subjectSoftBackground(subjectResult.subject)
    val progress = (subjectResult.netMarks.coerceAtLeast(0).toFloat() / subjectResult.maxMarks.toFloat())

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(8.dp), color = softBg) {
                        Text(
                            text = subjectResult.subject.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = FormatUtils.formatDurationReadable(subjectResult.timeSpentSeconds),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${subjectResult.netMarks} / ${subjectResult.maxMarks}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily
                    ),
                    color = NavyPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progress },
                color = accent,
                trackColor = softBg,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = softBg.copy(alpha = 0.75f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("subject_percentile_card_${subjectResult.subject.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "${subjectResult.subject.displayName} estimated percentile",
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Est. Percentile (NTA)",
                            style = MaterialTheme.typography.labelMedium,
                            color = NavyPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${String.format(Locale.US, "%.2f", subjectResult.percentile)} %ile",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = accent,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatPill("Right: ${subjectResult.correct}", "+${subjectResult.positiveMarks}", StatusAnswered)
                StatPill("Wrong: ${subjectResult.incorrect}", "−${subjectResult.negativeMarks}", StatusNotAnswered)
                StatPill("Skipped: ${subjectResult.unattempted}", "0", MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun StatPill(label: String, marks: String, color: Color) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "$marks marks",
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun QuestionSolutionCard(item: QuestionReviewItem) {
    val q = item.question
    val statusColor = when {
        item.isCorrect -> StatusAnswered
        item.isAttempted -> StatusNotAnswered
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val statusBg = when {
        item.isCorrect -> StatusAnsweredBg
        item.isAttempted -> StatusNotAnsweredBg
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val statusLabel = when {
        item.isCorrect -> "Correct (+4)"
        item.isAttempted -> "Incorrect (−1)"
        else -> "Unattempted (0)"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(shape = RoundedCornerShape(8.dp), color = NavyPrimary) {
                        Text(
                            text = "Q.${q.number}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = subjectSoftBackground(q.subject)) {
                        Text(
                            text = q.subject.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = subjectAccentColor(q.subject),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                Surface(shape = RoundedCornerShape(8.dp), color = statusBg) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when {
                                item.isCorrect -> Icons.Default.CheckCircle
                                item.isAttempted -> Icons.Default.Cancel
                                else -> Icons.Default.RemoveCircleOutline
                            },
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            val hasQuestionImage = !q.questionImageAsset.isNullOrBlank()
            val usesNumericPdfOptions = remember(q.questionImageAsset) {
                val asset = q.questionImageAsset.orEmpty()
                RESULT_NUMERIC_OPTION_REGEX.containsMatchIn(asset)
            }

            if (hasQuestionImage) {
                QuestionImageCard(
                    imageAsset = q.questionImageAsset!!,
                    questionNumber = q.number
                )
            } else {
                Text(
                    text = q.questionText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (!q.tableHeaders.isNullOrEmpty() && !q.tableRows.isNullOrEmpty()) {
                    QuestionTableView(headers = q.tableHeaders, rows = q.tableRows)
                }
                if (!q.diagramAsset.isNullOrBlank()) {
                    QuestionDiagramView(diagramAsset = q.diagramAsset, questionNumber = q.number)
                }
            }

            if (q.type == QuestionType.MCQ && hasQuestionImage) {
                fun formatOptionBadge(ans: String?): String {
                    if (ans.isNullOrBlank()) return "—"
                    if (!usesNumericPdfOptions) return ans.uppercase(Locale.US)
                    val idx = when (ans.uppercase(Locale.US)) {
                        "A" -> 1
                        "B" -> 2
                        "C" -> 3
                        "D" -> 4
                        else -> null
                    }
                    return if (idx != null) "${ans.uppercase(Locale.US)} ($idx)" else ans
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (item.isCorrect) StatusAnsweredBg else if (item.isAttempted) StatusNotAnsweredBg else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = "Your Answer",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatOptionBadge(item.userAnswer),
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = statusColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StatusAnsweredBg,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = "Correct Answer",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusAnswered.copy(alpha = 0.85f)
                            )
                            Text(
                                text = formatOptionBadge(q.correctAnswer),
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = StatusAnswered,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else if (q.type == QuestionType.MCQ) {
                q.options.forEachIndexed { idx, opt ->
                    val letter = FormatUtils.optionLetter(idx)
                    val isCorrectOpt = letter.equals(q.correctAnswer, ignoreCase = true)
                    val isUserOpt = item.userAnswer.equals(letter, ignoreCase = true)
                    val bg = when {
                        isCorrectOpt -> StatusAnsweredBg
                        isUserOpt && !isCorrectOpt -> StatusNotAnsweredBg
                        else -> Color.Transparent
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = bg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "$letter. $opt",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (isCorrectOpt || isUserOpt) FontWeight.Bold else FontWeight.Normal,
                            color = when {
                                isCorrectOpt -> StatusAnswered
                                isUserOpt -> StatusNotAnswered
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "Your Answer: ${item.userAnswer ?: "—"}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = if (item.isCorrect) StatusAnswered else StatusNotAnswered,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Correct: ${q.correctAnswer}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = StatusAnswered,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (q.solution.isNotBlank()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Solution",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CobaltSecondary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = q.solution,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

private val RESULT_NUMERIC_OPTION_REGEX = Regex("m([5-9]|1[0-4])_")
