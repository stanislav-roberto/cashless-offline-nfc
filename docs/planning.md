# Project Plan — Cashless Offline NFC

*Draft v0.2 · Ideation by December 2026, development by the end of January 2027. Final version after the SRS (mid-December).*

## 1. Work Breakdown Structure (WBS)

Deliverable-oriented, 100% rule: every piece of work in the project is in one of these packages.

```
CASHLESS OFFLINE NFC
├── 1.0 PROJECT MANAGEMENT
│   ├── 1.1 Project idea & charter
│   ├── 1.2 Feasibility report
│   ├── 1.3 WBS, RACI, Gantt, budget
│   ├── 1.4 Risk register (updated weekly)
│   └── 1.5 Status updates & change requests
├── 2.0 REQUIREMENTS
│   ├── 2.1 Organizer interview (elicitation)
│   ├── 2.2 SRS (FR, NFR, use cases, acceptance criteria)
│   └── 2.3 SRS validation with stakeholder + peer review
├── 3.0 DESIGN
│   ├── 3.1 Wristband data format & security (MAC, two-slot write)
│   ├── 3.2 UI mockups (Top-up, Pay, Kiosk, Settings)
│   └── 3.3 Local log structure & CSV format
├── 4.0 IMPLEMENTATION
│   ├── 4.1 NFC core module (read, verify, write, re-read)
│   ├── 4.2 Top-up mode
│   ├── 4.3 Pay mode
│   ├── 4.4 Kiosk mode
│   ├── 4.5 Settings & organizer PIN
│   └── 4.6 Transaction log & CSV export
├── 5.0 TESTING
│   ├── 5.1 Test plan & test cases (T-01 … T-09)
│   ├── 5.2 Functional tests
│   ├── 5.3 Offline, performance, tampering & interruption tests
│   └── 5.4 Usability test with 5 users + simulated festival
└── 6.0 DELIVERY & CLOSURE
    ├── 6.1 User guide (1–2 pages)
    ├── 6.2 Final presentation & live demo
    └── 6.3 Lessons learned
```

## 2. RACI matrix

**R** = Responsible (does it) · **A** = Accountable (owns the result, one per row) · **C** = Consulted · **I** = Informed

| Work package | Roberto | Emanuele | Teacher | Organizer |
|---|:---:|:---:|:---:|:---:|
| 1.1 Project idea & charter | R | A/R | C | I |
| 1.2 Feasibility report | A/R | R | I | — |
| 1.3 WBS, RACI, Gantt, budget | C | A/R | I | — |
| 1.4 Risk register | R | A/R | I | — |
| 1.5 Status updates & change requests | C | A/R | I | I |
| 2.1 Organizer interview | R | A/R | — | C |
| 2.2 SRS | R | A/R | C | C |
| 2.3 SRS validation | R | A/R | C | C |
| 3.1 Wristband data format & security | A/R | C | — | — |
| 3.2 UI mockups | C | A/R | — | C |
| 3.3 Log structure & CSV | C | A/R | — | I |
| 4.1 NFC core module | A/R | C | — | — |
| 4.2 Top-up mode | A/R | C | — | — |
| 4.3 Pay mode | A/R | C | — | — |
| 4.4 Kiosk mode | C | A/R | — | — |
| 4.5 Settings & PIN | C | A/R | — | — |
| 4.6 Transaction log & CSV | C | A/R | — | — |
| 5.1 Test plan & cases | C | A/R | — | — |
| 5.2–5.3 Test execution | R | A/R | — | — |
| 5.4 Usability test & simulation | R | A/R | I | C |
| 6.1 User guide | C | A/R | — | I |
| 6.2 Final presentation & demo | R | R | A | I |
| 6.3 Lessons learned | R | A/R | I | — |

**Rule:** the person who writes the code does not test it alone — Emanuele tests Roberto's modules, Roberto reviews Emanuele's Pull Requests.

## 3. Activities, dependencies and effort

| ID | Activity | Depends on | Effort | Owner |
|---|---|---|---|---|
| A1 | Commit project-idea.md, check NFC on the Samsung A20 with TagInfo, order wristbands | — | 4 h | Both |
| A2 | Interview organizer | A1 | 3 h | Emanuele (+Roberto) |
| A3 | Charter + feasibility report | A1 | 5 h | Emanuele / Roberto |
| A4 | Pitch (45 s) rehearsal and delivery | A3 | 2 h | Both |
| A5 | NFC technical spike: read/write one tag from a test app | A1 | 5 h | Roberto |
| A6 | SRS v1 + peer review | A2 | 10 h | Emanuele (+Roberto) |
| A7 | Final WBS, Gantt, budget | A6 | 3 h | Emanuele |
| A8 | Data format & security design | A5 | 5 h | Roberto |
| A9 | UI mockups + quick test with 3 people | A6 | 5 h | Emanuele |
| A10 | NFC core module | A8 | 10 h | Roberto |
| A11 | Top-up + Pay modes | A10, A9 | 10 h | Roberto |
| A12 | Kiosk mode | A10, A9 | 5 h | Emanuele |
| A13 | Transaction log + CSV export | A10 | 6 h | Emanuele |
| A14 | Settings & PIN | A9, A10 | 4 h | Emanuele |
| A15 | Test plan & test cases | A6 | 5 h | Emanuele |
| A16 | Test execution + bug fixing | A11–A15 | 12 h | Both |
| A17 | Usability test + simulated festival | A16 | 4 h | Both |
| A18 | User guide, final slides, demo, lessons learned | A17 | 10 h | Both |

