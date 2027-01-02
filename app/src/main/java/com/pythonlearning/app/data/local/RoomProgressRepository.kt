package com.pythonlearning.app.data.local

import com.pythonlearning.app.domain.progress.ProgressRepository
import kotlinx.coroutines.flow.Flow

class RoomProgressRepository(private val dao: ProgressDao) : ProgressRepository {
    override fun observeAllLessons(): Flow<List<LessonProgressEntity>> = dao.observeAllLessonProgress()
    override fun observeLesson(lessonId: String): Flow<LessonProgressEntity?> = dao.observeLessonProgress(lessonId)
    override fun observeCompletedLessonCount(): Flow<Int> = dao.observeCompletedLessonCount()
    override fun observeAttempts(lessonId: String): Flow<List<ExerciseAttemptEntity>> = dao.observeAttempts(lessonId)

    override suspend fun recordAttempt(exerciseId: String, lessonId: String, answer: String, correct: Boolean) {
        dao.insertAttempt(
            ExerciseAttemptEntity(
                exerciseId = exerciseId,
                lessonId = lessonId,
                answer = answer,
                correct = correct,
                createdAtEpochMillis = System.currentTimeMillis()
            )
        )
        val current = dao.getLessonProgressOnce(lessonId)
        dao.saveLessonProgress(
            (current ?: LessonProgressEntity(lessonId = lessonId)).copy(
                attempts = (current?.attempts ?: 0) + 1,
                lastOpenedAtEpochMillis = System.currentTimeMillis()
            )
        )
    }

    override suspend fun saveLessonResult(lessonId: String, scorePercent: Int, passPercent: Int): Boolean {
        val safeScore = scorePercent.coerceIn(0, 100)
        val passed = safeScore >= passPercent.coerceIn(1, 100)
        val current = dao.getLessonProgressOnce(lessonId)
        val now = System.currentTimeMillis()
        dao.saveLessonProgress(
            (current ?: LessonProgressEntity(lessonId = lessonId)).copy(
                completed = (current?.completed == true) || passed,
                bestScore = maxOf(current?.bestScore ?: 0, safeScore),
                lastOpenedAtEpochMillis = now,
                completedAtEpochMillis = if (passed) current?.completedAtEpochMillis ?: now else current?.completedAtEpochMillis
            )
        )
        return passed
    }
}
