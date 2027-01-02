# Architecture foundation

## Product boundaries
PythonLearning is a native Android learning application. The first implementation is offline-first. Visual design is intentionally deferred until the contracts below are reviewed.

## Layers
- Presentation: Jetpack Compose screens, navigation and state holders. No business rules inside composables.
- Domain: Kotlin models and deterministic use cases. No Android dependencies.
- Data: Room for progress and attempt history; DataStore for user preferences; bundled course content.
- Content: structured lesson blocks and typed exercises, independent of UI rendering.

Dependency direction: presentation -> domain; data -> domain contracts. Domain must not depend on Android, Compose, Room or DataStore.

## Curriculum and exercise model
Specialization -> Course -> Module -> Lesson. Lesson blocks represent explanations, code examples, key points and common mistakes. Exercises support single/multiple choice, code-token assembly, fill blanks, output prediction, ordering, error correction and free-code tasks.

## Answer checking
AnswerChecker is pure Kotlin. It checks deterministic exercise types. Free-code tasks must use executable tests or a defined runtime; string similarity must never be represented as proof of correctness.

## Persistence
Room stores lesson progress and attempt history. DataStore stores selected specialization, theme ID, font scale and reminder preference. Bundled content is the source of truth; progress references stable content IDs.

## Python runtime boundary
Arbitrary Python execution is not part of this foundation. Before enabling it, threat-model an isolated runtime, filesystem/network/process restrictions, resource quotas, cancellation and test execution. Never run learner code with unrestricted app privileges.

## UI requirements for the next phase
Edge-to-edge aware, vertical scrolling, no fixed screen-height assumptions, support 360 dp width and large font scale. Code blocks may scroll horizontally inside their own container; the whole page must not.

## Testing
Domain grading rules use JVM unit tests. Room DAO/instrumentation tests and Compose UI tests are added with their respective implementations. CI runs unit tests and builds a debug APK on every push to main.
