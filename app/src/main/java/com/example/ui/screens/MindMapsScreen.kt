package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MindMapTopic
import com.example.data.StudyContentData
import com.example.model.Subject
import com.example.ui.theme.SurfaceWhite

@Composable
fun MindMapsScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)

    var selectedSubject by remember { mutableStateOf<Subject?>(null) }
    val filteredMaps = remember(selectedSubject) {
        if (selectedSubject == null) StudyContentData.mindMaps
        else StudyContentData.mindMaps.filter { it.subject == selectedSubject }
    }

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
                title = "Mind Maps",
                subtitle = "Visual concept trees for fast chapter recall",
                onBack = onBack
            )

            SubjectFilterRow(
                selectedSubject = selectedSubject,
                onSelectSubject = { selectedSubject = it }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredMaps, key = { it.id }) { map ->
                    MindMapCard(map = map)
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
private fun MindMapCard(map: MindMapTopic) {
    val (accent, accentBg) = subjectAccentPair(map.subject)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mind_map_${map.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Central Node
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = accent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = map.centralTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = map.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = map.subject.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Connector Tree Stem + Branches
            Column(modifier = Modifier.fillMaxWidth()) {
                map.branches.forEachIndexed { index, branch ->
                    val isLast = index == map.branches.lastIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 0.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Branch connector line drawn with Compose Canvas
                        Canvas(
                            modifier = Modifier
                                .width(26.dp)
                                .height(46.dp)
                        ) {
                            val strokeW = 2.5.dp.toPx()
                            val xMid = size.width * 0.45f
                            val yJoin = size.height * 0.58f
                            drawLine(
                                color = accent.copy(alpha = 0.55f),
                                start = Offset(xMid, 0f),
                                end = Offset(xMid, if (isLast) yJoin else size.height),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = accent.copy(alpha = 0.55f),
                                start = Offset(xMid, yJoin),
                                end = Offset(size.width, yJoin),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round
                            )
                            drawCircle(
                                color = accent,
                                radius = 4.dp.toPx(),
                                center = Offset(xMid, yJoin)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = accentBg.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 10.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = branch.heading,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                branch.items.forEach { leaf ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .background(accent, CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = leaf,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
