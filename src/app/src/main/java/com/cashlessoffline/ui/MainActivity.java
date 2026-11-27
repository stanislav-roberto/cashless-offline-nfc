package com.cashlessoffline.ui;

import android.app.Activity;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import com.cashlessoffline.R;
import com.cashlessoffline.core.EventKey;
import com.cashlessoffline.core.Money;
import com.cashlessoffline.core.RecordCodec;
import com.cashlessoffline.core.WristbandService;
import com.cashlessoffline.core.WristbandService.Operation;
import com.cashlessoffline.core.WristbandService.Result;
import com.cashlessoffline.nfc.NtagTagMemory;

import java.io.IOException;

/**
 * Test app (technical spike, work package 4.1).
 *
 * The user first chooses an operation (Top up / Charge / Activate) and then taps the wristband.
 * With no operation chosen, tapping a wristband shows its balance (like the Kiosk mode).
 * After a successful operation the app goes back to "check balance", so ONE press = ONE charge.
 */
public class MainActivity extends Activity implements NfcAdapter.ReaderCallback {

    private static final int READER_FLAGS =
            NfcAdapter.FLAG_READER_NFC_A | NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK;

    private static final int COLOR_WAIT = 0xFF1565C0;   // blue
    private static final int COLOR_OK = 0xFF2E7D32;     // green
    private static final int COLOR_WARN = 0xFFEF6C00;   // orange
    private static final int COLOR_ERROR = 0xFFC62828;  // red

    private NfcAdapter nfcAdapter;
    private WristbandService service;

    // written on the UI thread, read on the NFC thread
    private volatile Operation armedOperation = Operation.READ;
    private volatile int armedAmount = 0;

    private TextView statusText;
    private TextView balanceText;
    private EditText amountInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.status_text);
        balanceText = findViewById(R.id.balance_text);
        amountInput = findViewById(R.id.amount_input);
        TextView deviceText = findViewById(R.id.device_text);

        int deviceId = DeviceIdentity.get(this);
        service = new WristbandService(new RecordCodec(EventKey.demoKey()), deviceId);
        deviceText.setText(getString(R.string.device_id, deviceId));

        findViewById(R.id.button_top_up).setOnClickListener(v -> armWithAmount(Operation.TOP_UP));
        findViewById(R.id.button_pay).setOnClickListener(v -> armWithAmount(Operation.PAY));
        findViewById(R.id.button_activate).setOnClickListener(v -> arm(Operation.ACTIVATE, 0));
        findViewById(R.id.button_cancel).setOnClickListener(v -> arm(Operation.READ, 0));

        nfcAdapter = NfcAdapter.getDefaultAdapter(this);
        if (nfcAdapter == null) {
            showStatus(getString(R.string.no_nfc), COLOR_ERROR);
        } else {
            arm(Operation.READ, 0);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (nfcAdapter == null) {
            return;
        }
        if (!nfcAdapter.isEnabled()) {
            showStatus(getString(R.string.nfc_off), COLOR_ERROR);
        }
        // reader mode: while this screen is open, every tapped tag comes to onTagDiscovered()
        nfcAdapter.enableReaderMode(this, this, READER_FLAGS, null);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (nfcAdapter != null) {
            nfcAdapter.disableReaderMode(this);
        }
    }

    // ------------------------------------------------------------------ choosing the operation

    private void armWithAmount(Operation operation) {
        try {
            int cents = Money.parse(amountInput.getText().toString());
            arm(operation, cents);
        } catch (IllegalArgumentException e) {
            showStatus(getString(R.string.invalid_amount), COLOR_ERROR);
        }
    }

    private void arm(Operation operation, int amountCents) {
        armedAmount = amountCents;
        armedOperation = operation;
        switch (operation) {
            case ACTIVATE:
                showStatus(getString(R.string.tap_to_activate), COLOR_WAIT);
                break;
            case TOP_UP:
                showStatus(getString(R.string.tap_to_top_up, Money.format(amountCents)), COLOR_WAIT);
                break;
            case PAY:
                showStatus(getString(R.string.tap_to_pay, Money.format(amountCents)), COLOR_WAIT);
                break;
            default:
                showStatus(getString(R.string.tap_to_read), COLOR_WAIT);
                break;
        }
    }

    /** Back to "check balance" without changing the message on screen. */
    private void disarm() {
        armedOperation = Operation.READ;
        armedAmount = 0;
    }

    // ------------------------------------------------------------------ NFC (background thread)

    @Override
    public void onTagDiscovered(Tag tag) {
        Operation operation = armedOperation;
        int amount = armedAmount;
        Result result;
        try (NtagTagMemory memory = NtagTagMemory.open(tag)) {
            result = execute(memory, operation, amount);
        } catch (IOException e) {
            result = null; // could not even connect: nothing was written
        }
        Result shown = result;
        runOnUiThread(() -> showResult(operation, amount, shown));
    }

    private Result execute(NtagTagMemory memory, Operation operation, int amount) {
        switch (operation) {
            case ACTIVATE:
                return service.activate(memory);
            case TOP_UP:
                return service.topUp(memory, amount);
            case PAY:
                return service.pay(memory, amount);
            default:
                return service.readBalance(memory);
        }
    }

    // ------------------------------------------------------------------ showing the result (UI thread)

    private void showResult(Operation operation, int amount, Result result) {
        if (result == null) {
            showStatus(getString(R.string.tap_again), COLOR_WARN);
            return; // operation stays armed: tap again
        }
        switch (result.status) {
            case OK:
                showBalance(result.balanceCents);
                showStatus(successMessage(operation, amount), COLOR_OK);
                disarm();
                break;
            case INVALID_WRISTBAND:
                showBalance(-1);
                showStatus(getString(R.string.err_invalid), COLOR_ERROR);
                disarm();
                break;
            case ALREADY_ACTIVE:
                showBalance(result.balanceCents);
                showStatus(getString(R.string.err_already_active), COLOR_WARN);
                disarm();
                break;
            case INSUFFICIENT_BALANCE:
                showBalance(result.balanceCents);
                showStatus(getString(R.string.err_insufficient, Money.format(result.balanceCents)), COLOR_ERROR);
                disarm();
                break;
            case AMOUNT_NOT_ALLOWED:
                showStatus(getString(R.string.err_amount), COLOR_ERROR);
                disarm();
                break;
            case BALANCE_LIMIT:
                showBalance(result.balanceCents);
                showStatus(getString(R.string.err_limit, Money.format(result.balanceCents)), COLOR_ERROR);
                disarm();
                break;
            case WRITE_INTERRUPTED:
                showStatus(getString(R.string.err_interrupted), COLOR_WARN);
                break; // stays armed: the next tap completes or confirms the operation
            case READ_ERROR:
            default:
                showStatus(getString(R.string.tap_again), COLOR_WARN);
                break; // stays armed
        }
    }

    private String successMessage(Operation operation, int amount) {
        switch (operation) {
            case ACTIVATE:
                return getString(R.string.ok_activate);
            case TOP_UP:
                return getString(R.string.ok_top_up, Money.format(amount));
            case PAY:
                return getString(R.string.ok_pay, Money.format(amount));
            default:
                return getString(R.string.ok_read);
        }
    }

    private void showStatus(String message, int color) {
        statusText.setText(message);
        statusText.setBackgroundColor(color);
    }

    private void showBalance(int cents) {
        balanceText.setText(cents >= 0 ? Money.format(cents) : getString(R.string.balance_unknown));
    }
}
