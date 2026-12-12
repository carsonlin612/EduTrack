package com.edutrack.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.edutrack.app.data.entity.Subject
import com.edutrack.app.data.model.SessionWithSubject
import com.edutrack.app.ui.components.EduTrackTopAppBar
import com.edutrack.app.ui.components.EmptyState
import com.edutrack.app.ui.components.SessionCard
import com.edutrack.app.ui.model.HistoryFilter
import com.edutrack.app.ui.model.HistoryRange
import com.edutrack.app.util.formatDuration
import com.edutrack.app.util.formatRelativeDay
import com.edutrack.app.util.toLocalDate

/** Both filter rows share the same selected colours for a consistent look. */
@Composable
private fun subjectChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
)

/**
 * Session History: one scrollable list of every session, filterable by subject
 * and by date range. Tapping a row opens its detail screen.
 */
@Composable
fun HistoryScreen(
    sessions: List<SessionWithSubject>,
    subjects: List<Subject>,
    filter: HistoryFilter,
    onRangeSelected: (HistoryRange) -> Unit,
    onSubjectSelected: (Long?) -> Unit,
    onOpenSession: (Long) -> Unit,
    onLogSession: () -> Unit
) {
    val totalMinutes = sessions.sumOf { it.session.durationMinutes }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { EduTrackTopAppBar(title = "Session History") }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding)
        ) {
            // Date-range filters
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(HistoryRange.entries.toList()) { range ->
                    FilterChip(
                        selected = filter.range == range,
                        onClick = { onRangeSelected(range) },
                        label = { Text(range.label) },
                        leadingIcon = if (filter.range == range) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    modifier = Modifier.height(16.dp)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Subject filters
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = filter.subjectId == null,
                        onClick = { onSubjectSelected(null) },
                        label = { Text("All subjects") },
                        colors = subjectChipColors()
                    )
                }
                items(subjects, key = { "filter-${it.id}" }) { subject ->
                    FilterChip(
                        selected = filter.subjectId == subject.id,
                        onClick = { onSubjectSelected(subject.id) },
                        label = { Text(subject.name) },
                        colors = subjectChipColors()
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${sessions.size} session${if (sessions.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatDuration(totalMinutes),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(4.dp))

            if (sessions.isEmpty()) {
                EmptyState(
                    icon = Icons.Filled.DateRange,
                    title = "No sessions found",
                    message = if (filter.subjectId != null || filter.range != HistoryRange.ALL)
                        "Try a different subject or date range."
                    else "Log your first study session to see it here.",
                    actionLabel = "Log study",
                    onAction = onLogSession,
                    modifier = Modifier.padding(top = 32.dp)
                )
            } else {
                val grouped = sessions.groupBy { it.session.date.toLocalDate() }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    grouped.forEach { (date, daySessions) ->
                        item(key = "header-$date") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp, bottom = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = formatRelativeDay(date),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = formatDuration(daySessions.sumOf { it.session.durationMinutes }),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        items(daySessions, key = { "session-${it.session.id}" }) { session ->
                            SessionCard(
                                item = session,
                                onClick = { onOpenSession(session.session.id) },
                                showDate = false
                            )
                        }
                    }
                }
            }
        }
    }
}
