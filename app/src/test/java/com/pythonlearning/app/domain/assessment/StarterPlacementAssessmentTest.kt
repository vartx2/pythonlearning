package com.pythonlearning.app.domain.assessment

import com.pythonlearning.app.data.content.StarterPlacementAssessment
import org.junit.Assert.*
import org.junit.Test

class StarterPlacementAssessmentTest {
    @Test fun everyCorrectAnswerConfirmsAllStarterCompetencies() {
        val result = PlacementEvaluator.evaluate(
            StarterPlacementAssessment.assessment,
            StarterPlacementAssessment.prompts.map { PlacementAnswer(it.question.id, true) }
        )
        assertTrue(result.passed)
        assertEquals(100, result.scorePercent)
        assertEquals(6, result.masteredCompetencyIds.size)
        assertTrue(result.missedCompetencyIds.isEmpty())
    }

    @Test fun missedTopicIsNotMarkedAsMasteredEvenWhenOverallScoreIsHigh() {
        val missedId = StarterPlacementAssessment.prompts.last().question.id
        val result = PlacementEvaluator.evaluate(
            StarterPlacementAssessment.assessment,
            StarterPlacementAssessment.prompts.map { PlacementAnswer(it.question.id, it.question.id != missedId) }
        )
        assertEquals(83, result.scorePercent)
        assertFalse(result.passed)
        assertFalse("conditions" in result.masteredCompetencyIds)
        assertTrue("conditions" in result.missedCompetencyIds)
        assertEquals(5, result.masteredCompetencyIds.size)
    }
}
