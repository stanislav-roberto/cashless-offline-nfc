# Software Requirements Specification (SRS) — Cashless Offline NFC

| | |
|---|---|
| **Version** | 1.0 (4 Dec 2026) |
| **Authors** | Roberto (Tech Lead), Emanuele (Project Coordinator) |
| **Status** | Draft for teacher review — open issues in §8 |
| **Related documents** | `charter.md`, `feasibility.md`, `requirements.md` (elicitation, user stories, traceability), `WBS.md`, `user-guide.md`, `tests/README.md` |

---

## 1. Introduction

### 1.1 Purpose
This document specifies **what** the Cashless Offline NFC system must do. It is the agreement between the team, the teacher (sponsor) and the festival organizer (main stakeholder), and it is the basis for design, testing and acceptance.

### 1.2 Scope
Cashless Offline NFC is an Android app that lets small outdoor festivals accept cashless payments **without any internet connection**. Guests receive a prepaid NFC wristband: the credit is stored on the wristband itself. One app runs in three modes: **Cashier** (activate, top up, refund), **Stand** (charge orders) and **Kiosk** (balance check).

**Goal:** by the end of January 2027, demonstrate the prototype completing 50 simulated payments in airplane mode with zero balance errors and ≤ 2 s per payment.

### 1.3 Definitions and acronyms

| Term | Meaning |
|---|---|
| **Wristband** | Silicone bracelet with an NTAG215 NFC chip (NFC Forum Type 2) |
| **Balance** | Credit stored on the wristband, in euro cents |
| **Tap** | Holding the wristband near the back of the phone (≈ 1 s) |
| **Device** | An Android phone or tablet running the app |
| **Organizer** | Person responsible for the event; knows the PIN and the event passphrase |
| **Event passphrase** | Secret text, the same on all devices of an event, used to sign wristband data |
| **MAC** | Message Authentication Code: signature that detects any change to the wristband data |
| **FR / NFR** | Functional / Non-Functional Requirement |
| **MoSCoW** | Priority scale: MUST, SHOULD, COULD, WON'T |

### 1.4 Requirement format
Each requirement has a unique **ID**, a **priority** (MoSCoW), a **source** (who needs it) and **acceptance criteria** that can be tested. Requirements use "**shall**" and describe behaviour, not implementation.

---

## 2. Overall description

### 2.1 Product perspective
A **stand-alone** system: no server, no cloud, no network. Each device works alone; wristbands carry the shared state (the balance). At the end of the event, each device's log is exported as a file.

```
 [Cashier phone] --tap--> (Wristband: balance + signature) <--tap-- [Stand phone]
                                     ^
                                     |tap (read only)
                               [Kiosk phone]
 Each phone: local transaction log  --> CSV export at the end
```

### 2.2 Main functions
1. Activate a new wristband with € 0.00
2. Top up credit; refund remaining credit
3. Charge orders at stands (product buttons or typed amount); cancel the last payment
4. Show the balance (read only)
5. Reject invalid or tampered wristbands
6. Keep a local log of every operation; show totals; export CSV
7. Protect settings and mode changes with the organizer PIN

### 2.3 User classes

| User | Technical skill | Frequency | Main need |
|---|---|---|---|
| Organizer | Medium | Before/after the event | Setup, control, accounting |
| Cashier | Low | Whole evening | Fast top-ups, correct change |
| Stand volunteer | Low, changes every evening | Whole evening | Very simple and fast payment |
| Guest | Any | A few times | Pay quickly, know the balance |

### 2.4 Operating environment
- Android **10 or later**, with NFC (reference device: Samsung Galaxy A12, Android 12)
- Wristbands: **NTAG213/215/216** (NTAG215 recommended)
- Outdoor use, possibly in sunlight; **no mobile data or Wi-Fi**

### 2.5 Constraints
- C-1: No internet connection may be required (core idea of the project).
- C-2: Budget for the prototype < € 50; only devices the team already owns.
- C-3: Two developers; development by the end of January 2027.
- C-4: Android only (iOS requires a Mac and a paid developer account).
- C-5: No personal data of guests (privacy by design).

