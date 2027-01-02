package com.pythonlearning.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import com.pythonlearning.app.data.content.StarterCourse
import com.pythonlearning.app.data.content.withSpecialization
import com.pythonlearning.app.data.content.StarterPlacementAssessment
import com.pythonlearning.app.data.local.DatabaseProvider
import com.pythonlearning.app.data.local.RoomProgressRepository
import com.pythonlearning.app.data.local.UserPreferences
import com.pythonlearning.app.data.local.UserSettings
import com.pythonlearning.app.domain.answer.AnswerChecker
import com.pythonlearning.app.domain.assessment.PlacementAnswer
import com.pythonlearning.app.domain.assessment.PlacementEvaluator
import com.pythonlearning.app.domain.model.*
import com.pythonlearning.app.domain.progress.*
import kotlinx.coroutines.launch

private val AppBackground = Color(0xFF080808)
private val Panel = Color(0xFF171717)
private val PanelElevated = Color(0xFF202020)
private val Accent = Color(0xFFFFFFFF)
private val Muted = Color(0xFF9A9A9A)
private val Hairline = Color(0xFF303030)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = RoomProgressRepository(DatabaseProvider.get(applicationContext).progressDao())
        val preferences = UserPreferences(applicationContext)
        setContent { AppRoot(repository, preferences) }
    }
}

@Composable
private fun AppRoot(repository: RoomProgressRepository, preferences: UserPreferences) {
    val settings by preferences.settings.collectAsState(initial = UserSettings())
    val density = LocalDensity.current
    val slate = settings.accentThemeId == "slate"
    CompositionLocalProvider(LocalDensity provides androidx.compose.ui.unit.Density(density.density, density.fontScale * settings.fontScalePercent / 100f)) {
        MaterialTheme(colorScheme = darkColorScheme(
            primary = Accent, onPrimary = Color(0xFF080808), background = AppBackground, surface = Panel,
            onSurface = Accent, onBackground = Accent, secondary = Muted, surfaceVariant = PanelElevated,
            onSurfaceVariant = Muted, outline = Hairline
        ), shapes = Shapes(extraSmall = RoundedCornerShape(10.dp), small = RoundedCornerShape(14.dp), medium = RoundedCornerShape(20.dp), large = RoundedCornerShape(28.dp), extraLarge = RoundedCornerShape(32.dp))) { LearningApp(repository, preferences, settings) }
    }
}
@Composable
private fun LearningApp(repository: RoomProgressRepository, preferences: UserPreferences, settings: UserSettings) {
    val savedProgress by repository.observeAllLessons().collectAsState(initial = emptyList())
    val statistics by repository.observeLearningStatistics().collectAsState(initial = LearningStatistics())
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableStateOf("Карта") }
    var selectedLessonId by remember { mutableStateOf<String?>(null) }

    val selectedSpecialization = Specialization.values().firstOrNull { it.id == settings.selectedSpecializationId } ?: Specialization.CORE
    val course = remember(selectedSpecialization) { StarterCourse.course.withSpecialization(selectedSpecialization) }
    val snapshots = savedProgress.associate { it.lessonId to LessonProgressSnapshot(it.completed, it.bestScore) }
    val summary = remember(savedProgress) { CourseProgression.evaluate(course, snapshots) }
    val lessonStates = summary.modules.flatMap { it.lessons }.associateBy { it.lessonId }
    val orderedLessons = course.modules.sortedBy { it.stage }.flatMap { it.lessons }
    val selectedLessonIndex = orderedLessons.indexOfFirst { it.id == selectedLessonId }
    val selectedLesson = orderedLessons.getOrNull(selectedLessonIndex)
    BackHandler(enabled = true) {
        when {
            selectedLessonId != null -> selectedLessonId = null
            selectedTab != "Карта" -> selectedTab = "Карта"
        }
    }

    Surface(modifier = Modifier.fillMaxSize().safeDrawingPadding(), color = MaterialTheme.colorScheme.background) {
        if (settings.selectedSpecializationId == null) {
            SpecializationOnboarding(preferences)
            return@Surface
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (selectedLesson != null) {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LessonScreen(
                        lesson = selectedLesson,
                        repository = repository,
                        onBack = { selectedLessonId = null },
                        onNextLesson = { selectedLessonId = orderedLessons.getOrNull(selectedLessonIndex + 1)?.id },
                        hasNextLesson = selectedLessonIndex >= 0 && selectedLessonIndex < orderedLessons.lastIndex
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("PYTHON  /  LEARNING", color = Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                        Text("Освой Python", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    }
                    Text("${summary.progressPercent}%", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${selectedSpecialization.title}", color = Muted, style = MaterialTheme.typography.labelMedium)
                    TextButton(onClick = { selectedTab = "Настройки" }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                        Text("Сменить направление")
                    }
                }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (selectedTab) {
                        "Карта" -> CourseMap(
                            course = course,
                            summary = summary,
                            specialization = selectedSpecialization,
                            onOpenLesson = { selectedLessonId = it }
                        )
                        "Тест уровня" -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PlacementScreen(repository, onBack = { selectedTab = "Карта" })
                        }
                        "Достижения" -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AchievementsScreen(statistics)
                        }
                        "Настройки" -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SettingsScreen(settings, preferences)
                        }
                    }
                }
                NavigationBar(
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    containerColor = AppBackground,
                    tonalElevation = 0.dp
                ) {
                    listOf("Карта", "Тест уровня", "Достижения", "Настройки").forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = { Text(listOf("⌂", "✓", "★", "⚙")[index], fontSize = 17.sp) },
                            label = { Text(listOf("Карта", "Тест", "Награды", "Профиль")[index], fontSize = 9.sp, maxLines = 1) },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.Black,
                                selectedTextColor = Accent,
                                indicatorColor = Accent,
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        }
    }
}



