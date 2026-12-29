# Content Quality & Review Policy

**Last Updated:** 2026-12-29

## 1. Eight-Step Governance Pipeline

1. **Official Source Mapping:** Record official notice/syllabus URL, edition, access date, publication date, and usage rights.
2. **AI Drafting (Optional, Provider-Independent):** Store outputs strictly as `DRAFT` with drafting tool/model metadata. Never treat AI drafts as verified facts.
3. **Automated Deterministic Validation:** Run `tools/content_validator.py` for schema, ID uniqueness, option explanations, references, duplicates, license tags, and declared math checks. Automation never silently mutates answer keys.
4. **Independent AI Audit:** Check factual consistency, ambiguity, multiple-correct risk, distractor plausibility, translation accuracy, and similarity risk. Record as `AI_AUDITED` (still **not** academically verified).
5. **Qualified Subject-Expert Review:** High-risk scientific/technical/legal items and answer keys require human subject-expert review before `EXPERT_REVIEWED` / `APPROVED`. Never fabricate reviewer names, qualifications, or dates.
6. **Student Feedback & Item Analysis:** Offline-queued dispute reporting (`content_disputes`) tracks wrong answers, ambiguity, typos, translation issues, outdated syllabus refs, and diagram defects. Small samples are flagged for human review — never auto-deleted or auto-rekeyed.
7. **9-State Approval Lifecycle:**
   - `DRAFT` → `AI_AUDITED` → `EXPERT_REVIEW_PENDING` → `EXPERT_REVIEWED` → `APPROVED` → `PUBLISHED`
   - Exception states: `DEPRECATED`, `REJECTED`, `UNDER_DISPUTE`
8. **Production Packaging Gate:** `content_validator.py --production` refuses to package any item that is not `APPROVED`/`PUBLISHED` or lacks cleared commercial rights.

## 2. Translation Policy

- Concept and question IDs are language-independent.
- Each language (`en`, `hi`, `hinglish`, future regional languages) carries independent completeness and review status.
- Machine-translated items remain `DRAFT` until independently reviewed.
- A language must never be advertised as fully supported if only UI strings are translated.
