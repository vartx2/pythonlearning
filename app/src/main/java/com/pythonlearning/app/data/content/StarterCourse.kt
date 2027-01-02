package com.pythonlearning.app.data.content
import com.pythonlearning.app.domain.model.*

/** Seed data validates the lesson contract; it is not the completed curriculum. */
object StarterCourse {
    val course = Course(
        id = "python-foundations", title = "Python с нуля",
        description = "Первые понятия программирования и основы Python.", specializationId = "core",
        modules = listOf(LearningModule(
            id = "stage-01-first-steps", title = "Первые шаги",
            description = "Пойми, что такое программа, и запусти первую команду.", stage = 1,
            lessons = listOf(
                Lesson(
                    id = "what-is-programming", title = "Что такое программирование",
                    goal = "Понять, что программа — точная последовательность инструкций.", estimatedMinutes = 8,
                    blocks = listOf(
                        LessonBlock.Explanation("Программа — инструкция для компьютера", "Компьютер выполняет команды буквально. Программа — последовательность понятных ему инструкций."),
                        LessonBlock.KeyPoint("Инструкции должны быть точными: компьютер не догадывается о намерении.")
                    ),
                    exercises = listOf(Exercise.SingleChoice(
                        id = "program-definition-01", instruction = "Что лучше всего описывает программу?",
                        options = listOf(AnswerOption("a", "Набор точных инструкций"), AnswerOption("b", "Любая картинка на экране"), AnswerOption("c", "Случайный набор символов")),
                        correctOptionId = "a", explanation = "Программа задаёт компьютеру последовательность инструкций."
                    ))
                ),
                Lesson(
                    id = "first-print", title = "Первая команда print()",
                    goal = "Понять назначение print() и увидеть результат выполнения.", estimatedMinutes = 12,
                    prerequisites = listOf("what-is-programming"),
                    blocks = listOf(
                        LessonBlock.Explanation("Команда print() показывает данные", "Функция print() выводит переданное ей значение. Круглые скобки содержат то, что нужно вывести."),
                        LessonBlock.CodeExample("Выведем текст", "print(\"Привет, Python!\")", "Привет, Python!", "print — имя функции; скобки содержат аргумент; кавычки обозначают текст."),
                        LessonBlock.CommonMistake("print Привет", "print(\"Привет\") — нужны круглые скобки и кавычки вокруг текста.")
                    ),
                    exercises = listOf(
                        Exercise.BuildCode("print-build-01", "Собери команду, которая выведет слово Привет.", listOf("print", "(", "\"Привет\"", ")"), listOf(listOf("print", "(", "\"Привет\"", ")")), "Имя функции пишется перед скобками, текст помещается внутрь кавычек."),
                        Exercise.PredictOutput("print-output-01", "Что появится на экране?", "print(\"Python\")", listOf("Python"), "print() выводит содержимое строки без кавычек.")
                    )
                )
            )
        ))
    )
}
