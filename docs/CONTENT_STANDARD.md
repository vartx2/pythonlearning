# Lesson and curriculum authoring standard

## Teaching principles
1. Assume no prior programming knowledge unless prerequisites explicitly say otherwise.
2. Explain simply without losing technical accuracy.
3. Introduce every syntax element before asking the learner to use it.
4. Progress from intuition to syntax, worked example, guided practice and independent transfer.
5. Explain why code works, not only what to type.
6. Do not use unexplained advanced syntax in beginner examples.
7. Initial learner-facing content is Russian; Python keywords and identifiers remain exact.

## Required lesson structure
Every lesson needs a stable ID, title, goal, estimated time and prerequisites; motivation; plain-language explanation; exact syntax explanation including punctuation; complete code example and expected output; line-by-line explanation; safe experiment; common mistakes; feedback; recap and bridge to the next topic.

Include at least three varied exercises unless the lesson is explicitly conceptual.

## Exercise types
Single/multiple choice; assemble code from shuffled tokens; fill a missing token/expression; predict exact output; order code lines or algorithm steps; find and correct an error; free-code task with explicit test cases.

Token assembly uses accepted token sequences. Free-code tasks require executable tests. Never use fuzzy text comparison to claim code is correct.

## Progression and placement tests
Every new concept must be introduced before use. Prerequisites form an acyclic graph. A learner may skip a module only after passing its placement test. Assessments sample essential competencies; passing marks only covered objectives as mastered. Failed tests recommend lessons based on missed objectives. Keep attempt history and best score. Review older concepts using spaced repetition.

## Quality checklist
- [ ] Python syntax and expected outputs are correct.
- [ ] No unexplained syntax.
- [ ] One primary learning objective.
- [ ] Examples are deterministic.
- [ ] Distractors diagnose plausible misconceptions.
- [ ] Every exercise has useful feedback.
- [ ] IDs are stable and unique.
- [ ] Prerequisites exist and contain no cycles.
- [ ] Lesson and answer content is reviewed.
