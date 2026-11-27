package com.cashlessoffline.core;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.cashlessoffline.core.WristbandService.Result;
import com.cashlessoffline.core.WristbandService.Status;

import java.util.Random;

import org.junit.Before;
import org.junit.Test;

/**
 * Tests named after the test IDs in docs/requirements.md (traceability).
 */
public class WristbandServiceTest {

    private static final int CASHIER_DEVICE = 1;
    private static final int STAND_DEVICE = 2;

    private RecordCodec codec;
    private WristbandService cashier;
    private WristbandService stand;
    private FakeTagMemory tag;

    @Before
    public void setUp() {
        codec = new RecordCodec(EventKey.demoKey());
        cashier = new WristbandService(codec, CASHIER_DEVICE);
        stand = new WristbandService(codec, STAND_DEVICE);
        tag = FakeTagMemory.withUid(1);
    }

    /** Activates the tag and loads the given amount (helper). */
    private void prepare(int balanceCents) {
        assertTrue(cashier.activate(tag).isOk());
        if (balanceCents > 0) {
            assertTrue(cashier.topUp(tag, balanceCents).isOk());
        }
    }

    private int balanceOf(FakeTagMemory t) {
        Result r = new WristbandService(codec, 99).readBalance(t);
        return r.isOk() ? r.balanceCents : -1;
    }

    // ---------------------------------------------------------------- T-04 activation and top-up

    @Test
    public void t04_newWristbandIsActivatedWithZeroThenToppedUp() {
        assertEquals(Status.INVALID_WRISTBAND, cashier.readBalance(tag).status);

        Result activated = cashier.activate(tag);
        assertEquals(Status.OK, activated.status);
        assertEquals(0, activated.balanceCents);

        Result topUp = cashier.topUp(tag, 2000);
        assertEquals(Status.OK, topUp.status);
        assertEquals(2000, topUp.balanceCents);
        assertEquals(2000, balanceOf(tag));
    }

    @Test
    public void activatingTwiceDoesNotResetTheBalance() {
        prepare(1500);
        Result again = cashier.activate(tag);
        assertEquals(Status.ALREADY_ACTIVE, again.status);
        assertEquals(1500, balanceOf(tag));
    }

    // ---------------------------------------------------------------- T-02 / T-03 payments

    @Test
    public void t02_paymentDeductsTheAmount() {
        prepare(1000);
        Result paid = stand.pay(tag, 450);
        assertEquals(Status.OK, paid.status);
        assertEquals(550, paid.balanceCents);
        assertEquals(550, balanceOf(tag));
    }

    @Test
    public void t03_paymentWithInsufficientBalanceIsRejected() {
        prepare(300);
        Result paid = stand.pay(tag, 450);
        assertEquals(Status.INSUFFICIENT_BALANCE, paid.status);
        assertEquals(300, paid.balanceCents);
        assertEquals(300, balanceOf(tag));
    }

    @Test
    public void exactBalanceCanBeSpent() {
        prepare(450);
        assertEquals(0, stand.pay(tag, 450).balanceCents);
    }

    @Test
    public void fiftyPaymentsInARowAreAllCorrect() {
        prepare(1000);
        for (int i = 1; i <= 50; i++) {
            Result r = stand.pay(tag, 10);
            assertEquals("payment " + i, Status.OK, r.status);
            assertEquals(1000 - i * 10, r.balanceCents);
        }
        assertEquals(500, balanceOf(tag));
    }

    // ---------------------------------------------------------------- limits (FR-01, FR-09)

    @Test
    public void topUpOutsideAllowedRangeIsRefused() {
        prepare(0);
        assertEquals(Status.AMOUNT_NOT_ALLOWED, cashier.topUp(tag, 50).status);     // 0.50
        assertEquals(Status.AMOUNT_NOT_ALLOWED, cashier.topUp(tag, 10001).status);  // 100.01
        assertEquals(0, balanceOf(tag));
    }

    @Test
    public void balanceCannotExceedMaximum() {
        prepare(10000);
        assertTrue(cashier.topUp(tag, 4000).isOk());                         // 140.00
        Result tooMuch = cashier.topUp(tag, 2000);                           // would be 160.00
        assertEquals(Status.BALANCE_LIMIT, tooMuch.status);
        assertEquals(14000, balanceOf(tag));
    }

    // ---------------------------------------------------------------- T-05 kiosk is read-only

    @Test
    public void t05_kioskReadDoesNotWrite() {
        prepare(720);
        byte[][] before = snapshot(tag);
        int writesBefore = tag.writeCount;

        Result r = new WristbandService(codec, 3).readBalance(tag);
        assertEquals(Status.OK, r.status);
        assertEquals(720, r.balanceCents);
        assertEquals(writesBefore, tag.writeCount);
        for (int i = 0; i < before.length; i++) {
            assertArrayEquals(before[i], tag.pages[i]);
        }
    }

