package com.pythonlearning.app.domain.progress

import com.pythonlearning.app.data.local.ExerciseAttemptEntity
import com.pythonlearning.app.data.local.LessonProgressEntity
import com.pythonlearning.app.data.local.StudyDayEntity
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class LearningStatisticsCalculatorTest {
    private val today = LocalDate.parse("2027-01-02")

    @Test fun aggregatesLessonAndAnswerMetrics() {
        val stats = LearningStatisticsCalculator.calculate(
            lessons = listOf(
                LessonProgressEntity("a", completed = true, bestScore = 100),
                LessonProgressEntity("b", completed = true, bestScore = 96),
                LessonProgressEntity("c", completed = false, bestScore = 80)
            ),
            attempts = listOf(
                ExerciseAttemptEntity(1, "e1", "a", "x", true, 1),
                ExerciseAttemptEntity(2, "e2", "a", "y", false, 2)
            ),
            studyDays = listOf(StudyDayEntity("2027-01-01", 12, 1)),
            today = today
        )
        assertEquals(2, stats.completedLessons)
        assertEquals(2, stats.masteredLessons)
        assertEquals(1, stats.perfectLessons)
        assertEquals(1, stats.correctAnswers)
        assertEquals(2, stats.totalAnswers)
        assertEquals(50, stats.accuracyPercent)
        assertEquals(12, stats.totalStudyMinutes)
    }

    @Test fun currentStreakIncludesYesterdayButNotAnOlderBrokenRun() {
        val stats = LearningStatisticsCalculator.calculate(
            emptyList(), emptyList(),
            listOf(
                StudyDayEntity("2026-12-29", 1, 1),
                StudyDayEntity("2026-12-30", 1, 1),
                StudyDayEntity("2027-01-01", 1, 1)
            ),
            today
        )
        assertEquals(1, stats.currentStreakDays)
        assertEquals(2, stats.longestStreakDays)
    }

    @Test fun currentStreakCountsConsecutiveDaysThroughToday() {
        val stats = LearningStatisticsCalculator.calculate(
            emptyList(), emptyList(),
            listOf(
                StudyDayEntity("2026-12-31", 0, 1),
                StudyDayEntity("2027-01-01", 5, 1),
                StudyDayEntity("2027-01-02", 10, 1)
            ),
            today
        )
        assertEquals(3, stats.currentStreakDays)
        assertEquals(3, stats.longestStreakDays)
    }

    @Test fun noActivityMeansZeroStreak() {
        val stats = LearningStatisticsCalculator.calculate(emptyList(), emptyList(), emptyList(), today)
        assertEquals(0, stats.currentStreakDays)
        assertEquals(0, stats.longestStreakDays)
    }
}