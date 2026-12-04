package com.cashlessoffline.nfc;

import android.nfc.Tag;
import android.nfc.tech.MifareUltralight;
import android.nfc.tech.NfcA;

import com.cashlessoffline.core.TagMemory;

import java.io.Closeable;
import java.io.IOException;

/**
 * Real wristband (NTAG213/215/216 or MIFARE Ultralight) accessed through Android NFC.
 *
 * Uses the MifareUltralight API when the phone offers it; otherwise sends the raw
 * NTAG commands through NfcA:
 *   READ  = 0x30 page        -> returns 16 bytes (4 pages)
 *   WRITE = 0xA2 page b0..b3 -> writes 1 page
 */
public final class NtagTagMemory implements TagMemory, Closeable {

    private static final int TIMEOUT_MS = 500;
    private static final byte CMD_READ = 0x30;
    private static final byte CMD_WRITE = (byte) 0xA2;

    private final MifareUltralight ultralight;   // null if not supported by the phone
    private final NfcA nfcA;                     // used only if ultralight is null
    private final byte[] uid;

    private NtagTagMemory(MifareUltralight ultralight, NfcA nfcA, byte[] uid) {
        this.ultralight = ultralight;
        this.nfcA = nfcA;
        this.uid = uid;
    }

    /**
     * Connects to the tag that was just tapped.
     *
     * @throws UnsupportedTagException if it is not an NTAG / Ultralight chip
     *         (bank cards, health cards, MIFARE Classic badges...)
     */
    public static NtagTagMemory open(Tag tag) throws IOException {
        byte[] uid = tag.getId();
        NfcA check = NfcA.get(tag);
        if (check == null) {
            throw new UnsupportedTagException("Not an NFC-A tag");
        }
        // NTAG and MIFARE Ultralight always answer with SAK = 0x00.
        // Bank/health cards (ISO 14443-4) and MIFARE Classic use other values.
        if (check.getSak() != 0x00) {
            throw new UnsupportedTagException("Unsupported chip, SAK=" + check.getSak());
        }
        MifareUltralight ultralight = MifareUltralight.get(tag);
        if (ultralight != null) {
            try {
                ultralight.connect();
                ultralight.setTimeout(TIMEOUT_MS);
            } catch (IOException e) {
                closeQuietly(ultralight::close);
                throw e;
            }
            return new NtagTagMemory(ultralight, null, uid);
        }
        NfcA nfcA = NfcA.get(tag);
        if (nfcA == null) {
            throw new IOException("Not an NFC-A tag");
        }
        try {
            nfcA.connect();
            nfcA.setTimeout(TIMEOUT_MS);
        } catch (IOException e) {
            closeQuietly(nfcA::close);
            throw e;
        }
        return new NtagTagMemory(null, nfcA, uid);
    }

    private interface Closer {
        void close() throws IOException;
    }

    /** Releases the connection even if the wristband was pulled away during connect. */
    private static void closeQuietly(Closer closer) {
        try {
            closer.close();
        } catch (IOException ignored) {
            // nothing to do: the tag is gone
        }
    }

    @Override
    public byte[] uid() {
        return uid.clone();
    }

    @Override
    public byte[] read4Pages(int startPage) throws IOException {
        byte[] data = ultralight != null
                ? ultralight.readPages(startPage)
                : nfcA.transceive(new byte[]{CMD_READ, (byte) startPage});
        if (data == null || data.length < 16) {
            throw new IOException("Short read at page " + startPage);
        }
        return data;
    }

    @Override
    public void writePage(int page, byte[] d) throws IOException {
        if (d.length != 4) {
            throw new IllegalArgumentException("A page is 4 bytes");
        }
        if (ultralight != null) {
            ultralight.writePage(page, d);
        } else {
            nfcA.transceive(new byte[]{CMD_WRITE, (byte) page, d[0], d[1], d[2], d[3]});
        }
    }

    @Override
    public void close() {
        try {
            if (ultralight != null) {
                ultralight.close();
            } else {
                nfcA.close();
            }
        } catch (IOException ignored) {
            // the tag is already gone: nothing to do
        }
    }
}
