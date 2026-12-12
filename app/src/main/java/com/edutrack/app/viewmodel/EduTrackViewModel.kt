package com.edutrack.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.edutrack.app.EduTrackApplication
import com.edutrack.app.data.entity.StudySession
import com.edutrack.app.data.entity.Subject
import com.edutrack.app.data.model.SessionWithSubject
import com.edutrack.app.ui.model.DailyTotal
import com.edutrack.app.ui.model.EduTrackUiState
import com.edutrack.app.ui.model.HistoryFilter
import com.edutrack.app.ui.model.HistoryRange
import com.edutrack.app.ui.model.SubjectProgress
import com.edutrack.app.util.startOfWeek
import com.edutrack.app.util.toEpochMillis
import com.edutrack.app.util.toLocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * The single ViewModel used by every destination.
 *
 * It owns the Room-backed state, exposes immutable [StateFlow]s to Compose and
 * performs all writes in [viewModelScope]. One-off confirmations are sent as
 * [messages] so the Activity can show a Snackbar even after navigating away.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class EduTrackViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as EduTrackApplication).repository

    val subjects: StateFlow<List<Subject>> = repository.observeSubjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val allSessions: StateFlow<List<SessionWithSubject>> = repository.observeSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Dashboard / statistics state, recomputed whenever Room reports a change. */
    val uiState: StateFlow<EduTrackUiState> =
        combine(subjects, allSessions) { subjectList, sessions ->
            buildUiState(subjectList, sessions)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            EduTrackUiState()
        )

    // ---- History filtering -------------------------------------------------

    private val _historyFilter = MutableStateFlow(HistoryFilter())
    val historyFilter: StateFlow<HistoryFilter> = _historyFilter.asStateFlow()

    /**
     * Re-queries Room whenever the subject or date-range filter changes. The
     * query itself filters by date, so the app never loads rows it will not
     * display.
     */
    val historySessions: StateFlow<List<SessionWithSubject>> = _historyFilter
        .flatMapLatest { filter ->
            val today = LocalDate.now()
            val start = when (filter.range) {
                HistoryRange.ALL -> 0L
                HistoryRange.THIS_WEEK -> today.startOfWeek().toEpochMillis()
                HistoryRange.THIS_MONTH -> today.withDayOfMonth(1).toEpochMillis()
            }
            val end = when (filter.range) {
                HistoryRange.ALL -> Long.MAX_VALUE
                else -> today.plusDays(1).toEpochMillis() - 1
            }
            repository.observeSessionsInRange(start, end, filter.subjectId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun selectHistorySubject(subjectId: Long?) {
        _historyFilter.value = _historyFilter.value.copy(subjectId = subjectId)
    }

    fun selectHistoryRange(range: HistoryRange) {
        _historyFilter.value = _historyFilter.value.copy(range = range)
    }

    // ---- Subject CRUD ------------------------------------------------------

    suspend fun isSubjectNameTaken(name: String, excludeId: Long = 0L): Boolean =
        repository.isSubjectNameTaken(name, excludeId)

    fun saveSubject(
        subjectId: Long,
        name: String,
        colorArgb: Long,
        weeklyGoalMinutes: Int
    ) {
        viewModelScope.launch {
            if (subjectId == 0L) {
                repository.addSubject(
                    Subject(
                        name = name.trim(),
                        colorArgb = colorArgb,
                        weeklyGoalMinutes = weeklyGoalMinutes
                    )
                )
                emitMessage("Subject \"${name.trim()}\" added")
            } else {
                val existing = repository.getSubject(subjectId) ?: return@launch
                repository.updateSubject(
                    existing.copy(
                        name = name.trim(),
                        colorArgb = colorArgb,
                        weeklyGoalMinutes = weeklyGoalMinutes
                    )
                )
                emitMessage("Subject updated")
            }
        }
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
            emitMessage("Subject \"${subject.name}\" and its sessions were deleted")
        }
    }

    // ---- Study session CRUD ------------------------------------------------

    fun saveSession(
        sessionId: Long,
        subjectId: Long,
        durationMinutes: Int,
        dateMillis: Long,
        notes: String
    ) {
        viewModelScope.launch {
            val existing = if (sessionId != 0L) repository.getSession(sessionId) else null
            val session = StudySession(
                id = sessionId,
                subjectId = subjectId,
                durationMinutes = durationMinutes,
                date = dateMillis.toLocalDate().toEpochMillis(),
                notes = notes.trim(),
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
            if (existing == null) {
                repository.addSession(session)
                emitMessage("Study session saved")
            } else {
                repository.updateSession(session)
                emitMessage("Study session updated")
            }
        }
    }

    fun deleteSession(session: StudySession) {
        viewModelScope.launch {
            repository.deleteSession(session)
            emitMessage("Study session deleted")
        }
    }

    // ---- Snackbar events ---------------------------------------------------

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }

    // ---- State derivation --------------------------------------------------

    private fun buildUiState(
        subjects: List<Subject>,
        sessions: List<SessionWithSubject>
    ): EduTrackUiState {
        val today = LocalDate.now()
        val todayStart = today.toEpochMillis()
        val tomorrowStart = today.plusDays(1).toEpochMillis()
        val weekStart = today.startOfWeek().toEpochMillis()

        val todaySessions = sessions.filter { it.session.date in todayStart until tomorrowStart }
        val weekSessions = sessions.filter { it.session.date >= weekStart }
        val sessionsBySubject = sessions.groupBy { it.session.subjectId }

        val progress = subjects.map { subject ->
            val subjectSessions = sessionsBySubject[subject.id].orEmpty()
            SubjectProgress(
                subject = subject,
                minutesThisWeek = subjectSessions
                    .filter { it.session.date >= weekStart }
                    .sumOf { it.session.durationMinutes },
                totalMinutes = subjectSessions.sumOf { it.session.durationMinutes },
                sessionCount = subjectSessions.size,
                lastStudiedMillis = subjectSessions.maxOfOrNull { it.session.date }
            )
        }

        val lastSevenDays = (6 downTo 0).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            val dayStart = date.toEpochMillis()
            val dayEnd = date.plusDays(1).toEpochMillis()
            DailyTotal(
                date = date,
                minutes = sessions
                    .filter { it.session.date in dayStart until dayEnd }
                    .sumOf { it.session.durationMinutes }
            )
        }

        return EduTrackUiState(
            isLoading = false,
            subjects = subjects,
            subjectProgress = progress,
            recentSessions = sessions.take(4),
            todayMinutes = todaySessions.sumOf { it.session.durationMinutes },
            todaySessionCount = todaySessions.size,
            weekMinutes = weekSessions.sumOf { it.session.durationMinutes },
            weeklyGoalMinutes = subjects.sumOf { it.weeklyGoalMinutes },
            totalMinutes = sessions.sumOf { it.session.durationMinutes },
            totalSessions = sessions.size,
            currentStreak = calculateStreak(sessions, today),
            dailyLast7Days = lastSevenDays,
            sessions = sessions
        )
    }

    /**
     * Counts consecutive days with at least one session. A day without study
     * today is allowed: the streak is still alive if the student studied
     * yesterday, which matches how streak counters are normally understood.
     */
    private fun calculateStreak(
        sessions: List<SessionWithSubject>,
        today: LocalDate
    ): Int {
        val studiedDays = sessions.map { it.session.date.toLocalDate() }.toSet()
        var cursor = if (studiedDays.contains(today)) today else today.minusDays(1)
        var streak = 0
        while (studiedDays.contains(cursor)) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }
}
