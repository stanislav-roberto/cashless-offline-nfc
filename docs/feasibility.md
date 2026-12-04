# Feasibility Assessment — Cashless Offline NFC

*Version 0.2*

## 1. Summary

| Dimension | Finding | Decision |
|---|---|---|
| **Technical** | Android NFC API is well documented and the app can be written in **Java**, which we know. NFC programming and cryptographic signatures are new for both. **Our iPhones (16 and 15 Pro) cannot be used:** an iOS app that writes NFC tags needs a Mac with Xcode and a paid Apple Developer account. **MIFARE Classic is not supported by every Android phone** (it depends on the phone's NFC controller). | Possible with guidance — **change chip to NTAG215** (see §3) |
| **Time** | Ideation by December, development by the end of January: about 6–7 school weeks (plus the Christmas holidays as buffer). | Build MUST requirements first; SHOULD only if time remains |
| **Economic** | Android Studio, GitHub and sideloading the APK are free. Only cost: test wristbands. | Feasible (< €50, see `planning.md` §6) |
| **Operational** | Volunteers are often not technical and change every evening: the Pay screen must be extremely simple. | Prototype the UI first and test it with 3–5 people |
| **Risk** | Main risks: wristband tampering, interrupted writes, phone compatibility. | Mitigations in `risks.md` |

### Decision: **GO** — with a revised scope

We continue with the project, but: (1) we build an **Android app in Java** and test it on a Samsung Galaxy A12 with NFC, (2) we use NTAG215 wristbands instead of MIFARE Classic, (3) we do not build any cloud component, (4) blocking lost wristbands stays out of scope.

## 2. Why the money can live on the wristband

There is no internet, so no server can store the balances. Each wristband stores its own balance; every device (cashier, stand, kiosk) can read it and only staff devices can change it. Each device also keeps a **local log** of every transaction, which the organizer can export at the end of the event to check the totals.

## 3. Design choices (to confirm in the SRS / design phase)

> These are **design decisions**, not requirements: they describe *how* we plan to satisfy the requirements. They may change after the prototype.

### 3.1 Chip choice

| Option | Android support | Security | Cost | Choice |
|---|---|---|---|---|
| MIFARE Classic 1K | Only phones with an NXP NFC controller | Weak (encryption broken since 2008) | Low | ❌ |
| **NTAG215 (NFC Forum Type 2)** | Virtually all NFC Android phones | 32-bit write password + our own signature | Very low | ✅ **Prototype** |
| MIFARE DESFire EV3 | Most NFC phones (ISO 14443-4) | Strong (AES) | Higher | Future version |

**Week-1 check:** confirm NFC is enabled on the Samsung A12 (Settings → Connections → NFC), install *NXP TagInfo* and read one NTAG215 tag. If it fails, we change chip before writing any code.

### 3.2 Data stored on the wristband (draft)

| Field | Size | Purpose |
|---|---|---|
| Format version | 1 byte | Allows future changes |
| Balance (in cents) | 4 bytes | €12.50 → `1250` (no decimal errors) |
| Transaction counter | 4 bytes | Increases at every write; helps detect old copies |
| Last device ID | 2 bytes | Which device wrote it last |
| Signature (MAC) | 8 bytes | HMAC-SHA256 of *chip UID + balance + counter + device ID*, made with a secret event key known only to staff devices |

- A guest who edits the balance with a generic NFC app cannot produce a valid signature → the wristband is rejected (supports FR-06 / NFR-04).
- The signature includes the **chip UID**, so copying data onto another wristband does not work.
- Data is written in **two slots (A/B)**: the new value goes into the slot that is not current, then it is re-read and verified. If the guest pulls the hand away mid-write, the previous valid slot is still there (supports NFR-03).

**Residual risk (documented, not solved in v1):** a skilled attacker could save the wristband content and restore it later to reuse old credit. The local logs make this detectable after the event. A DESFire chip would solve it in a future version.

### 3.3 One app, three modes

A single Android app. The mode (Top-up / Pay / Kiosk) is chosen in a settings screen protected by an organizer PIN. Kiosk mode can only read. Because the mode can be changed, **one phone is enough to demonstrate the whole flow**; a second Android phone makes the demo more realistic (cashier + stand).

## 4. Resources available

| Resource | Available? |
|---|---|
| Android phone with NFC | ✅ Samsung Galaxy A12 (NFC to check in Settings → Connections) |
| Second Android phone with NFC | ☐ Optional — borrow for the demo |
| iPhone 16 (Roberto), iPhone 15 Pro (Emanuele) | ❌ Not usable for development (Mac + paid Apple account needed) |
| PC with Android Studio | ☐ |
| GitHub repository | ✅ Public repository on Roberto's account |
| Test wristbands / NFC tags | ☐ To buy (see budget) |
