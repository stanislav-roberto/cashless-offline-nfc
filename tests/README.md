# Tests

## Automated unit tests (JUnit)

Location: `src/app/src/test/java/com/cashlessoffline/core/`. They run on the PC with a **simulated NTAG215** (`FakeTagMemory`), so no wristband is needed.

| Test ID | Requirement | JUnit test | Result (27 Nov 2026) |
|---|---|---|---|
| T-02 | FR-02 | `t02_paymentDeductsTheAmount` (€10.00 − €4.50 = €5.50) | ✅ Pass |
| T-03 | FR-03 | `t03_paymentWithInsufficientBalanceIsRejected` | ✅ Pass |
| T-04 | FR-01, FR-04 | `t04_newWristbandIsActivatedWithZeroThenToppedUp` | ✅ Pass |
| T-05 | FR-05 | `t05_kioskReadDoesNotWrite` | ✅ Pass |
| T-06 | FR-06, NFR-04 | `t06_balanceEditedWithExternalAppIsRejected_10times` (10/10 rejected) | ✅ Pass |
| T-07 | NFR-03 | `t07_interruptedPayment_20cases_balanceIsAlwaysValidAndChargedOnce` (20/20) | ✅ Pass |
| — | FR-01, FR-09 | `topUpOutsideAllowedRangeIsRefused`, `balanceCannotExceedMaximum` | ✅ Pass |
| — | FR-06 | `dataClonedOntoAnotherWristbandIsRejected`, `randomByteChangesNeverIncreaseTheBalance` (200 cases) | ✅ Pass |

Total: **26 tests, 26 passed** (`MoneyTest`, `RecordCodecTest`, `WristbandServiceTest`).

## Tests still to run on the real phone + wristbands

| Test ID | What | Status |
|---|---|---|
| T-01 | Full flow in airplane mode (NFR-01) | ☐ needs wristbands |
| T-06 | Edit the balance with a generic NFC app (e.g. NXP TagWriter) | ☐ needs wristbands |
| T-07 | Pull the wristband away during a payment, 20 times | ☐ needs wristbands |
| T-08 | 50 timed payments, ≥ 95% within 2 s (NFR-02) | ☐ needs wristbands |
| T-09 | Transaction log + CSV export | ☐ not developed yet |
