package com.cashlessoffline.core;

/** What a device is used for during the event. Changed only with the organizer PIN (FR-08). */
public enum AppMode {
    /** Entrance: activate wristbands, top up, refund. */
    CASHIER,
    /** Food/drink stand: charge orders, cancel the last payment. */
    STAND,
    /** Self-service balance check: read only (FR-05). */
    KIOSK
}
