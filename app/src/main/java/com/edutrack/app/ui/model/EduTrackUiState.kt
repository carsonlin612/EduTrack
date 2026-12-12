package com.edutrack.app.ui.model

import com.edutrack.app.data.entity.Subject
import com.edutrack.app.data.model.SessionWithSubject
import java.time.LocalDate

/** Aggregated numbers for one subject, computed once in the ViewModel. */
data class SubjectProgress(
    val subject: Subject,
    val minutesThisWeek: Int,
    val totalMinutes: Int,
    val sessionCount: Int,
    val lastStudiedMillis: Long?
) {
    val weeklyProgress: Float
        get() = if (subject.weeklyGoalMinutes <= 0) 0f
        else (minutesThisWeek.toFloat() / subject.weeklyGoalMinutes).coerceIn(0f, 1f)
}

/** One bar in the last-seven-days chart. */
data class DailyTotal(
    val date: LocalDate,
    val minutes: Int
)

/**
 * Everything the screens need, derived from the two Room Flows. Keeping a
 * single immutable state object means Compose recomposes only when a number
 * that is actually displayed changes.
 */
data class EduTrackUiState(
    val isLoading: Boolean = true,
    val subjects: List<Subject> = emptyList(),
    val subjectProgress: List<SubjectProgress> = emptyList(),
    val recentSessions: List<SessionWithSubject> = emptyList(),
    val todayMinutes: Int = 0,
    val todaySessionCount: Int = 0,
    val weekMinutes: Int = 0,
    val weeklyGoalMinutes: Int = 0,
    val totalMinutes: Int = 0,
    val totalSessions: Int = 0,
    val currentStreak: Int = 0,
    val dailyLast7Days: List<DailyTotal> = emptyList(),
    val sessions: List<SessionWithSubject> = emptyList()
) {
    val weeklyProgress: Float
        get() = if (weeklyGoalMinutes <= 0) 0f
        else (weekMinutes.toFloat() / weeklyGoalMinutes).coerceIn(0f, 1f)
}

/** Date range choices offered on the Session History screen. */
enum class HistoryRange(val label: String) {
    ALL("All time"),
    THIS_WEEK("This week"),
    THIS_MONTH("This month")
}

data class HistoryFilter(
    val subjectId: Long? = null,
    val range: HistoryRange = HistoryRange.ALL
)
