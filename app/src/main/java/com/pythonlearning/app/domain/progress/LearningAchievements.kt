package com.pythonlearning.app.domain.progress

/**
 * Aggregated learning metrics. Date/streak calculation belongs to the persistence layer,
 * while this immutable snapshot keeps achievement rules deterministic and easy to test.
 */
data class LearningStatistics(
    val completedLessons: Int = 0,
    val masteredLessons: Int = 0,
    val perfectLessons: Int = 0,
    val correctAnswers: Int = 0,
    val totalAnswers: Int = 0,
    val activeDays: Int = 0,
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val totalStudyMinutes: Int = 0
) {
    init {
        require(completedLessons >= 0)
        require(masteredLessons in 0..completedLessons)
        require(perfectLessons in 0..completedLessons)
        require(correctAnswers >= 0)
        require(totalAnswers >= correctAnswers)
        require(activeDays >= 0)
        require(currentStreakDays in 0..activeDays)
        require(longestStreakDays >= currentStreakDays)
        require(totalStudyMinutes >= 0)
    }

    val accuracyPercent: Int
        get() = if (totalAnswers == 0) 0 else correctAnswers * 100 / totalAnswers
}

enum class AchievementCategory {
    LEARNING,
    MASTERY,
    CONSISTENCY,
    ACCURACY
}

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val category: AchievementCategory,
    val target: Int
)

data class AchievementProgress(
    val achievement: AchievementDefinition,
    val current: Int,
    val isUnlocked: Boolean,
    val progressPercent: Int
)

/** Central catalogue and deterministic progress evaluator for learner achievements. */
object LearningAchievements {
    val catalogue = listOf(
        AchievementDefinition("first-lesson", "Первый шаг", "Заверши первый урок.", AchievementCategory.LEARNING, 1),
        AchievementDefinition("five-lessons", "Вошёл в ритм", "Заверши пять уроков.", AchievementCategory.LEARNING, 5),
        AchievementDefinition("first-mastery", "Твёрдые знания", "Освой любой урок на 95% или выше.", AchievementCategory.MASTERY, 1),
        AchievementDefinition("perfect-lesson", "Без ошибок", "Заверши урок со 100% результатом.", AchievementCategory.MASTERY, 1),
        AchievementDefinition("seven-day-streak", "Неделя практики", "Занимайся семь дней подряд.", AchievementCategory.CONSISTENCY, 7),
        AchievementDefinition("hundred-answers", "Сотня ответов", "Дай сто правильных ответов.", AchievementCategory.ACCURACY, 100)
    )

    fun evaluate(statistics: LearningStatistics): List<AchievementProgress> =
        catalogue.map { definition ->
            val current = when (definition.id) {
                "first-lesson", "five-lessons" -> statistics.completedLessons
                "first-mastery" -> statistics.masteredLessons
                "perfect-lesson" -> statistics.perfectLessons
                "seven-day-streak" -> statistics.longestStreakDays
                "hundred-answers" -> statistics.correctAnswers
                else -> 0
            }
            val bounded = current.coerceAtMost(definition.target)
            AchievementProgress(
                achievement = definition,
                current = current,
                isUnlocked = current >= definition.target,
                progressPercent = bounded * 100 / definition.target
            )
        }
}
