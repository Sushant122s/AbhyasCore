# Database Schema — Room (`2.7.2`) / SQLite

**Schema Version:** `1` (export enabled in `:core:database/schemas/`)  
**Database Name:** `abhyascore.db`

## Architectural Isolation Rule

The database explicitly divides tables into **two ownership zones**:
1. **Published Content & Registry Tables** (updated idempotently from verified packs; safe to upsert or replace by version).
2. **Student-Owned Tables** (never deleted or overwritten by content updates; append-only where auditable history matters).

## Zone 1: Exam Registry & Content Tables

- `exams` (`exam_id` PK, `official_name`, `category`, `format_type` [CBT/OMR/HYBRID], `description`, `active_version_id`)
- `exam_versions` (`version_id` PK, `exam_id`, `applicable_year`, `syllabus_version`, `config_version`, `source_title`, `source_url`, `source_date`, `valid_from`, `valid_until`, `last_verified_at`, `verification_status`, `stale_status`)
- `exam_rules` (`rule_id` PK, `version_id`, `section_id`, `section_name`, `question_count`, `max_marks`, `duration_minutes`, `marks_correct`, `marks_incorrect`, `marks_unattempted`, `sectional_timing_locked`, `allow_back_navigation`, `display_order`)
- `subjects` (`subject_id` PK, `exam_id`, `name_en`, `name_hi`, `name_hinglish`, `display_order`)
- `chapters` (`chapter_id` PK, `subject_id`, `name_en`, `name_hi`, `name_hinglish`, `display_order`, `syllabus_ref`)
- `topics` (`topic_id` PK, `chapter_id`, `name_en`, `name_hi`, `name_hinglish`, `display_order`)
- `concepts` (`concept_id` PK, `topic_id`, `chapter_id`, `subject_id`, `exam_id`, `title_en`, `title_hi`, `title_hinglish`, `learning_objective`, `difficulty_level`, `basic_explanation`, `detailed_explanation`, `analogy`, `important_facts_json`, `common_confusion`, `examiner_traps`, `exceptions`, `quick_recap`, `diagram_spec_json`, `table_spec_json`, `formula_summary`, `search_text`, `content_version`, `approval_status`, `ai_audit_status`, `expert_review_status`, `source_id`, `license_status`)
- `concept_prerequisites` (`concept_id`, `prerequisite_concept_id`, PK composite)
- `revision_cards` (`card_id` PK, `concept_id`, `prompt`, `answer`, `card_type` [FLASHCARD/FORMULA/EXCEPTION/TRAP], `language`, `approval_status`)
- `questions` (`question_id` PK, `concept_id`, `exam_id`, `subject_id`, `chapter_id`, `topic_id`, `archetype`, `difficulty_level`, `language`, `body_en`, `body_hi`, `body_hinglish`, `correct_option_id`, `correct_explanation`, `common_trap`, `numeric_answer`, `duplicate_fingerprint`, `content_version`, `approval_status`, `ai_audit_status`, `expert_review_status`, `reviewer_id`, `reviewed_at`, `source_id`, `license_status`, `dispute_status`, `search_text`, `is_high_risk`)
- `question_options` (`question_id`, `option_id`, `display_order`, `text_en`, `text_hi`, `text_hinglish`, `incorrect_explanation`, PK composite `(question_id, option_id)`) — **stable option IDs** independent of shuffle order!
- `terminology` (`term_id` PK, `term_en`, `term_hi`, `term_hinglish`, `definition`, `subject_area`, `language_review_status`)
- `sources` (`source_id` PK, `title`, `url`, `organization`, `publication_date`, `access_date`, `edition`, `license_type`, `commercial_ok`, `attribution_required`)
- `installed_packs` (`pack_id` PK, `exam_id`, `subject_id`, `version`, `schema_version`, `language`, `size_bytes`, `sha256`, `signature_status`, `installed_at`, `approval_status`, `previous_version`, `status`)

## Zone 2: Student-Owned Progress & History Tables (Preserved Across Pack Updates)

