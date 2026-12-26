# AI Usage Log — Appendix 2(b) (WIA2007 Sem. 1, 2026/2027)

> **Important (UM Academic Integrity Level 2 Policy):** Replace/update entries below with your team's actual prompts, testing evidence, and modifications before submitting your final report.

## Group Information
- **Group Name:** `<Insert Group Name>`
- **Course:** WIA2007 Mobile Application Development (Universiti Malaya)
- **Project:** UM Smart Library (Perpustakaan Utama)
- **Chosen SDG & Target:** `<Confirm SDG & Target with Lecturer / Appendix 1>`

## AI Tool Usage Entries

| # | Date | Member | AI Tool Used | Prompt / Purpose | How Output Was Tested, Verified & Modified |
| :- | :- | :- | :- | :- | :- |
| 1 | 2026-12-18 | Fachri Razali | Antigravity (Gemini) | Scaffold UM Smart Library Android Studio project (Java + XML + Navigation Component + Firebase + ZXing + Retrofit) with warm minimalist design system. | Reviewed all generated package layers (`ui`, `data/model`, `data/repository`, `utils`, `ai`); configured Firebase Console project and replaced `app/google-services.json`. |
| 2 | 2026-12-27 | Fachri Razali | Antigravity (Gemini) | Audit and fix edge cases: full-zone check-in rejection, missing user doc merge in transaction, live `roomLocks` availability listener, check-in history UI, Weekday/Weekend forecast curves, email verification, `firestore.rules`, `firestore.indexes.json`, dark mode (`values-night`), and string extraction. | Verified transaction read-before-write order in `CheckInRepository.java`; added `PeakHourForecasterTest.java`; reviewed Firestore security rules for owner-scoped reservations and `@siswa.um.edu.my` access. |
| 3 | `<YYYY-MM-DD>` | `<Member Name>` | `<Tool>` | `<Specific task/prompt>` | `<Tests run, bugs fixed, manual edits made>` |

## Declaration of Human Verification
We confirm that our team has reviewed, tested, understood, and takes full intellectual responsibility for the final code, architecture, NFR verification, and written report submitted for WIA2007.
