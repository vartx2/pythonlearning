package com.pythonlearning.app.domain.content

import com.pythonlearning.app.domain.model.*

enum class ContentIssueSeverity { ERROR, WARNING }
data class ContentIssue(val severity: ContentIssueSeverity, val path: String, val message: String)
data class ContentValidationResult(val issues: List<ContentIssue>) {
    val isValid: Boolean get() = issues.none { it.severity == ContentIssueSeverity.ERROR }
    val errors: List<ContentIssue> get() = issues.filter { it.severity == ContentIssueSeverity.ERROR }
}

/** Validates author-created course data before it is shipped to learners. */
object CourseContentValidator {
    fun validate(course: Course): ContentValidationResult {
        val issues = mutableListOf<ContentIssue>()
        fun error(path: String, message: String) { issues += ContentIssue(ContentIssueSeverity.ERROR, path, message) }
        fun warning(path: String, message: String) { issues += ContentIssue(ContentIssueSeverity.WARNING, path, message) }

        if (course.id.isBlank()) error("course.id", "Course ID must not be blank.")
        if (course.title.isBlank()) error("course.title", "Course title must not be blank.")
        if (course.modules.isEmpty()) error("course.modules", "Course must contain at least one module.")

        val moduleIds = course.modules.map { it.id }
        moduleIds.filter { it.isBlank() }.forEach { error("course.modules", "Module ID must not be blank.") }
        moduleIds.groupingBy { it }.eachCount().filterValues { it > 1 }.keys.forEach {
            error("course.modules", "Duplicate module ID: $it.")
        }

        val lessons = course.modules.flatMap { it.lessons }
        val lessonIds = lessons.map { it.id }.toSet()
        lessons.groupingBy { it.id }.eachCount().filterValues { it > 1 }.keys.forEach {
            error("course.lessons", "Duplicate lesson ID: $it.")
        }

        course.modules.forEachIndexed { moduleIndex, module ->
            val modulePath = "modules[${moduleIndex}:${module.id}]"
            if (module.stage < 1) error(modulePath, "Module stage must be at least 1.")
            if (module.title.isBlank()) error(modulePath, "Module title must not be blank.")
            if (module.lessons.isEmpty()) warning(modulePath, "Module contains no lessons.")

            module.lessons.forEachIndexed { lessonIndex, lesson ->
                val path = "$modulePath.lessons[${lessonIndex}:${lesson.id}]"
                if (lesson.id.isBlank()) error(path, "Lesson ID must not be blank.")
                if (lesson.title.isBlank()) error(path, "Lesson title must not be blank.")
                if (lesson.goal.isBlank()) error(path, "Lesson goal must not be blank.")
                if (lesson.estimatedMinutes <= 0) error(path, "Estimated minutes must be positive.")
                if (lesson.blocks.isEmpty()) warning(path, "Lesson has no explanation blocks.")
                if (lesson.exercises.isEmpty()) warning(path, "Lesson has no exercises.")

                lesson.prerequisites.forEach { prerequisite ->
                    if (prerequisite == lesson.id) error(path, "Lesson cannot depend on itself.")
                    else if (prerequisite !in lessonIds) error(path, "Unknown prerequisite: $prerequisite.")
                }
                if (lesson.prerequisites.distinct().size != lesson.prerequisites.size) {
                    error(path, "Prerequisite IDs must be unique.")
                }

                lesson.exercises.forEachIndexed { exerciseIndex, exercise ->
                    val exercisePath = "$path.exercises[${exerciseIndex}:${exercise.id}]"
                    if (exercise.id.isBlank()) error(exercisePath, "Exercise ID must not be blank.")
                    if (exercise.instruction.isBlank()) error(exercisePath, "Exercise instruction must not be blank.")
                    if (exercise.explanation.isBlank()) warning(exercisePath, "Exercise has no explanation.")
                    when (exercise) {
                        is Exercise.SingleChoice -> {
                            validateOptions(exercise.options, exercisePath, ::error)
                            if (exercise.correctOptionId !in exercise.options.map { it.id }) error(exercisePath, "Correct option does not exist.")
                        }
                        is Exercise.MultipleChoice -> {
                            validateOptions(exercise.options, exercisePath, ::error)
                            val optionIds = exercise.options.map { it.id }.toSet()
                            if (exercise.correctOptionIds.isEmpty() || !optionIds.containsAll(exercise.correctOptionIds)) {
                                error(exercisePath, "Correct options must be non-empty and exist in the option list.")
                            }
                        }
                        is Exercise.BuildCode -> {
                            if (exercise.tokens.isEmpty() || exercise.acceptedSolutions.isEmpty()) error(exercisePath, "Build-code exercise needs tokens and at least one solution.")
                            if (exercise.acceptedSolutions.any { it.isEmpty() || it.any { token -> token !in exercise.tokens } }) {
                                error(exercisePath, "Every accepted solution must use available tokens.")
                            }
                        }
                        is Exercise.FillBlanks -> if (exercise.acceptedAnswers.isEmpty()) error(exercisePath, "Fill-blank exercise needs at least one accepted answer.")
                        is Exercise.PredictOutput -> if (exercise.acceptedOutputs.isEmpty()) error(exercisePath, "Output prediction needs at least one accepted output.")
                        is Exercise.OrderSteps -> if (exercise.shuffledSteps.isEmpty() || exercise.shuffledSteps.toSet() != exercise.correctOrder.toSet() || exercise.shuffledSteps.size != exercise.correctOrder.size) {
                            error(exercisePath, "Correct order must contain each displayed step exactly once.")
                        }
                        is Exercise.FindError -> if (exercise.acceptedFixes.isEmpty()) error(exercisePath, "Find-error exercise needs at least one accepted fix.")
                        is Exercise.FreeCode -> if (exercise.sampleSolution.isBlank()) error(exercisePath, "Free-code exercise needs a sample solution.")
                    }
                }
            }
        }

        val exerciseIds = lessons.flatMap { it.exercises }.map { it.id }
        exerciseIds.groupingBy { it }.eachCount().filterValues { it > 1 }.keys.forEach {
            error("course.exercises", "Duplicate exercise ID: $it.")
        }
        return ContentValidationResult(issues)
    }

    private fun validateOptions(options: List<AnswerOption>, path: String, error: (String, String) -> Unit) {
        if (options.isEmpty()) error(path, "Choice exercise must contain options.")
        options.groupingBy { it.id }.eachCount().filterValues { it > 1 }.keys.forEach {
            error(path, "Duplicate option ID: $it.")
        }
        options.forEach { if (it.id.isBlank() || it.text.isBlank()) error(path, "Option IDs and labels must not be blank.") }
    }
}
