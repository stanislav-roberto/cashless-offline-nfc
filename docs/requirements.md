# Requirements — Cashless Offline NFC

*Working document v0.3 · The official specification is **`SRS.md`** (v1.0). This file keeps the elicitation notes, user stories, use case, traceability and implementation status.*

## 1. Actors and user roles

| Actor | Role | Device mode |
|---|---|---|
| **Organizer** | Sets up devices, PINs, prices; exports logs at the end | Settings (PIN) |
| **Cashier** | Initializes wristbands and adds credit at the entrance | Top-up |
| **Stand volunteer** | Charges orders at food/drink stands | Pay |
| **Guest** | Wears the wristband, pays, checks the balance | Kiosk (self-service) |

Other stakeholders (not direct users): municipality & safety officers, wristband suppliers, sponsors, teacher.

## 2. Functional requirements

| ID | Requirement | Priority | Source |
|---|---|---|---|
| FR-01 | The system shall allow a cashier to add credit from €1 to €100 to a wristband in Top-up mode. | MUST | Organizer need |
| FR-02 | The system shall deduct the confirmed order amount from the wristband balance when the wristband is tapped in Pay mode. | MUST | Organizer need |
| FR-03 | The system shall reject a payment when the wristband balance is lower than the order amount, and display the current balance. | MUST | Volunteer need |
| FR-04 | The system shall initialize a blank wristband with a balance of €0.00 in Top-up mode. | MUST | Technical need |
| FR-05 | The system shall display the current balance of a tapped wristband in Kiosk mode without modifying it. | MUST | Guest need |
| FR-06 | The system shall reject any wristband whose stored data fails the integrity check, showing the message "Invalid wristband". | MUST | Organizer need (fraud) |
| FR-07 | The system shall record each top-up and payment in a local log on the device (date and time, wristband ID, amount, new balance, device ID). | MUST | Organizer need (accounting) |
| FR-08 | The system shall require the organizer PIN to change the device mode or the settings. | MUST | Organizer need (security) |
| FR-09 | The system shall prevent a wristband balance from exceeding €150. | SHOULD | Organizer need (risk of loss) |
| FR-10 | The system shall allow the organizer to export the local log of a device as a CSV file. | SHOULD | Organizer need (accounting) |
| FR-11 | The system shall allow a stand volunteer to cancel the last payment of the same wristband within 2 minutes, restoring the previous balance. | SHOULD | Volunteer need — *pending clarification Q2* |
| FR-12 | The system shall allow the organizer to define a product list with prices for each stand, so that the volunteer selects products instead of typing the amount. | COULD | Volunteer need |
| FR-13 | The system shall allow a cashier to refund the remaining credit and set the balance to €0.00. | COULD | *Pending clarification Q1* |

## 3. Non-functional requirements

| ID | Quality | Requirement (quality + metric + target + test conditions) | Priority |
|---|---|---|---|
| NFR-01 | Availability | Top-up, payment and balance check shall work with the device in airplane mode in 100% of the acceptance tests. | MUST |
| NFR-02 | Performance | In a test of 50 payments on the Samsung Galaxy A12, at least 95% shall show the confirmation within 2 seconds of the tap. | MUST |
| NFR-03 | Reliability | If the wristband is removed during a write, the wristband shall still hold either the old or the new valid balance in 20 out of 20 interruption tests. | MUST |
| NFR-04 | Security | A wristband whose balance has been changed with a generic NFC app shall be rejected in 10 out of 10 tampering tests. | MUST |
| NFR-05 | Privacy | The wristbands and the devices shall store no personal data of guests (no name, phone number or e-mail). | MUST |
| NFR-06 | Usability | 4 out of 5 test users who have never used the app shall complete a payment within 15 seconds after a 2-minute explanation. | SHOULD |
| NFR-07 | Compatibility | The app shall run on Android 10 or later on devices with NFC. | SHOULD |

## 4. MoSCoW summary (first release)

| MUST | SHOULD | COULD | WON'T (now) |
|---|---|---|---|
| FR-01 … FR-08, NFR-01 … NFR-05 | FR-09, FR-10, FR-11, NFR-06, NFR-07 | FR-12, FR-13 | Cloud dashboard · blocking lost wristbands · card payments · iOS app |

## 5. User stories with acceptance criteria

**US-01 — Top-up** (FR-01, FR-04)
*As a **cashier**, I want to **load credit onto a wristband**, so that **the guest can pay at the stands without cash**.*
- Given a blank wristband, when I tap it in Top-up mode, then it is initialized with €0.00.
- Given a valid wristband with €5.00, when I add €20.00 and tap it, then the balance becomes €25.00.

**US-02 — Pay** (FR-02, FR-03)
*As a **stand volunteer**, I want to **charge an order by tapping the wristband**, so that **I serve guests quickly without handling change**.*
- Given a wristband with €10.00, when I charge €4.50, then the balance becomes €5.50 and a green confirmation appears.
- Given a wristband with €3.00, when I charge €4.50, then the payment is rejected and "Balance €3.00" is shown.

