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
            assertEquals(2, course.modules.size)
            assertEquals(3, course.modules.last().lessons.size)
        }
    }

    @Test
    fun specializationLessonsUnlockInSequenceAfterSharedFoundations() {
        val course = StarterCourse.course.withSpecialization(Specialization.GAMES)
        val foundationsCompleted = course.modules.first().lessons.associate {
            it.id to LessonProgressSnapshot(completed = true, bestScore = 100)
        }
        val first = CourseProgression.evaluate(course, foundationsCompleted)
        val specialized = first.modules.last().lessons
        assertEquals(LessonAvailability.AVAILABLE, specialized[0].availability)
        assertEquals(LessonAvailability.LOCKED, specialized[1].availability)
        assertEquals(LessonAvailability.LOCKED, specialized[2].availability)

        val second = CourseProgression.evaluate(
            course,
            foundationsCompleted + (specialized[0].lessonId to LessonProgressSnapshot(completed = true, bestScore = 90))
        )
        assertEquals(LessonAvailability.COMPLETED, second.modules.last().lessons[0].availability)
        assertEquals(LessonAvailability.AVAILABLE, second.modules.last().lessons[1].availability)
        assertEquals(LessonAvailability.LOCKED, second.modules.last().lessons[2].availability)
    }
}
