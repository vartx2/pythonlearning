package com.pythonlearning.app.domain.progress

import org.junit.Assert.*
import org.junit.Test

class LearningAchievementsTest {
    @Test fun emptyStatisticsHaveZeroAccuracyAndNoAchievements() {
        val stats = LearningStatistics()
        assertEquals(0, stats.accuracyPercent)
        assertTrue(LearningAchievements.evaluate(stats).none { it.isUnlocked })
    }

    @Test fun accuracyIsCalculatedFromAllRecordedAnswers() {
        val stats = LearningStatistics(correctAnswers = 8, totalAnswers = 10)
        assertEquals(80, stats.accuracyPercent)
    }

    @Test fun achievementsUnlockAtTheirExactThresholds() {
        val stats = LearningStatistics(
            completedLessons = 5,
            masteredLessons = 1,
            perfectLessons = 1,
            correctAnswers = 100,
            totalAnswers = 120,
            activeDays = 9,
            currentStreakDays = 7,
            longestStreakDays = 7,
            totalStudyMinutes = 240
        )
        val achievements = LearningAchievements.evaluate(stats)
        assertTrue(achievements.all { it.isUnlocked })
        assertTrue(achievements.all { it.progressPercent == 100 })
    }

    @Test fun progressIsCappedAtOneHundredPercent() {
        val achievements = LearningAchievements.evaluate(
            LearningStatistics(completedLessons = 12, correctAnswers = 150, totalAnswers = 160)
        )
        assertEquals(100, achievements.first { it.achievement.id == "five-lessons" }.progressPercent)
        assertFalse(achievements.first { it.achievement.id == "seven-day-streak" }.isUnlocked)
    }

    @Test(expected = IllegalArgumentException::class)
    fun impossibleMasteryCountIsRejected() {
        LearningStatistics(completedLessons = 2, masteredLessons = 3)
    }
}
