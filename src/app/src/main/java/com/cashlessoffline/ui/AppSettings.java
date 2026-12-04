package com.cashlessoffline.ui;

import android.content.Context;
import android.content.SharedPreferences;

import com.cashlessoffline.core.AppMode;
import com.cashlessoffline.core.EventKey;
import com.cashlessoffline.core.PinHasher;
import com.cashlessoffline.core.ProductList;

import java.security.SecureRandom;

/** Settings of this device, saved in the phone (SharedPreferences). */
final class AppSettings {

    private static final String PREFS = "cashless";
    private static final String KEY_DEVICE_ID = "device_id";
    private static final String KEY_MODE = "mode";
    private static final String KEY_PIN_SALT = "pin_salt";
    private static final String KEY_PIN_HASH = "pin_hash";
    private static final String KEY_PASSPHRASE = "passphrase";
    private static final String KEY_PRODUCTS = "products";
    private static final String KEY_FEEDBACK = "feedback";

    private final SharedPreferences prefs;

    private AppSettings(SharedPreferences prefs) {
        this.prefs = prefs;
    }

    static AppSettings of(Context context) {
        return new AppSettings(context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE));
    }

    /** Random ID (1..65535) created at first launch, written on the wristband and in the log. */
    int deviceId() {
        int id = prefs.getInt(KEY_DEVICE_ID, 0);
        if (id == 0) {
            id = 1 + new SecureRandom().nextInt(65535);
            prefs.edit().putInt(KEY_DEVICE_ID, id).apply();
        }
        return id;
    }

    AppMode mode() {
        try {
            return AppMode.valueOf(prefs.getString(KEY_MODE, AppMode.CASHIER.name()));
        } catch (IllegalArgumentException e) {
            return AppMode.CASHIER;
        }
    }

    void setMode(AppMode mode) {
        prefs.edit().putString(KEY_MODE, mode.name()).apply();
    }

    boolean hasPin() {
        return prefs.getString(KEY_PIN_HASH, null) != null;
    }

    boolean checkPin(String pin) {
        return PinHasher.verify(pin, prefs.getString(KEY_PIN_SALT, null), prefs.getString(KEY_PIN_HASH, null));
    }

    void setPin(String pin) {
        String salt = PinHasher.newSalt();
        prefs.edit()
                .putString(KEY_PIN_SALT, salt)
                .putString(KEY_PIN_HASH, PinHasher.hash(pin, salt))
                .apply();
    }

    String passphrase() {
        return prefs.getString(KEY_PASSPHRASE, EventKey.DEMO_PASSPHRASE);
    }

    boolean usesDemoPassphrase() {
        return EventKey.DEMO_PASSPHRASE.equals(passphrase());
    }

    void setPassphrase(String passphrase) {
        prefs.edit().putString(KEY_PASSPHRASE, passphrase).apply();
    }

    String productsText() {
        return prefs.getString(KEY_PRODUCTS, ProductList.DEFAULT_TEXT);
    }

    void setProductsText(String text) {
        prefs.edit().putString(KEY_PRODUCTS, text).apply();
    }

    /** Sound and vibration after every tap (default: on). */
    boolean feedbackEnabled() {
        return prefs.getBoolean(KEY_FEEDBACK, true);
    }

    void setFeedbackEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_FEEDBACK, enabled).apply();
    }
}
