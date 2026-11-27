# User Guide — Cashless Offline NFC

*Work package 6.1 · for organizers, cashiers and stand volunteers · version 1.0*

## Before the event (organizer)

1. Install the app on every device (cashier phone, stand phones, kiosk tablet/phone).
2. First start on each device: create the **organizer PIN** (4–8 digits). Use the same PIN everywhere.
3. In **Settings**:
   - choose the **mode** of the device: *Cashier*, *Stand* or *Kiosk*;
   - write the **event passphrase** — the **same on all devices**, at least 8 characters, kept secret. Wristbands activated with one passphrase do not work with another one;
   - for stands: write the **products**, one per line, e.g. `Panino 4,50` (max 8).
4. Turn on **NFC** on every device. Mobile data and Wi-Fi are not needed.
5. Kiosk device: turn on **App pinning** (search *Pin windows* in the phone Settings) so guests cannot leave the app.

## Cashier (entrance)

| Task | Steps |
|---|---|
| **New guest** | *Activate new wristband* → hold the wristband on the back of the phone → green "Wristband activated" |
| **Top up** | type the amount or press € 5 / 10 / 20 / 50 → *Top up* → wristband → green message → take the cash |
| **Refund at the exit** | *Refund remaining credit* → wristband → the screen says how much cash to give back → the balance becomes € 0,00 |
| **Check balance** | just hold the wristband on the phone |

Limits: a top-up is between € 1 and € 100; a wristband can hold at most € 150.

## Stand volunteer

1. Press the product buttons (each press adds the price) or type the total.
2. Press **Charge**.
3. The guest holds the wristband on the phone until the screen turns **green** (about 1 second).
4. **Red** = insufficient balance: the guest must top up at the entrance.

**Wrong order?** Within 2 minutes press *Cancel last payment* and tap the **same** wristband: the money goes back on the wristband. It works only for the last payment of that wristband made on this phone.

## Messages

| Colour / message | Meaning | What to do |
|---|---|---|
| 🟢 green | Done | Next guest |
| 🔴 *Insufficient balance* | Not enough credit | Send the guest to the cashier |
| 🔴 *Invalid wristband* | Not activated, modified or from another event | Cashier: activate it, or call the organizer |
| 🟠 *Wristband moved away* | The wristband left during the write | Tap the **same** wristband again: the app completes or confirms the payment, **never charges twice** |
| 🟠 *Hold the wristband still* | Reading failed, nothing changed | Tap again |

## After the event (organizer)

1. On each device: *⚙ Settings* → PIN → *Transaction log*.
2. Check the totals: **cash expected in the box** (cashier) and **net sales** (stands).
3. Press **Export CSV** and save the file (e.g. in *Downloads* or on a USB stick). It opens in Excel.
4. Only after exporting: *Delete log*.

## Privacy

Wristbands are anonymous: no name, phone number or e-mail is stored on the wristband or on the devices.
