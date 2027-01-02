# PythonLearning

Native Android application for learning Python from absolute beginner to advanced practice, with specialization paths.

## Product principles
- Kotlin + Jetpack Compose; offline-first progress and settings.
- Russian-first instruction: simple explanations without losing technical depth.
- Shared Python core with pathways for games, backend, data, AI, automation, bots, desktop, networking and cybersecurity.
- Short lessons with explanations, code examples, common mistakes and interactive exercises.
- Placement assessment confirms familiar topics so learners can skip material they already know.
- Responsive UI, accessible text sizing and a calm monochrome default theme.

## Implemented
- Native Android bootstrap and Compose application shell.
- Course/module/lesson models and exercise types.
- Deterministic answer checking for structured exercises.
- Course progression and prerequisite-based lesson unlocking.
- Content validator for lesson, exercise, option and prerequisite integrity.
- Room persistence for lesson progress, exercise attempts and daily study activity.
- Room migration from schema v1 to v2 without deleting existing learner progress.
- Learning statistics: completion, mastery, answer accuracy, active days, streaks and study minutes.
- Six starter achievements with deterministic unlock rules.
- DataStore preferences for specialization, theme, font scale and reminder preference.
- Initial UI: learning map, lesson reader, practice, statistics, achievements, settings and placement test.
- Six first-step lessons plus nine shared Python foundation lessons: strings, input/output, loops, lists, dictionaries/sets, modules, list comprehensions, functions, and exception handling.
- Ten specialization tracks, each with a separate ordered starter curriculum that unlocks only after the shared foundations. The game-development track now includes Pygame window/event loop, sprites and frame-independent timing.
- Specialized lesson examples, expected outputs, exercises and common-mistake guidance.
- GitHub Actions unit-test and debug-APK pipeline.

## Not yet complete
- Expand each specialization from its starter sequence into a complete beginner-to-professional curriculum with projects and assessments.
- Full exercise set: drag/token bank, ordering, fill-in-the-blanks and other planned formats.
- Onboarding flow and full specialization-specific maps.
- Real reminder scheduling (the preference is currently stored only).
- Python editor, isolated/safe execution runtime and automated free-code grading.
- Device-level UI validation, signed release APK and public GitHub Release.

## Build
Requirements: JDK 17, Android SDK platform 35, Gradle 8.11.1.

```bash
gradle testDebugUnitTest
gradle assembleDebug
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Documentation
- [Architecture](docs/ARCHITECTURE.md)
- [Lesson authoring standard](docs/CONTENT_STANDARD.md)
- [Curriculum and competency map](docs/CURRICULUM_BLUEPRINT.md)
- [Development roadmap](docs/ROADMAP.md)

All work is committed directly to `main`. A feature is complete only after implementation and relevant tests; successful APK compilation does not mean the product is release-ready.