private fun specializationModules(specialization: Specialization): List<Pair<String, String>> = when (specialization) {
    Specialization.CORE -> listOf(
        "Функции и модули" to "Аргументы, возвращаемые значения, области видимости и структура проектов.",
        "Файлы, ошибки и ООП" to "Чтение и запись данных, исключения, классы и объектная модель.",
        "Алгоритмы и инженерная практика" to "Тестирование, отладка, Git, архитектура и итоговый проект."
    )
    Specialization.GAMES -> listOf(
        "Основы игровой разработки" to "Игровой цикл, кадры, координаты, события клавиатуры и мыши.",
        "Графика и взаимодействие" to "Окна, спрайты, анимации, столкновения, звук и интерфейс игры.",
        "Физика и архитектура игры" to "Скорость, ускорение, состояния объектов, уровни и управление сценами.",
        "Игровой проект" to "Создание законченной 2D-игры, тестирование и сборка проекта."
    )
    Specialization.BACKEND -> listOf(
        "Интернет и HTTP" to "Клиент-серверная модель, запросы, ответы, методы и статусы.",
        "API и сервер на Python" to "Маршруты, валидация, сериализация и обработка ошибок.",
        "Базы данных и безопасность" to "SQL, модели данных, аутентификация и защита API.",
        "Backend-проект" to "Разработка, тестирование и развёртывание полноценного сервиса."
    )
    Specialization.DATA -> listOf(
        "Работа с данными" to "CSV, таблицы, очистка, пропуски и преобразование данных.",
        "Анализ и визуализация" to "Статистика, группировки, графики и интерпретация результатов.",
        "Исследовательский проект" to "Подготовка набора данных, анализ и отчёт с выводами."
    )
    Specialization.AI -> listOf(
        "Математика и подготовка данных" to "Массивы, признаки, нормализация и разбиение выборок.",
        "Машинное обучение" to "Обучение моделей, метрики, переобучение и проверка качества.",
        "Нейросети и AI-проект" to "Нейронные сети, инференс и создание прикладной модели."
    )
    Specialization.AUTOMATION -> listOf(
        "Файлы и системные задачи" to "Пути, каталоги, форматы данных и пакетная обработка.",
        "Автоматизация процессов" to "Планирование задач, браузерная автоматизация и интеграции.",
        "Надёжные скрипты" to "Логирование, конфигурация, обработка сбоев и повторные запуски."
    )
    Specialization.BOTS -> listOf(
        "Основы API и событий" to "Webhook, polling, JSON и обработка пользовательских событий.",
        "Создание ботов" to "Команды, состояния, клавиатуры, хранение данных и интеграции.",
        "Публикация бота" to "Тестирование, безопасность токенов, хостинг и мониторинг."
    )
    Specialization.DESKTOP -> listOf(
        "Графические интерфейсы" to "Окна, виджеты, события, формы и компоновка элементов.",
        "Архитектура приложений" to "Состояние интерфейса, работа с файлами и многопоточность.",
        "Desktop-проект" to "Сборка, настройки, хранение данных и распространение приложения."
    )
    Specialization.NETWORKS -> listOf(
        "Сетевые основы" to "Адресация, DNS, порты, TCP, UDP и клиент-серверная связь.",
        "Сетевые приложения" to "Сокеты, протоколы, тайм-ауты и асинхронный ввод-вывод.",
        "Сетевой проект" to "Создание клиента и сервера с обработкой ошибок и тестами."
    )
    Specialization.SECURITY -> listOf(
        "Основы безопасной разработки" to "Модель угроз, валидация входных данных и управление секретами.",
        "Сети и защита приложений" to "Безопасные соединения, контроль доступа и типовые уязвимости.",
        "Практика анализа" to "Безопасное тестирование собственных приложений и исправление проблем."
    )
}