**US-03 — Check balance** (FR-05)
*As a **guest**, I want to **see how much credit I have left**, so that **I know if I need to top up before queueing**.*
- Given a wristband with €7.20, when I tap it on the kiosk, then €7.20 is shown and the wristband data is unchanged.

**US-04 — Reject tampered wristband** (FR-06)
*As an **organizer**, I want **modified wristbands to be refused**, so that **nobody can create credit for free**.*
- Given a wristband whose balance was edited with another app, when it is tapped in any mode, then "Invalid wristband" is shown and no transaction is made.

## 6. Use case — UC-02 Pay at a stand

| Element | Description |
|---|---|
| **Actor** | Stand volunteer |
| **Precondition** | Device is in Pay mode; guest wears a valid wristband |
| **Trigger** | Volunteer enters the order amount and presses "Charge" |
| **Main flow** | 1. App shows "Tap wristband" → 2. Guest taps → 3. App reads and verifies the data → 4. App writes the new balance and verifies it → 5. App shows green confirmation with new balance → 6. App saves the transaction in the local log |
| **Alternative flow A** | Balance too low → red message with current balance → no write |
| **Alternative flow B** | Integrity check fails → "Invalid wristband" → no write |
| **Alternative flow C** | Wristband removed during write → "Tap again" → app completes or confirms the previous state |
| **Postcondition** | Wristband holds the new balance; transaction is in the device log |

## 7. Traceability (need → requirement → story → test)

| Need | Requirement | Story | Test |
|---|---|---|---|
| Pay without signal | NFR-01 | US-02 | T-01: full payment flow in airplane mode |
| Charge orders | FR-02 | US-02 | T-02: €10.00 − €4.50 = €5.50 |
| No negative balances | FR-03 | US-02 | T-03: charge €4.50 on €3.00 → rejected |
| Load credit | FR-01, FR-04 | US-01 | T-04: blank → €0.00 → +€20.00 → €20.00 |
| Guests know their credit | FR-05 | US-03 | T-05: kiosk read leaves data unchanged |
| No free credit | FR-06, NFR-04 | US-04 | T-06: edit balance with external app → rejected (×10) |
| Reliable writes | NFR-03 | US-02 | T-07: remove wristband mid-write (×20) → valid balance |
| Fast queues | NFR-02 | US-02 | T-08: 50 timed payments, ≥ 95% within 2 s |
| Accounting | FR-07, FR-10 | — | T-09: 10 transactions → 10 log rows → CSV export |
| Easy for volunteers | NFR-06 | US-02 | T-10: 5 new users pay within 15 s after 2 min of explanation |

## 8. Implementation status (app v1.0, 27 Nov 2026)

| Requirement | Implemented | Verified by unit test | Verified on phone |
|---|---|---|---|
| FR-01 … FR-06 | ✅ | ✅ | ☐ |
| FR-07 Local log | ✅ | ✅ T-09 | ☐ |
| FR-08 Organizer PIN | ✅ | ✅ | ☐ |
| FR-09 Max balance € 150 | ✅ | ✅ | ☐ |
| FR-10 CSV export | ✅ | ✅ T-09 | ☐ |
| FR-11 Cancel last payment | ✅ (pending Q2 confirmation) | ✅ | ☐ |
| FR-12 Product list | ✅ | ✅ | ☐ |
| FR-13 Refund | ✅ (pending Q1 confirmation) | ✅ | ☐ |
| NFR-01 Offline | ✅ (no Internet permission) | — | ☐ T-01 |
| NFR-02 ≤ 2 s | — | — | ☐ T-08 |
| NFR-03 Interrupted writes | ✅ | ✅ T-07 | ☐ |
| NFR-04 Tampering | ✅ | ✅ T-06 | ☐ |
| NFR-05 No personal data | ✅ | — (code review) | — |
| NFR-06 Usability | — | — | ☐ T-10 |
| NFR-07 Android 10+ | ✅ (minSdk 29) | — | ☐ |

## 9. Elicitation — interview with a festival organizer

Open, non-leading questions (do **not** ask "Would you like an NFC app?").

1. How do guests pay at your festival today?
2. What happens when the card terminal does not work?
3. Where do errors or delays happen during a busy evening?
4. How do you count the money at the end of the night? How long does it take?
5. How many stands, volunteers and guests do you have on a typical evening?
6. Which devices do your volunteers usually have with them?

Follow-up questions:
- Can you give me an example of an evening when something went wrong?
- How often does that happen?

**Interview output:** notes + at least 3 new or revised requirements with the stakeholder as source.

## 10. Open questions

- Q1: Refund of remaining credit at the exit? (affects FR-13)
- Q2: Can a payment be cancelled? Who authorizes it? (affects FR-11)
- Q3: Typical number of stands and guests? (affects NFR-02 test load and budget)
