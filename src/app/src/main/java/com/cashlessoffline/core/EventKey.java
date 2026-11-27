package com.cashlessoffline.core;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Secret key shared by all staff devices of one event.
 *
 * The key is derived from the event passphrase typed by the organizer in Settings.
 * The DEMO passphrase below is used until the organizer changes it.
 * The demo passphrase is public (the code is on GitHub): anyone could create valid wristbands
 * with it, so for a real event the organizer MUST type a new secret passphrase on every device.
 */
public final class EventKey {

    public static final String DEMO_PASSPHRASE = "cashless-offline-nfc-demo-event";

    private EventKey() {
    }

    /** Derives a 32-byte key from a passphrase (SHA-256). */
    public static byte[] fromPassphrase(String passphrase) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            return sha.digest(passphrase.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    public static byte[] demoKey() {
        return fromPassphrase(DEMO_PASSPHRASE);
    }
}
