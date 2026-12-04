# Risk Register — Cashless Offline NFC

*Version 0.2 · Review at every weekly meeting*

**Rating:** Probability × Impact → LOW / MEDIUM / HIGH, using the course matrix (e.g. Medium × High = HIGH, Low × High = MEDIUM, High × Low = MEDIUM). Address HIGH risks first (R-01, R-02, R-04, R-05, R-06, R-13).

| ID | Risk (uncertain event) | Probability | Impact | Rating | Response / mitigation | Owner |
|---|---|---|---|---|---|---|
| R-01 | The Samsung A12 cannot read/write the chosen chip | Medium | High | **HIGH** | Use NTAG215 (not MIFARE Classic); confirm NFC in settings and test with NXP TagInfo in week 1, before coding | Roberto |
| R-02 | A guest edits the balance with a generic NFC app | High | High | **HIGH** | Signature (MAC) with secret event key + chip UID (**implemented**, tests T-06 pass); tag write password (planned); the event passphrase is set by the organizer in Settings (**implemented**); a warning is shown while the public demo passphrase is in use | Roberto |
| R-03 | A guest saves and restores old wristband content to reuse credit | Low | High | **MEDIUM** | Transaction counter + local logs to detect it after the event; documented as residual risk; DESFire in future version | Roberto |
| R-04 | Wristband removed during a write → corrupted balance | High | High | **HIGH** | Two-slot write + re-read verification + no double charge on retry (**implemented**, tests T-07 pass) | Roberto |
| R-05 | Development time is short (end of January) and the deadline is missed | High | High | **HIGH** | MoSCoW: build MUST first; SHOULD only if time remains; Christmas holidays as buffer; weekly planned-vs-actual check | Emanuele |
| R-06 | One team member is absent for a period (only 2 people) | Medium | High | **HIGH** | Everything on GitHub; each one reviews the other's code; both can build and run the app | Both |
| R-07 | Skill gap on Android/NFC | Medium | Medium | **MEDIUM** | Roberto builds the NFC core first with a simple API; Emanuele starts from the read-only Kiosk mode; pair programming sessions | Roberto |
| R-08 | No real organizer available for the interview | Medium | Medium | **MEDIUM** | Contact 2–3 local festival committees early; fallback: simulated interview (role-play) | Emanuele |
| R-09 | Scope creep (e.g. "add a live online dashboard") | Medium | Medium | **MEDIUM** | Change request process: assess impact on scope, time, cost, quality before accepting | Emanuele |
| R-10 | Lost wristband: guest loses the credit (cannot be blocked) | High | Low | **MEDIUM** | Accepted limit (out of scope); inform guests with a sign at the entrance; keep top-ups small (FR-09) | Organizer |
| R-11 | Phone battery runs out at a stand during the event | Medium | Medium | **MEDIUM** | Operational advice: power banks for each stand; app keeps the screen usable with low power | Organizer |
| R-12 | Test wristbands arrive late | Medium | Medium | **MEDIUM** | Order in the first week of December; start with cheap NFC stickers of the same chip | Emanuele |
| R-13 | Only one Android phone with NFC: if it breaks or is forgotten, we cannot test or demo | Medium | High | **HIGH** | Borrow a second Android phone with NFC; record a demo video as backup; keep the APK in the repo | Both |
| R-14 | The teacher asks to see an iPhone version (most guests have iPhones) | Low | Medium | **LOW** | Explain the constraint (Mac + paid Apple account); iOS stays out of scope for v1 | Both |

## Constraints, assumptions, risks and issues

| Type | Example in our project |
|---|---|
| **Constraint** (known limit) | 2 students, development by the end of January, budget < €50, one Android phone |
| **Assumption** (unverified belief) | The Samsung A12 supports NTAG215 |
| **Risk** (may happen) | R-01: the phone cannot read the chip |
| **Issue** (already happened) | Our iPhones cannot be used for development → we switched to the Samsung A12 (record future issues as GitHub Issues with label `issue`) |
