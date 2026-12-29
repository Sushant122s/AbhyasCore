# Known Limitations

**Last Updated:** 2026-12-29

1. **Cloud CI & APK Build Not Yet Executed:** No GitHub repository exists for this project yet; founder approval is required before creating one and pushing. Local Windows host lacks Android SDK and has ~359 MB free RAM, so Gradle compilation, Kotlin unit tests, Android Lint, and APK outputs are currently `NOT RUN` / `BLOCKED`.
2. **Draft Content Only:** The bundled SSC CGL Tier-I vertical slice (24 concepts, 160 questions) is **original draft/demonstration content** (`DRAFT`, `expertReviewStatus = PENDING`). It has **not** been reviewed by qualified subject experts and must NOT be marketed as exam-verified or production-approved.
3. **Partial Hindi/Hinglish Content Coverage:** App UI labels, terminology glossary, and key concepts support English/Hindi/Hinglish switching, while full prose translations of all 160 question bodies/explanations remain English-first with Hindi/Hinglish titles/terms/summaries until verified translators review them.
4. **Live OTA & Signing Not Provisioned:** No remote manifest server URL, production ECDSA/Ed25519 manifest signing keypair, or permanent Android release keystore is configured. OTA signature verification fails closed until provisioned.
5. **Single Vertical Slice Populated:** All 21 target examinations exist in the extensible registry (`exams.json`), but only `ssc_cgl_t1` has draft learning content; all other exams honestly show `0` concepts/questions and `NEEDS_VERIFICATION` where official notices were not yet re-checked.
6. **Physical Device & Accessibility Audit Pending:** No physical Android phone or emulator run has been performed yet; TalkBack, font scaling, low-RAM startup, and Airplane Mode field testing are scheduled for Phase 9.
7. **TTS Offline Voices:** Text-to-speech delegates to Android's built-in `TextToSpeech` engine and gracefully reports unavailable offline voices; availability varies by device vendor and OS.
8. **Legal Review Pending:** DPDP Act 2023 / Rules 2025, Copyright Act 1957, and trademark checks for working name `AbhyasCore` require qualified legal review prior to public release.
