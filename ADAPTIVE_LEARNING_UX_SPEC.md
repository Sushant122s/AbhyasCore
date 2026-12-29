# Adaptive Learning UX Specification — AbhyasCore v2

**Date:** 2026-12-29  
**Engine:** `:domain:engines/AdaptiveRecommendationEngine.kt` (100% pure Kotlin/JVM, offline-first, deterministic, zero paid API dependency)

## 1. Inputs Considered (Real Local Data Only)

1. **Answer correctness** (`attempts.isCorrect`)
2. **Repeated mistakes** (`concept_progress.repeatedMistakeCount`, unresolved `mistakes`)
3. **Concept mastery estimates** (`concept_progress.masteryScore`, `masteryLevel`)
4. **Unseen-question performance** (`attempts.isUnseen`)
5. **Revision schedule & recall history** (`revision_schedules.dueAt`, `lastRecallRating`)
6. **Available daily study time** (`preferences.dailyStudyMinutes`: `15 / 30 / 45 / 60 / 90` min)
7. **Self-reported confidence** (`attempts.confidenceLevel`: LOW / MEDIUM / HIGH)
8. **Student feedback signals** (stored offline in DataStore):
   - Marked **Confusing** (`confusingConceptIds`)
   - Requested **Simpler explanation** (`simplerExplanationConceptIds`)
   - Requested **Another example** (`moreExamplesConceptIds`)
   - Reported **Too difficult** (`tooHardConceptIds`)
   - Reported **Too easy** (`tooEasyConceptIds`)
   - Reported wrong answer / wrong explanation (`content_disputes` in Room)

## 2. Outputs Generated (Always With Understandable Reasons)

1. **Today's Personalised Study Plan** (`List<StudyPlanTask>` fitted to `dailyStudyMinutes`, typically 2–3 focused tasks):
   - Prioritises due revisions → confusing / repeated-mistake concepts → weak foundational prerequisites → resume next unread concept → unseen-question transfer practice.
   - Each task includes: `title`, `subtitle`, `reason` (e.g., `"You missed 2 questions here recently"` or `"Marked confusing — review core idea first"`), `estimatedMinutes`, `actionType`, `targetId`.
2. **Continue Learning Target**: Exact next unread or last-opened concept (honest fallback to first concept when starting fresh).
3. **Difficulty Adjustment Guidance**:
   - Increases challenge when accuracy ≥ 80% on unseen items OR learner taps **Too easy**.
   - Lowers difficulty / routes to prerequisite foundational explanation when repeated mistakes ≥ 2, unseen accuracy < 50%, OR learner taps **Too hard / Confusing**.
4. **Simpler Explanation Mode on Concept Detail**: When the student taps **Simpler explanation** or **More examples**, the screen reveals a calm step-by-step plain-language breakdown & analogy/worked hint derived locally from the concept's stored fields (zero AI hallucination, zero network needed) and clearly notes if draft content awaits expert review.

## 3. Honesty & Safety Guardrails

- Never claims AI recommendations or draft explanations are guaranteed correct.
- Never silently changes the student's active exam or daily study-time goal.
- Works 100% offline using deterministic local rules.
- Future optional AI explanation enrichment remains cleanly behind `ContentDraftProvider` (provider-independent, zero mandatory paid API).
