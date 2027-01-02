package com.pythonlearning.app.domain.answer
import com.pythonlearning.app.domain.model.Exercise

/** Pure Kotlin grading rules. Free-code tasks require a real execution/test runtime. */
object AnswerChecker {
    fun check(exercise: Exercise, answer: String): Boolean = when (exercise) {
        is Exercise.SingleChoice -> answer.trim() == exercise.correctOptionId
        is Exercise.MultipleChoice -> answer.toIdSet() == exercise.correctOptionIds
        is Exercise.BuildCode -> exercise.acceptedSolutions.any { answer.toTokens() == it.map(String::normalizeToken) }
        is Exercise.FillBlanks -> exercise.acceptedAnswers.any { answer.normalizeSpace() == it.normalizeSpace() }
        is Exercise.PredictOutput -> exercise.acceptedOutputs.any { answer.normalizeOutput() == it.normalizeOutput() }
        is Exercise.OrderSteps -> answer.toTokens() == exercise.correctOrder
        is Exercise.FindError -> exercise.acceptedFixes.any { answer.normalizeSpace() == it.normalizeSpace() }
        is Exercise.FreeCode -> false
    }
    private fun String.toIdSet(): Set<String> = split('|', ',', ' ', '\n').filter(String::isNotBlank).toSet()
    private fun String.toTokens(): List<String> = split('|').map(String::normalizeToken).filter(String::isNotEmpty)
    private fun String.normalizeSpace(): String = trim().replace("\r\n", "\n").replace(Regex("\\s+"), " ")
    private fun String.normalizeOutput(): String = lineSequence().map(String::trimEnd).joinToString("\n").trim()
    private fun String.normalizeToken(): String = trim()
}
