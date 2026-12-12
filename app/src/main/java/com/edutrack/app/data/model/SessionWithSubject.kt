package com.edutrack.app.data.model

import androidx.room.Embedded
import androidx.room.Relation
import com.edutrack.app.data.entity.StudySession
import com.edutrack.app.data.entity.Subject

/**
 * Read model returned by the session DAO. Room fills [subject] by following
 * the foreign key, so screens can show the subject name and colour without a
 * second query.
 */
data class SessionWithSubject(
    @Embedded
    val session: StudySession,
    @Relation(parentColumn = "subjectId", entityColumn = "id")
    val subject: Subject
)
