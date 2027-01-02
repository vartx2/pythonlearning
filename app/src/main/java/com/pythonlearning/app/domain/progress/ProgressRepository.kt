package com.pythonlearning.app.domain.progress

import com.pythonlearning.app.data.local.ExerciseAttemptEntity
import com.pythonlearning.app.data.local.LessonProgressEntity
import kotlinx.coroutines.flow.Flow

interface ProgressRepository {
    fun observeAllLessons(): Flow<List<LessonProgressEntity>>
    fun observeLesson(lessonId: String): Flow<LessonProgressEntity?>
    fun observeCompletedLessonCount(): Flow<Int>
    fun observeAttempts(lessonId: String): Flow<List<ExerciseAttemptEntity>>
    fun observeLearningStatistics(): Flow<LearningStatistics>
    suspend fun recordAttempt(exerciseId: String, lessonId: String, answer: String, correct: Boolean)
    suspend fun saveLessonResult(lessonId: String, scorePercent: Int, passPercent: Int = 80): Boolean
    suspend fun recordStudyMinutes(minutes: Int)
}