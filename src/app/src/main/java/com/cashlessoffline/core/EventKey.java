package com.cashlessoffline.core;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Secret key shared by all staff devices of one event.
 *
 * PROTOTYPE ONLY: the key is derived from a passphrase written in the code.
 * Anyone who reads the source code (which is public on GitHub) could create valid wristbands.
 * In a real event the organizer would type a secret passphrase on each device
 * in the Settings screen (work package 4.5), and it would never be in the repository.
 */
public final class EventKey {

    private static final String DEMO_PASSPHRASE = "cashless-offline-nfc-demo-event";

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
