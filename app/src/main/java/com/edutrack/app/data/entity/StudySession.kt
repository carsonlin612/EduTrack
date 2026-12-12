package com.edutrack.app.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One logged study session belonging to a [Subject].
 *
 * A foreign key is declared with CASCADE delete: removing a subject also
 * removes its sessions, which keeps the database free of orphan rows.
 * [date] is an epoch millisecond value normalised to the start of the chosen
 * day by the ViewModel; storing a day boundary makes grouping and date-range
 * filters accurate regardless of the time of day a session was entered.
 */
@Entity(
    tableName = "study_sessions",
    foreignKeys = [
        ForeignKey(
            entity = Subject::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subjectId"), Index("date")]
)
data class StudySession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val subjectId: Long,
    val durationMinutes: Int,
    val date: Long,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
