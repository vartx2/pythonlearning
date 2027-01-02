package com.pythonlearning.app.domain.answer
import com.pythonlearning.app.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class AnswerCheckerTest {
    @Test fun singleChoiceChecksOptionId() {
        val q = Exercise.SingleChoice("q1", "Choose", listOf(AnswerOption("yes", "Yes"), AnswerOption("no", "No")), "yes", "")
        assertTrue(AnswerChecker.check(q, "yes"))
        assertFalse(AnswerChecker.check(q, "no"))
    }
    @Test fun outputPredictionIgnoresTrailingWhitespace() {
        val q = Exercise.PredictOutput("q2", "Predict", "print(1)", listOf("1\n"), "")
        assertTrue(AnswerChecker.check(q, "1"))
    }
    @Test fun freeCodeIsNotGradedByTextSimilarity() {
        val q = Exercise.FreeCode("q3", "Write code", sampleSolution = "print(1)", explanation = "")
        assertFalse(AnswerChecker.check(q, "print(1)"))
    }
}
