# Development roadmap

All work is committed directly to `main`, in small, reviewable increments. No feature branches.

## Foundation
- [x] Native Android project skeleton (Kotlin, Compose, Gradle).
- [x] Domain curriculum and exercise contracts.
- [x] Deterministic answer checker contract.
- [x] Room schema for lesson progress and attempt history.
- [x] DataStore preferences.
- [x] Starter lesson data.
- [x] Content authoring standard and architecture notes.
- [x] Curriculum and competency blueprint.
- [ ] Green CI: unit tests and debug APK build.

## Domain completion
- [ ] Repository wiring and dependency container.
- [ ] Placement-test persistence, versioning and missed-competency mapping.
- [ ] Unlock rules and stage progression use cases.
- [ ] Achievement and streak domain rules.
- [ ] Content validator for unique IDs, prerequisite graph, exercise keys and Python examples.

## Product UI
- [ ] Design tokens, typography and monochrome theme.
- [ ] Onboarding and specialization selection.
- [ ] Duolingo-inspired learning map and stage navigation.
- [ ] Lesson reader and code examples.
- [ ] Exercise UI: choices, token bank, ordering, fill blanks and output prediction.
- [ ] Placement tests and mastery/skip flow.
- [ ] Settings, achievements and progress.
- [ ] 360 dp width, edge-to-edge and large-font accessibility checks.

## Learning content
- [ ] Finalize core Python competency map.
- [ ] Author and validate first 10–15 complete beginner lessons.
- [ ] Author stage placement tests.
- [ ] Expand core through intermediate and advanced Python.
- [ ] Create complete specialization curricula and capstone projects.

## Runtime and release
- [ ] Python editor.
- [ ] Threat model for safe Python execution on Android.
- [ ] Constrained runtime and test runner after security review.
- [ ] Room instrumentation and Compose UI tests.
- [ ] Signed release pipeline using GitHub Actions Secrets.
- [ ] Publish signed release APK after physical-device testing.

## Definition of done
A feature is complete only when implemented, tested and documented. APK compilation alone does not establish product readiness.
