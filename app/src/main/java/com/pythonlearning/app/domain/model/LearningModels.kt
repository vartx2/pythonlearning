package com.pythonlearning.app.domain.model

enum class Specialization(val id: String, val title: String, val description: String) {
    CORE("core", "Python с нуля", "Полная программа от основ до профессиональной разработки"),
    GAMES("games", "Разработка игр", "Игровая логика, графика, физика и проекты"),
    BACKEND("backend", "Backend и API", "Серверы, HTTP, базы данных и веб-сервисы"),
    DATA("data", "Анализ данных", "Таблицы, визуализация и статистика"),
    AI("ai", "Машинное обучение и AI", "Данные, модели и основы искусственного интеллекта"),
    AUTOMATION("automation", "Автоматизация", "Скрипты, файлы, процессы и интеграции"),
    BOTS("bots", "Боты и интеграции", "Чат-боты и API"),
    DESKTOP("desktop", "Desktop-приложения", "Графические интерфейсы"),
    NETWORKS("networks", "Сетевое программирование", "Сети и протоколы"),
    SECURITY("security", "Кибербезопасность", "Защитное программирование")
}
data class Course(val id: String, val title: String, val description: String, val specializationId: String, val modules: List<LearningModule>)
data class LearningModule(val id: String, val title: String, val description: String, val stage: Int, val lessons: List<Lesson>)
data class Lesson(
    val id: String, val title: String, val goal: String, val estimatedMinutes: Int,
    val prerequisites: List<String> = emptyList(), val blocks: List<LessonBlock>, val exercises: List<Exercise>
)
sealed interface LessonBlock {
    data class Explanation(val heading: String, val body: String) : LessonBlock
    data class CodeExample(val heading: String, val code: String, val expectedOutput: String, val explanation: String) : LessonBlock
    data class KeyPoint(val text: String) : LessonBlock
    data class CommonMistake(val mistake: String, val correction: String) : LessonBlock
}
sealed interface Exercise {
    val id: String
    val instruction: String
    val explanation: String
    data class SingleChoice(override val id: String, override val instruction: String, val options: List<AnswerOption>, val correctOptionId: String, override val explanation: String) : Exercise
    data class MultipleChoice(override val id: String, override val instruction: String, val options: List<AnswerOption>, val correctOptionIds: Set<String>, override val explanation: String) : Exercise
    data class BuildCode(override val id: String, override val instruction: String, val tokens: List<String>, val acceptedSolutions: List<List<String>>, override val explanation: String) : Exercise
    data class FillBlanks(override val id: String, override val instruction: String, val codeBefore: String, val codeAfter: String, val acceptedAnswers: List<String>, override val explanation: String) : Exercise
    data class PredictOutput(override val id: String, override val instruction: String, val code: String, val acceptedOutputs: List<String>, override val explanation: String) : Exercise
    data class OrderSteps(override val id: String, override val instruction: String, val shuffledSteps: List<String>, val correctOrder: List<String>, override val explanation: String) : Exercise
    data class FindError(override val id: String, override val instruction: String, val code: String, val acceptedFixes: List<String>, override val explanation: String) : Exercise
    data class FreeCode(override val id: String, override val instruction: String, val starterCode: String = "", val sampleSolution: String, override val explanation: String) : Exercise
}
data class AnswerOption(val id: String, val text: String)
data class ExerciseResult(val exerciseId: String, val isCorrect: Boolean, val normalizedAnswer: String, val feedback: String)