### 2.6 Assumptions and dependencies
- A-1: All devices of one event use the same event passphrase.
- A-2: Guests keep their wristband during the event; a lost wristband is lost credit (accepted limit).
- A-3: The organizer exports the logs before deleting them.
- A-4: The organizer's answers to the open questions (§8) do not change the MUST requirements.

---

## 3. External interface requirements

### 3.1 User interface
- One screen per mode; a large coloured status bar: **blue** = waiting, **green** = done, **orange** = tap again, **red** = refused.
- Balance shown in large digits (≥ 48 sp).
- Texts in **Italian** and **English** (follow the phone language).
- Main buttons at least 72 dp high (usable with gloves or in a hurry).

### 3.2 Hardware interface
- NFC-A (ISO 14443-A) reader of the phone, in Android reader mode.
- Wristband memory used: pages 4–13 (two copies of a 20-byte record).

### 3.3 Software interfaces
- Android file picker (Storage Access Framework) to save the CSV export.
- No other app or service is used.

### 3.4 Data interface — CSV export
`timestamp;device_id;operation;wristband_id;amount_eur;balance_after_eur` — separator `;`, decimal `,`, UTF-8 with BOM (opens correctly in Italian Excel).

---

## 4. Functional requirements

### 4.1 Wristband lifecycle (Cashier mode)

| ID | Requirement | Priority | Source | Acceptance criteria |
|---|---|---|---|---|
| **FR-04** | The system shall activate a wristband with no valid data, giving it a balance of € 0.00. | MUST | Technical need | Given a new wristband, when the cashier chooses *Activate* and taps it, then the balance is € 0.00. An already active wristband is not reset. |
| **FR-01** | The system shall allow the cashier to add credit from € 1 to € 100 to an active wristband. | MUST | Organizer | Given € 5.00, when the cashier tops up € 20.00, then the balance is € 25.00. € 0.50 and € 100.01 are refused. |
| **FR-09** | The system shall prevent a balance from exceeding € 150. | SHOULD | Organizer (risk of loss) | Given € 140.00, a top-up of € 20.00 is refused and the balance stays € 140.00. |
| **FR-13** | The system shall allow the cashier to refund the whole remaining credit, setting the balance to € 0.00 and showing the amount to give back. | COULD | Organizer — *Q1* | Given € 15.50, refund shows "Give back € 15,50" and the balance becomes € 0.00. A € 0.00 wristband is refused. |

### 4.2 Payments (Stand mode)

| ID | Requirement | Priority | Source | Acceptance criteria |
|---|---|---|---|---|
| **FR-02** | The system shall deduct the confirmed order amount from the balance when the wristband is tapped. | MUST | Organizer | Given € 10.00, a charge of € 4.50 gives € 5.50 and a green confirmation. |
| **FR-03** | The system shall refuse a payment higher than the balance and show the current balance. | MUST | Volunteer | Given € 3.00, a charge of € 4.50 is refused with "Insufficient balance: € 3,00"; nothing is written. |
| **FR-11** | The system shall allow the volunteer to cancel the last payment made on that device, within 2 minutes, by tapping the same wristband, if the wristband was not used elsewhere in the meantime. | SHOULD | Volunteer — *Q2* | Cancel after 1 min restores the balance; after 2 min, on another wristband, a second time, or after a payment at another stand it is refused. |
| **FR-12** | The system shall let the organizer define up to 8 products with prices; each product button adds its price to the order. | COULD | Volunteer | "Panino 4,50" and "Bibita 2,00" pressed once each give an order of € 6,50. |

### 4.3 Balance check (Kiosk mode)

| ID | Requirement | Priority | Source | Acceptance criteria |
|---|---|---|---|---|
| **FR-05** | The system shall show the balance of a tapped wristband without modifying it. | MUST | Guest | Given € 7.20, the kiosk shows € 7,20 and the wristband memory is unchanged. |

### 4.4 Security and integrity (all modes)

| ID | Requirement | Priority | Source | Acceptance criteria |
|---|---|---|---|---|
| **FR-06** | The system shall reject any wristband whose data fails the integrity check (modified, copied to another chip, or from another event) with the message "Invalid wristband", and make no transaction. | MUST | Organizer (fraud) | A wristband edited with a generic NFC app, or data cloned onto another chip, is refused. |
| **FR-08** | The system shall require the organizer PIN (4–8 digits) to open the settings and change the mode. The PIN shall not be stored in clear. | MUST | Organizer | Wrong PIN → settings not opened. First start → PIN must be created. |
| **FR-14** | The system shall let the organizer set the event passphrase (≥ 8 characters) and shall warn while the public demo passphrase is in use. | MUST | Organizer (fraud) | A wristband activated with passphrase A is "Invalid" on a device using passphrase B. |

