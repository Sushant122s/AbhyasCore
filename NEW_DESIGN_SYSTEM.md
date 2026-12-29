# New Design System — AbhyasCore v2 ("Calm Academic Studio")

**Date:** 2026-12-29  
**Module:** `:core:designsystem`  
**Design Goal:** Clean, serene, modern Indian exam-preparation companion — simplicity on the surface, powerful learning intelligence underneath. Original identity (no third-party branding copied).

## 1. Colour System (Restrained, High-Contrast Light & Dark)

| Role | Light Hex | Dark Hex | Usage |
| :--- | :--- | :--- | :--- |
| Primary (Deep Academic Teal) | `#0F5C6E` | `#74C9DA` | Primary CTA, active tab, key progress bars |
| Primary Soft Container | `#E3F1F4` | `#123C47` | Continue Learning highlight, selected chips |
| Background (Warm Off-White / Slate) | `#F7F9FA` | `#0F1417` | Screen canvas (low glare for long reading) |
| Surface (Card) | `#FFFFFF` | `#171F24` | Tonal elevated surfaces (minimal hairline borders) |
| Surface Subtle | `#EFF3F5` | `#202B31` | Grouped rows, input backgrounds, empty icon wells |
| Ink Primary | `#132026` | `#E8F0F2` | Headings, body text (Devanagari & Latin crisp) |
| Ink Secondary | `#52646D` | `#A2B4BC` | Supporting captions & metadata |
| Success (Recall Green) | `#1B7A43` / bg `#E6F5EC` | `#6CD497` / bg `#143524` | Correct answers, completed chapters |
| Attention (Soft Amber) | `#9A5B00` / bg `#FFF6E6` | `#F5BE6B` / bg `#3A2A10` | Due revisions, weak hints, gentle draft note |
| Error (Muted Crimson) | `#B42318` / bg `#FDECEC` | `#F58C84` / bg `#3C1A18` | Incorrect answers, destructive actions |
| Subject Accent — Quant | `#0F5C6E` (Teal) | `#74C9DA` | Quantitative Aptitude card icon/tint |
| Subject Accent — Polity | `#5B4B8A` (Indigo) | `#B8AAE6` | Indian Polity card icon/tint |
| Subject Accent — Science / General | `#2E7D5B` (Sage) | `#83CFA9` | Future Biology/Chemistry/Physics/GA packs |

## 2. Spacing, Radius & Touch-Target Tokens (`AbhyasSpacing`, `AbhyasRadius`)

- **Spacing:** `xxs = 4dp`, `xs = 8dp`, `sm = 12dp`, `md = 16dp`, `lg = 20dp`, `xl = 24dp`, `xxl = 32dp`.
- **Corner Radius:** `chip = 20dp`, `small = 12dp`, `card = 16dp`, `hero = 20dp`, `sheet = 24dp`.
- **Touch Targets:** Minimum `48dp × 48dp` on every interactive button, chip, icon button, and row.
- **Borders:** Prefer subtle tonal elevation or `0.5.dp` hairline (`outlineVariant.copy(alpha = 0.45f)`) instead of heavy `1–2.dp` boxes.
- **Max Content Width:** `680.dp` centered on large phones/tablets (`840dp+`) to preserve optimal reading line length.

## 3. Typography (Devanagari + Latin Balanced)

- **Display / Greeting:** `24.sp` / `30.sp` Bold
- **Headline:** `20.sp` / `26.sp` SemiBold
- **Section Title:** `17.sp` / `24.sp` SemiBold
- **Card Title:** `15.5.sp` / `22.sp` SemiBold
- **Body Reading:** `15.5.sp` / `25.sp` (generous line height for crisp Hindi matras & long explanations; user-scalable 85%–140%)
- **Caption / Meta:** `12.5.sp` / `18.sp` Medium (never tiny `<11sp` labels!)

## 4. Reusable Components

- `AbhyasResponsiveColumn` (width-constrained centered scrolling container for phones & tablets)
- `HeroActionCard` (soft-tinted focal card with single prominent CTA)
- `SubjectCard` (distinct subject icon well + progress bar + chapters/concepts count + resume action)
- `StudyPlanRow` (clean numbered task row with duration, reason, and single chevron)
- `GroupedMenuSection` (iOS/M3-style grouped list container with hairline dividers)
- `GentleDraftNotice` (compact unobtrusive disclosure chip/footer — honest without screaming!)
- `CleanMetricPill` (compact label+value without heavy nested cards)
- `CompactProgressBar` (rounded `6.dp` indicator)
- `GuidedEmptyState` (friendly icon well, clear title, concise reason, single next-step button)
- `IntentActionCard` (Practice intent grouping card with icon, clear student-goal title, 1-line description)
- `FeedbackChipRow` (student adaptive feedback actions)
