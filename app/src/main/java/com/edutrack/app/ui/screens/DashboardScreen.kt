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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.edutrack.app.ui.components.EduTrackTopAppBar
import com.edutrack.app.ui.components.EmptyState
import com.edutrack.app.ui.components.ProgressBar
import com.edutrack.app.ui.components.SectionHeader
import com.edutrack.app.ui.components.SessionCard
import com.edutrack.app.ui.components.StatTile
import com.edutrack.app.ui.components.SubjectAvatar
import com.edutrack.app.ui.model.EduTrackUiState
import com.edutrack.app.ui.model.SubjectProgress
import com.edutrack.app.ui.theme.IndigoDark
import com.edutrack.app.util.formatDuration
import com.edutrack.app.util.formatFullDate
import com.edutrack.app.util.formatGoalHours
import com.edutrack.app.util.formatLastStudied
import java.time.LocalTime
import kotlin.math.roundToInt

/**
 * Home dashboard: today's study time, weekly goal progress, per-subject
 * progress and the most recent sessions.
 */
@Composable
fun DashboardScreen(
    uiState: EduTrackUiState,
    onLogSession: () -> Unit,
    onManageSubjects: () -> Unit,
    onSeeHistory: () -> Unit,
    onOpenSession: (Long) -> Unit,
    onAddSubject: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            EduTrackTopAppBar(
                title = "EduTrack",
                actions = {
                    Text(
                        text = formatFullDate(System.currentTimeMillis()),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 20.dp)
                    )
                }
            )
        },
        floatingActionButton = {
            // A session needs a subject, so the FAB is hidden until at least
            // one exists; the empty state below guides the user to create one.
            if (uiState.subjects.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = onLogSession,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Log study") }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GreetingHeader(subjectCount = uiState.subjects.size)
            }

            item {
                TodayHeroCard(uiState)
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
                        label = "Day streak",
                        value = "${uiState.currentStreak}",
                        icon = Icons.Filled.Star,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Sessions",
                        value = "${uiState.totalSessions}",
                        icon = Icons.AutoMirrored.Filled.List,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                SectionHeader(
                    title = "Subjects",
                    actionLabel = "Manage",
                    onAction = onManageSubjects
                )
            }

            if (uiState.subjects.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.AutoMirrored.Filled.List,
                        title = "No subjects yet",
                        message = "Add a subject to start tracking your study goals.",
                        actionLabel = "Add subject",
                        onAction = onAddSubject
                    )
                }
            } else {
                items(uiState.subjectProgress, key = { "subject-${it.subject.id}" }) { progress ->
                    SubjectProgressCard(
                        progress = progress,
                        onClick = onManageSubjects
                    )
                }
            }

            item {
                SectionHeader(
                    title = "Recent sessions",
                    actionLabel = "See all",
                    onAction = onSeeHistory
                )
            }

            if (uiState.recentSessions.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Filled.DateRange,
                        title = "No sessions logged",
                        message = "Tap “Log study” to record your first study session.",
                        actionLabel = "Log study",
                        onAction = onLogSession
                    )
                }
            } else {
                items(uiState.recentSessions, key = { "session-${it.session.id}" }) { session ->
                    SessionCard(
                        item = session,
                        onClick = { onOpenSession(session.session.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun GreetingHeader(subjectCount: Int) {
    val hour = LocalTime.now().hour
    val greeting = when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
    Column(modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)) {
        Text(
            text = greeting,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = if (subjectCount == 0) "Let's set up your first subject."
            else "Let's keep your $subjectCount subject${if (subjectCount == 1) "" else "s"} on track.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TodayHeroCard(uiState: EduTrackUiState) {
    val gradient = Brush.linearGradient(
        colors = listOf(MaterialTheme.colorScheme.primary, IndigoDark)
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(gradient)
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TODAY'S STUDY TIME",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.75f),
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = formatDuration(uiState.todayMinutes),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (uiState.todaySessionCount == 1) "1 session logged today"
                        else "${uiState.todaySessionCount} sessions logged today",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { uiState.weeklyProgress },
                        modifier = Modifier.size(92.dp),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.22f),
                        strokeWidth = 8.dp,
                        strokeCap = StrokeCap.Round
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (uiState.weeklyGoalMinutes > 0)
                                "${(uiState.weeklyProgress * 100).roundToInt()}%"
                            else "—",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "weekly",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.18f))
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Weekly goal",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = if (uiState.weeklyGoalMinutes > 0)
                        "${formatDuration(uiState.weekMinutes)} of ${formatGoalHours(uiState.weeklyGoalMinutes)}"
                    else "No goal set yet",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun SubjectProgressCard(
    progress: SubjectProgress,
    onClick: () -> Unit
) {
    val color = Color(progress.subject.colorArgb)
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SubjectAvatar(
                    name = progress.subject.name,
                    colorArgb = progress.subject.colorArgb
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = progress.subject.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatLastStudied(progress.lastStudiedMillis),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${formatDuration(progress.minutesThisWeek)} / ${formatGoalHours(progress.subject.weeklyGoalMinutes)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(12.dp))
            ProgressBar(progress = progress.weeklyProgress, color = color)
        }
    }
}
