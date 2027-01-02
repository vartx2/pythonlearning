package com.pythonlearning.app.domain.progress

import com.pythonlearning.app.data.local.ExerciseAttemptEntity
import com.pythonlearning.app.data.local.LessonProgressEntity
import com.pythonlearning.app.data.local.StudyDayEntity
import java.time.LocalDate
import java.time.ZoneId

/** Pure mapper from persisted learning events to the statistics shown in the product. */
object LearningStatisticsCalculator {
    fun calculate(
        lessons: List<LessonProgressEntity>,
        attempts: List<ExerciseAttemptEntity>,
        studyDays: List<StudyDayEntity>,
        today: LocalDate = LocalDate.now(ZoneId.systemDefault())
    ): LearningStatistics {
        val completed = lessons.filter { it.completed }
        val dates = studyDays.mapNotNull { runCatching { LocalDate.parse(it.dateKey) }.getOrNull() }.toSet()
        val currentStreak = streakEndingTodayOrYesterday(dates, today)
        val longestStreak = longestStreak(dates)

        return LearningStatistics(
            completedLessons = completed.size,
            masteredLessons = completed.count { it.bestScore >= 95 },
            perfectLessons = completed.count { it.bestScore == 100 },
            correctAnswers = attempts.count { it.correct },
            totalAnswers = attempts.size,
            activeDays = dates.size,
            currentStreakDays = currentStreak,
            longestStreakDays = maxOf(currentStreak, longestStreak),
            totalStudyMinutes = studyDays.sumOf { it.studyMinutes.coerceAtLeast(0) }
        )
    }

    private fun streakEndingTodayOrYesterday(dates: Set<LocalDate>, today: LocalDate): Int {
        var cursor = when {
            today in dates -> today
            today.minusDays(1) in dates -> today.minusDays(1)
            else -> return 0
        }
        var count = 0
        while (cursor in dates) {
            count++
            cursor = cursor.minusDays(1)
        }
        return count
    }

    private fun longestStreak(dates: Set<LocalDate>): Int {
        if (dates.isEmpty()) return 0
        val sorted = dates.sorted()
        var longest = 1
        var current = 1
        for (index in 1 until sorted.size) {
            current = if (sorted[index] == sorted[index - 1].plusDays(1)) current + 1 else 1
            longest = maxOf(longest, current)
        }
        return longest
    }
}