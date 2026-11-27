package com.cashlessoffline.core;

import java.io.IOException;
import java.util.Arrays;

/**
 * An NTAG215 simulated in memory (135 pages of 4 bytes), used by the tests.
 * It can simulate a guest who pulls the wristband away:
 * after N page writes, or on the next read, it throws IOException like the real tag.
 */
final class FakeTagMemory implements TagMemory {

    private static final int PAGES = 135;

    private final byte[] uid;
    final byte[][] pages = new byte[PAGES][4];

    /** Number of writes still allowed before the "wristband is pulled away". -1 = unlimited. */
    int writesBeforeFailure = -1;
    /** If true, the next read fails once. */
    boolean failNextRead = false;
    /** When writeCount reaches this value, the next read fails once (-1 = never). */
    int failReadWhenWriteCountIs = -1;
    int writeCount = 0;

    FakeTagMemory(byte[] uid) {
        this.uid = uid.clone();
        // a factory-new NTAG215 is often NDEF formatted: page 4 = 03 00 FE 00
        pages[4] = new byte[]{0x03, 0x00, (byte) 0xFE, 0x00};
    }

    static FakeTagMemory withUid(int seed) {
        return new FakeTagMemory(new byte[]{0x04, 0x11, 0x22, 0x33, 0x44, 0x55, (byte) seed});
    }

    @Override
    public byte[] uid() {
        return uid.clone();
    }

    @Override
    public byte[] read4Pages(int startPage) throws IOException {
        if (failNextRead) {
            failNextRead = false;
            throw new IOException("Tag was lost (simulated)");
        }
        if (failReadWhenWriteCountIs >= 0 && writeCount == failReadWhenWriteCountIs) {
            failReadWhenWriteCountIs = -1;
            throw new IOException("Tag was lost before verification (simulated)");
        }
        byte[] out = new byte[16];
        for (int i = 0; i < 4; i++) {
            System.arraycopy(pages[(startPage + i) % PAGES], 0, out, i * 4, 4);
        }
        return out;
    }

    @Override
    public void writePage(int page, byte[] fourBytes) throws IOException {
        if (writesBeforeFailure == 0) {
            throw new IOException("Tag was lost during write (simulated)");
        }
        if (writesBeforeFailure > 0) {
            writesBeforeFailure--;
        }
        if (page < 4 || page > 129 || fourBytes.length != 4) {
            throw new IOException("Invalid write");
        }
        pages[page] = Arrays.copyOf(fourBytes, 4);
        writeCount++;
    }

    /** Copies the memory of another tag (simulates cloning the data onto this chip). */
    void copyMemoryFrom(FakeTagMemory other) {
        for (int i = 0; i < PAGES; i++) {
            pages[i] = Arrays.copyOf(other.pages[i], 4);
        }
    }
}