@Composable
private fun SpecializationOnboarding(preferences: UserPreferences) {
    val scope = rememberCoroutineScope()
    var selectedId by remember { mutableStateOf<String?>(null) }
    val options = listOf(
        Specialization.CORE to ("⌘" to "Язык и основы"),
        Specialization.GAMES to ("🎮" to "Игры и механики"),
        Specialization.BACKEND to ("▤" to "Сайты и API"),
        Specialization.DATA to ("▥" to "Данные и аналитика"),
        Specialization.AI to ("✳" to "AI и нейросети"),
        Specialization.AUTOMATION to ("⚙" to "Автоматизация"),
        Specialization.BOTS to ("◈" to "Чат-боты"),
        Specialization.SECURITY to ("⬡" to "Кибербезопасность"),
        Specialization.DESKTOP to ("▣" to "Desktop-приложения"),
        Specialization.NETWORKS to ("⌁" to "Сети и протоколы")
    )
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("PYTHON  /  LEARNING", color = Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text("Выбери свой\nпуть разработки", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, lineHeight = 31.sp)
        Text("Основы Python будут общими. Дальше — практика по твоему направлению.", color = Muted, style = MaterialTheme.typography.bodySmall)
        options.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { (specialization, visual) ->
                    val selected = selectedId == specialization.id
                    Card(
                        modifier = Modifier.weight(1f).height(88.dp)
                            .border(if (selected) 2.dp else 1.dp, if (selected) Color.White else Hairline, RoundedCornerShape(18.dp))
                            .clickable { selectedId = specialization.id },
                        colors = CardDefaults.cardColors(containerColor = if (selected) Color(0xFF292929) else Panel),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.SpaceBetween) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Text(visual.first, style = MaterialTheme.typography.headlineMedium, color = Accent)
                                if (selected) Text("✓", color = Accent, fontWeight = FontWeight.Black)
                            }
                            Text(specialization.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(visual.second, color = Muted, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = { selectedId?.let { id -> scope.launch { preferences.selectSpecialization(id) } } }, enabled = selectedId != null, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.Black)) {
            Text("Начать обучение", fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun CourseMap(course: Course, summary: CourseProgressSummary, specialization: Specialization, onOpenLesson: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Text(
                if (specialization == Specialization.CORE) "Основы Python" else "Python · ${specialization.title}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Text("${summary.progressPercent}%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        }
        LinearProgressIndicator(
            progress = { summary.progressPercent / 100f },
            modifier = Modifier.fillMaxWidth().height(5.dp),
            color = Accent,
            trackColor = Hairline
        )
        Text("${summary.completedLessons} из ${summary.totalLessons} уроков завершено", color = Muted, style = MaterialTheme.typography.labelSmall)
        summary.modules.forEachIndexed { index, module ->
            Text(
                "0${index + 1}  /  ${course.modules.firstOrNull { it.id == module.moduleId }?.title ?: module.moduleId}",
                color = Muted,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp
            )
            module.lessons.chunked(3).forEachIndexed { rowIndex, row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEachIndexed { colIndex, lesson ->
                        val title = course.modules.flatMap { it.lessons }.firstOrNull { it.id == lesson.lessonId }?.title ?: lesson.lessonId
                        val unlocked = lesson.availability != LessonAvailability.LOCKED
                        val completed = lesson.availability == LessonAvailability.COMPLETED || lesson.availability == LessonAvailability.MASTERED
                        Card(
                            modifier = Modifier.weight(1f).height(54.dp)
                                .border(
                                    if (unlocked && !completed) 1.dp else 0.7.dp,
                                    if (unlocked && !completed) Accent else Hairline,
                                    RoundedCornerShape(13.dp)
                                )
                                .clickable(enabled = unlocked) { onOpenLesson(lesson.lessonId) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (completed) PanelElevated else Panel
                            ),
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Column(
                                Modifier.fillMaxSize().padding(horizontal = 7.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${rowIndex * 3 + colIndex + 1}", color = Muted, style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        if (completed) "✓" else if (unlocked) "›" else "·",
                                        color = if (unlocked) Accent else Muted,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                Text(
                                    title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    lineHeight = 11.sp
                                )
                            }
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
@Composable
private fun PlacementScreen(repository: RoomProgressRepository, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val answers = remember { mutableStateMapOf<String, String>() }
    var result by remember { mutableStateOf<com.pythonlearning.app.domain.assessment.PlacementResult?>(null) }

    TextButton(onClick = onBack) { Text("← Назад к карте") }
    Text("Проверка уровня", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Text(
        "Ответь на вопросы по основам Python. Уже знакомые темы будут отмечены как освоенные, чтобы не проходить их повторно.",
        color = Muted
    )
    StarterPlacementAssessment.prompts.forEachIndexed { index, prompt ->
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ВОПРОС ${index + 1} ИЗ ${StarterPlacementAssessment.prompts.size}", color = Muted, style = MaterialTheme.typography.labelMedium)
                Text(prompt.instruction, fontWeight = FontWeight.SemiBold)
                prompt.options.forEach { option ->
                    OutlinedButton(
                        onClick = { answers[prompt.question.id] = option.id },
                        enabled = result == null,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (answers[prompt.question.id] == option.id) Color(0xFF394044) else Color.Transparent
                        )
                    ) { Text(option.text) }
                }
            }
        }
    }
    Button(
        onClick = {
            val evaluated = PlacementEvaluator.evaluate(
                StarterPlacementAssessment.assessment,
                StarterPlacementAssessment.prompts.map { prompt ->
                    PlacementAnswer(
                        questionId = prompt.question.id,
                        correct = answers[prompt.question.id] == prompt.correctOptionId
                    )
                }
            )
            result = evaluated
            scope.launch {
                StarterPlacementAssessment.prompts
                    .filter { it.question.competencyId in evaluated.masteredCompetencyIds }
                    .forEach { repository.saveLessonResult(it.targetLessonId, 100) }
            }
        },
        enabled = result == null && answers.size == StarterPlacementAssessment.prompts.size,
        modifier = Modifier.fillMaxWidth()
    ) { Text("Проверить уровень") }
    result?.let { evaluated ->
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (evaluated.passed) "Проверка пройдена" else "Результат проверки", fontWeight = FontWeight.Bold)
                Text("Общий результат: ${evaluated.scorePercent}%")
                Text("Подтверждено компетенций: ${evaluated.masteredCompetencyIds.size} из ${StarterPlacementAssessment.prompts.size}")
                Text(
                    if (evaluated.missedCompetencyIds.isEmpty()) "Все темы начального этапа подтверждены."
                    else "Оставшиеся темы будут доступны для обычного изучения.",
                    color = Muted
                )
            }
        }
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Вернуться к карте") }
    }
}

@Composable
private fun StatisticsScreen(stats: LearningStatistics) {
    Text("Твоя статистика", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    val values = listOf(
        "Завершено уроков" to stats.completedLessons.toString(),
        "Освоено на 95%+" to stats.masteredLessons.toString(),
        "Точность ответов" to "${stats.accuracyPercent}%",
        "Правильных ответов" to stats.correctAnswers.toString(),
        "Активных дней" to stats.activeDays.toString(),
        "Текущая серия" to "${stats.currentStreakDays} дн.",
        "Лучшая серия" to "${stats.longestStreakDays} дн.",
        "Время обучения" to "${stats.totalStudyMinutes} мин."
    )
    values.chunked(2).forEach { pair ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            pair.forEach { (label, value) ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(label, color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun AchievementsScreen(stats: LearningStatistics) {
    Text("Достижения", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    LearningAchievements.evaluate(stats).forEach { item ->
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(item.achievement.title, fontWeight = FontWeight.SemiBold)
                    Text(if (item.isUnlocked) "Получено" else "${item.progressPercent}%", color = Muted)
                }
                Text(item.achievement.description, color = Muted, style = MaterialTheme.typography.bodySmall)
                LinearProgressIndicator(
                    progress = { item.progressPercent / 100f },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color(0xFF394044)
                )
            }
        }
    }
}

@Composable
private fun SettingsScreen(settings: UserSettings, preferences: UserPreferences) {
    val scope = rememberCoroutineScope()
    Text("Настройки", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Text("Специализация", fontWeight = FontWeight.SemiBold)
    Text("Выбери направление. Позже карта и проекты будут учитывать выбранную специализацию.", color = Muted)
    Specialization.values().forEach { specialization ->
        OutlinedButton(onClick = { scope.launch { preferences.selectSpecialization(specialization.id) } }, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                Text((if (settings.selectedSpecializationId == specialization.id) "✓  " else "") + specialization.title, fontWeight = FontWeight.SemiBold)
                Text(specialization.description, color = Muted, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
    Text("Цветовая тема", fontWeight = FontWeight.SemiBold)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FilterChip(selected = settings.accentThemeId == "monochrome", onClick = { scope.launch { preferences.updateTheme("monochrome") } }, label = { Text("Чёрно-белая") })
        FilterChip(selected = settings.accentThemeId == "slate", onClick = { scope.launch { preferences.updateTheme("slate") } }, label = { Text("Холодная") })
    }
    Text("Размер текста", fontWeight = FontWeight.SemiBold)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(90, 100, 110, 120).forEach { scale ->
            FilterChip(selected = settings.fontScalePercent == scale, onClick = { scope.launch { preferences.updateFontScale(scale) } }, label = { Text("$scale%") })
        }
    }
}
@Composable
private fun LessonScreen(
    lesson: Lesson,
    repository: RoomProgressRepository,
    onBack: () -> Unit,
    onNextLesson: () -> Unit,
    hasNextLesson: Boolean
) {
    val scope = rememberCoroutineScope()
    val sessionStartedAt = remember(lesson.id) { System.currentTimeMillis() }
    DisposableEffect(lesson.id) {
        onDispose {
            val minutes = ((System.currentTimeMillis() - sessionStartedAt) / 60_000L).toInt()
            if (minutes > 0) scope.launch { repository.recordStudyMinutes(minutes) }
        }
    }
    val answers = remember(lesson.id) { mutableStateMapOf<String, String>() }
    val checked = remember(lesson.id) { mutableStateMapOf<String, Boolean>() }
    var completed by remember(lesson.id) { mutableStateOf(false) }
    var resultMessage by remember(lesson.id) { mutableStateOf<String?>(null) }

    TextButton(onClick = onBack) { Text("← Назад к карте") }
    Text(lesson.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    Text(lesson.goal, color = Muted)
    lesson.blocks.filterNot { it is LessonBlock.CommonMistake }.forEach { block ->
        when (block) {
            is LessonBlock.Explanation -> Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(block.heading, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(block.body, color = Color(0xFFE0E0E0), style = MaterialTheme.typography.bodyLarge)
            }
            is LessonBlock.CodeExample -> Column(
                Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(block.heading, color = Muted, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text(block.code, color = Color(0xFFF2F2F2), fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, style = MaterialTheme.typography.bodyMedium)
                Text("Вывод: ${block.expectedOutput}", color = Color(0xFFBDBDBD), fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                Text(block.explanation, color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            is LessonBlock.KeyPoint -> Text(block.text, color = Color(0xFFE0E0E0), fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
            is LessonBlock.CommonMistake -> Unit
        }
    }
    lesson.exercises.forEachIndexed { index, exercise ->
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ПРАКТИКА ${index + 1}", color = Muted, style = MaterialTheme.typography.labelMedium)
                Text(exercise.instruction, fontWeight = FontWeight.SemiBold)
                when (exercise) {
                    is Exercise.SingleChoice -> exercise.options.forEach { option ->
                        val selected = answers[exercise.id] == option.id
                        val result = checked[exercise.id]
                        val selectedCorrect = result == true && selected
                        val selectedWrong = result == false && selected
                        val background = when {
                            selectedCorrect -> Color(0xFF245D3B)
                            selectedWrong -> Color(0xFF6A2929)
                            selected -> PanelElevated
                            else -> Color.Transparent
                        }
                        OutlinedButton(
                            onClick = {
                                if (!completed) {
                                    answers[exercise.id] = option.id
                                    val correct = AnswerChecker.check(exercise, option.id)
                                    checked[exercise.id] = correct
                                    scope.launch { repository.recordAttempt(exercise.id, lesson.id, option.id, correct) }
                                }
                            },
                            enabled = !completed,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = background)
                        ) {
                            Text(option.text)
                            if (selectedCorrect) Text("  ✓", color = Color(0xFF8BE0A8))
                            else if (selectedWrong) Text("  ✕", color = Color(0xFFFF9999))
                        }
                    }
                    is Exercise.MultipleChoice -> {
                        Text("Выбери все подходящие варианты.", color = Muted)
                        exercise.options.forEach { option ->
                            val selected = option.id in answers[exercise.id].orEmpty().split(",").filter { it.isNotBlank() }
                            val result = checked[exercise.id]
                            val correctOption = option.id in exercise.correctOptionIds
                            val optionColor = when {
                                result == true && selected && correctOption -> Color(0xFF245D3B)
                                result == false && selected && !correctOption -> Color(0xFF6A2929)
                                selected -> PanelElevated
                                else -> Panel
                            }
                            OutlinedButton(
                                onClick = {
                                    if (!completed) {
                                        val current = answers[exercise.id].orEmpty().split(",").filter { it.isNotBlank() }.toMutableSet()
                                        if (selected) current.remove(option.id) else current.add(option.id)
                                        val answer = current.sorted().joinToString(",")
                                        answers[exercise.id] = answer
                                        if (current.isEmpty()) checked.remove(exercise.id)
                                        else if (current.any { it !in exercise.correctOptionIds }) {
                                            checked[exercise.id] = false
                                            scope.launch { repository.recordAttempt(exercise.id, lesson.id, answer, false) }
                                        } else if (current == exercise.correctOptionIds) {
                                            checked[exercise.id] = true
                                            scope.launch { repository.recordAttempt(exercise.id, lesson.id, answer, true) }
                                        } else checked.remove(exercise.id)
                                    }
                                },
                                enabled = !completed,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = optionColor)
                            ) {
                                Text(option.text)
                                if (selected && result == true && correctOption) Text("  ✓", color = Color(0xFF8BE0A8))
                                else if (selected && result == false && !correctOption) Text("  ✕", color = Color(0xFFFF9999))
                            }
                        }
                    }
                    is Exercise.BuildCode -> {
                        Text("Собери выражение. Выбери блоки по порядку.", color = Muted)
                        val selectedTokens = answers[exercise.id].orEmpty().split("|").filter { it.isNotBlank() }
                        val expectedSize = exercise.acceptedSolutions.firstOrNull()?.size ?: 0
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            exercise.tokens.chunked(2).forEach { tokenRow ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    tokenRow.forEach { token ->
                                        OutlinedButton(
                                            onClick = {
                                                if (!completed && selectedTokens.size < expectedSize) {
                                                    val next = selectedTokens + token
                                                    val encoded = next.joinToString("|")
                                                    answers[exercise.id] = encoded
                                                    if (next.size == expectedSize) {
                                                        val correct = AnswerChecker.check(exercise, encoded)
                                                        checked[exercise.id] = correct
                                                        scope.launch { repository.recordAttempt(exercise.id, lesson.id, encoded, correct) }
                                                    }
                                                }
                                            },
                                            enabled = !completed && selectedTokens.size < expectedSize,
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(horizontal = 5.dp, vertical = 7.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = if (token in selectedTokens) PanelElevated else Color.Transparent
                                            )
                                        ) { Text(token, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, maxLines = 1) }
                                    }
                                    if (tokenRow.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                        if (selectedTokens.isNotEmpty()) {
                            Text(selectedTokens.joinToString(" "), fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, color = Accent)
                            TextButton(onClick = { answers[exercise.id] = ""; checked.remove(exercise.id) }) {
                                Text(if (checked[exercise.id] == false) "Попробовать ещё раз" else "Сбросить")
                            }
                        }
                    }
                    is Exercise.PredictOutput -> {
                        Text(exercise.code, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                        OutlinedTextField(
                            value = answers[exercise.id].orEmpty(),
                            onValueChange = { answers[exercise.id] = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Результат выполнения") }
                        )
                    }
                    is Exercise.FindError -> {
                        Text(exercise.code, color = Color(0xFFFFB4AB), fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                        OutlinedTextField(
                            value = answers[exercise.id].orEmpty(),
                            onValueChange = { answers[exercise.id] = it },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            label = { Text("Исправленная строка кода") }
                        )
                    }
                    is Exercise.FillBlanks -> {
                        Text(exercise.codeBefore + " ___ " + exercise.codeAfter, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                        OutlinedTextField(
                            value = answers[exercise.id].orEmpty(),
                            onValueChange = { answers[exercise.id] = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Пропущенное значение") }
                        )
                    }
                    else -> {
                        OutlinedTextField(
                            value = answers[exercise.id].orEmpty(),
                            onValueChange = { answers[exercise.id] = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Твой ответ") }
                        )
                    }
                }
                if (exercise !is Exercise.SingleChoice && exercise !is Exercise.MultipleChoice && exercise !is Exercise.BuildCode) {
                    Button(
                        onClick = {
                            val answer = answers[exercise.id].orEmpty()
                            val correct = AnswerChecker.check(exercise, answer)
                            checked[exercise.id] = correct
                            scope.launch { repository.recordAttempt(exercise.id, lesson.id, answer, correct) }
                        },
                        enabled = !answers[exercise.id].isNullOrBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Проверить") }
                }
                checked[exercise.id]?.let { correct ->
                    Text(
                        if (correct) "Верно. ${exercise.explanation}" else "Пока неверно. ${exercise.explanation}",
                        color = if (correct) Color(0xFFB9D7C2) else Color(0xFFE0B7B7)
                    )
                }
            }
        }
    }
    val allExercisesCorrect = lesson.exercises.isNotEmpty() && lesson.exercises.all { checked[it.id] == true }
    LaunchedEffect(allExercisesCorrect, completed) {
        if (allExercisesCorrect && !completed) {
            val score = 100
            val passed = repository.saveLessonResult(lesson.id, score)
            resultMessage = if (passed) "Все задания выполнены." else "Не удалось сохранить результат. Повтори попытку."
            completed = passed
        }
    }
    resultMessage?.let { Text(it, color = Muted, fontWeight = FontWeight.SemiBold) }
    if (completed) {
        Button(
            onClick = if (hasNextLesson) onNextLesson else onBack,
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (hasNextLesson) "Следующий урок →" else "Вернуться к карте") }
    }
}
