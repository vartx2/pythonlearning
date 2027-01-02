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
                id = "core-strings",
                title = "Строки и форматирование текста",
                goal = "Соединять текст, обращаться к символам и подставлять значения в строки.",
                explanation = "str хранит текст. Строки можно объединять оператором +, получать отдельные символы по индексу и формировать через f-строки. Метод strip удаляет пробелы по краям, lower приводит текст к нижнему регистру. Строки неизменяемы: методы создают новую строку.",
                code = "name = 'Ada'\nscore = 95\nmessage = f'{name}: {score} баллов'\nprint(message)\nprint(name.lower())",
                output = "Ada: 95 баллов\nada",
                codeExplanation = "f-строка подставляет значения выражений в фигурных скобках. lower возвращает новую строку в нижнем регистре.",
                question = "Как вставить значение переменной в f-строку?",
                options = listOf(AnswerOption("a", "{variable}"), AnswerOption("b", "[variable]"), AnswerOption("c", "(variable)")),
                correct = "a",
                answerExplanation = "В f-строке выражения помещаются в фигурные скобки."
            ),
            lesson(
                id = "core-input-output",
                title = "Ввод и вывод данных",
                goal = "Понимать, как программа получает данные пользователя и показывает результат.",
                explanation = "print() выводит информацию. input() ждёт ввод пользователя и возвращает введённый текст типа str. Если нужно число, строку преобразуют через int() или float(). Некорректное преобразование может вызвать ValueError.",
                code = "raw_age = '20'\nage = int(raw_age)\nprint(f'Через год: {age + 1}')",
                output = "Через год: 21",
                codeExplanation = "input() возвращает строку. В примере заранее задана строка '20', затем int преобразует её в число.",
                question = "Какой тип возвращает input()?",
                options = listOf(AnswerOption("a", "str"), AnswerOption("b", "int всегда"), AnswerOption("c", "bool")),
                correct = "a",
                answerExplanation = "input() возвращает строку даже тогда, когда пользователь вводит цифры."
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
                id = "core-modules",
                title = "Модули и импорт",
                goal = "Повторно использовать готовые инструменты стандартной библиотеки Python.",
                explanation = "Модуль содержит готовый код. import подключает модуль, после чего его функции доступны через точку. Можно импортировать отдельное имя через from ... import .... Не используй import * без необходимости: так сложнее понимать, откуда пришло имя.",
                code = "import math\nfrom statistics import mean\nprint(math.sqrt(81))\nprint(mean([2, 4, 6]))",
                output = "9.0\n4",
                codeExplanation = "math.sqrt вычисляет квадратный корень. mean из statistics возвращает среднее арифметическое.",
                question = "Как вызвать функцию sqrt после import math?",
                options = listOf(AnswerOption("a", "math.sqrt(число)"), AnswerOption("b", "sqrt.math(число)"), AnswerOption("c", "math->sqrt(число)")),
                correct = "a",
                answerExplanation = "После import math обращаются к функции через имя модуля и точку."
            ),
            lesson(
                id = "core-comprehensions",
                title = "Генераторы списков",
                goal = "Создавать новые списки на основе последовательностей компактным и понятным способом.",
                explanation = "Генератор списка записывается в квадратных скобках: выражение, затем for и при необходимости if. Он создаёт новый список. Для сложной логики лучше использовать обычный цикл, чтобы код оставался читаемым.",
                code = "numbers = [1, 2, 3, 4, 5]\nsquares = [number ** 2 for number in numbers if number % 2 == 0]\nprint(squares)",
                output = "[4, 16]",
                codeExplanation = "Цикл перебирает числа, условие оставляет только чётные, а выражение вычисляет квадрат каждого оставшегося числа.",
                question = "Что делает if внутри генератора списка?",
                options = listOf(AnswerOption("a", "Оставляет элементы, для которых условие истинно"), AnswerOption("b", "Останавливает Python"), AnswerOption("c", "Сортирует список автоматически")),
                correct = "a",
                answerExplanation = "Фильтр if включает в новый список только элементы, прошедшие условие."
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
                val example = item.blocks.filterIsInstance<LessonBlock.CodeExample>().first()
                val applied = buildAppliedExercise(item.id, example.code, example.expectedOutput, example.explanation, index % 3)
                item.copy(
                    prerequisites = listOf(if (index == 0) "conditions-if-else" else lessons[index - 1].id),
                    exercises = item.exercises.dropLast(1) + applied
                )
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
            LessonBlock.Explanation(title, explanation),
            LessonBlock.CodeExample("Разбор на данных", code, output, codeExplanation),
            LessonBlock.KeyPoint("Проверь понимание: измени входные данные и заранее предскажи новый результат.")
        ),
        exercises = listOf(
            Exercise.SingleChoice(
                id = "$id-choice",
                instruction = question,
                options = options,
                correctOptionId = correct,
                explanation = answerExplanation
            ),
            buildAppliedExercise(id, code, output, codeExplanation)
        )
    )

private fun buildAppliedExercise(id: String, code: String, output: String, explanation: String, variant: Int = Math.floorMod(id.hashCode(), 3)): Exercise {
    val firstLine = code.lineSequence().firstOrNull { it.isNotBlank() }?.trim().orEmpty()
    val parts = firstLine.split(Regex("\\s+")).filter { it.isNotBlank() }
    val distractors = listOf("==", ":", "[", "]", "None", "return", "while", ";", "lambda", "break")
    val tokens = (parts + distractors).distinct().take(8)
    val brokenLine = when {
        firstLine.contains("=") -> firstLine.replaceFirst("=", "==")
        firstLine.contains("(") -> firstLine.replaceFirst("(", "[")
        firstLine.contains(":") -> firstLine.replaceFirst(":", "")
        firstLine.startsWith("import ") -> firstLine.replaceFirst("import", "improt")
        else -> "$firstLine #"
    }
    return when (variant) {
        0 -> Exercise.BuildCode(
            id = "$id-build",
            instruction = "Собери первую строку кода для этой задачи. Лишние блоки не подходят.",
            tokens = tokens,
            acceptedSolutions = listOf(parts),
            explanation = "Правильная строка: $firstLine"
        )
        1 -> Exercise.FindError(
            id = "$id-fix",
            instruction = "Исправь ошибку и введи правильную строку целиком.",
            code = brokenLine,
            acceptedFixes = listOf(firstLine),
            explanation = "Исправленная строка: $firstLine. $explanation"
        )
        else -> Exercise.PredictOutput(
            id = "$id-output",
            instruction = "Проследи выполнение программы и укажи точный вывод.",
            code = code,
            acceptedOutputs = listOf(output),
            explanation = explanation
        )
    }
}
}
