package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PyqItem
import com.example.data.StudyContentData
import com.example.model.Subject
import com.example.ui.theme.CobaltSecondary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusAnswered
import com.example.ui.theme.StatusAnsweredBg
import com.example.ui.theme.StatusNotAnswered
import com.example.ui.theme.StatusNotAnsweredBg
import com.example.ui.theme.SurfaceWhite

@Composable
fun PyqsScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)

    var selectedSubject by remember { mutableStateOf<Subject?>(null) }
    var selectedAnswers by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }

    val filteredPyqs = remember(selectedSubject) {
        if (selectedSubject == null) StudyContentData.pyqs
        else StudyContentData.pyqs.filter { it.subject == selectedSubject }
    }

    val attemptedCount = filteredPyqs.count { it.id in selectedAnswers }
    val correctCount = filteredPyqs.count { selectedAnswers[it.id] == it.correctIndex }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter)
        ) {
            StudySectionTopBar(
                title = "PYQs",
                subtitle = "JEE Main 2024–2025 practice with instant solutions",
                onBack = onBack
            )

            SubjectFilterRow(
                selectedSubject = selectedSubject,
                onSelectSubject = { selectedSubject = it }
            )

            // Session Score Strip
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                shape = RoundedCornerShape(14.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Score: $correctCount / $attemptedCount attempted",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = NavyPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (selectedAnswers.isNotEmpty()) {
                        TextButton(
                            onClick = { selectedAnswers = emptyMap() },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset answers",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredPyqs, key = { it.id }) { pyq ->
                    PyqCard(
                        pyq = pyq,
                        selectedOptionIndex = selectedAnswers[pyq.id],
                        onSelectOption = { idx ->
                            selectedAnswers = selectedAnswers + (pyq.id to idx)
                        }
                    )
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
private fun PyqCard(
    pyq: PyqItem,
    selectedOptionIndex: Int?,
    onSelectOption: (Int) -> Unit
) {
    val (accent, accentBg) = subjectAccentPair(pyq.subject)
    val isAnswered = selectedOptionIndex != null
    val isCorrect = selectedOptionIndex == pyq.correctIndex

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pyq_card_${pyq.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(8.dp), color = accentBg) {
                    Text(
                        text = pyq.subject.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Surface(shape = RoundedCornerShape(8.dp), color = GoldSoft) {
                    Text(
                        text = pyq.examTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = pyq.question,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(12.dp))

            pyq.options.forEachIndexed { idx, optText ->
                val letter = listOf("A", "B", "C", "D").getOrElse(idx) { "${idx + 1}" }
                val isSelected = selectedOptionIndex == idx
                val isRightOption = idx == pyq.correctIndex

                val bgColor = when {
                    isAnswered && isRightOption -> StatusAnsweredBg
                    isAnswered && isSelected && !isRightOption -> StatusNotAnsweredBg
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                }
                val borderColor = when {
                    isAnswered && isRightOption -> StatusAnswered
                    isAnswered && isSelected && !isRightOption -> StatusNotAnswered
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = bgColor,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .testTag("pyq_${pyq.id}_opt_$idx")
                        .clickable { onSelectOption(idx) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$letter.",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = CobaltSecondary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = optText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (isAnswered && isRightOption) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Correct answer",
                                tint = StatusAnswered,
                                modifier = Modifier.size(20.dp)
                            )
                        } else if (isAnswered && isSelected && !isRightOption) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = "Wrong answer",
                                tint = StatusNotAnswered,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = isAnswered) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCorrect) StatusAnsweredBg.copy(alpha = 0.55f) else StatusNotAnsweredBg.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (isCorrect) "Correct! (+4)" else "Incorrect (−1) • Solution",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isCorrect) StatusAnswered else StatusNotAnswered,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = pyq.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
