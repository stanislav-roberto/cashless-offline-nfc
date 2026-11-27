package com.cashlessoffline.core;

import java.io.IOException;

/**
 * Minimal view of an NFC tag memory (NTAG21x / NFC Forum Type 2).
 * Memory is organised in PAGES of 4 bytes.
 *
 * The real implementation talks to the wristband through Android NFC
 * ({@code com.cashlessoffline.nfc.NtagTagMemory}); the tests use a fake
 * in-memory tag, so the logic can be tested without hardware.
 */
public interface TagMemory {

    /** Unique ID of the chip (7 bytes for NTAG). Cannot be changed. */
    byte[] uid();

    /** Reads 4 pages (16 bytes) starting from {@code startPage}. */
    byte[] read4Pages(int startPage) throws IOException;

    /** Writes exactly 4 bytes into {@code page}. */
    void writePage(int page, byte[] fourBytes) throws IOException;
}
