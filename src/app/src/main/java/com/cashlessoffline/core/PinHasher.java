package com.cashlessoffline.core;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * FR-08: the organizer PIN protects the settings and the change of mode.
 * The PIN is never saved in clear: we save a random "salt" and SHA-256(salt + PIN).
 */
public final class PinHasher {

    public static final int MIN_LENGTH = 4;
    public static final int MAX_LENGTH = 8;

    private PinHasher() {
    }

    /** A PIN is 4 to 8 digits. */
    public static boolean isValidPin(String pin) {
        return pin != null && pin.matches("\\d{" + MIN_LENGTH + "," + MAX_LENGTH + "}");
    }

    public static String newSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return toHex(salt);
    }

    public static String hash(String pin, String salt) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            sha.update(salt.getBytes(StandardCharsets.UTF_8));
            return toHex(sha.digest(pin.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    public static boolean verify(String pin, String salt, String expectedHash) {
        if (pin == null || salt == null || expectedHash == null) {
            return false;
        }
        byte[] a = hash(pin, salt).getBytes(StandardCharsets.UTF_8);
        byte[] b = expectedHash.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(a, b);
    }

    /** Bytes to hexadecimal text, e.g. {0x04, 0xA1} -> "04A1". Also used for wristband IDs. */
    public static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02X", b & 0xFF));
        }
        return sb.toString();
    }
}
