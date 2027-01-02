package com.pythonlearning.app.domain.assessment

data class PlacementQuestion(
    val id: String,
    val competencyId: String,
    val weight: Int = 1
)

data class PlacementAssessment(
    val id: String,
    val targetModuleId: String,
    val questions: List<PlacementQuestion>,
    val requiredCompetencyIds: Set<String>,
    val passPercent: Int = 80,
    val minimumCompetencyPercent: Int = 60
)

data class PlacementAnswer(val questionId: String, val correct: Boolean)

data class PlacementResult(
    val passed: Boolean,
    val scorePercent: Int,
    val masteredCompetencyIds: Set<String>,
    val missedCompetencyIds: Set<String>
)

object PlacementEvaluator {
    fun evaluate(assessment: PlacementAssessment, answers: List<PlacementAnswer>): PlacementResult {
        require(assessment.questions.isNotEmpty()) { "Placement assessment must contain questions." }
        require(assessment.passPercent in 1..100)
        require(assessment.minimumCompetencyPercent in 1..100)
        require(assessment.questions.map { it.id }.distinct().size == assessment.questions.size) {
            "Question IDs must be unique."
        }
        val questionById = assessment.questions.associateBy { it.id }
        val validAnswers = answers.filter { it.questionId in questionById }.distinctBy { it.questionId }
        val correct = validAnswers.filter { it.correct }
        val totalWeight = assessment.questions.sumOf { it.weight.coerceAtLeast(0) }.coerceAtLeast(1)
        val earnedWeight = correct.sumOf { questionById.getValue(it.questionId).weight.coerceAtLeast(0) }
        val score = (earnedWeight * 100 / totalWeight).coerceIn(0, 100)

        val mastered = assessment.requiredCompetencyIds.filterTo(mutableSetOf()) { competencyId ->
            val competencyQuestions = assessment.questions.filter { it.competencyId == competencyId }
            val competencyCorrectIds = correct.map { it.questionId }.toSet()
            val possible = competencyQuestions.sumOf { it.weight.coerceAtLeast(0) }
            val earned = competencyQuestions.filter { it.id in competencyCorrectIds }.sumOf { it.weight.coerceAtLeast(0) }
            possible > 0 && earned * 100 / possible >= assessment.minimumCompetencyPercent
        }
        val missed = assessment.requiredCompetencyIds - mastered
        return PlacementResult(score >= assessment.passPercent && missed.isEmpty(), score, mastered, missed)
    }
}
