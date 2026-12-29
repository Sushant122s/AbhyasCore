# Data Dictionary — AbhyasCore

**Last Updated:** 2026-12-29

| Field / Enum | Values / Format | Semantics |
| :--- | :--- | :--- |
| `*_id` | Stable slug or UUID v4 (e.g., `ssc_cgl_t1_pct_001`) | Never recycled; independent of language or display order |
| `option_id` | `A`, `B`, `C`, `D` (or stable key) | Bound to meaning, never array position; safe under option shuffling |
| `LanguageCode` | `en`, `hi`, `hinglish` (extensible: `bn`, `mr`, `gu`, `ta`, `te`, `kn`, `ml`, `pa`, `or`, `as`) | UI + content tracked independently |
| `ApprovalStatus` | `DRAFT`, `AI_AUDITED`, `EXPERT_REVIEW_PENDING`, `EXPERT_REVIEWED`, `APPROVED`, `PUBLISHED`, `DEPRECATED`, `REJECTED`, `UNDER_DISPUTE` | Never collapsed into a single `verified` boolean |
| `VerificationStatus` | `VERIFIED_OFFICIAL`, `NEEDS_VERIFICATION`, `STALE`, `EXPIRED` | Applied to time-sensitive exam rules & notices |
| `QuestionArchetype` | `DIRECT_FACTUAL`, `CONCEPTUAL`, `APPLICATION`, `STATEMENT_BASED`, `CORRECT_STATEMENT`, `INCORRECT_STATEMENT`, `MATCH_FOLLOWING`, `ASSERTION_REASON`, `DIAGRAM_BASED`, `TABLE_BASED`, `COMPARISON`, `CASE_BASED`, `MULTI_CONCEPT`, `NUMERICAL`, `FORMULA_BASED`, `DATA_INTERPRETATION`, `SEQUENCE_ORDER`, `EXAM_SPECIFIC` | Not every concept must use every archetype |
| `DifficultyLevel` | `1` Foundation, `2` Basic, `3` Conceptual, `4` Application, `5` Exam Trap, `6` Advanced Mixed | Configurable per exam |
| `MistakeCategory` | `CONCEPTUAL_MISUNDERSTANDING`, `FACT_FORGOTTEN`, `TERMINOLOGY_CONFUSION`, `SIMILAR_CONCEPT_CONFUSION`, `CALCULATION_ERROR`, `FORMULA_SELECTION_ERROR`, `MISREAD_NEGATION`, `EXAM_TRAP`, `GUESSING`, `TIME_PRESSURE`, `CARELESS_MISTAKE`, `UNKNOWN` | `UNKNOWN` is used honestly when evidence is insufficient |
| `RecallRating` | `REMEMBERED`, `PARTIALLY_REMEMBERED`, `FORGOTTEN` | Drives adaptive Day 1/3/7/14/30 revision intervals |
| `TestSessionStatus` | `IN_PROGRESS`, `COMPLETED`, `INTERRUPTED`, `ABANDONED` | Prevents silent auto-submit on recoverable interruptions |
| `ConfidenceLevel` | `LOW`, `MEDIUM`, `HIGH`, `NOT_PROVIDED` | Optional learner self-report; never mandatory |
| `LicenseStatus` | `ORIGINAL_AUTHORED`, `PUBLIC_DOMAIN_VERIFIED`, `LICENSED_COMMERCIAL`, `UNRESOLVED_BLOCKED` | `UNRESOLVED_BLOCKED` cannot enter production packs |
| `source_date` / `valid_from` / `valid_until` / `last_verified_at` | ISO-8601 `YYYY-MM-DD` | Enables automatic staleness warnings |
| `duplicate_fingerprint` | SHA-256 prefix of normalized question body + sorted options | Flags exact and near-duplicate questions |
