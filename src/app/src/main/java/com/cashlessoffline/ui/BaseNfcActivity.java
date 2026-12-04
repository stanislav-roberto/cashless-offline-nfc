package com.cashlessoffline.ui;

import android.app.Activity;
import android.content.Intent;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Bundle;
import android.widget.TextView;

import com.cashlessoffline.R;
import com.cashlessoffline.core.AppMode;
import com.cashlessoffline.core.Money;
import com.cashlessoffline.core.PinHasher;
import com.cashlessoffline.core.TransactionLog;
import com.cashlessoffline.core.WristbandService;
import com.cashlessoffline.core.WristbandService.Result;
import com.cashlessoffline.nfc.NtagTagMemory;
import com.cashlessoffline.nfc.UnsupportedTagException;

import java.io.IOException;

/**
 * Common code of the three mode screens (Cashier, Stand, Kiosk):
 * NFC reader mode, status bar, balance, settings button and transaction log.
 *
 * Flow of one tap:
 *   onTagDiscovered (NFC background thread) -> handleTag() of the subclass
 *   -> write the log line if the balance changed -> showResult() on the UI thread.
 */
abstract class BaseNfcActivity extends Activity implements NfcAdapter.ReaderCallback {

    private static final int READER_FLAGS =
            NfcAdapter.FLAG_READER_NFC_A | NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK;

    static final int COLOR_WAIT = 0xFF1565C0;   // blue
    static final int COLOR_OK = 0xFF2E7D32;     // green
    static final int COLOR_WARN = 0xFFEF6C00;   // orange
    static final int COLOR_ERROR = 0xFFC62828;  // red

    protected AppSettings settings;
    protected TransactionLog log;
    private NfcAdapter nfcAdapter;
    private TextView statusText;
    private TextView balanceText;

    /** The mode this screen belongs to. */
    protected abstract AppMode mode();

    /** Name of the mode, shown in the footer. */
    protected abstract int modeNameRes();

    /** Called on the NFC thread with the connected wristband. Do NOT touch views here. */
    protected abstract Result handleTag(NtagTagMemory memory);

    /** Called on the UI thread with the result of handleTag(). */
    protected abstract void showResult(Result result);

    /** Shows the waiting message of the current state (e.g. "Tap a wristband"). */
    protected abstract void showIdle();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        settings = AppSettings.of(this);
        log = Services.log(this);
    }

    /** Subclasses call this right after setContentView(). */
    protected void initCommonViews() {
        statusText = findViewById(R.id.status_text);
        balanceText = findViewById(R.id.balance_text);
        TextView footer = findViewById(R.id.footer_text);
        footer.setText(getString(R.string.footer, getString(modeNameRes()), settings.deviceId()));
        findViewById(R.id.button_settings).setOnClickListener(v -> PinDialog.ask(this, settings,
                () -> startActivity(new Intent(this, SettingsActivity.class))));
        nfcAdapter = NfcAdapter.getDefaultAdapter(this);
    }

    protected WristbandService service() {
        return Services.wristbands(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (settings.mode() != mode()) {
            // the mode was changed in the settings: open the right screen
            startActivity(LauncherActivity.intent(this));
            finish();
            return;
        }
        if (nfcAdapter == null) {
            showStatus(getString(R.string.no_nfc), COLOR_ERROR);
            return;
        }
        if (!nfcAdapter.isEnabled()) {
            showStatus(getString(R.string.nfc_off), COLOR_ERROR);
        } else {
            showIdle();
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

    @Override
    public final void onTagDiscovered(Tag tag) {
        Result result;
        String wristbandId = null;
        boolean unsupported = false;
        try (NtagTagMemory memory = NtagTagMemory.open(tag)) {
            wristbandId = PinHasher.toHex(memory.uid());
            result = handleTag(memory);
        } catch (UnsupportedTagException e) {
            result = null; // not a wristband (bank card, health card...): nothing read or written
            unsupported = true;
        } catch (IOException e) {
            result = null; // could not even connect: nothing was written
        }
        boolean logFailed = false;
        if (result != null && result.changedBalance()) {
            try {
                log.append(new TransactionLog.Entry(System.currentTimeMillis(), service().deviceId(),
                        result.operation, wristbandId, result.amountCents, result.balanceCents));
            } catch (IOException e) {
                logFailed = true;
            }
        }
        Result shown = result;
        boolean showLogError = logFailed;
        boolean showUnsupported = unsupported;
        runOnUiThread(() -> {
            if (showUnsupported) {
                showBalance(-1);
                showStatus(getString(R.string.err_unsupported), COLOR_ERROR);
            } else if (shown == null) {
                showStatus(getString(R.string.tap_again), COLOR_WARN);
            } else {
                showResult(shown);
            }
            if (showLogError) {
                showStatus(getString(R.string.err_log), COLOR_ERROR);
            }
        });
    }

    /**
     * Shows the results that are the same on every screen.
     *
     * @return true if the result was handled here
     */
    protected boolean showCommonResult(Result result) {
        switch (result.status) {
            case INVALID_WRISTBAND:
                showBalance(-1);
                showStatus(getString(R.string.err_invalid), COLOR_ERROR);
                return true;
            case AMOUNT_NOT_ALLOWED:
                showStatus(getString(R.string.err_amount), COLOR_ERROR);
                return true;
            case WRITE_INTERRUPTED:
                showStatus(getString(R.string.err_interrupted), COLOR_WARN);
                return true;
            case READ_ERROR:
                showStatus(getString(R.string.tap_again), COLOR_WARN);
                return true;
            default:
                return false;
        }
    }

    protected void showStatus(String message, int color) {
        statusText.setText(message);
        statusText.setBackgroundColor(color);
    }

    protected void showBalance(int cents) {
        balanceText.setText(cents >= 0 ? Money.format(cents) : getString(R.string.balance_unknown));
    }
}
