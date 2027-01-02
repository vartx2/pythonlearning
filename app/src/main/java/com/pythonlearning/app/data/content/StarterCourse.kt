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

            ),
            Lesson(
                id = "variables-and-assignment", title = "Переменные и присваивание",
                goal = "Научиться сохранять значения в переменных и понимать знак =.",
                estimatedMinutes = 15, prerequisites = listOf("first-print"),
                blocks = listOf(
                    LessonBlock.Explanation(
                        "Переменная хранит значение",
                        "Переменная — это имя, по которому программа может обратиться к значению. Строка name = \"Ada\" связывает имя name со строкой \"Ada\". Это не коробка с буквами, а понятная метка для объекта в памяти."
                    ),
                    LessonBlock.CodeExample(
                        "Создадим и используем переменную",
                        "name = \"Ada\"\nprint(name)",
                        "Ada",
                        "Сначала Python выполняет присваивание. Затем print(name) получает значение, связанное с именем name. Кавычки нужны при создании строки, но не при обращении к переменной."
                    ),
                    LessonBlock.KeyPoint("Знак = в Python означает присваивание: вычислить правую часть и связать результат с именем слева."),
                    LessonBlock.CommonMistake("print(\"name\")", "Это выведет само слово name. Чтобы вывести значение переменной, напиши print(name) без кавычек.")
                ),
                exercises = listOf(
                    Exercise.SingleChoice(
                        id = "variable-assignment-choice", instruction = "Какая строка сохраняет текст Ada в переменной name?",
                        options = listOf(AnswerOption("a", "name = \"Ada\""), AnswerOption("b", "\"Ada\" = name"), AnswerOption("c", "name == \"Ada\"")),
                        correctOptionId = "a", explanation = "Оператор = связывает имя слева со значением справа."
                    ),
                    Exercise.BuildCode(
                        id = "variable-build", instruction = "Собери присваивание строки переменной city.",
                        tokens = listOf("city", "=", "\"Tokyo\""),
                        acceptedSolutions = listOf(listOf("city", "=", "\"Tokyo\"")),
                        explanation = "Имя переменной находится слева от =, значение — справа."
                    )
                )
            ),
            Lesson(
                id = "basic-data-types", title = "Числа, строки и логические значения",
                goal = "Различать основные типы данных и понимать, почему тип имеет значение.",
                estimatedMinutes = 18, prerequisites = listOf("variables-and-assignment"),
                blocks = listOf(
                    LessonBlock.Explanation(
                        "Тип описывает значение",
                        "Тип данных определяет, что представляет значение и какие операции с ним осмысленны. int хранит целые числа, float — числа с дробной частью, str — текст, bool — логическое значение True или False."
                    ),
                    LessonBlock.CodeExample(
                        "Разные значения — разные типы",
                        "age = 14\nprice = 2.5\nname = \"Mira\"\nis_ready = True",
                        "Четыре переменные с разными типами",
                        "14 — int, 2.5 — float, текст в кавычках — str, True — bool. Регистр важен: Python использует True и False с заглавной буквы."
                    ),
                    LessonBlock.KeyPoint("Число 5 и строка \"5\" — разные значения. Первое можно складывать как число, второе является текстом.")
                ),
                exercises = listOf(
                    Exercise.MultipleChoice(
                        id = "types-select", instruction = "Выбери типы, которые подходят для целого числа и текста.",
                        options = listOf(AnswerOption("int", "int — целое число"), AnswerOption("str", "str — строка"), AnswerOption("bool", "bool — логическое значение")),
                        correctOptionIds = setOf("int", "str"),
                        explanation = "int описывает целые числа, а str — текстовые строки."
                    ),
                    Exercise.PredictOutput(
                        id = "types-output", instruction = "Что выведет эта программа?",
                        code = "value = \"5\"\nprint(value)",
                        acceptedOutputs = listOf("5"),
                        explanation = "print выводит содержимое строки. Кавычки в вывод не попадают."
                    )
                )
            ),
            Lesson(
                id = "arithmetic-operators", title = "Арифметика и операторы",
                goal = "Использовать основные арифметические операторы и различать деление.",
                estimatedMinutes = 18, prerequisites = listOf("basic-data-types"),
                blocks = listOf(
                    LessonBlock.Explanation(
                        "Операторы выполняют действия",
                        "Для сложения используется +, вычитания -, умножения *, обычного деления /, целочисленного деления //, остатка от деления % и возведения в степень **. В выражении Python сначала учитывает приоритет операций, а скобки позволяют явно задать порядок."
                    ),
                    LessonBlock.CodeExample(
                        "Обычное и целочисленное деление",
                        "print(7 / 2)\nprint(7 // 2)\nprint(7 % 2)",
                        "3.5\n3\n1",
                        "/ возвращает результат деления, // — целую часть частного для положительных чисел, % — остаток."
                    ),
                    LessonBlock.KeyPoint("Не путай = (присваивание) и == (сравнение). Это разные операторы.")
                ),
                exercises = listOf(
                    Exercise.SingleChoice(
                        id = "operator-power", instruction = "Какой оператор возводит число в степень?",
                        options = listOf(AnswerOption("a", "**"), AnswerOption("b", "^"), AnswerOption("c", "//")),
                        correctOptionId = "a", explanation = "В Python 2 ** 3 означает 2 в третьей степени. Символ ^ выполняет побитовое XOR."
                    ),
                    Exercise.PredictOutput(
                        id = "operator-floor-output", instruction = "Какой результат появится после выполнения?",
                        code = "print(7 // 2)",
                        acceptedOutputs = listOf("3"),
                        explanation = "Оператор // выполняет целочисленное деление."
                    )
                )
            ),
            Lesson(
                id = "conditions-if-else", title = "Условия if и else",
                goal = "Научиться выполнять разные команды в зависимости от условия.",
                estimatedMinutes = 20, prerequisites = listOf("arithmetic-operators"),
                blocks = listOf(
                    LessonBlock.Explanation(
                        "Условие выбирает путь выполнения",
                        "Конструкция if проверяет логическое выражение. Если результат True, выполняется блок с отступом. Иначе можно выполнить блок else. Двоеточие после условия открывает блок, а отступ показывает, какие строки в него входят."
                    ),
                    LessonBlock.CodeExample(
                        "Проверим возраст",
                        "age = 18\nif age >= 18:\n    print(\"Доступ разрешён\")\nelse:\n    print(\"Доступ запрещён\")",
                        "Доступ разрешён",
                        "Оператор >= означает «больше или равно». Условие истинно, поэтому выполняется первая ветка. Четыре пробела — обычный рекомендуемый отступ."
                    ),
                    LessonBlock.CommonMistake("if age >= 18 print(\"OK\")", "После условия требуется двоеточие, а тело if должно находиться на следующей строке с отступом.")
                ),
                exercises = listOf(
                    Exercise.BuildCode(
                        id = "if-build", instruction = "Собери начало условия, проверяющего равенство x и 10.",
                        tokens = listOf("if", "x", "==", "10", ":"),
                        acceptedSolutions = listOf(listOf("if", "x", "==", "10", ":")),
                        explanation = "Сравнение выполняется через ==, а двоеточие завершает заголовок if."
                    ),
                    Exercise.PredictOutput(
                        id = "if-output", instruction = "Что будет выведено?",
                        code = "score = 75\nif score >= 50:\n    print(\"pass\")\nelse:\n    print(\"retry\")",
                        acceptedOutputs = listOf("pass"),
                        explanation = "75 больше или равно 50, поэтому выполняется ветка if."
                    )
                )
            )
        ))
    )
}
