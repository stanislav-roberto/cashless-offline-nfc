package com.cashlessoffline.core;

/**
 * The data that lives on a wristband (one "slot").
 * Immutable: every change creates a new record with counter + 1.
 */
public final class WristbandRecord {

    /** Version of the data format, so we can change it in the future. */
    public final int version;
    /** Current credit in cents. Never negative. */
    public final int balanceCents;
    /** Increases by 1 at every write: the slot with the higher counter is the current one. */
    public final int counter;
    /** ID (1..65535) of the device that wrote this record last. */
    public final int deviceId;

    public WristbandRecord(int version, int balanceCents, int counter, int deviceId) {
        this.version = version;
        this.balanceCents = balanceCents;
        this.counter = counter;
        this.deviceId = deviceId;
    }

    /** Returns the next record: new balance, counter + 1, written by {@code byDeviceId}. */
    public WristbandRecord next(int newBalanceCents, int byDeviceId) {
        return new WristbandRecord(version, newBalanceCents, counter + 1, byDeviceId);
    }

    @Override
    public String toString() {
        return "WristbandRecord{balance=" + balanceCents + ", counter=" + counter
                + ", device=" + deviceId + ", v=" + version + "}";
    }
}
