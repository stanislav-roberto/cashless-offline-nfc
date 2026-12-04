# Project Charter — Cashless Offline NFC

*One-page agreement on WHY and WHAT · Version 0.2 · To be approved by the teacher*

| | |
|---|---|
| **Title** | Cashless Offline NFC |
| **Business need** | Small outdoor festivals in areas with poor mobile signal cannot rely on card terminals, and cash creates long queues, change errors and hygiene problems. Organizers need a payment method that works offline and costs little. |
| **Problem** | Payments fail or slow down when the signal drops; cash handling causes queues and errors. |
| **Goal (SMART)** | By the end of January 2027, demonstrate an Android prototype that tops up, charges and shows the balance of NFC wristbands in airplane mode, completing 50 simulated payments with zero balance errors and ≤ 2 s per payment. |
| **In scope** | Wristband initialization · top-up · payment · read-only balance kiosk · tamper check · PIN-protected staff modes · local transaction log · CSV export |
| **Out of scope** | Card/bank payments · cloud dashboard and live stats · blocking lost wristbands · iOS app · personal data of guests · real-money deployment |
| **Deliverables** | Working Android app (APK + source code on GitHub) · SRS · test report · WBS, RACI and Gantt · final presentation and live demo · short user guide |
| **Stakeholders** | Event organizers · cashiers and stand volunteers · festival guests · municipality & safety officers · NFC wristband suppliers · sponsors · teacher (sponsor and assessor) |
| **Owner & team** | **Roberto** — Tech Lead (architecture, NFC and security, Pay & Top-up modes). **Emanuele** — Project Coordinator (plan, documents, testing) and developer (Kiosk mode, transaction log). Decisions on scope are taken together and approved by the teacher. |
| **Constraints** | 2 students · initiation and requirements by December 2026, development and testing by the end of January 2027 · budget < €50 · one Android test phone (Samsung Galaxy A12 with NFC); our iPhones are not usable · Java · no real personal data · no real money in tests |
| **Assumptions** | The Samsung A12 reads and writes NTAG215 (to verify in week 1) · a second Android phone with NFC can be borrowed for the demo · we can interview at least one real or simulated organizer · the teacher accepts a sideloaded APK (no Play Store) |
| **Success indicators** | 50/50 test payments with correct balance · 100% of tampered wristbands rejected · all MUST requirements passed · demo completed in front of the class |

**Approval:** Teacher ____________ Date ________
