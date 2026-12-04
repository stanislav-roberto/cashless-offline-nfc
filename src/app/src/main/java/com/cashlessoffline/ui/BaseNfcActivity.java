package com.cashlessoffline.ui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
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
 * NFC reader mode, top bar, coloured status card, balance, sound/vibration,
 * transaction log.
 *
 * Flow of one tap:
 *   onTagDiscovered (NFC background thread) -> handleTag() of the subclass
 *   -> write the log line if the balance changed -> showResult() on the UI thread
 *   -> sound/vibration matching the colour shown.
 */
abstract class BaseNfcActivity extends Activity implements NfcAdapter.ReaderCallback {

    private static final int READER_FLAGS =
            NfcAdapter.FLAG_READER_NFC_A | NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK;

    /** The four states of the status card. */
    enum Tone { WAIT, OK, WARN, ERROR }

    protected AppSettings settings;
    protected TransactionLog log;
    private Feedback feedback;
    private NfcAdapter nfcAdapter;
    private View statusCard;
    private ImageView statusIcon;
    private TextView statusText;
    private TextView balanceText;
    private Tone lastTone = Tone.WAIT;

    /** The mode this screen belongs to. */
    protected abstract AppMode mode();

    /** Name of the mode, shown in the top bar. */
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
        // the screen must not switch off during the event
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    /** Subclasses call this right after setContentView(). */
    protected void initCommonViews() {
        statusCard = findViewById(R.id.status_card);
        statusIcon = findViewById(R.id.status_icon);
        statusText = findViewById(R.id.status_text);
        balanceText = findViewById(R.id.balance_text);
        TextView modeChip = findViewById(R.id.mode_chip);
        modeChip.setText(modeNameRes());
        TextView footer = findViewById(R.id.footer_text);
        footer.setText(getString(R.string.footer, getString(R.string.app_version), settings.deviceId()));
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
        feedback = new Feedback(this, settings.feedbackEnabled());
        findViewById(R.id.demo_banner)
                .setVisibility(settings.usesDemoPassphrase() ? View.VISIBLE : View.GONE);
        if (nfcAdapter == null) {
            showStatus(getString(R.string.no_nfc), Tone.ERROR);
            return;
        }
        if (!nfcAdapter.isEnabled()) {
            showStatus(getString(R.string.nfc_off), Tone.ERROR);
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
        if (feedback != null) {
            feedback.release();
            feedback = null;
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
                showStatus(getString(R.string.err_unsupported), Tone.ERROR);
            } else if (shown == null) {
                showStatus(getString(R.string.tap_again), Tone.WARN);
            } else {
                showResult(shown);
            }
            if (showLogError) {
                showStatus(getString(R.string.err_log), Tone.ERROR);
            }
            signal(lastTone);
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
                showStatus(getString(R.string.err_invalid), Tone.ERROR);
                return true;
            case AMOUNT_NOT_ALLOWED:
                showStatus(getString(R.string.err_amount), Tone.ERROR);
                return true;
            case WRITE_INTERRUPTED:
                showStatus(getString(R.string.err_interrupted), Tone.WARN);
                return true;
            case READ_ERROR:
                showStatus(getString(R.string.tap_again), Tone.WARN);
                return true;
            default:
                return false;
        }
    }

    /** Colour + icon + message of the status card. */
    protected void showStatus(String message, Tone tone) {
        lastTone = tone;
        statusText.setText(message);
        int color;
        int icon;
        switch (tone) {
            case OK:
                color = getColor(R.color.state_ok);
                icon = R.drawable.ic_check;
                break;
            case WARN:
                color = getColor(R.color.state_warn);
                icon = R.drawable.ic_warning;
                break;
            case ERROR:
                color = getColor(R.color.state_error);
                icon = R.drawable.ic_close;
                break;
            case WAIT:
            default:
                color = getColor(R.color.state_wait);
                icon = R.drawable.ic_contactless;
                break;
        }
        GradientDrawable background = (GradientDrawable) statusCard.getBackground().mutate();
        background.setColor(color);
        statusIcon.setImageResource(icon);
    }

    protected void showBalance(int cents) {
        balanceText.setText(cents >= 0 ? Money.format(cents) : getString(R.string.balance_unknown));
    }

    /** Sound + vibration after a tap, matching what the screen shows. */
    private void signal(Tone tone) {
        if (feedback == null) {
            return;
        }
        switch (tone) {
            case OK:
                feedback.success();
                break;
            case ERROR:
                feedback.error();
                break;
            case WARN:
                feedback.warning();
                break;
            default:
                break;
        }
    }
}
