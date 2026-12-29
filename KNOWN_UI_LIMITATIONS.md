# Known UI & UX Limitations — AbhyasCore v2

**Last Updated:** 2026-12-29

1. **Physical Device Verification Pending:** Automated Compose UI tests ran under Robolectric (SDK 35). Real-device visual polish (status bar insets, keyboard resize, font scaling at 140%–200%, TalkBack focus order, OEM Hindi fonts, low-RAM smoothness) has **not** yet been verified on an Android phone.
2. **Draft Content Only:** All 24 concepts & 160 questions (`SSC CGL Tier-I`) remain `DRAFT` / `PENDING` expert review, honestly disclosed via `GentleDraftNotice`.
3. **Partial Hindi/Hinglish Body Translations:** Navigation, Home dashboard, headings, and terminology glossary switch cleanly between English, Hindi, and Hinglish. However, full prose translations of all 160 question stems and detailed explanations remain English-first with an honest fallback note until human translators review them.
4. **Live Usability Study Not Run:** Real-student timing metrics ("time to find today's task", "first-time navigation success rate" with 15–20 aspirants) are planned in `PRODUCT_VALIDATION_PLAN.md` and have **not** been measured yet.
5. **Minor Remaining Warnings:** Android Lint reported `0` errors and `52` warnings (`45 GradleDependency` + `6 AndroidGradlePluginVersion` upgrade notices + `1 DataExtractionRules` advisory). Five harmless `Icons.Outlined.*` AutoMirrored deprecation compiler warnings remain (`MenuBook`, `VolumeUp`, `TrendingUp`).
6. **Simpler Explanation Mode Scope:** Tapping **Simpler view** or **More examples** uses locally stored `basicExplanation` / `quickRecap` / `formulaSummary` fields — no live AI rewriting is wired (by design, to keep offline operation free and avoid unverified AI claims).
7. **Sectional Timer Lock UI:** `ExamEngine.canNavigateToSection()` enforces locked sectional timing rules at the domain level; the Compose `MockSimulatorScreen` currently uses a unified quick-practice session timer and does not yet render a full 4×15 min locked CBT section switcher or NEET OMR bubble-sheet grid.
8. **Remaining 19 Exams:** Appear cleanly inside the Exam Selector with honest `"Content pack coming later"` messaging and guided empty states; no content packs exist for them yet.
