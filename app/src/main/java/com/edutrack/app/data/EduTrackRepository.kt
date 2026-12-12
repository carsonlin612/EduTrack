package com.edutrack.app.data

import com.edutrack.app.data.dao.StudySessionDao
import com.edutrack.app.data.dao.SubjectDao
import com.edutrack.app.data.entity.StudySession
import com.edutrack.app.data.entity.Subject
import com.edutrack.app.data.model.SessionWithSubject
import kotlinx.coroutines.flow.Flow

/**
 * Single access point to persisted data. The ViewModel never touches a DAO
 * directly, which keeps SQL details out of the UI layer and makes the data
 * source swappable (for example for a fake repository in tests).
 */
class EduTrackRepository(
    private val subjectDao: SubjectDao,
    private val sessionDao: StudySessionDao
) {

    // ---- Subjects ---------------------------------------------------------

    fun observeSubjects(): Flow<List<Subject>> = subjectDao.observeAll()

    fun observeSubject(id: Long): Flow<Subject?> = subjectDao.observeById(id)

    suspend fun getSubject(id: Long): Subject? = subjectDao.getById(id)

    suspend fun isSubjectNameTaken(name: String, excludeId: Long = 0L): Boolean =
        subjectDao.countWithName(name, excludeId) > 0

    suspend fun addSubject(subject: Subject): Long = subjectDao.insert(subject)

    suspend fun updateSubject(subject: Subject) = subjectDao.update(subject)

    /** Sessions are removed first so Room invalidates the session Flow even when
     *  the foreign-key cascade is not observed by the invalidation tracker. */
    suspend fun deleteSubject(subject: Subject) {
        sessionDao.deleteForSubject(subject.id)
        subjectDao.delete(subject)
    }

    // ---- Study sessions ----------------------------------------------------

    fun observeSessions(): Flow<List<SessionWithSubject>> = sessionDao.observeAll()

    fun observeSession(id: Long): Flow<SessionWithSubject?> = sessionDao.observeById(id)

    fun observeSessionsInRange(
        startOfRange: Long,
        endOfRange: Long,
        subjectId: Long?
    ): Flow<List<SessionWithSubject>> =
        sessionDao.observeInRange(startOfRange, endOfRange, subjectId)

    suspend fun getSession(id: Long): StudySession? = sessionDao.getById(id)

    suspend fun addSession(session: StudySession): Long = sessionDao.insert(session)

    suspend fun updateSession(session: StudySession) = sessionDao.update(session)

    suspend fun deleteSession(session: StudySession) = sessionDao.delete(session)
}
