# Project Idea — Cashless Offline NFC

*Version 0.2 · Team: Roberto & Emanuele*

## 1. Project title

**Cashless Offline NFC** — prepaid NFC wristbands and an Android app for payments at outdoor festivals with no mobile signal.

## 2. Problem statement

**WHO:** Organizers and volunteers who run food and drink stands at small outdoor festivals in mountain or rural areas (village *sagre*, local fairs).

**CURRENT SITUATION:** Payments are made in cash, or with card terminals (POS) that need a mobile data connection. In valleys and open fields the signal is weak or overloaded when many people are in the same place.

**NEGATIVE EFFECT:** When the POS fails, guests who have no cash cannot pay, or queue to find an ATM. Cash slows down every order (counting, giving change), causes change errors at the end of the night and is unhygienic at food stands. The result is long queues, lost sales and stressed volunteers.

### Evidence

> ⚠️ To be collected before the pitch. Do not invent numbers: write only what you observed or were told.

| Evidence | Source | Status |
|---|---|---|
| Interview with at least one local festival organizer (questions in `requirements.md` §8) | Organizer of a festival in our valley | ☐ To do |
| Mobile coverage at the festival site | Operator coverage maps + test with our phones on site | ☐ To do |
| Average time to serve one order with cash (timed observation, 10 orders) | Observation at a stand, or estimate from the interview | ☐ To do |
| Existing solutions and why they do not fit small festivals | Web research (online cashless systems need connection or are expensive) | ☐ To do |

## 3. The 4W

| | Question | Answer |
|---|---|---|
| **WHY** | Which problem matters? Why now? | Payments must work even with zero signal; cash makes queues long and causes errors. Small festivals cannot afford professional cashless systems. |
| **WHO** | Who uses, requests, funds or supports it? | **Users:** cashiers, stand volunteers, festival guests. **Requests/funds:** event organizers. **Supports/affected:** municipality and safety officers, wristband suppliers, sponsors, our teacher. |
| **WHAT** | What result do we create? What is excluded? | An Android app (Top-up, Pay and Kiosk modes) + prepaid NFC wristbands. **Excluded:** card/online payments, cloud dashboard with live statistics, blocking lost wristbands, iOS app. |
| **WITHIN WHICH LIMITS** | Constraints | 2 students, ideation by December and development by the end of January, budget under €50, one Android phone with NFC (Samsung Galaxy A20) — our iPhones cannot be used (see feasibility), no real personal data (anonymous wristbands), no real money handled during tests. |

## 4. Project goal (SMART)

> By **the end of January 2027**, demonstrate an Android prototype that **tops up, charges and shows the balance** of NFC wristbands **with the phones in airplane mode**, completing **50 simulated payments with zero balance errors** and a tap-to-confirmation time of **2 seconds or less**.

## 5. First scope boundary

| IN SCOPE (first version) | OUT OF SCOPE |
|---|---|
| Initialize a wristband | Credit card or bank payments |
| Top up credit at the entrance | Cloud server and real-time statistics |
| Pay at a stand by tapping the wristband | Blocking a lost wristband |
| Read-only balance check (kiosk) | Native iOS app |
| Reject tampered or unknown wristbands | Guest accounts or personal data |
| Local transaction log on each device | Selling the product to real festivals |

## 6. First requirements

| ID | Requirement | Type |
|---|---|---|
| **FR-01** | The system shall allow a cashier to add credit (from €1 to €100) to a wristband in Top-up mode. | Functional |
| **FR-02** | The system shall deduct the confirmed order amount from the wristband balance when the wristband is tapped in Pay mode. | Functional |
| **FR-03** | The system shall reject a payment when the wristband balance is lower than the order amount, and display the current balance. | Functional |
| **NFR-01** | Top-up, payment and balance check shall work with the device in airplane mode in 100% of the acceptance tests. | Non-functional (availability) |
| **NFR-02** | In a test of 50 payments on the Samsung Galaxy A20, at least 95% shall show the confirmation within 2 seconds of the tap. | Non-functional (performance) |

## 7. Clarification questions (for the organizer)

1. What should happen to the credit left on a wristband at the end of the event — refund at the exit, or no refund?
2. Should a volunteer be able to cancel a payment made by mistake? Who authorizes it?
3. How many stands and how many guests does a typical evening have?

## 8. GitHub commit & pitch

- [ ] Commit this file to `docs/project-idea.md`
- [ ] Rehearse the 45-second pitch (`docs/pitch.md`)
