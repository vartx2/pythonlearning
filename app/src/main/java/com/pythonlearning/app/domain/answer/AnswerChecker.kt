package com.pythonlearning.app.domain.answer

import com.pythonlearning.app.domain.model.Exercise

/** Deterministic grading only. Free-code tasks must be evaluated by executable tests. */
object AnswerChecker {
    fun check(exercise: Exercise, answer: String): Boolean = when (exercise) {
        is Exercise.SingleChoice -> answer.trim() == exercise.correctOptionId
        is Exercise.MultipleChoice -> answer.toIdSet() == exercise.correctOptionIds
        is Exercise.BuildCode -> exercise.acceptedSolutions.any { solution -> answer.toTokens() == solution.map { it.trim() } }
        is Exercise.FillBlanks -> exercise.acceptedAnswers.any { answer.normalizeSpace() == it.normalizeSpace() }
        is Exercise.PredictOutput -> exercise.acceptedOutputs.any { answer.normalizeOutput() == it.normalizeOutput() }
        is Exercise.OrderSteps -> answer.toTokens() == exercise.correctOrder
        is Exercise.FindError -> exercise.acceptedFixes.any { answer.normalizeSpace() == it.normalizeSpace() }
        is Exercise.FreeCode -> false
    }
    private fun String.toIdSet(): Set<String> = split('|', ',', ' ', '\n', '\t').filter(String::isNotBlank).toSet()
    private fun String.toTokens(): List<String> = split('|').map { it.trim() }.filter(String::isNotEmpty)
    private fun String.normalizeSpace(): String = trim().replace("\r\n", "\n").replace(Regex("\\s+"), " ")
    private fun String.normalizeOutput(): String = lineSequence().map { it.trimEnd() }.joinToString("\n").trim()
}
