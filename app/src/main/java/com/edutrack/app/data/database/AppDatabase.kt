package com.edutrack.app.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.edutrack.app.data.dao.StudySessionDao
import com.edutrack.app.data.dao.SubjectDao
import com.edutrack.app.data.entity.StudySession
import com.edutrack.app.data.entity.Subject

/**
 * The single Room database for EduTrack.
 *
 * Two entities are declared: [Subject] is the parent and [StudySession] is the
 * child. Version 1 is the initial schema; exportSchema is disabled because the
 * project does not ship migration tests.
 */
@Database(
    entities = [Subject::class, StudySession::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun studySessionDao(): StudySessionDao

    companion object {
        const val DATABASE_NAME = "edutrack.db"
    }
}
