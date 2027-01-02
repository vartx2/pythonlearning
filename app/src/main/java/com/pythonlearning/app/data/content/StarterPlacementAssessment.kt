package com.pythonlearning.app.data.content

import com.pythonlearning.app.domain.assessment.PlacementAssessment
import com.pythonlearning.app.domain.assessment.PlacementQuestion
import com.pythonlearning.app.domain.model.AnswerOption

data class PlacementPrompt(
    val question: PlacementQuestion,
    val instruction: String,
    val options: List<AnswerOption>,
    val correctOptionId: String,
    val targetLessonId: String
)

/** Short diagnostic that maps each checked competency to a lesson that can be skipped. */
object StarterPlacementAssessment {
    val prompts = listOf(
        PlacementPrompt(
            PlacementQuestion("placement-program", "program-basics"),
            "Что точнее всего описывает программу?",
            listOf(AnswerOption("a", "Последовательность точных инструкций"), AnswerOption("b", "Любое изображение"), AnswerOption("c", "Случайные символы")),
            "a", "what-is-programming"
        ),
        PlacementPrompt(
            PlacementQuestion("placement-print", "output"),
            "Что выведет команда print(\"Hi\")?",
            listOf(AnswerOption("a", "print Hi"), AnswerOption("b", "Hi"), AnswerOption("c", "\"Hi\"")),
            "b", "first-print"
        ),
        PlacementPrompt(
            PlacementQuestion("placement-variable", "variables"),
            "Какая строка присваивает значение переменной count?",
            listOf(AnswerOption("a", "count = 3"), AnswerOption("b", "3 = count"), AnswerOption("c", "count == 3")),
            "a", "variables-and-assignment"
        ),
        PlacementPrompt(
            PlacementQuestion("placement-types", "types"),
            "Какое значение имеет тип bool?",
            listOf(AnswerOption("a", "\"False\""), AnswerOption("b", "0"), AnswerOption("c", "False")),
            "c", "basic-data-types"
        ),
        PlacementPrompt(
            PlacementQuestion("placement-operators", "operators"),
            "Чему равно выражение 9 // 2?",
            listOf(AnswerOption("a", "4.5"), AnswerOption("b", "4"), AnswerOption("c", "1")),
            "b", "arithmetic-operators"
        ),
        PlacementPrompt(
            PlacementQuestion("placement-conditions", "conditions"),
            "Как правильно начать условие равенства x и 5?",
            listOf(AnswerOption("a", "if x = 5:"), AnswerOption("b", "if x == 5:"), AnswerOption("c", "if x equals 5")),
            "b", "conditions-if-else"
        )
    )

    val assessment = PlacementAssessment(
        id = "python-foundations-placement",
        targetModuleId = "stage-01-first-steps",
        questions = prompts.map { it.question },
        requiredCompetencyIds = prompts.map { it.question.competencyId }.toSet(),
        passPercent = 80,
        minimumCompetencyPercent = 100
    )
}
