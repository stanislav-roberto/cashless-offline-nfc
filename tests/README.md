# Tests

## Automated unit tests (JUnit)

Location: `src/app/src/test/java/com/cashlessoffline/core/`. They run on the PC with a **simulated NTAG215** (`FakeTagMemory`) and a simulated clock, so no wristband is needed.

| Test ID | Requirement | JUnit test | Result (27 Nov 2026) |
|---|---|---|---|
| T-02 | FR-02 | `t02_paymentDeductsTheAmount` (€10.00 − €4.50 = €5.50) | ✅ Pass |
| T-03 | FR-03 | `t03_paymentWithInsufficientBalanceIsRejected` | ✅ Pass |
| T-04 | FR-01, FR-04 | `t04_newWristbandIsActivatedWithZeroThenToppedUp` | ✅ Pass |
| T-05 | FR-05 | `t05_kioskReadDoesNotWrite` | ✅ Pass |
| T-06 | FR-06, NFR-04 | `t06_balanceEditedWithExternalAppIsRejected_10times` (10/10 rejected) | ✅ Pass |
| T-07 | NFR-03 | `t07_interruptedPayment_20cases_balanceIsAlwaysValidAndChargedOnce` (20/20) | ✅ Pass |
| T-09 | FR-07, FR-10 | `t09_tenTransactionsGiveTenRowsAndCorrectTotals` | ✅ Pass |
| — | FR-01, FR-09 | `topUpOutsideAllowedRangeIsRefused`, `balanceCannotExceedMaximum` | ✅ Pass |
| — | FR-06 | `dataClonedOntoAnotherWristbandIsRejected`, `randomByteChangesNeverIncreaseTheBalance` (200 cases) | ✅ Pass |
| — | FR-08 | `pinMustBe4to8Digits`, `correctPinIsAcceptedWrongPinIsRefused`, `pinIsNotStoredInClear…` | ✅ Pass |
| — | FR-11 | 6 tests in `CancelAndRefundTest` (within 2 min, not twice, not after 2 min, not on another wristband, not after use elsewhere, interrupted cancel applied once) | ✅ Pass |
| — | FR-12 | `productsAreParsedFromLines`, `badLinesAreIgnoredAndListIsLimited` | ✅ Pass |
| — | FR-13 | `refundGivesBackAllTheCredit`, `refundOfEmptyWristbandIsRefused`, `interruptedRefundIsNotPaidTwice` | ✅ Pass |

Total: **45 tests, 45 passed** — also confirmed on the team Mac in Android Studio Rabbit 2 with the real Android SDK (`./gradlew :app:testDebugUnitTest`, 4 Dec 2026, 5.2 s) (`MoneyTest`, `RecordCodecTest`, `WristbandServiceTest`, `CancelAndRefundTest`, `TransactionLogTest`, `PinAndProductsTest`).

Quality check of the tests: when the "no double charge" protection is removed from the code on purpose, `t07_…` fails (balance 5.00 instead of 7.50). So the test really detects the defect.

## Tests still to run on the real phone + wristbands

| Test ID | What | Status |
|---|---|---|
| T-01 | Full flow (activate, top up, pay, kiosk) in **airplane mode** (NFR-01) | ☐ needs wristbands |
| T-06 | Edit the balance with a generic NFC app (e.g. NXP TagWriter) → *Invalid wristband* | ☐ needs wristbands |
| T-07 | Pull the wristband away during a payment, 20 times → never a wrong balance | ☐ needs wristbands |
| T-08 | 50 timed payments, ≥ 95% within 2 s (NFR-02) | ☐ needs wristbands |
| T-09 | 10 operations → log shows 10 rows → CSV opens in Excel | ☐ needs wristbands |
| T-10 | Usability: 5 people who never used the app complete a payment within 15 s after 2 min of explanation (NFR-06) | ☐ needs wristbands |

Record the results in this table (date, result, notes) and open a GitHub Issue with label `bug` for every failure.
