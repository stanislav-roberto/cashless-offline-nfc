package com.cashlessoffline.ui;

import android.content.Context;
import android.content.SharedPreferences;

import java.security.SecureRandom;

/** Gives each phone a random device ID (1..65535), created at first launch and then kept. */
final class DeviceIdentity {

    private static final String PREFS = "cashless";
    private static final String KEY_DEVICE_ID = "device_id";

    private DeviceIdentity() {
    }

    static int get(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int id = prefs.getInt(KEY_DEVICE_ID, 0);
        if (id == 0) {
            id = 1 + new SecureRandom().nextInt(65535);
            prefs.edit().putInt(KEY_DEVICE_ID, id).apply();
        }
        return id;
    }
}