- `local_profiles` (`profile_id` PK, `display_name`, `preferred_language`, `active_exam_id`, `created_at`, `updated_at`)
- `attempts` (**append-only**, `attempt_id` PK, `profile_id`, `question_id`, `question_version`, `concept_id`, `exam_id`, `mode`, `selected_option_id`, `correct_option_id`, `is_correct`, `response_time_ms`, `confidence_level`, `mistake_category`, `is_unseen`, `session_id`, `attempted_at`)
- `bookmarks` (`bookmark_id` PK, `profile_id`, `target_type` [CONCEPT/QUESTION], `target_id`, `created_at`, unique `(profile_id, target_type, target_id)`)
- `notes` (`note_id` PK, `profile_id`, `concept_id`, `body`, `highlight_text`, `created_at`, `updated_at`)
- `mistakes` (`mistake_id` PK, `attempt_id`, `profile_id`, `question_id`, `concept_id`, `category`, `resolved`, `recorded_at`, `resolved_at`)
- `concept_progress` (`profile_id`, `concept_id`, `is_read`, `read_progress_pct`, `mastery_score`, `mastery_level`, `factor_breakdown_json`, `archetypes_attempted_json`, `distinct_days_count`, `unseen_accuracy_pct`, `last_7d_recall_pct`, `last_30d_recall_pct`, `repeated_mistake_count`, `updated_at`, PK composite)
- `revision_schedules` (`schedule_id` PK, `profile_id`, `target_type` [CONCEPT/QUESTION/CARD], `target_id`, `concept_id`, `interval_days`, `stage_index`, `due_at`, `last_reviewed_at`, `last_recall_rating`, `status`, unique `(profile_id, target_type, target_id)`)
- `revision_history` (**append-only**, `history_id` PK, `schedule_id`, `profile_id`, `target_id`, `recall_rating`, `previous_interval_days`, `next_interval_days`, `reviewed_at`)
- `test_sessions` (`session_id` PK, `profile_id`, `exam_id`, `exam_version_id`, `test_type` [SECTIONAL/FULL_MOCK/CHAPTER/TOPIC/MIXED/PRACTICE], `status` [IN_PROGRESS/COMPLETED/INTERRUPTED/ABANDONED], `current_section_index`, `current_question_index`, `remaining_seconds`, `section_remaining_seconds_json`, `started_at`, `updated_at`, `completed_at`)
- `test_questions` (`session_id`, `question_id`, `question_version`, `section_index`, `order_index`, `selected_option_id`, `marked_for_review`, `visited`, `time_spent_ms`, PK composite)
- `test_results` (`session_id` PK, `profile_id`, `exam_id`, `score`, `max_marks`, `correct_count`, `incorrect_count`, `unattempted_count`, `accuracy_pct`, `attempt_rate_pct`, `analysis_json`, `completed_at`)
- `download_tasks` (`task_id` PK, `pack_id`, `version`, `url`, `target_path`, `total_bytes`, `downloaded_bytes`, `sha256_expected`, `status`, `retry_count`, `error_message`, `updated_at`)
- `update_history` (`history_id` PK, `update_type` [CONTENT_PACK/APP_BINARY], `target_id`, `from_version`, `to_version`, `outcome`, `details`, `occurred_at`)
- `content_disputes` (`dispute_id` PK, `profile_id`, `target_type`, `target_id`, `content_version`, `issue_type`, `description`, `status`, `created_at`)

## Key Indexes

- `concepts(exam_id, subject_id, chapter_id)`
- `questions(concept_id, archetype, difficulty_level, approval_status)`
- `questions(duplicate_fingerprint)`
- `attempts(profile_id, concept_id, attempted_at)`
- `attempts(profile_id, question_id)`
- `revision_schedules(profile_id, status, due_at)`
- `test_sessions(profile_id, status, updated_at)`

## Migrations

Version `1` is the baseline schema. Every future schema bump MUST define an explicit Room `Migration(from, to)` and test progress preservation before shipping. `fallbackToDestructiveMigration()` is **forbidden** in production builds.
