package com.cashlessoffline.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.widget.EditText;

import com.cashlessoffline.R;

/** FR-08: asks the organizer PIN before opening the settings. */
final class PinDialog {

    private PinDialog() {
    }

    static void ask(Activity activity, AppSettings settings, Runnable onCorrectPin) {
        if (!settings.hasPin()) {
            onCorrectPin.run();
            return;
        }
        EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setHint(R.string.pin_hint);
        new AlertDialog.Builder(activity)
                .setTitle(R.string.pin_title)
                .setView(input)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    if (settings.checkPin(input.getText().toString())) {
                        onCorrectPin.run();
                    } else {
                        new AlertDialog.Builder(activity)
                                .setMessage(R.string.pin_wrong)
                                .setPositiveButton(android.R.string.ok, null)
                                .show();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