    // ---------------------------------------------------------------- T-06 tampering (FR-06, NFR-04)

    @Test
    public void t06_balanceEditedWithExternalAppIsRejected_10times() {
        Random random = new Random(6);
        for (int test = 0; test < 10; test++) {
            tag = FakeTagMemory.withUid(10 + test);
            prepare(500);
            // attacker writes a higher balance in both slots (bytes 1-4 of each slot)
            int fakeBalance = 5000 + random.nextInt(90000);
            writeBalanceBytes(WristbandService.SLOT_A_PAGE, fakeBalance);
            writeBalanceBytes(WristbandService.SLOT_B_PAGE, fakeBalance);

            assertEquals("test " + test, Status.INVALID_WRISTBAND, stand.readBalance(tag).status);
            assertEquals("test " + test, Status.INVALID_WRISTBAND, stand.pay(tag, 100).status);
        }
    }

    @Test
    public void randomByteChangesNeverIncreaseTheBalance() {
        Random random = new Random(42);
        for (int test = 0; test < 200; test++) {
            tag = FakeTagMemory.withUid(test);
            prepare(800);
            assertTrue(stand.pay(tag, 300).isOk());                  // real balance 5.00
            int page = 4 + random.nextInt(10);
            tag.pages[page][random.nextInt(4)] ^= (byte) (1 + random.nextInt(255));
            int seen = balanceOf(tag);
            assertTrue("balance increased in test " + test, seen <= 800);
        }
    }

    @Test
    public void dataClonedOntoAnotherWristbandIsRejected() {
        prepare(5000);
        FakeTagMemory clone = FakeTagMemory.withUid(99);
        clone.copyMemoryFrom(tag);
        assertEquals(Status.INVALID_WRISTBAND, stand.readBalance(clone).status);
    }

    // ---------------------------------------------------------------- T-07 interrupted writes (NFR-03)

    @Test
    public void t07_interruptedPayment_20cases_balanceIsAlwaysValidAndChargedOnce() {
        for (int test = 0; test < 20; test++) {
            tag = FakeTagMemory.withUid(50 + test);
            prepare(1000);
            WristbandService standDevice = new WristbandService(codec, STAND_DEVICE);

            if (test < 15) {
                // pulled away after 0..4 of the 5 page writes
                tag.writesBeforeFailure = test % 5;
            } else {
                // write completed, but pulled away before the verification read
                tag.failReadWhenWriteCountIs = tag.writeCount + 5;
            }

            Result first = standDevice.pay(tag, 250);
            assertEquals("test " + test, Status.WRITE_INTERRUPTED, first.status);
            tag.writesBeforeFailure = -1;

            // the wristband always holds a VALID balance: the old one or the new one
            int afterInterruption = balanceOf(tag);
            assertTrue("test " + test + " balance=" + afterInterruption,
                    afterInterruption == 1000 || afterInterruption == 750);

            // the volunteer asks to tap again: the payment is applied exactly once
            Result retry = standDevice.pay(tag, 250);
            assertEquals("test " + test, Status.OK, retry.status);
            assertEquals("test " + test, 750, retry.balanceCents);
            assertEquals("test " + test, 750, balanceOf(tag));
            assertFalse(standDevice.hasPendingWrite());
        }
    }

    @Test
    public void readErrorBeforeWritingChangesNothing() {
        prepare(1000);
        int writes = tag.writeCount;
        tag.failNextRead = true;
        assertEquals(Status.READ_ERROR, stand.pay(tag, 100).status);
        assertEquals(writes, tag.writeCount);
        assertEquals(1000, balanceOf(tag));
    }

    // ---------------------------------------------------------------- two devices, one event key

    @Test
    public void cashierAndStandAreDifferentDevicesWithTheSameKey() {
        prepare(2000);
        assertTrue(stand.pay(tag, 500).isOk());
        assertTrue(cashier.topUp(tag, 1000).isOk());
        assertEquals(2500, balanceOf(tag));
    }

    // ---------------------------------------------------------------- helpers

    private void writeBalanceBytes(int slotPage, int balance) {
        // slot bytes 1-4 = balance: byte 1-3 are in the first page, byte 4 in the second
        byte[] first = tag.pages[slotPage].clone();
        first[1] = (byte) (balance >>> 24);
        first[2] = (byte) (balance >>> 16);
        first[3] = (byte) (balance >>> 8);
        byte[] second = tag.pages[slotPage + 1].clone();
        second[0] = (byte) balance;
        tag.pages[slotPage] = first;
        tag.pages[slotPage + 1] = second;
    }

    private static byte[][] snapshot(FakeTagMemory t) {
        byte[][] copy = new byte[t.pages.length][];
        for (int i = 0; i < t.pages.length; i++) {
            copy[i] = t.pages[i].clone();
        }
        return copy;
    }
}
