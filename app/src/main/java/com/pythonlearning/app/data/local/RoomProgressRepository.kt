package com.pythonlearning.app.data.local

import com.pythonlearning.app.domain.progress.LearningStatistics
import com.pythonlearning.app.domain.progress.LearningStatisticsCalculator
import com.pythonlearning.app.domain.progress.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.ZoneId

class RoomProgressRepository(private val dao: ProgressDao) : ProgressRepository {
    override fun observeAllLessons(): Flow<List<LessonProgressEntity>> = dao.observeAllLessonProgress()
    override fun observeLesson(lessonId: String): Flow<LessonProgressEntity?> = dao.observeLessonProgress(lessonId)
    override fun observeCompletedLessonCount(): Flow<Int> = dao.observeCompletedLessonCount()
    override fun observeAttempts(lessonId: String): Flow<List<ExerciseAttemptEntity>> = dao.observeAttempts(lessonId)

    override fun observeLearningStatistics(): Flow<LearningStatistics> =
        combine(
            dao.observeAllLessonProgress(),
            dao.observeAllAttempts(),
            dao.observeStudyDays()
        ) { lessons, attempts, days ->
            LearningStatisticsCalculator.calculate(lessons, attempts, days)
        }

    override suspend fun recordAttempt(exerciseId: String, lessonId: String, answer: String, correct: Boolean) {
        val now = System.currentTimeMillis()
        val dateKey = LocalDate.ofInstant(java.time.Instant.ofEpochMilli(now), ZoneId.systemDefault()).toString()
        dao.insertAttemptAndTouchDay(
            ExerciseAttemptEntity(
                exerciseId = exerciseId,
                lessonId = lessonId,
                answer = answer,
                correct = correct,
                createdAtEpochMillis = now
            ),
            dateKey
        )
        val current = dao.getLessonProgressOnce(lessonId)
        dao.saveLessonProgress(
            (current ?: LessonProgressEntity(lessonId = lessonId)).copy(
                attempts = (current?.attempts ?: 0) + 1,
                lastOpenedAtEpochMillis = now
            )
        )
    }

    override suspend fun saveLessonResult(lessonId: String, scorePercent: Int, passPercent: Int): Boolean {
        val safeScore = scorePercent.coerceIn(0, 100)
        val passed = safeScore >= passPercent.coerceIn(1, 100)
        val current = dao.getLessonProgressOnce(lessonId)
        val now = System.currentTimeMillis()
        val dateKey = LocalDate.ofInstant(java.time.Instant.ofEpochMilli(now), ZoneId.systemDefault()).toString()
        dao.touchStudyDay(dateKey, now)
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

    override suspend fun recordStudyMinutes(minutes: Int) {
        require(minutes in 1..1440) { "Study duration must be between 1 and 1440 minutes." }
        val now = System.currentTimeMillis()
        val dateKey = LocalDate.ofInstant(java.time.Instant.ofEpochMilli(now), ZoneId.systemDefault()).toString()
        dao.addStudyMinutes(dateKey, minutes, now)
    }
}