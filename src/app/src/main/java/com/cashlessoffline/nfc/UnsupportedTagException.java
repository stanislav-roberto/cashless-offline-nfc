package com.cashlessoffline.nfc;

import java.io.IOException;

/**
 * The tapped card is not an NTAG / MIFARE Ultralight wristband
 * (for example a bank card, a health card or a MIFARE Classic badge).
 * Nothing is read or written on it.
 */
public final class UnsupportedTagException extends IOException {

    private static final long serialVersionUID = 1L;

    public UnsupportedTagException(String message) {
        super(message);
    }
}
