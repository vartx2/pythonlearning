package com.pythonlearning.app.domain.progress

import com.pythonlearning.app.domain.model.Course
import com.pythonlearning.app.domain.model.Lesson
import com.pythonlearning.app.domain.model.LearningModule

/** Progress data required by the domain layer; deliberately independent of Room entities. */
data class LessonProgressSnapshot(
    val completed: Boolean = false,
    val bestScore: Int = 0
)

enum class LessonAvailability {
    LOCKED,
    AVAILABLE,
    COMPLETED,
    MASTERED
}

enum class ModuleAvailability {
    LOCKED,
    IN_PROGRESS,
    COMPLETED
}

data class LessonProgressState(
    val lessonId: String,
    val availability: LessonAvailability,
    val bestScore: Int,
    val isRecommendedNext: Boolean = false
)

data class ModuleProgressState(
    val moduleId: String,
    val availability: ModuleAvailability,
    val completedLessons: Int,
    val totalLessons: Int,
    val progressPercent: Int,
    val lessons: List<LessonProgressState>
)

data class CourseProgressSummary(
    val completedLessons: Int,
    val masteredLessons: Int,
    val totalLessons: Int,
    val progressPercent: Int,
    val nextLessonId: String?,
    val modules: List<ModuleProgressState>
)

/**
 * Applies deterministic course unlocking rules.
 *
 * A lesson opens only when its module is open and every declared prerequisite is complete.
 * Modules are sequential: every lesson in the previous module must be completed before the
 * next module opens. A completed lesson becomes mastered at the configured mastery score.
 */
object CourseProgression {
    fun evaluate(
        course: Course,
        savedProgress: Map<String, LessonProgressSnapshot>,
        masteryPercent: Int = 95
    ): CourseProgressSummary {
        require(masteryPercent in 1..100) { "Mastery percent must be between 1 and 100." }

        val orderedModules = course.modules.sortedBy(LearningModule::stage)
        val allLessons = orderedModules.flatMap(LearningModule::lessons)
        val completedIds = savedProgress.filterValues { it.completed }.keys

        var previousModulesCompleted = true
        var nextLessonId: String? = null
        var totalCompleted = 0
        var totalMastered = 0

        val moduleStates = orderedModules.map { module ->
            val moduleUnlocked = previousModulesCompleted
            val lessonStates = module.lessons.map { lesson ->
                val progress = savedProgress[lesson.id] ?: LessonProgressSnapshot()
                val completed = progress.completed
                val mastered = completed && progress.bestScore.coerceIn(0, 100) >= masteryPercent
                val prerequisitesMet = lesson.prerequisites.all { it in completedIds }

                val availability = when {
                    mastered -> LessonAvailability.MASTERED
                    completed -> LessonAvailability.COMPLETED
                    moduleUnlocked && prerequisitesMet -> LessonAvailability.AVAILABLE
                    else -> LessonAvailability.LOCKED
                }

                if (completed) totalCompleted++
                if (mastered) totalMastered++
                if (availability == LessonAvailability.AVAILABLE && nextLessonId == null) {
                    nextLessonId = lesson.id
                }

                LessonProgressState(
                    lessonId = lesson.id,
                    availability = availability,
                    bestScore = progress.bestScore.coerceIn(0, 100)
                )
            }

            val completedInModule = lessonStates.count {
                it.availability == LessonAvailability.COMPLETED ||
                    it.availability == LessonAvailability.MASTERED
            }
            val totalInModule = lessonStates.size
            val moduleComplete = totalInModule > 0 && completedInModule == totalInModule
            val moduleAvailability = when {
                moduleComplete -> ModuleAvailability.COMPLETED
                moduleUnlocked -> ModuleAvailability.IN_PROGRESS
                else -> ModuleAvailability.LOCKED
            }

            previousModulesCompleted = moduleComplete
            ModuleProgressState(
                moduleId = module.id,
                availability = moduleAvailability,
                completedLessons = completedInModule,
                totalLessons = totalInModule,
                progressPercent = if (totalInModule == 0) 0
                    else completedInModule * 100 / totalInModule,
                lessons = lessonStates
            )
        }

        val totalLessons = allLessons.size
        return CourseProgressSummary(
            completedLessons = totalCompleted,
            masteredLessons = totalMastered,
            totalLessons = totalLessons,
            progressPercent = if (totalLessons == 0) 0 else totalCompleted * 100 / totalLessons,
            nextLessonId = nextLessonId,
            modules = moduleStates
        )
    }
}
