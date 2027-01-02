package com.pythonlearning.app.domain.progress

import com.pythonlearning.app.domain.model.Course
import com.pythonlearning.app.domain.model.LearningModule
import com.pythonlearning.app.domain.model.Lesson
import org.junit.Assert.*
import org.junit.Test

class CourseProgressionTest {
    private fun lesson(id: String, prerequisites: List<String> = emptyList()) = Lesson(
        id = id,
        title = id,
        goal = "goal",
        estimatedMinutes = 5,
        prerequisites = prerequisites,
        blocks = emptyList(),
        exercises = emptyList()
    )

    private val course = Course(
        id = "test-course",
        title = "Test",
        description = "Test course",
        specializationId = "core",
        modules = listOf(
            LearningModule("module-1", "One", "", 1, listOf(
                lesson("lesson-1"),
                lesson("lesson-2", listOf("lesson-1"))
            )),
            LearningModule("module-2", "Two", "", 2, listOf(lesson("lesson-3")))
        )
    )

    @Test fun onlyFirstLessonIsAvailableInitially() {
        val result = CourseProgression.evaluate(course, emptyMap())
        assertEquals(LessonAvailability.AVAILABLE, result.modules[0].lessons[0].availability)
        assertEquals(LessonAvailability.LOCKED, result.modules[0].lessons[1].availability)
        assertEquals(ModuleAvailability.LOCKED, result.modules[1].availability)
        assertEquals("lesson-1", result.nextLessonId)
    }

    @Test fun completingPrerequisiteUnlocksNextLesson() {
        val result = CourseProgression.evaluate(
            course,
            mapOf("lesson-1" to LessonProgressSnapshot(completed = true, bestScore = 82))
        )
        assertEquals(LessonAvailability.COMPLETED, result.modules[0].lessons[0].availability)
        assertEquals(LessonAvailability.AVAILABLE, result.modules[0].lessons[1].availability)
        assertEquals("lesson-2", result.nextLessonId)
    }

    @Test fun nextModuleOpensOnlyAfterEveryPreviousLessonIsComplete() {
        val partial = CourseProgression.evaluate(
            course,
            mapOf("lesson-1" to LessonProgressSnapshot(completed = true, bestScore = 100))
        )
        assertEquals(ModuleAvailability.IN_PROGRESS, partial.modules[0].availability)
        assertEquals(ModuleAvailability.LOCKED, partial.modules[1].availability)

        val complete = CourseProgression.evaluate(
            course,
            mapOf(
                "lesson-1" to LessonProgressSnapshot(completed = true, bestScore = 100),
                "lesson-2" to LessonProgressSnapshot(completed = true, bestScore = 84)
            )
        )
        assertEquals(ModuleAvailability.COMPLETED, complete.modules[0].availability)
        assertEquals(ModuleAvailability.IN_PROGRESS, complete.modules[1].availability)
        assertEquals(LessonAvailability.AVAILABLE, complete.modules[1].lessons[0].availability)
    }

    @Test fun highScoreMarksCompletedLessonAsMastered() {
        val result = CourseProgression.evaluate(
            course,
            mapOf("lesson-1" to LessonProgressSnapshot(completed = true, bestScore = 95))
        )
        assertEquals(LessonAvailability.MASTERED, result.modules[0].lessons[0].availability)
        assertEquals(1, result.masteredLessons)
    }

    @Test fun emptyCourseHasZeroProgressAndNoNextLesson() {
        val empty = course.copy(modules = emptyList())
        val result = CourseProgression.evaluate(empty, emptyMap())
        assertEquals(0, result.progressPercent)
        assertNull(result.nextLessonId)
    }
}
