package com.cashlessoffline.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.cashlessoffline.core.AppMode;

/**
 * Entry point of the app: opens the screen of the mode chosen in the settings.
 * On the very first start (no PIN yet) it opens the settings to create the organizer PIN.
 */
public class LauncherActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        startActivity(intent(this));
        finish();
    }

    /** Intent that opens the right screen and clears the previous ones. */
    static Intent intent(Context context) {
        AppSettings settings = AppSettings.of(context);
        Class<?> target = settings.hasPin() ? screenFor(settings.mode()) : SettingsActivity.class;
        Intent intent = new Intent(context, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        return intent;
    }

    static Class<?> screenFor(AppMode mode) {
        switch (mode) {
            case STAND:
                return StandActivity.class;
            case KIOSK:
                return KioskActivity.class;
            case CASHIER:
            default:
                return CashierActivity.class;
        }
    }
}
