package com.pythonlearning.app.data.content

import com.pythonlearning.app.domain.model.*

/**
 * Shared Python foundations taught before any specialization-specific curriculum.
 * Lesson IDs are stable because learner progress is persisted by ID.
 */
object SharedPythonCurriculum {
    val module = LearningModule(
        id = "stage-02-python-foundations",
        title = "Основы языка Python",
        description = "Циклы, коллекции, функции и надёжная обработка ошибок — общая база для любого направления.",
        stage = 2,
        lessons = listOf(
            lesson(
                id = "core-loops",
                title = "Циклы for и while",
                goal = "Научиться повторять действия и понимать, когда нужен каждый вид цикла.",
                explanation = "Цикл for перебирает элементы последовательности. while повторяет блок, пока условие истинно. Следи за условием остановки while: если оно никогда не станет ложным, получится бесконечный цикл.",
                code = "for number in range(3):\n    print(number)\n\ncount = 0\nwhile count < 2:\n    count += 1",
                output = "0\n1\n2",
                codeExplanation = "range(3) создаёт последовательность 0, 1, 2. Цикл while отдельно увеличивает count до двух и завершается.",
                question = "Какой цикл удобнее использовать, когда нужно перебрать все элементы списка?",
                options = listOf(AnswerOption("a", "for"), AnswerOption("b", "while без условия"), AnswerOption("c", "if")),
                correct = "a",
                answerExplanation = "for последовательно получает элементы и подходит для обхода коллекций."
            ),
            lesson(
                id = "core-lists",
                title = "Списки и индексы",
                goal = "Хранить несколько значений в одном списке и получать элементы по индексу.",
                explanation = "Список list хранит упорядоченную последовательность значений. Индексация начинается с нуля: items[0] — первый элемент. append добавляет элемент в конец. Обращение к несуществующему индексу вызывает IndexError.",
                code = "fruits = ['яблоко', 'груша']\nfruits.append('слива')\nprint(fruits[0])\nprint(len(fruits))",
                output = "яблоко\n3",
                codeExplanation = "append добавляет третий элемент. Индекс 0 указывает на первый элемент, а len возвращает количество элементов.",
                question = "Как получить первый элемент списка items?",
                options = listOf(AnswerOption("a", "items[0]"), AnswerOption("b", "items[1]"), AnswerOption("c", "items.first")),
                correct = "a",
                answerExplanation = "Индексы Python начинаются с нуля, поэтому первый элемент находится по индексу 0."
            ),
            lesson(
                id = "core-dictionaries",
                title = "Словари и множества",
                goal = "Хранить данные по ключам и работать с уникальными значениями.",
                explanation = "Словарь dict связывает ключи со значениями: user['name']. Метод get позволяет получить значение без KeyError, если ключ отсутствует. Множество set хранит только уникальные элементы и удобно для проверки принадлежности.",
                code = "user = {'name': 'Ada', 'age': 20}\nprint(user.get('name'))\nunique = {1, 1, 2}\nprint(len(unique))",
                output = "Ada\n2",
                codeExplanation = "get возвращает значение по ключу name. Повторяющаяся единица в множестве хранится только один раз.",
                question = "Какая структура данных хранит пары ключ — значение?",
                options = listOf(AnswerOption("a", "dict"), AnswerOption("b", "list"), AnswerOption("c", "str")),
                correct = "a",
                answerExplanation = "dict — словарь, в котором ключ используется для получения связанного с ним значения."
            ),
            lesson(
                id = "core-functions-foundation",
                title = "Функции, параметры и return",
                goal = "Создавать повторно используемые блоки кода и возвращать результаты.",
                explanation = "def объявляет функцию. Параметры получают данные при вызове. return возвращает результат вызывающему коду; print лишь показывает информацию на экране и не заменяет return.",
                code = "def calculate_total(price, count):\n    return price * count\n\nresult = calculate_total(5, 3)\nprint(result)",
                output = "15",
                codeExplanation = "В функцию передаются 5 и 3. Умножение вычисляет 15, а return передаёт это значение в переменную result.",
                question = "Что делает return внутри функции?",
                options = listOf(AnswerOption("a", "Возвращает значение из функции"), AnswerOption("b", "Всегда печатает текст"), AnswerOption("c", "Создаёт цикл")),
                correct = "a",
                answerExplanation = "return завершает выполнение функции и возвращает значение вызывающему коду."
            ),
            lesson(
                id = "core-exceptions",
                title = "Исключения и обработка ошибок",
                goal = "Обрабатывать ожидаемые ошибки, не скрывая проблемы программы.",
                explanation = "Исключение сообщает об ошибке во время выполнения. В блоке try размещают операцию, которая может завершиться ошибкой, а except обрабатывает конкретный тип исключения. Не используй пустой except: он скрывает неожиданные проблемы.",
                code = "text = '42'\ntry:\n    value = int(text)\nexcept ValueError:\n    print('Некорректное число')\nelse:\n    print(value + 1)",
                output = "43",
                codeExplanation = "Строка преобразуется в число. Если преобразование успешно, выполняется else и выводится 43. При неподходящем формате возникнет ValueError.",
                question = "Какое исключение возникает при попытке выполнить int('hello')?",
                options = listOf(AnswerOption("a", "ValueError"), AnswerOption("b", "KeyError"), AnswerOption("c", "IndexError")),
                correct = "a",
                answerExplanation = "ValueError возникает, когда тип объекта подходит для операции, но само значение имеет неподходящий формат."
            )
        ).let { lessons ->
            lessons.mapIndexed { index, item ->
                item.copy(prerequisites = listOf(if (index == 0) "conditions-if-else" else lessons[index - 1].id))
            }
        }
    )

    private fun lesson(
        id: String,
        title: String,
        goal: String,
        explanation: String,
        code: String,
        output: String,
        codeExplanation: String,
        question: String,
        options: List<AnswerOption>,
        correct: String,
        answerExplanation: String
    ) = Lesson(
        id = id,
        title = title,
        goal = goal,
        estimatedMinutes = 15,
        prerequisites = emptyList(),
        blocks = listOf(
            LessonBlock.Explanation("Разберём тему", explanation),
            LessonBlock.CodeExample("Пример на Python", code, output, codeExplanation),
            LessonBlock.CommonMistake(
                "Запомнить пример, но не понимать, почему он работает.",
                "Измени входные значения, предскажи результат до запуска и проверь граничные случаи."
            ),
            LessonBlock.KeyPoint("Сначала объясни своими словами, что делает каждая строка, затем переходи к следующей теме.")
        ),
        exercises = listOf(
            Exercise.SingleChoice(
                id = "$id-choice",
                instruction = question,
                options = options,
                correctOptionId = correct,
                explanation = answerExplanation
            ),
            Exercise.PredictOutput(
                id = "$id-output",
                instruction = "Предскажи вывод примера, не запуская код.",
                code = code,
                acceptedOutputs = listOf(output),
                explanation = codeExplanation
            )
        )
    )
}
