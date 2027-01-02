package com.pythonlearning.app.domain.assessment

import org.junit.Assert.*
import org.junit.Test

class PlacementEvaluatorTest {
    private val assessment = PlacementAssessment(
        id = "stage-1-check",
        targetModuleId = "stage-2",
        questions = listOf(
            PlacementQuestion("q1", "variables"),
            PlacementQuestion("q2", "variables"),
            PlacementQuestion("q3", "types"),
            PlacementQuestion("q4", "types")
        ),
        requiredCompetencyIds = setOf("variables", "types")
    )

    @Test fun passingRequiresOverallScoreAndRequiredCompetencies() {
        val answers = listOf(
            PlacementAnswer("q1", true), PlacementAnswer("q2", true),
            PlacementAnswer("q3", true), PlacementAnswer("q4", true)
        )
        assertTrue(PlacementEvaluator.evaluate(assessment, answers).passed)
    }

    @Test fun highOverallScoreDoesNotHideMissingCompetency() {
        val answers = listOf(
            PlacementAnswer("q1", true), PlacementAnswer("q2", true),
            PlacementAnswer("q3", false), PlacementAnswer("q4", false)
        )
        val result = PlacementEvaluator.evaluate(assessment, answers)
        assertFalse(result.passed)
        assertEquals(setOf("types"), result.missedCompetencyIds)
    }
}
