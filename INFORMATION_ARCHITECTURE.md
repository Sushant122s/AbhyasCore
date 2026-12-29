# Information Architecture — AbhyasCore v2

**Date:** 2026-12-29

## 1. Five Primary Bottom-Bar Destinations (Maximum 5)

| Tab | Label (EN / HI / Hinglish) | Clear Purpose |
| :--- | :--- | :--- |
| 1 | **Home** / होम / Home | Personalised daily dashboard: target, continue learning, today's plan, due revision, concise progress, recommended next. |
| 2 | **Learn** / सीखें / Padhein | Subject → Chapter → Concept structured offline learning with completion bars & resume. |
| 3 | **Practice** / अभ्यास / Practice | 6 intent-grouped practice flows + timed exam simulator (replaces flat 13-mode list). |
| 4 | **Revision** / दोहराएं / Revise | Priority **Due Today** queue, upcoming schedule, weak concept refresh, quick vault access. |
| 5 | **Profile** / प्रोफ़ाइल / Profile | Learner summary, daily study-time goal, and 4 cleanly categorized tool groups. |

## 2. Secondary Tools (Organized Inside Profile & Contextual Links)

### Group A — Progress & Insights
- Study Analytics (`Screen.Analytics`)
- Mistake Analysis (`Screen.Mistakes`)
- Weakness Dashboard (`Screen.Weakness`)
- Mock-Test & Practice History (`Screen.History`)

### Group B — Study Vault
- Flashcards & Formula Vault (`Screen.Vault`)
- Bookmarks (`Screen.Bookmarks`)
- Personal Notes (`Screen.Notes`)

### Group C — Exam & Content
- Exam Selection & Registry (`Screen.ExamSelector`) — 21 Indian exams
- Content Downloads & Pack Manager (`Screen.Packs`)
- Update Centre (`Screen.Updates`) — Content OTA vs App Binary separated
- Report Content Issue (`Screen.Dispute`)

### Group D — App & Data
- Offline Search (`Screen.Search`, also accessible via Search icon on Home & Learn!)
- Backup & Restore (`Screen.Backup`)
- Settings (`Screen.Settings`) — Language, dark/light theme, reading text size, quiz size, Wi-Fi-only downloads, daily study time, clear local data.

## 3. Navigation Flow Rules

- Zero dead-end screens — every secondary screen shows a clear back arrow and contextual next CTA.
- Maximum **2 taps** from Home to resume learning or start today's revision.
- Maximum **1 tap** from Home to open today's plan task or search.
- Practice & Mock Simulator hide the bottom navigation bar so exams stay calm and distraction-free.