### 4.5 Accounting (all modes)

| ID | Requirement | Priority | Source | Acceptance criteria |
|---|---|---|---|---|
| **FR-07** | The system shall record every operation that changes a balance in a local log (date and time, device ID, operation, wristband ID, amount, new balance). | MUST | Organizer | 10 operations → 10 log rows; a refused operation adds no row. |
| **FR-10** | The system shall show the totals of the device (top-ups, payments, cancellations, refunds, cash expected, net sales) and export the log as CSV. | SHOULD | Organizer | Totals match the sum of the rows; the CSV opens in Excel. |

---

## 5. Non-functional requirements

| ID | Quality | Requirement | Priority | Verification |
|---|---|---|---|---|
| **NFR-01** | Availability | Top-up, payment and balance check shall work with the device in airplane mode in 100% of the acceptance tests. | MUST | T-01 |
| **NFR-02** | Performance | In 50 payments on the Samsung A12, ≥ 95% shall show the confirmation within 2 s of the tap. | MUST | T-08 |
| **NFR-03** | Reliability | If the wristband is removed during a write, it shall hold the old or the new valid balance in 20/20 tests, and a repeated tap shall never charge twice. | MUST | T-07 |
| **NFR-04** | Security | A balance changed with a generic NFC app shall be rejected in 10/10 tests. | MUST | T-06 |
| **NFR-05** | Privacy | No personal data of guests shall be stored on wristbands or devices. | MUST | Code review |
| **NFR-06** | Usability | 4 of 5 new users shall complete a payment within 15 s after a 2-minute explanation. | SHOULD | T-10 |
| **NFR-07** | Compatibility | The app shall run on Android 10+ devices with NFC. | SHOULD | Install on A12 |
| **NFR-08** | Maintainability | The business logic shall be separated from Android code and covered by automated unit tests. | SHOULD | 45 JUnit tests |

---

## 6. Out of scope (WON'T in this release)
Card or bank payments · cloud server and live statistics · blocking a lost wristband · iOS app · guest accounts or personal data · real-money deployment · NTAG write password (planned improvement).

---

## 7. Acceptance and verification

The system is accepted when:
1. All **MUST** requirements pass their acceptance criteria (unit tests + tests on the phone, see `tests/README.md`).
2. The demo of the goal is completed: 50 payments in airplane mode, 0 balance errors, ≤ 2 s.
3. The teacher approves this SRS and the test report.

| Verification method | Requirements |
|---|---|
| Automated unit tests (JUnit, 45 tests) | FR-01 … FR-14, NFR-03, NFR-04, NFR-08 |
| Test on phone with wristbands | NFR-01, NFR-02, NFR-03, NFR-04, NFR-06, NFR-07, FR-07, FR-10 |
| Code review | NFR-05 |

---

## 8. Open issues

| ID | Question | Affects | Who answers | Status |
|---|---|---|---|---|
| Q1 | Should remaining credit be refunded at the exit? | FR-13 | Organizer (interview) | Open — implemented as COULD |
| Q2 | Can a volunteer cancel a payment? Who authorizes it? | FR-11 | Organizer (interview) | Open — implemented as SHOULD |
| Q3 | Typical number of stands and guests per evening? | NFR-02, budget | Organizer (interview) | Open |
| Q4 | Final delivery date and demo format | Schedule | Teacher | Open — assumed 29 Jan 2027 |

---

## 9. Version history

| Version | Date | Change |
|---|---|---|
| 0.1 | 27 Nov 2026 | First requirements (project idea) |
| 0.3 | 27 Nov 2026 | FR-01 … FR-13, NFR-01 … NFR-07, user stories, traceability |
| 1.0 | 4 Dec 2026 | Full SRS; added FR-14 (event passphrase) and NFR-08 (maintainability); acceptance section |

**Approval:** Teacher ____________ Organizer ____________ Date ________
