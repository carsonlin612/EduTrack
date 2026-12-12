package com.edutrack.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edutrack.app.ui.components.EduTrackTopAppBar
import com.edutrack.app.ui.components.EmptyState
import com.edutrack.app.ui.components.ProgressBar
import com.edutrack.app.ui.components.SectionHeader
import com.edutrack.app.ui.components.StatTile
import com.edutrack.app.ui.components.SubjectAvatar
import com.edutrack.app.ui.model.DailyTotal
import com.edutrack.app.ui.model.EduTrackUiState
import com.edutrack.app.util.formatDuration
import com.edutrack.app.util.formatWeekday
import com.edutrack.app.util.formatGoalHours
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Progress & Stats: all-time totals, weekly goal progress, the last seven
 * days as a bar chart and a per-subject breakdown. All values come from the
 * aggregated [EduTrackUiState] built in the ViewModel.
 */
@Composable
fun StatsScreen(uiState: EduTrackUiState) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { EduTrackTopAppBar(title = "Progress & Stats") }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "ALL-TIME STUDY",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f),
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = formatDuration(uiState.totalMinutes),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "across ${uiState.totalSessions} session${if (uiState.totalSessions == 1) "" else "s"} and ${uiState.subjects.size} subject${if (uiState.subjects.size == 1) "" else "s"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        label = "This week",
                        value = formatDuration(uiState.weekMinutes),
                        icon = Icons.Filled.DateRange,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Current streak",
                        value = "${uiState.currentStreak} day${if (uiState.currentStreak == 1) "" else "s"}",
                        icon = Icons.Filled.Star,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                WeeklyGoalCard(uiState)
            }

            item {
                SectionHeader(title = "Last 7 days")
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    WeeklyBarChart(
                        daily = uiState.dailyLast7Days,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
                    )
                }
            }

            item {
                SectionHeader(title = "Hours by subject")
            }

            if (uiState.subjectProgress.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Filled.DateRange,
                        title = "Nothing to show yet",
                        message = "Add a subject and log a session to see your progress."
                    )
                }
            } else {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            val maxMinutes = max(
                                uiState.subjectProgress.maxOfOrNull { it.totalMinutes } ?: 1,
                                1
                            )
                            uiState.subjectProgress
                                .sortedByDescending { it.totalMinutes }
                                .forEachIndexed { index, progress ->
                                    SubjectTotalRow(
                                        name = progress.subject.name,
                                        colorArgb = progress.subject.colorArgb,
                                        totalMinutes = progress.totalMinutes,
                                        sessionCount = progress.sessionCount,
                                        fraction = progress.totalMinutes.toFloat() / maxMinutes
                                    )
                                    if (index != uiState.subjectProgress.lastIndex) {
                                        Spacer(Modifier.height(14.dp))
                                    }
                                }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyGoalCard(uiState: EduTrackUiState) {
    val percent = if (uiState.weeklyGoalMinutes > 0)
        (uiState.weeklyProgress * 100).roundToInt()
    else 0
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Weekly goal",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (uiState.weeklyGoalMinutes > 0) "$percent%" else "Not set",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(10.dp))
            ProgressBar(
                progress = uiState.weeklyProgress,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (uiState.weeklyGoalMinutes > 0)
                    "${formatDuration(uiState.weekMinutes)} of ${formatGoalHours(uiState.weeklyGoalMinutes)} completed this week"
                else "Set a weekly goal on each subject to track progress.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WeeklyBarChart(
    daily: List<DailyTotal>,
    modifier: Modifier = Modifier
) {
    val maxMinutes = max(daily.maxOfOrNull { it.minutes } ?: 1, 1)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        daily.forEach { day ->
            val isToday = day.date == daily.last().date
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (day.minutes > 0) "${day.minutes}" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    val barHeight = if (day.minutes == 0) 5.dp
                    else (96f * day.minutes / maxMinutes).dp.coerceAtLeast(6.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.62f)
                            .height(barHeight)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (isToday) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            )
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = formatWeekday(day.date),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isToday) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun SubjectTotalRow(
    name: String,
    colorArgb: Long,
    totalMinutes: Int,
    sessionCount: Int,
    fraction: Float
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SubjectAvatar(name = name, colorArgb = colorArgb, size = 36.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = formatDuration(totalMinutes),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(6.dp))
            ProgressBar(
                progress = fraction,
                color = Color(colorArgb),
                height = 7.dp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "$sessionCount session${if (sessionCount == 1) "" else "s"}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
