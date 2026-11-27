# Android app — Cashless Offline NFC

Version **0.1-spike** (work package 4.1 — NFC core + test screen). Java · Android 10+ · tested target: Samsung Galaxy A20.

## How to open, run and test

1. Install **Android Studio** (free) on your PC.
2. *File → Open* → select this **`src`** folder (not the whole repository). Wait for the Gradle sync to finish (the first time it downloads Gradle and the Android SDK — it can take 10–15 minutes). If Android Studio proposes to upgrade the Android Gradle Plugin, accept.
3. **Unit tests (no phone needed):** in the Project panel right-click `app/src/test/java` → *Run 'Tests in java'*. All 26 tests must be green.
4. **Install on the Samsung A20:**
   - On the phone: *Settings → About phone → Software information* → tap **Build number** 7 times → *Developer options* → enable **USB debugging**.
   - Connect the phone with a USB cable, accept the request on the phone.
   - In Android Studio select the phone in the device list and press **Run ▶**.
5. On the phone: *Settings → Connections → NFC* must be **ON**.

## How to use the test screen

| You want to… | Do this |
|---|---|
| Activate a new wristband | *Activate new wristband* → tap the wristband |
| Top up | type the amount (e.g. `20`) → *Top up* → tap |
| Charge an order | type the amount (e.g. `4,50`) → *Charge* → tap |
| Check the balance | just tap the wristband (or *Cancel / check balance*) |

The NFC antenna of the Samsung A20 is in the **middle of the back**: hold the wristband there for about 1 second.

## Code structure

```
app/src/main/java/com/cashlessoffline/
├── core/                    ← pure Java, NO Android: tested with JUnit on the PC
│   ├── Money.java           ← amounts in cents, parse "4,50", format "€ 4,50"
│   ├── WristbandRecord.java ← balance, counter, device ID
│   ├── RecordCodec.java     ← 20 bytes on the tag + HMAC-SHA256 signature
│   ├── WristbandService.java← activate / top up / pay / read, two slots, no double charge
│   ├── TagMemory.java       ← interface "a tag with 4-byte pages"
│   └── EventKey.java        ← secret key of the event (DEMO key in the prototype!)
├── nfc/NtagTagMemory.java   ← real NTAG wristband through Android NFC
└── ui/                      ← screen (MainActivity) and device ID
app/src/test/java/…/core/    ← JUnit tests T-02 … T-07 (see docs/requirements.md §7)
```

### Memory layout on the wristband (NTAG213/215/216)

| Pages | Content |
|---|---|
| 4–8 | Slot A (20 bytes: version, balance, counter, device ID, MAC) |
| 9–13 | Slot B (same format) |

The current record is the valid slot with the higher counter; each write goes into the other slot.

## Known limits of this version

- The event key is fixed in the code (public repository): fine for a school demo, **not** for a real event.
- The NTAG write password (PWD_AUTH) is not used yet.
- No transaction log and no PIN yet (work packages 4.5 and 4.6).
