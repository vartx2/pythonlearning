# PythonLearning

Native Android application for structured Python learning, from absolute beginner to advanced practice, with selectable specialization paths.

## Product principles
- Native Android app built with Kotlin and Jetpack Compose.
- Russian-first instruction: simple explanations without sacrificing technical depth.
- Shared Python core plus specialization pathways: games, backend, data, AI, automation, bots, desktop, networking and cybersecurity.
- Duolingo-inspired short lessons and interactive exercises: choice, code-token assembly, fill-in, output prediction, ordering and error correction.
- Placement tests let learners skip already-mastered material; only verified competencies are skipped.
- Offline-first progress and settings.

## Current repository status
The repository contains the Android project skeleton and initial domain/data foundation. It is not yet a finished learning app and does not yet contain a complete curriculum or Python execution runtime.

Implemented:
- Kotlin/Compose Android bootstrap.
- Course, module, lesson, lesson-block and exercise models.
- Deterministic answer checking for structured exercise types.
- Placement-assessment evaluator with competency thresholds.
- Room entities/DAO and progress repository.
- DataStore preferences for specialization, theme, font scale and reminders.
- Starter sample lessons and curriculum authoring standards.
- GitHub Actions workflow for unit tests and debug APK build.

Not yet implemented:
- Designed product UI and navigation.
- Complete authored and reviewed course content.
- Full placement-test content and recommendation flow.
- Python editor and safe code execution.
- Signed production APK and physical-device validation.

## Build
Requirements: JDK 17, Android SDK platform 35, Gradle 8.11.1.

```bash
gradle testDebugUnitTest
gradle assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Documentation
- [Architecture](docs/ARCHITECTURE.md)
- [Lesson authoring standard](docs/CONTENT_STANDARD.md)
- [Curriculum and competency map](docs/CURRICULUM_BLUEPRINT.md)
- [Development roadmap](docs/ROADMAP.md)

Work directly on `main` in small, verifiable commits. A feature is complete only after implementation and relevant tests; APK compilation alone does not mean the product is ready.
