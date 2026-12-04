# Work Breakdown Structure (WBS) — Cashless Offline NFC

*Version 1.0 · 4 Dec 2026 · Deliverable-oriented, 100% rule: every piece of work of the project is in exactly one work package. Owners follow the RACI in `planning.md`; effort is the team estimate.*

## 1. WBS tree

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
│   ├── 3.2 Screens (Cashier, Stand, Kiosk, Settings, Log)
│   └── 3.3 Local log structure & CSV format
├── 4.0 IMPLEMENTATION
│   ├── 4.1 NFC core module (read, verify, write, re-read)
│   ├── 4.2 Cashier mode (activate, top up, refund)
│   ├── 4.3 Stand mode (products, charge, cancel last payment)
│   ├── 4.4 Kiosk mode
│   ├── 4.5 Settings, organizer PIN & event passphrase
│   └── 4.6 Transaction log & CSV export
├── 5.0 TESTING
│   ├── 5.1 Test plan & test cases (T-01 … T-10)
│   ├── 5.2 Automated unit tests
│   ├── 5.3 Tests on the phone (offline, speed, tampering, interruption)
│   └── 5.4 Usability test with 5 users + simulated festival
└── 6.0 DELIVERY & CLOSURE
    ├── 6.1 User guide
    ├── 6.2 Final presentation & live demo
    └── 6.3 Lessons learned
```

## 2. WBS dictionary

| WP | Deliverable | Done when… | Owner (A) | Effort | Status (4 Dec) |
|---|---|---|---|---|---|
| 1.1 | `project-idea.md`, `charter.md` | Committed and approved by the teacher | Emanuele | 5 h | 🟡 Written — approval pending |
| 1.2 | `feasibility.md` | GO / REVISE / NO-GO decision written | Roberto | 3 h | ✅ Done (GO with revised scope) |
| 1.3 | `WBS.md`, `planning.md`, `gantt.png` | Every WP has owner, effort, dates | Emanuele | 3 h | ✅ Done (v1.0) |
| 1.4 | `risks.md` | Reviewed at every weekly meeting | Emanuele | 2 h | 🔄 Ongoing |
| 1.5 | Status updates, Issues | One update per milestone | Emanuele | 2 h | 🔄 Ongoing |
| 2.1 | Interview notes | ≥ 3 requirements with the organizer as source; Q1–Q3 answered | Emanuele | 3 h | ⬜ To do |
| 2.2 | `SRS.md` | All FR/NFR testable, with acceptance criteria | Emanuele | 10 h | ✅ v1.0 written |
| 2.3 | Reviewed SRS | Peer review + organizer/teacher sign-off | Emanuele | 2 h | ⬜ To do |
| 3.1 | Data format in `feasibility.md` §3.2 + code | Format documented and implemented | Roberto | 5 h | ✅ Done |
| 3.2 | Screens (layouts in `src/`) | All 5 screens exist in EN + IT | Emanuele | 5 h | ✅ Done — screenshots to add |
| 3.3 | CSV format (SRS §3.4) | Opens in Excel | Emanuele | 1 h | ✅ Done |
| 4.1 | `core/`, `nfc/` | Unit tests T-02 … T-07 pass | Roberto | 10 h | ✅ Done |
| 4.2 | `CashierActivity` | FR-01, FR-04, FR-09, FR-13 pass | Roberto | 5 h | ✅ Done |
| 4.3 | `StandActivity` | FR-02, FR-03, FR-11, FR-12 pass | Roberto | 5 h | ✅ Done |
| 4.4 | `KioskActivity` | FR-05 passes | Emanuele | 5 h | ✅ Done |
| 4.5 | `SettingsActivity`, `PinDialog` | FR-08, FR-14 pass | Emanuele | 4 h | ✅ Done |
| 4.6 | `TransactionLog`, `LogActivity` | FR-07, FR-10 pass (T-09) | Emanuele | 6 h | ✅ Done |
| 5.1 | `tests/README.md` | Every MUST requirement has a test | Emanuele | 5 h | ✅ Done |
| 5.2 | 45 JUnit tests | All green on PC and on the team Mac | Both | 4 h | ✅ Done (4 Dec, 45/45) |
| 5.3 | Test report (phone) | T-01, T-06 … T-09 recorded | Both | 8 h | ⬜ To do — needs wristbands |
| 5.4 | Usability report | T-10 recorded; simulated festival done | Both | 4 h | ⬜ To do — needs wristbands |
| 6.1 | `user-guide.md` | A new volunteer can use it alone | Emanuele | 2 h | ✅ Done |
| 6.2 | Final slides + demo | Demo of the goal (50 payments offline) | Both (A: teacher) | 6 h | ⬜ To do — January |
| 6.3 | `lessons-learned.md` | What went well / badly / to change | Emanuele | 2 h | ⬜ To do — January |

**Summary:** 15 of 24 work packages done, 2 ongoing, 1 waiting for approval, 6 to do. All remaining work packages depend on the **organizer interview** (2.1, 2.3) or on the **wristbands** (5.3, 5.4, 6.2).

## 3. Milestones

| ID | Milestone | Planned | Status |
|---|---|---|---|
| M1 | Project proposal pitch | 18 Dec 2026 | ⬜ |
| M2 | NFC core working | 23 Dec 2026 | ✅ 27 Nov (in advance) |
| M3 | First real payment on a wristband | 11 Jan 2027 | ⬜ needs wristbands |
| M4 | Feature freeze (all MUST done) | 15 Jan 2027 | ✅ 27 Nov (code complete) |
| M5 | Test report | 25 Jan 2027 | 🟡 unit tests done |
| M6 | Final demo | 29 Jan 2027 (to confirm) | ⬜ |
