package com.pythonlearning.app.domain.content

import com.pythonlearning.app.data.content.StarterCourse
import com.pythonlearning.app.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class CourseContentValidatorTest {
    @Test fun starterCoursePassesValidation() {
        val result = CourseContentValidator.validate(StarterCourse.course)
        assertTrue(result.errors.joinToString("\n") { "${it.path}: ${it.message}" }, result.isValid)
    }

    @Test fun duplicateLessonAndExerciseIdsAreRejected() {
        val original = StarterCourse.course
        val module = original.modules.first()
        val lesson = module.lessons.first()
        val duplicate = lesson.copy(title = "Duplicate", exercises = lesson.exercises.map { it.copy(instruction = "Another instruction") })
        val result = CourseContentValidator.validate(original.copy(modules = listOf(module.copy(lessons = module.lessons + duplicate))))
        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.message.contains("Duplicate lesson ID") })
        assertTrue(result.errors.any { it.message.contains("Duplicate exercise ID") })
    }

    @Test fun unknownPrerequisitesAreRejected() {
        val original = StarterCourse.course
        val module = original.modules.first()
        val lesson = module.lessons.first().copy(prerequisites = listOf("missing-lesson"))
        val result = CourseContentValidator.validate(original.copy(modules = listOf(module.copy(lessons = listOf(lesson)))))
        assertTrue(result.errors.any { it.message.contains("Unknown prerequisite") })
    }

    @Test fun invalidChoiceAnswerReferenceIsRejected() {
        val exercise = Exercise.SingleChoice("bad-choice", "Choose", listOf(AnswerOption("one", "One")), "missing", "Explanation")
        val module = StarterCourse.course.modules.first()
        val lesson = module.lessons.first().copy(exercises = listOf(exercise))
        val result = CourseContentValidator.validate(StarterCourse.course.copy(modules = listOf(module.copy(lessons = listOf(lesson)))))
        assertTrue(result.errors.any { it.message.contains("Correct option does not exist") })
    }
}
