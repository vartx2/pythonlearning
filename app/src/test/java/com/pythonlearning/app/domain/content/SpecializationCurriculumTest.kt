package com.pythonlearning.app.domain.content

import com.pythonlearning.app.data.content.StarterCourse
import com.pythonlearning.app.data.content.withSpecialization
import com.pythonlearning.app.domain.model.Specialization
import com.pythonlearning.app.domain.progress.CourseProgression
import com.pythonlearning.app.domain.progress.LessonAvailability
import com.pythonlearning.app.domain.progress.LessonProgressSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpecializationCurriculumTest {
    @Test
    fun everySpecializationHasValidUniqueCourseContent() {
        Specialization.values().forEach { specialization ->
            val course = StarterCourse.course.withSpecialization(specialization)
            val validation = CourseContentValidator.validate(course)
            assertTrue(
                "${specialization.id}: ${validation.errors.joinToString { it.message }}",
                validation.isValid
            )
            assertEquals(3, course.modules.size)
            assertEquals(9, course.modules[1].lessons.size)
            assertEquals(if (specialization == Specialization.GAMES) 6 else 3, course.modules[2].lessons.size)
        }
    }

    @Test
    fun specializationLessonsUnlockInSequenceAfterSharedFoundations() {
        val course = StarterCourse.course.withSpecialization(Specialization.GAMES)
        val starterCompleted = course.modules.first().lessons.associate {
            it.id to LessonProgressSnapshot(completed = true, bestScore = 100)
        }
        val beforeCore = CourseProgression.evaluate(course, starterCompleted)
        val shared = beforeCore.modules[1].lessons
        assertEquals(LessonAvailability.AVAILABLE, shared.first().availability)
        assertEquals(LessonAvailability.LOCKED, shared[1].availability)

        val sharedCompleted = course.modules[1].lessons.associate {
            it.id to LessonProgressSnapshot(completed = true, bestScore = 100)
        }
        val foundationsCompleted = starterCompleted + sharedCompleted
        val first = CourseProgression.evaluate(course, foundationsCompleted)
        val specialized = first.modules[2].lessons
        assertEquals(LessonAvailability.AVAILABLE, specialized[0].availability)
        assertEquals(LessonAvailability.LOCKED, specialized[1].availability)
        assertEquals(LessonAvailability.LOCKED, specialized[2].availability)

        val second = CourseProgression.evaluate(
            course,
            foundationsCompleted + (specialized[0].lessonId to LessonProgressSnapshot(completed = true, bestScore = 90))
        )
        assertEquals(LessonAvailability.COMPLETED, second.modules[2].lessons[0].availability)
        assertEquals(LessonAvailability.AVAILABLE, second.modules[2].lessons[1].availability)
        assertEquals(LessonAvailability.LOCKED, second.modules[2].lessons[2].availability)
    }
}
