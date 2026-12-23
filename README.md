# Exam Sovereign AI

Personal exam-preparation Android app (package `com.examsov.ultimate`).

## Status of this repository (Phase 1, v0.1)

| Area | Status |
|---|---|
| Android app (Kotlin, Compose, Material 3, Room, Navigation) | Implemented. Built by GitHub Actions. |
| Exam projects (multiple, independent, local persistence) | Implemented |
| Import PDF (text layer, page by page), TXT, DOCX, PPTX, HTML, CSV, URL, pasted text | Implemented. No OCR. |
| Deterministic question extraction (MCQ, answers, answer keys, explanations, page refs) | Implemented, unit tested (`QuestionExtractorTest`) |
| Duplicate flagging, bookmarks, wrong-answer tracking | Implemented |
| Mock tests (timed or untimed, revision pool of wrong answers) | Implemented |
| Text-to-speech (Android TTS, EN/HI, speeds 0.5x-2x, pause/resume/next/previous) | Implemented. Needs the device voice installed. No background service yet. |
| Hindi / English interface | Implemented |
| Coverage dashboard (from your own data, numerator/denominator shown) | Basic |
| Project export (JSON) | Implemented. Import not yet. |
| Exam / syllabus auto-discovery | NOT implemented (needs backend) |
| AI explanations, question generation, translation, RAG | NOT implemented (needs backend) |
| Python FastAPI backend, n8n workflows | NOT implemented (planned phases) |
| Cloud backup, OCR | NOT implemented |

Nothing marked NOT implemented is faked in the app.

## Build

Pushes to `main` run `.github/workflows/android-build.yml`: unit tests, debug APK, and a GitHub Release with `EXAM-SOVEREIGN-AI.apk`.
Optional signed release: add secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

Local: Android Studio (JDK 17) open the folder and run `app`.
