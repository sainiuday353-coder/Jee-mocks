package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.QuestionStatus
import com.example.model.Subject
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusAnswered
import com.example.ui.theme.StatusMarked
import com.example.ui.theme.StatusNotAnswered
import com.example.ui.theme.StatusNotVisited
import com.example.ui.theme.StatusNotVisitedText
import com.example.ui.theme.SurfaceWhite
import com.example.viewmodel.ExamSessionState

fun statusBubbleColors(status: QuestionStatus): Pair<Color, Color> = when (status) {
    QuestionStatus.ANSWERED -> StatusAnswered to Color.White
    QuestionStatus.NOT_ANSWERED -> StatusNotAnswered to Color.White
    QuestionStatus.MARKED_FOR_REVIEW -> StatusMarked to Color.White
    QuestionStatus.ANSWERED_AND_MARKED -> StatusMarked to Color.White
    QuestionStatus.NOT_VISITED -> StatusNotVisited to StatusNotVisitedText
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExamPaletteSheet(
    session: ExamSessionState,
    onSelectQuestion: (Int) -> Unit,
    onDismiss: () -> Unit,
    onSubmitClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question Palette",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NavyPrimary
                )
                Text(
                    text = "${session.totalAnsweredCount}/${session.test.questions.size} Answered",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = StatusAnswered,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Legend Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LegendPill("Answered (${session.statusCount(QuestionStatus.ANSWERED)})", StatusAnswered)
                LegendPill("Not Answered (${session.statusCount(QuestionStatus.NOT_ANSWERED)})", StatusNotAnswered)
                LegendPill(
                    "Marked (${session.statusCount(QuestionStatus.MARKED_FOR_REVIEW) + session.statusCount(QuestionStatus.ANSWERED_AND_MARKED)})",
                    StatusMarked
                )
                LegendPill("Not Visited (${session.statusCount(QuestionStatus.NOT_VISITED)})", StatusNotVisitedText)
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            Subject.entries.forEach { subject ->
                val qs = session.test.questions.filter { it.subject == subject }
                val accent = subjectAccentColor(subject)
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = subject.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${session.sectionAnsweredCount(subject)}/${qs.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    qs.forEach { q ->
                        val resp = session.responseFor(q.number)
                        val status = resp.status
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
                                .testTag("palette_q_${q.number}")
                                .clickable {
                                    onSelectQuestion(q.number)
                                    onDismiss()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${q.number}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                fontWeight = FontWeight.Bold,
                                color = fg
                            )
                            if (status == QuestionStatus.ANSWERED_AND_MARKED) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(StatusAnswered)
                                        .border(1.dp, Color.White, CircleShape)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    onDismiss()
                    onSubmitClick()
                },
                colors = ButtonDefaults.buttonColors(containerColor = StatusAnswered),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("palette_submit_button")
            ) {
                Text(
                    text = "Submit Test",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun LegendPill(label: String, dotColor: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = dotColor.copy(alpha = 0.12f),
        border = BorderStroke(0.5.dp, dotColor.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = dotColor
            )
        }
    }
}
