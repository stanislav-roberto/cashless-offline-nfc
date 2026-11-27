package com.cashlessoffline.core;

import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Arrays;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Converts a {@link WristbandRecord} to/from the 20 bytes stored on the tag,
 * and protects it with a signature (MAC).
 *
 * <pre>
 * byte  0      format version
 * bytes 1-4    balance in cents (int, big-endian)
 * bytes 5-8    counter (int)
 * bytes 9-10   device ID (unsigned short)
 * byte  11     reserved (0)
 * bytes 12-19  MAC = first 8 bytes of HMAC-SHA256(key, chip UID + bytes 0-11)
 * </pre>
 *
 * The MAC includes the chip UID, so the data copied onto another wristband is invalid.
 * Without the secret key nobody can create a valid MAC for a new balance.
 */
public final class RecordCodec {

    public static final int FORMAT_VERSION = 1;
    public static final int RECORD_SIZE = 20;      // = 5 pages of 4 bytes
    private static final int BODY_SIZE = 12;
    private static final int MAC_SIZE = 8;
    private static final String MAC_ALGORITHM = "HmacSHA256";

    private final SecretKeySpec key;

    public RecordCodec(byte[] secretKey) {
        if (secretKey == null || secretKey.length < 16) {
            throw new IllegalArgumentException("Key must be at least 16 bytes");
        }
        this.key = new SecretKeySpec(secretKey.clone(), MAC_ALGORITHM);
    }

    /** Builds the 20 bytes to write on the tag with the given UID. */
    public byte[] encode(byte[] uid, WristbandRecord record) {
        if (record.balanceCents < 0) {
            throw new IllegalArgumentException("Negative balance");
        }
        if (record.deviceId < 0 || record.deviceId > 0xFFFF) {
            throw new IllegalArgumentException("Device ID out of range");
        }
        ByteBuffer buffer = ByteBuffer.allocate(RECORD_SIZE);
        buffer.put((byte) record.version);
        buffer.putInt(record.balanceCents);
        buffer.putInt(record.counter);
        buffer.putShort((short) record.deviceId);
        buffer.put((byte) 0);
        byte[] body = Arrays.copyOf(buffer.array(), BODY_SIZE);
        buffer.put(mac(uid, body));
        return buffer.array();
    }

    /**
     * Reads the 20 bytes from the tag.
     *
     * @return the record, or {@code null} if the data is empty, damaged,
     *         modified, or was written for another chip
     */
    public WristbandRecord decode(byte[] uid, byte[] data) {
        if (data == null || data.length < RECORD_SIZE) {
            return null;
        }
        byte[] body = Arrays.copyOf(data, BODY_SIZE);
        byte[] storedMac = Arrays.copyOfRange(data, BODY_SIZE, RECORD_SIZE);
        // constant-time comparison: does not leak how many bytes were correct
        if (!MessageDigest.isEqual(storedMac, mac(uid, body))) {
            return null;
        }
        ByteBuffer buffer = ByteBuffer.wrap(data);
        int version = buffer.get() & 0xFF;
        int balance = buffer.getInt();
        int counter = buffer.getInt();
        int deviceId = buffer.getShort() & 0xFFFF;
        if (version != FORMAT_VERSION || balance < 0) {
            return null;
        }
        return new WristbandRecord(version, balance, counter, deviceId);
    }

    private byte[] mac(byte[] uid, byte[] body) {
        try {
            Mac mac = Mac.getInstance(MAC_ALGORITHM);
            mac.init(key);
            mac.update(uid);
            mac.update(body);
            return Arrays.copyOf(mac.doFinal(), MAC_SIZE);
        } catch (GeneralSecurityException e) {
            // HmacSHA256 is always available on Android and Java
            throw new IllegalStateException("HMAC not available", e);
        }
    }
}
