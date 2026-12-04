# Cashless Offline NFC

> Pay at local festivals with a wristband, even with zero signal.

**Team:** Roberto & Emanuele · **Course:** Project Management & Requirements Engineering (CLIL) · ITT M. Buonarroti

## The problem in one sentence

Organizers and volunteers at small outdoor festivals in mountain areas depend on cash or on card terminals that need mobile signal; when the signal drops, payments fail or slow down, causing long queues, change errors and lost sales.

## The idea

An Android app with three modes and prepaid NFC wristbands. The money lives **on the wristband**, so no internet connection is needed:

| Mode | Who uses it | What it does |
|---|---|---|
| **Top-up** | Cashier at the entrance | Writes credit onto the wristband |
| **Pay** | Stand volunteer | Deducts the order amount when the guest taps the wristband |
| **Kiosk** | Guest (self-service tablet) | Shows the balance, read-only |

## Repository structure

```
cashless-offline-nfc/
├── README.md
├── docs/
│   ├── project-idea.md     ← first deliverable (idea, 4W, first requirements)
│   ├── charter.md          ← one-page project charter
│   ├── feasibility.md      ← feasibility assessment + GO / REVISE / NO-GO
│   ├── SRS.md              ← Software Requirements Specification (official)
│   ├── requirements.md     ← elicitation, user stories, use cases, traceability, status
│   ├── WBS.md              ← WBS tree + dictionary + status of every work package
│   ├── risks.md            ← risk register
│   ├── planning.md         ← WBS, RACI, activities, Gantt, budget, communication plan
│   ├── gantt.png           ← Gantt chart image (draft)
│   ├── pitch.md            ← 45-second pitch script
│   └── user-guide.md       ← guide for organizers and volunteers
├── src/                    ← Android app (Java): open this folder in Android Studio, see src/README.md
└── tests/                  ← test cases and test reports
```

## How we work with GitHub

- `main` is always working. Each task gets a **branch** (`feature/kiosk-mode`, `docs/srs`).
- Each work package in `docs/planning.md` is a **GitHub Issue**, assigned to its owner.
- Every change goes through a **Pull Request** reviewed by the other team member before merging.
- Defects found during testing are recorded as Issues with the label `bug` and linked to the test ID (e.g. `T-03`).

## Status

| Phase | Status |
|---|---|
| Initiation (idea, charter, feasibility) | 🟡 In progress — December |
| Requirements (SRS) | 🟡 SRS v1.0 written — organizer interview and teacher review to do |
| Planning (WBS, Gantt) | ✅ WBS v1.0, Gantt v0.2 |
| Design & build | ✅ App v1.1 (final interface): Cashier, Stand, Kiosk, Settings with PIN, transaction log — 45 unit tests pass, installed on the Samsung A12 |
| Test & delivery | 🟡 Unit tests done · tests on the phone with wristbands to do · user guide written |
