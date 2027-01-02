# Development roadmap

The integration branch is main only. Commit directly to main in small, reviewable changes. Do not create feature branches.

## Foundation
- [x] Native Android project skeleton (Kotlin, Compose, Gradle).
- [x] Domain curriculum and exercise contracts.
- [x] Deterministic answer checker.
- [x] Room schema for lesson progress and attempt history.
- [x] DataStore preferences.
- [x] Starter lesson data.
- [x] Content authoring standard and architecture notes.
- [x] GitHub Actions test/build workflow.
- [ ] First CI run green and verified.

## Next: product UI and design
- [ ] Design tokens and typography.
- [ ] Onboarding and specialization selection.
- [ ] Duolingo-inspired learning map and stage navigation.
- [ ] Lesson reader and code examples.
- [ ] Exercise interaction patterns (choice, token bank, ordering, fill blank, output prediction).
- [ ] Placement test and mastery/skip rules.
- [ ] Settings, achievements and progress.
- [ ] 360 dp and large-font accessibility checks.

## Learning content
- [ ] Finalize core Python curriculum and competency map.
- [ ] Author and validate first 10-15 complete beginner lessons.
- [ ] Build stage assessments and placement tests.
- [ ] Expand core course through intermediate and advanced Python.
- [ ] Create complete specialization curricula and capstone projects.
- [ ] Add content validation for IDs, prerequisites, answer keys and references.

## Runtime and release
- [ ] Implement repository layer and Room migrations.
- [ ] Add Python editor.
- [ ] Research and threat-model safe Python execution on Android.
- [ ] Implement constrained execution and test runner after security review.
- [ ] Add UI/instrumentation and offline tests.
- [ ] Add signed release pipeline using GitHub Actions Secrets.
- [ ] Publish signed APKs after physical-device testing.

## Definition of done
A feature is complete only when implemented, tested and documented as needed. APK compilation alone does not establish product readiness.
