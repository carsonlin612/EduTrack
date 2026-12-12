package com.edutrack.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.edutrack.app.data.entity.StudySession
import com.edutrack.app.data.model.SessionWithSubject
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {

    /** Every session with its subject, newest first. */
    @Transaction
    @Query("SELECT * FROM study_sessions ORDER BY date DESC, createdAt DESC")
    fun observeAll(): Flow<List<SessionWithSubject>>

    @Transaction
    @Query("SELECT * FROM study_sessions WHERE id = :id")
    fun observeById(id: Long): Flow<SessionWithSubject?>

    @Query("SELECT * FROM study_sessions WHERE id = :id")
    suspend fun getById(id: Long): StudySession?

    /**
     * Date-range query used by the History screen. A null [subjectId] means
     * "all subjects"; the caller always supplies explicit start/end bounds.
     */
    @Transaction
    @Query(
        """
        SELECT * FROM study_sessions
        WHERE date BETWEEN :startOfRange AND :endOfRange
          AND (:subjectId IS NULL OR subjectId = :subjectId)
        ORDER BY date DESC, createdAt DESC
        """
    )
    fun observeInRange(
        startOfRange: Long,
        endOfRange: Long,
        subjectId: Long?
    ): Flow<List<SessionWithSubject>>

    @Insert
    suspend fun insert(session: StudySession): Long

    @Update
    suspend fun update(session: StudySession)

    @Delete
    suspend fun delete(session: StudySession)

    @Query("DELETE FROM study_sessions WHERE subjectId = :subjectId")
    suspend fun deleteForSubject(subjectId: Long)
}
