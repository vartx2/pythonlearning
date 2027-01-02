package com.pythonlearning.app.data.content

import com.pythonlearning.app.domain.model.*

/**
 * Adds a real, specialization-specific learning module after the shared Python foundations.
 * Every track has its own examples and exercises; progress remains stored by stable lesson IDs.
 */
fun Course.withSpecialization(specialization: Specialization): Course {
    val lessons = when (specialization) {
        Specialization.CORE -> coreLessons()
        Specialization.GAMES -> gameLessons()
        Specialization.BACKEND -> backendLessons()
        Specialization.DATA -> dataLessons()
        Specialization.AI -> aiLessons()
        Specialization.AUTOMATION -> automationLessons()
        Specialization.BOTS -> botLessons()
        Specialization.DESKTOP -> desktopLessons()
        Specialization.NETWORKS -> networkLessons()
        Specialization.SECURITY -> securityLessons()
    }
    val sequencedLessons = lessons.mapIndexed { index, item ->
        val example = item.blocks.filterIsInstance<LessonBlock.CodeExample>().first()
        val applied = buildAppliedExercise(item.id, example.code, example.expectedOutput, example.explanation, index % 3)
        item.copy(
            prerequisites = listOf(if (index == 0) "core-exceptions" else lessons[index - 1].id),
            exercises = item.exercises.dropLast(1) + applied
        )
    }
    val module = LearningModule(
        id = "specialization-${specialization.id}",
        title = when (specialization) {
            Specialization.CORE -> "Продвинутый Python"
            Specialization.GAMES -> "Первые шаги в игровой разработке"
            Specialization.BACKEND -> "Основы Web и Backend"
            Specialization.DATA -> "Первые шаги в анализе данных"
            Specialization.AI -> "Введение в искусственный интеллект"
            Specialization.AUTOMATION -> "Практическая автоматизация"
            Specialization.BOTS -> "Разработка чат-ботов"
            Specialization.DESKTOP -> "Создание Desktop-приложений"
            Specialization.NETWORKS -> "Сетевое программирование"
            Specialization.SECURITY -> "Безопасная разработка"
        },
        description = "Специализированные уроки после общего фундамента Python.",
        stage = 3,
        lessons = sequencedLessons
    )
    return copy(
        id = "python-${specialization.id}",
        title = if (specialization == Specialization.CORE) "Python с нуля до уверенного уровня" else "Python · ${specialization.title}",
        description = "Общий фундамент Python и отдельная программа выбранного направления.",
        specializationId = specialization.id,
        modules = modules + SharedPythonCurriculum.module + module
    )
}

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
    estimatedMinutes = 18,
    prerequisites = listOf("conditions-if-else"),
    blocks = listOf(
        LessonBlock.Explanation("Разберём концепцию", explanation),
        LessonBlock.CodeExample("Пример на Python", code, output, codeExplanation),
        LessonBlock.CommonMistake(
            "Скопировать пример и считать, что тема уже освоена.",
            "Измени входные значения, предскажи новый результат и проверь, как ведёт себя программа на граничных случаях."
        ),
        LessonBlock.KeyPoint("Не просто запоминай код: попробуй изменить значения и предсказать результат.")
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

private fun coreLessons() = listOf(
    lesson("core-functions", "Функции и аргументы", "Научиться выделять повторяющийся код в функции.",
        "Функция — именованный блок кода. def создаёт функцию, параметры принимают данные, return возвращает результат вызывающему коду.",
        "def double(number):\n    return number * 2\n\nprint(double(4))", "8",
        "При вызове double(4) число 4 попадает в параметр number. return возвращает 8, а print выводит результат.",
        "Какое ключевое слово возвращает значение из функции?",
        listOf(AnswerOption("a","print"),AnswerOption("b","return"),AnswerOption("c","input")), "b",
        "return возвращает значение. print только выводит его на экран."),
    lesson("core-files", "Чтение и запись файлов", "Понять безопасную работу с текстовыми файлами.",
        "Конструкция with open(...) открывает файл и автоматически закрывает его после блока. Режим w записывает данные, режим r читает.",
        "with open('notes.txt', 'w', encoding='utf-8') as file:\n    file.write('Изучаю Python')\n\nwith open('notes.txt', encoding='utf-8') as file:\n    print(file.read())",
        "Изучаю Python", "Сначала файл открывается для записи. Затем он открывается для чтения, а read() возвращает всё содержимое.",
        "Почему рекомендуется использовать with open(...)?",
        listOf(AnswerOption("a","Файл закрывается автоматически"),AnswerOption("b","Файл становится изображением"),AnswerOption("c","Код выполняется быстрее всегда")), "a",
        "Контекстный менеджер закрывает файл даже при возникновении исключения."),
    lesson("core-classes", "Классы и объекты", "Познакомиться с объектно-ориентированным программированием.",
        "Класс описывает структуру объектов. Метод __init__ настраивает новый объект, а self обозначает конкретный экземпляр.",
        "class Player:\n    def __init__(self, name):\n        self.name = name\n\nplayer = Player('Mira')\nprint(player.name)",
        "Mira", "Player('Mira') создаёт объект. Значение параметра name сохраняется в атрибуте self.name.",
        "Что описывает класс?",
        listOf(AnswerOption("a","Шаблон для создания объектов"),AnswerOption("b","Только одну переменную"),AnswerOption("c","Команду вывода")), "a",
        "Класс задаёт общую структуру и поведение объектов.")
)

private fun gameLessons() = listOf(
    lesson("games-game-loop", "Игровой цикл", "Понять, как игра повторяет обновление и отрисовку.",
        "Большинство игр постоянно повторяют цикл: получить ввод игрока, обновить состояние мира, нарисовать кадр. delta time помогает учитывать реальное время между кадрами.",
        "player_x = 10\nspeed = 120\ndelta_time = 0.5\nplayer_x += speed * delta_time\nprint(player_x)",
        "70.0", "Игрок перемещается со скоростью 120 условных единиц в секунду. За половину секунды он проходит 60 единиц.",
        "Зачем игровому циклу нужен delta time?",
        listOf(AnswerOption("a","Чтобы движение зависело от времени, а не FPS"),AnswerOption("b","Чтобы удалить кадры"),AnswerOption("c","Чтобы переименовать игрока")), "a",
        "delta time позволяет сохранять одинаковую скорость движения при разной частоте кадров."),
    lesson("games-input", "Управление игроком", "Связать нажатия клавиш с действиями игрового объекта.",
        "Игровой ввод обычно проверяется каждый кадр. Если нажата клавиша вправо, координата X увеличивается; если влево — уменьшается.",
        "player_x = 5\nkey = 'right'\nif key == 'right':\n    player_x += 1\nprint(player_x)",
        "6", "Условие проверяет значение key. Для right координата увеличивается на единицу.",
        "Как изменяется координата X при движении вправо в обычной 2D-системе координат?",
        listOf(AnswerOption("a","Увеличивается"),AnswerOption("b","Всегда становится нулём"),AnswerOption("c","Уменьшается")), "a",
        "В типичной экранной системе координат X растёт вправо."),
    lesson("games-collision", "Столкновения объектов", "Понять базовую проверку пересечения прямоугольников.",
        "Для простых 2D-игр столкновение часто проверяют по границам прямоугольников. Пересечение есть, если интервалы по обеим осям накладываются.",
        "a_left, a_right = 10, 30\nb_left, b_right = 25, 40\noverlap = a_left < b_right and b_left < a_right\nprint(overlap)",
        "True", "Горизонтальные интервалы пересекаются: объект B начинается раньше, чем заканчивается A.",
        "Какой результат означает, что два горизонтальных интервала пересекаются?",
        listOf(AnswerOption("a","True"),AnswerOption("b","None"),AnswerOption("c","Только число 0")), "a",
        "Логическое выражение возвращает True, если оба условия пересечения выполнены."),
    lesson("games-pygame-window", "Окно и главный цикл Pygame", "Создать основу интерактивного игрового окна.",
        "Pygame предоставляет окно, обработку событий и средства рисования. Приложение инициализирует библиотеку, создаёт окно, затем в цикле обрабатывает события, обновляет состояние и рисует кадр. После выхода цикл должен завершиться, а ресурсы — освободиться.",
        "import pygame\npygame.init()\nscreen = pygame.display.set_mode((800, 600))\nrunning = True\nwhile running:\n    for event in pygame.event.get():\n        if event.type == pygame.QUIT:\n            running = False\npygame.quit()",
        "Окно 800 × 600 до закрытия пользователем", "set_mode создаёт окно. pygame.event.get получает события, а событие QUIT сообщает о закрытии окна. Пример показывает каркас цикла; в настоящей игре в него добавляют обновление и отрисовку.",
        "Какое событие сообщает, что пользователь закрыл окно Pygame?",
        listOf(AnswerOption("a","pygame.QUIT"),AnswerOption("b","pygame.START"),AnswerOption("c","pygame.KEYDOWN")), "a",
        "pygame.QUIT — событие закрытия окна."),
    lesson("games-sprites", "Спрайты и изображения", "Представлять игровые объекты изображениями и управлять их положением.",
        "Спрайт — визуальное представление игрового объекта. В Pygame изображение загружают через pygame.image.load, а прямоугольник rect хранит положение и размеры. Разделение изображения и координат упрощает перемещение, столкновения и группировку объектов.",
        "player = pygame.image.load('player.png').convert_alpha()\nplayer_rect = player.get_rect()\nplayer_rect.topleft = (100, 120)\nprint(player_rect.x, player_rect.y)",
        "100 120", "get_rect создаёт прямоугольник по размеру изображения. topleft задаёт его левый верхний угол. Файл player.png должен существовать в ресурсах игры.",
        "Для чего обычно используют rect у спрайта?",
        listOf(AnswerOption("a","Для хранения позиции и границ объекта"),AnswerOption("b","Для воспроизведения музыки"),AnswerOption("c","Для запуска Python-интерпретатора")), "a",
        "rect хранит геометрию объекта и помогает проверять столкновения."),
    lesson("games-timing", "FPS, Clock и delta time", "Сделать движение игрового объекта независимым от частоты кадров.",
        "Частота кадров определяет, как часто игра обновляет изображение. pygame.time.Clock помогает ограничить FPS и измерить время между кадрами. Для движения используй скорость в единицах за секунду, умноженную на delta time в секундах.",
        "clock = pygame.time.Clock()\nspeed = 180\nx = 50\ndelta_time = 0.25\nx += speed * delta_time\nprint(x)",
        "95.0", "При скорости 180 пикселей в секунду за четверть секунды объект перемещается на 45 пикселей. В игровом цикле delta time получают из clock.tick(...), переводя миллисекунды в секунды.",
        "Почему движение не стоит задавать как x += 5 каждый кадр?",
        listOf(AnswerOption("a","Скорость будет зависеть от FPS устройства"),AnswerOption("b","Потому что x не может быть числом"),AnswerOption("c","Потому что кадры не повторяются")), "a",
        "Умножение скорости на delta time делает перемещение зависимым от прошедшего времени, а не от количества кадров.")
)

private fun backendLessons() = listOf(
    lesson("backend-http", "Как работает HTTP", "Понять обмен запросами и ответами между клиентом и сервером.",
        "Клиент отправляет HTTP-запрос серверу. Сервер обрабатывает его и возвращает статус и данные. GET обычно запрашивает ресурс, POST отправляет данные для обработки.",
        "method = 'GET'\nstatus = 200\nprint(method, status)",
        "GET 200", "GET — метод запроса. Статус 200 означает успешную обработку запроса.",
        "Какой метод обычно используют для получения ресурса?",
        listOf(AnswerOption("a","GET"),AnswerOption("b","DELETE"),AnswerOption("c","PATCH")), "a",
        "GET предназначен для получения представления ресурса."),
    lesson("backend-json", "Формат JSON и API", "Научиться представлять данные для обмена между приложениями.",
        "JSON — текстовый формат обмена данными. В Python модуль json преобразует словари и списки в JSON и обратно.",
        "import json\nuser = {'name': 'Ada', 'active': True}\ntext = json.dumps(user)\nprint(json.loads(text)['name'])",
        "Ada", "dumps сериализует словарь в JSON-строку, loads разбирает строку обратно в Python-объект.",
        "Что делает json.loads()?",
        listOf(AnswerOption("a","Преобразует JSON-текст в Python-объект"),AnswerOption("b","Запускает веб-сервер"),AnswerOption("c","Удаляет ключи словаря")), "a",
        "loads загружает структуру из JSON-строки."),
    lesson("backend-validation", "Проверка входных данных", "Понять, почему сервер должен проверять данные клиента.",
        "Данные от клиента нельзя считать доверенными. Сервер проверяет наличие обязательных полей, типы и допустимые значения до сохранения или обработки.",
        "payload = {'age': 21}\nage = payload.get('age')\nif isinstance(age, int) and age >= 0:\n    print('valid')\nelse:\n    print('invalid')",
        "valid", "get получает значение по ключу. isinstance проверяет тип, а условие ограничивает допустимый диапазон.",
        "Почему сервер проверяет входные данные?",
        listOf(AnswerOption("a","Клиент может прислать неверные или вредоносные данные"),AnswerOption("b","Чтобы увеличить размер ответа"),AnswerOption("c","Потому что Python не поддерживает строки")), "a",
        "Проверка защищает целостность данных и снижает риск ошибок и уязвимостей.")
)

private fun dataLessons() = listOf(
    lesson("data-csv", "Загрузка табличных данных", "Понять, как читать CSV-файлы стандартными средствами Python.",
        "CSV хранит строки и столбцы в текстовом виде. Модуль csv позволяет читать строки как записи, а заголовки использовать как имена полей.",
        "import csv\nfrom io import StringIO\nsource = StringIO('name,score\\nAda,95')\nrows = list(csv.DictReader(source))\nprint(rows[0]['name'])",
        "Ada", "DictReader превращает каждую строку в словарь, где ключи берутся из заголовка.",
        "Что представляет одна запись csv.DictReader?",
        listOf(AnswerOption("a","Словарь значений одной строки"),AnswerOption("b","График"),AnswerOption("c","Функцию сортировки")), "a",
        "Каждая строка данных становится словарём с полями из заголовка."),
    lesson("data-cleaning", "Очистка данных", "Научиться находить и обрабатывать пропущенные значения.",
        "Реальные наборы данных могут содержать пустые поля, дубликаты и значения неправильного типа. Перед анализом нужно проверить данные и явно выбрать стратегию обработки пропусков.",
        "scores = [10, None, 20]\nvalid = [value for value in scores if value is not None]\nprint(sum(valid) / len(valid))",
        "15.0", "Генератор списка исключает None. Среднее вычисляется только по двум доступным числам.",
        "Почему нельзя без проверки складывать None с числом?",
        listOf(AnswerOption("a","Это вызовет ошибку типов"),AnswerOption("b","None всегда равен нулю"),AnswerOption("c","Python автоматически удалит число")), "a",
        "None не является числом, поэтому его нужно обработать отдельно."),
    lesson("data-summary", "Группировка и сводные показатели", "Рассчитать простой показатель по набору данных.",
        "Агрегация превращает множество наблюдений в сводные показатели: сумму, среднее, минимум, максимум и количество.",
        "temperatures = [18, 20, 22]\naverage = sum(temperatures) / len(temperatures)\nprint(average)",
        "20.0", "sum складывает значения, len возвращает количество наблюдений, деление даёт среднее.",
        "Как вычислить среднее арифметическое списка?",
        listOf(AnswerOption("a","sum(values) / len(values)"),AnswerOption("b","max(values) * len(values)"),AnswerOption("c","len(values) - sum(values)")), "a",
        "Среднее равно сумме значений, разделённой на их количество.")
)

private fun aiLessons() = listOf(
    lesson("ai-features", "Что такое признаки и целевая переменная", "Различать входные данные модели и то, что она предсказывает.",
        "В задаче машинного обучения признаки описывают объект, а целевая переменная — ответ, который модель учится предсказывать. Нельзя включать в признаки информацию, раскрывающую правильный ответ.",
        "features = {'hours_studied': 5, 'attendance': 0.9}\ntarget = 'passed'\nprint(features['hours_studied'])",
        "5", "Словарь features хранит входные признаки, а target отдельно обозначает ожидаемый ответ.",
        "Что является целевой переменной в задаче предсказания сдачи экзамена?",
        listOf(AnswerOption("a","Факт сдачи экзамена"),AnswerOption("b","Количество столбцов в таблице"),AnswerOption("c","Имя файла")), "a",
        "Целевая переменная — значение, которое модель должна предсказать."),
    lesson("ai-split", "Обучающая и тестовая выборки", "Понять, зачем данные разделяют перед обучением модели.",
        "Обучающая выборка используется для настройки модели. Тестовая выборка нужна для независимой оценки качества на примерах, которые модель не использовала при обучении.",
        "data = [1, 2, 3, 4, 5]\ntrain = data[:3]\ntest = data[3:]\nprint(len(test))",
        "2", "В примере первые три элемента используются для обучения, оставшиеся два — для проверки.",
        "Зачем нужна тестовая выборка?",
        listOf(AnswerOption("a","Оценить качество на неиспользованных при обучении данных"),AnswerOption("b","Увеличить число признаков"),AnswerOption("c","Скрыть ошибки программы")), "a",
        "Тестовая выборка помогает оценить способность модели обобщать данные."),
    lesson("ai-metrics", "Оценка качества модели", "Познакомиться с метриками классификации.",
        "Accuracy — доля правильных предсказаний. Она понятна, но может вводить в заблуждение при сильном дисбалансе классов, поэтому метрику выбирают под задачу.",
        "correct = 90\ntotal = 100\naccuracy = correct / total\nprint(accuracy)",
        "0.9", "Девяносто правильных ответов из ста дают accuracy 0.9, то есть 90 процентов.",
        "Что показывает accuracy?",
        listOf(AnswerOption("a","Долю правильных предсказаний"),AnswerOption("b","Скорость интернета"),AnswerOption("c","Размер модели в мегабайтах")), "a",
        "Accuracy — доля предсказаний, совпавших с правильными ответами.")
)

private fun automationLessons() = listOf(
    lesson("automation-paths", "Работа с путями и папками", "Научиться безопасно строить пути к файлам.",
        "Модуль pathlib предоставляет объектный интерфейс для путей. Он помогает не склеивать части пути вручную и делает код переносимее между системами.",
        "from pathlib import Path\nfolder = Path('reports')\nfile_path = folder / 'summary.txt'\nprint(file_path.name)",
        "summary.txt", "Оператор / у объектов Path объединяет части пути. name возвращает имя файла.",
        "Для чего используют pathlib.Path?",
        listOf(AnswerOption("a","Для представления и обработки путей"),AnswerOption("b","Для рисования графиков"),AnswerOption("c","Для создания паролей")), "a",
        "Path предоставляет удобные операции над файловыми путями."),
    lesson("automation-batch", "Пакетная обработка файлов", "Понять, как находить несколько файлов по шаблону.",
        "Метод glob ищет элементы по шаблону. Это удобно для пакетной обработки файлов одного типа, например всех CSV в папке.",
        "from pathlib import Path\nfiles = list(Path('data').glob('*.csv'))\nprint(len(files))",
        "0", "Пример считает найденные CSV-файлы. В пустой или отсутствующей папке результат может быть пустым.",
        "Что означает шаблон *.csv?",
        listOf(AnswerOption("a","Все имена, заканчивающиеся на .csv"),AnswerOption("b","Только файл с именем звёздочка"),AnswerOption("c","Все папки")), "a",
        "Звёздочка заменяет любую последовательность символов."),
    lesson("automation-retries", "Обработка временных сбоев", "Понять, как ограниченно повторять неудачную операцию.",
        "В автоматизации сеть или внешний сервис могут временно быть недоступны. Повторные попытки должны иметь лимит и паузу, чтобы не создавать бесконечный цикл.",
        "attempts = 0\nwhile attempts < 3:\n    attempts += 1\nprint(attempts)",
        "3", "Цикл выполняется три раза. В реальной задаче внутри него выполняют операцию и выходят при успехе.",
        "Почему у повторных попыток должен быть лимит?",
        listOf(AnswerOption("a","Чтобы избежать бесконечного повтора"),AnswerOption("b","Чтобы гарантировать отсутствие ошибок"),AnswerOption("c","Чтобы удалить журнал")), "a",
        "Лимит защищает от бесконечных циклов и лишней нагрузки.")
)

private fun botLessons() = listOf(
    lesson("bots-events", "События и команды бота", "Понять событийную модель чат-бота.",
        "Бот реагирует на события: новое сообщение, команду или нажатие кнопки. Обработчик получает событие, проверяет его тип и выполняет нужное действие.",
        "message = '/start'\nif message == '/start':\n    print('Привет!')",
        "Привет!", "Условие распознаёт команду start и запускает соответствующий обработчик.",
        "Что запускает обработчик события?",
        listOf(AnswerOption("a","Полученное событие от платформы"),AnswerOption("b","Случайная переменная"),AnswerOption("c","Перезапуск телефона")), "a",
        "Обработчик вызывается, когда платформа передаёт подходящее событие."),
    lesson("bots-state", "Состояние диалога", "Понять, зачем боту хранить этап разговора.",
        "Состояние помогает боту понимать контекст. Например, после вопроса о городе следующее сообщение можно трактовать как ответ на этот вопрос, а не как новую команду.",
        "state = 'waiting_for_city'\nmessage = 'Berlin'\nif state == 'waiting_for_city':\n    print('Город:', message)",
        "Город: Berlin", "Состояние определяет, как интерпретировать следующее сообщение пользователя.",
        "Для чего нужно состояние диалога?",
        listOf(AnswerOption("a","Чтобы помнить текущий шаг разговора"),AnswerOption("b","Чтобы увеличить громкость"),AnswerOption("c","Чтобы заменить API")), "a",
        "Состояние сохраняет контекст между сообщениями."),
    lesson("bots-secrets", "Защита токена бота", "Не допускать публикации секретных ключей в коде.",
        "Токен даёт доступ к управлению ботом. Его нельзя публиковать в репозитории или отправлять в сообщения. Обычно секрет передают через переменные окружения или менеджер секретов.",
        "import os\ntoken = os.getenv('BOT_TOKEN')\nprint(token is not None)",
        "False", "Если переменная окружения не задана, os.getenv вернёт None. Секрет не хранится прямо в исходном файле.",
        "Где безопаснее хранить токен?",
        listOf(AnswerOption("a","В переменной окружения или хранилище секретов"),AnswerOption("b","В публичном GitHub-репозитории"),AnswerOption("c","В названии приложения")), "a",
        "Переменные окружения и хранилища секретов снижают риск утечки токена.")
)

private fun desktopLessons() = listOf(
    lesson("desktop-widgets", "Окна и элементы интерфейса", "Понять структуру графического приложения.",
        "Графический интерфейс состоит из окна и виджетов: кнопок, полей ввода, подписей. Виджет отображает состояние и может отправлять событие при взаимодействии.",
        "widgets = ['Label', 'Entry', 'Button']\nprint(len(widgets))",
        "3", "Список содержит три типа элементов интерфейса. В GUI-библиотеке они создаются как объекты.",
        "Что такое виджет?",
        listOf(AnswerOption("a","Элемент графического интерфейса"),AnswerOption("b","Файл базы данных"),AnswerOption("c","Сетевой порт")), "a",
        "Кнопка, поле ввода и подпись — примеры виджетов."),
    lesson("desktop-events", "Обработка действий пользователя", "Связать нажатие кнопки с функцией.",
        "GUI-приложения часто используют событийную модель. Функция-обработчик вызывается при действии пользователя, например нажатии кнопки.",
        "def on_click():\n    print('Нажато')\n\non_click()",
        "Нажато", "В реальном интерфейсе библиотека вызовет on_click при нажатии. Здесь мы вызываем функцию напрямую, чтобы показать её поведение.",
        "Что делает обработчик события?",
        listOf(AnswerOption("a","Выполняет действие в ответ на событие"),AnswerOption("b","Удаляет операционную систему"),AnswerOption("c","Сортирует все файлы автоматически")), "a",
        "Обработчик связывает событие интерфейса с логикой приложения."),
    lesson("desktop-state", "Состояние приложения", "Понять, как данные интерфейса меняются после действия.",
        "Состояние — данные, от которых зависит отображение интерфейса. Когда пользователь меняет значение, приложение обновляет связанные элементы.",
        "count = 0\ncount += 1\nprint(count)",
        "1", "Переменная count хранит состояние счётчика. После действия значение увеличивается.",
        "Почему интерфейсу важно состояние?",
        listOf(AnswerOption("a","Чтобы отображать актуальные данные"),AnswerOption("b","Чтобы скрыть все кнопки"),AnswerOption("c","Чтобы отключить обработчики")), "a",
        "Интерфейс отображает состояние приложения и обновляется при его изменении.")
)

private fun networkLessons() = listOf(
    lesson("network-addresses", "Адреса и порты", "Различать адрес компьютера и порт приложения.",
        "IP-адрес указывает на сетевой узел, а порт помогает выбрать приложение или службу на этом узле. Вместе они определяют конечную точку соединения.",
        "host = '127.0.0.1'\nport = 8000\nprint(f'{host}:{port}')",
        "127.0.0.1:8000", "127.0.0.1 — loopback-адрес текущего устройства, 8000 — номер порта.",
        "За что отвечает порт?",
        listOf(AnswerOption("a","Помогает выбрать службу на узле"),AnswerOption("b","Определяет цвет экрана"),AnswerOption("c","Шифрует диск")), "a",
        "Порт идентифицирует сетевую службу на устройстве."),
    lesson("network-sockets", "Сокеты и соединения", "Понять назначение сетевого сокета.",
        "Сокет — программная конечная точка для обмена данными по сети. Клиент подключается к адресу и порту сервера, затем отправляет и получает байты.",
        "payload = 'hello'\ndata = payload.encode('utf-8')\nprint(len(data))",
        "5", "encode преобразует строку в байты UTF-8. Сетевые сокеты передают данные в виде байтов.",
        "В каком виде сокет отправляет данные?",
        listOf(AnswerOption("a","В виде байтов"),AnswerOption("b","В виде элементов интерфейса"),AnswerOption("c","Только в виде изображений")), "a",
        "Низкоуровневый сетевой обмен работает с байтами."),
    lesson("network-timeouts", "Тайм-ауты и ошибки сети", "Понять, почему сетевое ожидание должно быть ограничено.",
        "Сетевой запрос может зависнуть из-за недоступного узла или проблем связи. Тайм-аут ограничивает ожидание и позволяет программе обработать ошибку.",
        "timeout_seconds = 5\nprint(timeout_seconds > 0)",
        "True", "Положительное значение задаёт ограничение времени ожидания для сетевой операции.",
        "Зачем задавать тайм-аут сетевому запросу?",
        listOf(AnswerOption("a","Чтобы программа не ждала бесконечно"),AnswerOption("b","Чтобы гарантировать ответ сервера"),AnswerOption("c","Чтобы скрыть IP-адрес")), "a",
        "Тайм-аут позволяет вернуть управление программе при слишком долгом ожидании.")
)

private fun securityLessons() = listOf(
    lesson("security-input", "Недоверенный ввод", "Понять, почему данные пользователя требуют проверки.",
        "Любые данные извне считаются недоверенными. Проверяй тип, длину, диапазон и допустимый формат до использования значения в запросах или командах.",
        "username = 'ada'\nvalid = username.isalnum() and len(username) <= 20\nprint(valid)",
        "True", "isalpha-подобные проверки и ограничение длины помогают задать простые правила допустимого имени.",
        "Как следует относиться к данным от пользователя?",
        listOf(AnswerOption("a","Считать недоверенными и проверять"),AnswerOption("b","Всегда считать безопасными"),AnswerOption("c","Исполнять как Python-код")), "a",
        "Проверка ввода предотвращает ошибки и часть атак на приложение."),
    lesson("security-passwords", "Хранение паролей", "Понять, почему пароли нельзя хранить открытым текстом.",
        "Пароли не должны храниться в базе в исходном виде. Для проверки применяют специализированные алгоритмы хеширования паролей с солью и настройкой вычислительной сложности.",
        "password = 'example'\nprint(len(password) >= 8)",
        "True", "Пример проверяет только минимальную длину. В реальном приложении нужна специализированная библиотека для безопасного хеширования.",
        "Как правильно хранить пароли пользователей?",
        listOf(AnswerOption("a","С помощью специализированного password hashing"),AnswerOption("b","Обычным текстом"),AnswerOption("c","В имени файла")), "a",
        "Используют алгоритмы вроде Argon2id, scrypt или bcrypt с корректными параметрами."),
    lesson("security-secrets", "Секреты и конфигурация", "Не допускать утечки ключей доступа.",
        "API-ключи, пароли и токены нельзя помещать в исходный код. Используй переменные окружения или защищённое хранилище и ограничивай права каждого ключа.",
        "import os\napi_key = os.getenv('SERVICE_API_KEY')\nprint(api_key is None)",
        "True", "Если ключ не задан, getenv возвращает None. Программа может остановиться с понятной ошибкой конфигурации.",
        "Почему нельзя коммитить API-ключ в открытый репозиторий?",
        listOf(AnswerOption("a","Любой получивший доступ сможет использовать секрет"),AnswerOption("b","Ключ станет короче"),AnswerOption("c","Python перестанет запускаться")), "a",
        "Утечка ключа может дать посторонним доступ к сервисам и данным.")
)
