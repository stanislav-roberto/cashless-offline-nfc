package com.cashlessoffline.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class RecordCodecTest {

    private static final byte[] UID = {0x04, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06};
    private final RecordCodec codec = new RecordCodec(EventKey.demoKey());

    @Test
    public void encodeThenDecodeGivesSameRecord() {
        WristbandRecord in = new WristbandRecord(RecordCodec.FORMAT_VERSION, 1250, 7, 4242);
        byte[] bytes = codec.encode(UID, in);
        assertEquals(RecordCodec.RECORD_SIZE, bytes.length);

        WristbandRecord out = codec.decode(UID, bytes);
        assertNotNull(out);
        assertEquals(1250, out.balanceCents);
        assertEquals(7, out.counter);
        assertEquals(4242, out.deviceId);
    }

    @Test
    public void changedBalanceIsRejected() {
        byte[] bytes = codec.encode(UID, new WristbandRecord(1, 500, 3, 1));
        bytes[4] = (byte) 0xFF; // attacker changes the lowest byte of the balance
        assertNull(codec.decode(UID, bytes));
    }

    @Test
    public void dataCopiedToAnotherChipIsRejected() {
        byte[] bytes = codec.encode(UID, new WristbandRecord(1, 5000, 3, 1));
        byte[] otherUid = UID.clone();
        otherUid[6] = 0x07;
        assertNull(codec.decode(otherUid, bytes));
    }

    @Test
    public void dataFromAnotherEventKeyIsRejected() {
        byte[] bytes = codec.encode(UID, new WristbandRecord(1, 5000, 3, 1));
        RecordCodec otherEvent = new RecordCodec(EventKey.fromPassphrase("another-event"));
        assertNull(otherEvent.decode(UID, bytes));
    }

    @Test
    public void emptyMemoryIsRejected() {
        assertNull(codec.decode(UID, new byte[RecordCodec.RECORD_SIZE]));
    }
}
