# Android app — Cashless Offline NFC

Version **1.1** · Java · Android 10+ · test phone: Samsung Galaxy A12 · works **100% offline** (the app does not even ask for the Internet permission).

## How to open and run it (on a Mac)

1. Download **Android Studio** from developer.android.com/studio (choose *Mac with Apple chip* or *Mac with Intel chip*: Apple menu → *About This Mac*). Open the `.dmg` and drag Android Studio into *Applications*.
2. First start: choose **Standard** setup and let it download the Android SDK (about 15 minutes).
3. Get the code: on the GitHub page press **Code → Download ZIP** and unzip it (or *File → New → Project from Version Control* in Android Studio with the repository URL).
4. In Android Studio: **File → Open** → select the **`src`** folder of the repository (not the whole repository) → *Trust project*. Wait for "Gradle sync" to finish. If it proposes to upgrade the Android Gradle Plugin, accept.
5. **Run the tests (no phone needed):** in the Project panel right-click `app/src/test/java` → *Run 'Tests in java'*. All 45 tests must be green.
6. **Install on the Samsung A12:**
   - Phone: *Settings → About phone → Software information* → tap **Build number** 7 times. Then *Settings → Developer options* → turn on **USB debugging**.
   - Connect the phone to the Mac with a USB-C cable and tap **Allow** on the phone.
   - In Android Studio choose *Samsung SM-A125…* in the device menu at the top and press the green **Run ▶** button. The app opens on the phone and stays installed.
7. On the phone: *Settings → Connections → NFC and contactless payments* must be **ON**.

> **Only want to see the screens?** *Tools → Device Manager → Create Virtual Device* (e.g. Pixel 8) and press Run: the app opens in a virtual phone on the Mac. The virtual phone has **no NFC**, so you can see the screens and the settings but you cannot tap wristbands.

## What changed in 1.1

New interface (brand colours, cards, big buttons, app icon) · status card with icon, always visible · Stand: product grid + order summary · sound and vibration after every tap · screen kept on · demo-passphrase banner · Kiosk Back button disabled · "Unsupported card" message for bank/health cards · settings with sticky Save bar.

## What the app does

| Screen | Who | Main actions |
|---|---|---|
| **Cashier** | entrance | activate new wristband · top up (quick buttons € 5/10/20/50) · refund remaining credit · check balance |
| **Stand** | food/drink stands | product buttons build the order · Charge · cancel last payment (2 min) · check balance |
| **Kiosk** | guests | tap → balance (read only), screen resets after 8 s, Back button disabled |
| **Settings** (PIN) | organizer | mode of the device · event passphrase · products · PIN · transaction log |
| **Transaction log** | organizer | totals (cash expected, net sales) · last 100 operations · export CSV · delete |

At the **first start** the app asks to create the organizer PIN (4–8 digits). Then it opens the screen of the chosen mode. To change mode: *⚙ Settings* → PIN.

See `docs/user-guide.md` for the step-by-step guide for volunteers.

## Code structure

```
app/src/main/java/com/cashlessoffline/
├── core/                       ← pure Java, NO Android → tested with JUnit on the PC
│   ├── Money.java              ← amounts in cents, "4,50" ↔ 450
│   ├── WristbandRecord.java    ← balance, counter, device ID
│   ├── RecordCodec.java        ← 20 bytes on the tag + HMAC-SHA256 signature
│   ├── WristbandService.java   ← activate / top up / pay / cancel / refund / read
│   ├── TransactionLog.java     ← CSV log on the device + totals
│   ├── PinHasher.java          ← organizer PIN (salted SHA-256, never in clear)
│   ├── ProductList.java        ← "Panino 4,50" lines → product buttons
│   ├── EventKey.java           ← key derived from the event passphrase
│   ├── AppMode.java            ← CASHIER / STAND / KIOSK
│   └── TagMemory.java          ← interface "a tag with 4-byte pages"
├── nfc/NtagTagMemory.java      ← real NTAG wristband via Android NFC
└── ui/                         ← screens
    ├── LauncherActivity        ← opens the screen of the current mode
    ├── BaseNfcActivity         ← common NFC + status + log code
    ├── CashierActivity · StandActivity · KioskActivity
    ├── SettingsActivity · LogActivity · PinDialog
    └── AppSettings · Services  ← saved settings, shared service and log
app/src/test/java/…/core/       ← 45 JUnit tests (see tests/README.md)
```

### Memory layout on the wristband (NTAG213/215/216)

| Pages | Content |
|---|---|
| 4–8 | Slot A (20 bytes: version, balance, counter, device ID, MAC) |
| 9–13 | Slot B (same format) |

The current record is the valid slot with the higher counter; each write goes into the other slot and is verified.

## Known limits

- The **demo passphrase is public** (it is in this repository). For a real event the organizer must set a new one on every device (Settings shows a warning while the demo one is in use).
- The NTAG write password (PWD_AUTH) is not used: security relies on the signature.
- A saved copy of old wristband data could be restored by an expert attacker (see `docs/feasibility.md` §3.2, residual risk); the logs make it detectable after the event.
- In Kiosk mode the Back button is disabled, but the Home button still works: use Android **App pinning** (search *Pin windows* in the phone Settings).
