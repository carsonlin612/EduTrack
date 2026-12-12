package com.edutrack.app

import android.app.Application
import androidx.room.Room
import com.edutrack.app.data.EduTrackRepository
import com.edutrack.app.data.database.AppDatabase

/**
 * Application-scoped container. Building the database and repository here gives
 * every screen the same instances without adding a dependency-injection
 * framework to a coursework-sized app.
 */
class EduTrackApplication : Application() {

    val database: AppDatabase by lazy {
        Room.databaseBuilder(this, AppDatabase::class.java, AppDatabase.DATABASE_NAME)
            .build()
    }

    val repository: EduTrackRepository by lazy {
        EduTrackRepository(database.subjectDao(), database.studySessionDao())
    }
}
