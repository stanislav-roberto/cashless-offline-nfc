package com.cashlessoffline.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.widget.EditText;
import android.widget.FrameLayout;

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
        // margin around the field, like the dialog title
        FrameLayout container = new FrameLayout(activity);
        int padding = Math.round(24 * activity.getResources().getDisplayMetrics().density);
        container.setPadding(padding, padding / 3, padding, 0);
        container.addView(input);
        new AlertDialog.Builder(activity)
                .setTitle(R.string.pin_title)
                .setView(container)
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
