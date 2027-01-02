# Development roadmap

All changes are committed directly to `main`, in small, verifiable increments.

## Foundation
- [x] Native Android project skeleton (Kotlin, Compose, Gradle).
- [x] Domain curriculum and exercise contracts.
- [x] Deterministic answer checker for structured exercises.
- [x] Room schema for lesson progress and exercise attempt history.
- [x] DataStore preferences.
- [x] Starter lesson data and content authoring standard.
- [x] Curriculum and competency blueprint.
- [x] GitHub Actions unit-test and debug APK pipeline.

## Domain completion
- [x] Repository connected to app screens.
- [x] Lesson unlock rules and prerequisite progression.
- [x] Achievement catalogue and unlock evaluator.
- [x] Daily activity, current/best streak and study-time aggregation.
- [x] Content validator for IDs, prerequisites and exercise answer integrity.
- [x] Starter placement evaluator and competency-to-lesson mapping.
- [ ] Placement result history, assessment versioning and review of missed topics.
- [ ] Broader automated tests for Room migrations and repository transactions.

## Product UI
- [x] Monochrome default theme and alternate slate palette.
- [x] Responsive scroll-based learning map and stage/lesson status.
- [x] Lesson reader with explanations, code examples and common mistakes.
- [x] Initial exercise UI for choices, code-token text assembly and output prediction.
- [x] Placement test with topic-level skip flow.
- [x] Statistics, achievements and settings screens.
- [x] Font scaling preference and persisted specialization selection.
- [x] First-launch specialization onboarding and persisted direction selection.
- [x] Starter lesson sequence for each specialization after shared Python foundations.
- [ ] Complete visual learning maps for every specialization.
- [ ] Full interactive token bank, ordering and fill-in-the-blank exercise controls.
- [ ] Validate 360 dp width, edge-to-edge insets, landscape and large system fonts on devices.

## Learning content
- [x] Six first-step lessons covering programming basics, print, variables, types, arithmetic and conditions.
- [x] Five additional shared lessons covering loops, lists, dictionaries/sets, functions and exceptions (11 lessons total).
- [ ] Add modules, files, OOP and a broader set of beginner exercises.
- [ ] Expand through intermediate and advanced Python.
- [x] Add ordered starter curricula with practical examples for all ten directions.
- [x] Expand the game-development starter path with Pygame window/event loop, sprites and frame-independent movement.
- [ ] Expand every specialization into a full professional path with projects and capstones.

## Runtime and release
- [ ] Python editor.
- [ ] Threat model and security review for on-device Python execution.
- [ ] Constrained runtime and test runner; do not grade free-code by string comparison.
- [ ] Room instrumentation and Compose UI tests.
- [ ] Signed release pipeline using GitHub Actions Secrets.
- [ ] Physical-device validation and signed APK publication in GitHub Releases.

## Definition of done
A feature is complete only when implemented, tested and documented. APK compilation alone does not establish product readiness.