**Critical path:** A1 → A5 → A8 → A10 → A11 → A16 → A17 → A18. A delay on the NFC core (A10) delays the whole project, so it must be finished **before the Christmas holidays**.

### Resource capacity check

Shared activities are split in half. *Settings & PIN* (A14) was moved to Emanuele to balance the load.

| | Estimated effort | Available (≈ 9 h/week × 6.5 school weeks) | Load |
|---|---|---|---|
| Roberto | ≈ 53 h | ≈ 58 h | 91% — tight |
| Emanuele | ≈ 55 h | ≈ 58 h | 95% — tight |

The schedule is tight. The **Christmas holidays (24 Dec – 6 Jan) are the time reserve**: if the NFC core or the SRS is late, we use part of the holidays to recover. If we are still late in mid-January, SHOULD requirements are dropped (MoSCoW).

## 4. Gantt chart (draft)

GitHub renders this diagram automatically. A PNG copy is in `docs/gantt.png`.

```mermaid
gantt
    title Cashless Offline NFC — schedule v0.2 (Dec 2026 – Jan 2027)
    dateFormat YYYY-MM-DD
    axisFormat %d/%m

    section 1 Initiation
    Project idea, A20 NFC check, order tags :a1, 2026-11-30, 5d
    Organizer interview                     :a2, 2026-12-01, 7d
    Charter + feasibility                   :a3, 2026-12-01, 7d

    section 2 Requirements & planning
    SRS v1 + peer review                    :a6, 2026-12-07, 10d
    Final WBS, Gantt, budget                :a7, 2026-12-14, 4d
    Pitch                                   :a4, 2026-12-14, 5d
    M1 Proposal pitch                       :milestone, m1, 2026-12-18, 0d

    section 3 Design
    Data format & security                  :a8, 2026-12-07, 7d
    UI mockups                              :a9, 2026-12-07, 7d

    section 4 Implementation
    NFC technical spike                     :crit, a5, 2026-12-03, 5d
    NFC core module                         :crit, a10, 2026-12-14, 10d
    M2 NFC core working                     :milestone, m2, 2026-12-23, 0d
    Christmas holidays (time reserve)       :done, hol, 2026-12-24, 14d
    Top-up + Pay modes                      :crit, a11, 2027-01-07, 8d
    Kiosk mode                              :a12, 2027-01-07, 5d
    Transaction log + CSV                   :a13, 2027-01-07, 8d
    Settings & PIN                          :a14, 2027-01-11, 5d
    M3 First real payment                   :milestone, m3, 2027-01-11, 0d
    M4 Feature freeze                       :milestone, m4, 2027-01-15, 0d

    section 5 Testing
    Test plan & cases                       :a15, 2026-12-14, 7d
    Test execution + fixes                  :crit, a16, 2027-01-15, 7d
    Usability + simulated festival          :a17, 2027-01-22, 4d
    M5 Test report                          :milestone, m5, 2027-01-25, 0d

    section 6 Delivery
    Guide, slides, demo, lessons learned    :a18, 2027-01-22, 7d
    M6 Final demo                           :milestone, m6, 2027-01-29, 0d
```

## 5. Milestones

| ID | Milestone | Date (planned) | Evidence |
|---|---|---|---|
| M1 | Project proposal pitch | 18 Dec 2026 (before the holidays) | project-idea.md, charter, SRS v1, 45-s pitch |
| M2 | NFC core working | 23 Dec 2026 | a test app reads and writes a signed balance |
| M3 | First real payment on a wristband | 11 Jan 2027 | demo video in the repo |
| M4 | Feature freeze (all MUST done) | 15 Jan 2027 | closed Issues |
| M5 | Test report | 25 Jan 2027 | tests/report.md |
| M6 | Final demo | 29 Jan 2027 (to confirm) | live demo + slides |

## 6. Budget

| Item | Quantity | Unit cost (estimate) | Total |
|---|---|---|---|
| NTAG215 silicone wristbands (test set) | 20 | €1.00 | €20 |
| NTAG215 stickers/cards (spare, for tampering tests) | 20 | €0.40 | €8 |
| Samsung Galaxy A20 (test phone) | own device | €0 | €0 |
| Android Studio, GitHub, sideloaded APK | — | €0 | €0 |
| Printing (signs for the simulation, user guide) | — | — | €5 |
| **Contingency (≈ 20%)** | — | — | €7 |
| **TOTAL** | | | **€40** |

*For the organizer (not our cost):* a real festival with 1,000 guests would need about 1,000 wristbands; bulk NTAG215 silicone wristbands cost roughly €0.60–1.50 each, depending on model and quantity — check updated supplier quotes.

## 7. Communication plan

| Audience | Message | Channel | Frequency |
|---|---|---|---|
| Team (Roberto ↔ Emanuele) | Done / next / blockers | 10-min meeting in class + group chat | Weekly (Monday) |
| Team | Tasks, bugs, decisions | GitHub Issues & Pull Requests | Continuous |
| Teacher | Progress, approvals, change requests | GitHub repo + short status update in English | At each milestone |
| Organizer | Interview, validation of SRS, demo invitation | E-mail / meeting | December (interview), M6 (demo) |
| Class | Pitch and final demo | Presentation | M1, M6 |

### Status update template (30 seconds, in English)

> "This week we completed ___. We are on schedule / behind schedule because ___. Next week we will ___. Our main risk now is ___, and we are mitigating it by ___."
