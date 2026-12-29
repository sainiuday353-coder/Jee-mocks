package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.db.TestAttemptEntity
import com.example.model.UserProfile
import com.example.ui.theme.CobaltSecondary
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusAnswered
import com.example.ui.theme.StatusAnsweredBg
import com.example.ui.theme.StatusMarked
import com.example.ui.theme.StatusMarkedBg
import com.example.ui.theme.SubjectChemistry
import com.example.ui.theme.SubjectChemistryBg
import com.example.ui.theme.SubjectMath
import com.example.ui.theme.SubjectMathBg
import com.example.ui.theme.SurfaceWhite
import java.io.File
import java.util.Locale

@Composable
fun DashboardHubScreen(
    profile: UserProfile,
    testCount: Int,
    pastAttempts: List<TestAttemptEntity>,
    onEditProfile: () -> Unit,
    onOpenMockTests: () -> Unit,
    onOpenRevisionNotes: () -> Unit,
    onOpenNcertBooks: () -> Unit,
    onOpenMindMaps: () -> Unit,
    onOpenPyqs: () -> Unit
) {
    val bestAttempt = remember(pastAttempts) { pastAttempts.maxByOrNull { it.score } }
    val photoFile = remember(profile.photoPath) {
        profile.photoPath?.let { File(it).takeIf { f -> f.exists() && f.length() > 0L } }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // Header with Motto + Profile Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = NavyPrimary,
                    shadowElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(NavyDark, NavyPrimary, CobaltSecondary)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        // Motto Badge
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = GoldBright.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "WORK HARD, NEVER GIVE UP",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldSoft,
                                    letterSpacing = 0.8.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "JEE Mains Mocks by Hariom",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Interactive Profile Summary Row
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hub_profile_card")
                                .clickable(onClick = onEditProfile),
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (photoFile != null) {
                                    AsyncImage(
                                        model = photoFile,
                                        contentDescription = "User profile photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, GoldBright, CircleShape)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(GoldSoft)
                                            .border(2.dp, GoldBright, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val initials = profile.name.trim()
                                            .split(" ")
                                            .filter { it.isNotBlank() }
                                            .take(2)
                                            .joinToString("") { it.first().uppercase() }
                                        if (initials.isNotEmpty()) {
                                            Text(
                                                text = initials,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = NavyDark,
                                                fontWeight = FontWeight.Bold
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = "Profile",
                                                tint = NavyDark,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = profile.name.ifBlank { "Student" },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = buildString {
                                            append(profile.studentClass.ifBlank { "Class 12" })
                                            if (profile.dob.isNotBlank()) {
                                                append(" • DOB: ${profile.dob}")
                                            }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.82f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = GoldBright.copy(alpha = 0.22f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit profile",
                                            tint = GoldSoft,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Profile",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldSoft,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Quick Stats Strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HubStatPill("Mock Tests", "$testCount", Modifier.weight(1f))
                            HubStatPill("Attempts", "${pastAttempts.size}", Modifier.weight(1f))
                            HubStatPill(
                                "Best %ile",
                                bestAttempt?.let { String.format(Locale.US, "%.1f", it.percentile) } ?: "—",
                                Modifier.weight(1.1f),
                                highlight = bestAttempt != null
                            )
                        }
                    }
                }
            }

            // Section Title
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Study Dashboard",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Choose what you want to practice today",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 1. Mock Tests
            item {
                HubOptionCard(
                    number = "1",
                    title = "Mock Tests",
                    subtitle = "$testCount Full-Syllabus CBT Tests • NTA Mode & Percentile",
                    badgeText = "CBT",
                    icon = Icons.Default.Quiz,
                    accentColor = SubjectMath,
                    accentBg = SubjectMathBg,
                    testTag = "hub_mock_tests_card",
                    onClick = onOpenMockTests
                )
            }

            // 2. Revision Notes
            item {
                HubOptionCard(
                    number = "2",
                    title = "Revision Notes",
                    subtitle = "High-weightage formulas & key concepts for PCM",
                    badgeText = "12 Topics",
                    icon = Icons.Default.AutoStories,
                    accentColor = StatusMarked,
                    accentBg = StatusMarkedBg,
                    testTag = "hub_revision_notes_card",
                    onClick = onOpenRevisionNotes
                )
            }

            // 3. NCERT Books
            item {
                HubOptionCard(
                    number = "3",
                    title = "NCERT Books",
                    subtitle = "Official Class 11 & 12 Physics, Chemistry & Maths PDFs",
                    badgeText = "11 Books",
                    icon = Icons.Default.MenuBook,
                    accentColor = SubjectChemistry,
                    accentBg = SubjectChemistryBg,
                    testTag = "hub_ncert_books_card",
                    onClick = onOpenNcertBooks
                )
            }

            // 4. Mind Maps
            item {
                HubOptionCard(
                    number = "4",
                    title = "Mind Maps",
                    subtitle = "Visual chapter trees for rapid last-minute recall",
                    badgeText = "6 Maps",
                    icon = Icons.Default.AccountTree,
                    accentColor = GoldAccent,
                    accentBg = GoldSoft,
                    testTag = "hub_mind_maps_card",
                    onClick = onOpenMindMaps
                )
            }

            // 5. PYQs
            item {
                HubOptionCard(
                    number = "5",
                    title = "PYQs",
                    subtitle = "Previous year JEE Main questions with instant solutions",
                    badgeText = "Practice",
                    icon = Icons.Default.HistoryEdu,
                    accentColor = StatusAnswered,
                    accentBg = StatusAnsweredBg,
                    testTag = "hub_pyqs_card",
                    onClick = onOpenPyqs
                )
            }
        }
    }
}

@Composable
private fun HubStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = if (highlight) 0.18f else 0.1f),
        border = BorderStroke(
            1.dp,
            if (highlight) GoldBright.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.16f)
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                color = if (highlight) GoldSoft else Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.74f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HubOptionCard(
    number: String,
    title: String,
    subtitle: String,
    badgeText: String,
    icon: ImageVector,
    accentColor: Color,
    accentBg: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = CobaltSoft
                    ) {
                        Text(
                            text = number,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = NavyPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentBg
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open $title",
                    tint = NavyPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
