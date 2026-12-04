package com.cashlessoffline.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;

import com.cashlessoffline.R;
import com.cashlessoffline.core.AppMode;
import com.cashlessoffline.core.PinHasher;

/**
 * Organizer settings (opened only with the PIN, FR-08):
 * mode of the device, event passphrase, products of the stand, PIN, transaction log.
 *
 * On the very first start there is no PIN yet: the screen asks to create one.
 */
public class SettingsActivity extends Activity {

    private static final int MIN_PASSPHRASE_LENGTH = 8;

    private AppSettings settings;
    private RadioGroup modeGroup;
    private EditText passphraseInput;
    private EditText productsInput;
    private EditText pinInput;
    private EditText pinConfirmInput;
    private TextView messageText;
    private Switch feedbackSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        settings = AppSettings.of(this);

        modeGroup = findViewById(R.id.mode_group);
        passphraseInput = findViewById(R.id.passphrase_input);
        productsInput = findViewById(R.id.products_input);
        pinInput = findViewById(R.id.pin_input);
        pinConfirmInput = findViewById(R.id.pin_confirm_input);
        messageText = findViewById(R.id.settings_message);
        feedbackSwitch = findViewById(R.id.feedback_switch);
        TextView title = findViewById(R.id.settings_title);
        TextView deviceText = findViewById(R.id.device_text);

        boolean firstStart = !settings.hasPin();
        title.setText(firstStart ? R.string.setup_title : R.string.settings_title);
        findViewById(R.id.pin_change_hint).setVisibility(firstStart ? View.GONE : View.VISIBLE);
        deviceText.setText(getString(R.string.footer, getString(R.string.app_version), settings.deviceId()));
        feedbackSwitch.setChecked(settings.feedbackEnabled());

        switch (settings.mode()) {
            case STAND:
                modeGroup.check(R.id.radio_stand);
                break;
            case KIOSK:
                modeGroup.check(R.id.radio_kiosk);
                break;
            default:
                modeGroup.check(R.id.radio_cashier);
                break;
        }
        passphraseInput.setText(settings.passphrase());
        findViewById(R.id.passphrase_demo_warning)
                .setVisibility(settings.usesDemoPassphrase() ? View.VISIBLE : View.GONE);
        productsInput.setText(settings.productsText());

        findViewById(R.id.button_save).setOnClickListener(v -> save(firstStart));
        View logButton = findViewById(R.id.button_log);
        logButton.setVisibility(firstStart ? View.GONE : View.VISIBLE);
        logButton.setOnClickListener(v -> startActivity(new Intent(this, LogActivity.class)));
    }

    private void save(boolean firstStart) {
        String pin = pinInput.getText().toString();
        String pinConfirm = pinConfirmInput.getText().toString();
        boolean changePin = firstStart || !pin.isEmpty() || !pinConfirm.isEmpty();
        if (changePin) {
            if (!PinHasher.isValidPin(pin)) {
                showError(R.string.err_pin_invalid);
                return;
            }
            if (!pin.equals(pinConfirm)) {
                showError(R.string.err_pin_mismatch);
                return;
            }
        }
        String passphrase = passphraseInput.getText().toString().trim();
        if (passphrase.length() < MIN_PASSPHRASE_LENGTH) {
            showError(R.string.err_passphrase);
            return;
        }

        if (changePin) {
            settings.setPin(pin);
        }
        settings.setPassphrase(passphrase);
        settings.setProductsText(productsInput.getText().toString());
        settings.setFeedbackEnabled(feedbackSwitch.isChecked());
        settings.setMode(selectedMode());

        // open the screen of the chosen mode and close everything else
        startActivity(LauncherActivity.intent(this));
        finish();
    }

    private AppMode selectedMode() {
        int checked = modeGroup.getCheckedRadioButtonId();
        if (checked == R.id.radio_stand) {
            return AppMode.STAND;
        }
        if (checked == R.id.radio_kiosk) {
            return AppMode.KIOSK;
        }
        return AppMode.CASHIER;
    }

    private void showError(int messageRes) {
        messageText.setText(messageRes);
        messageText.setVisibility(View.VISIBLE);
    }
}
