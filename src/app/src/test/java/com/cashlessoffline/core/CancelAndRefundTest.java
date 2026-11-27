package com.cashlessoffline.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.cashlessoffline.core.WristbandService.Result;
import com.cashlessoffline.core.WristbandService.Status;

import org.junit.Before;
import org.junit.Test;

/** FR-11 (cancel last payment) and FR-13 (refund remaining credit). */
public class CancelAndRefundTest {

    private long now = 1_000_000L;
    private RecordCodec codec;
    private WristbandService cashier;
    private WristbandService stand;
    private FakeTagMemory tag;

    @Before
    public void setUp() {
        codec = new RecordCodec(EventKey.demoKey());
        cashier = new WristbandService(codec, 1, () -> now);
        stand = new WristbandService(codec, 2, () -> now);
        tag = FakeTagMemory.withUid(1);
        assertTrue(cashier.activate(tag).isOk());
        assertTrue(cashier.topUp(tag, 2000).isOk());
    }

    private int balanceOf(FakeTagMemory t) {
        Result r = new WristbandService(codec, 99).readBalance(t);
        return r.isOk() ? r.balanceCents : -1;
    }

    // ---------------------------------------------------------------- FR-11 cancel

    @Test
    public void lastPaymentIsCancelledWithinTwoMinutes() {
        assertTrue(stand.pay(tag, 450).isOk());
        assertTrue(stand.canCancelLastPayment());
        now += 60_000;

        Result cancel = stand.cancelLastPayment(tag);
        assertEquals(Status.OK, cancel.status);
        assertEquals(450, cancel.amountCents);
        assertEquals(2000, balanceOf(tag));
        assertFalse(stand.canCancelLastPayment());
    }

    @Test
    public void cannotCancelTwice() {
        assertTrue(stand.pay(tag, 450).isOk());
        assertTrue(stand.cancelLastPayment(tag).isOk());
        assertEquals(Status.NOTHING_TO_CANCEL, stand.cancelLastPayment(tag).status);
        assertEquals(2000, balanceOf(tag));
    }

    @Test
    public void cannotCancelAfterTwoMinutes() {
        assertTrue(stand.pay(tag, 450).isOk());
        now += WristbandService.CANCEL_WINDOW_MILLIS + 1;
        assertEquals(Status.NOTHING_TO_CANCEL, stand.cancelLastPayment(tag).status);
        assertEquals(1550, balanceOf(tag));
    }

    @Test
    public void cannotCancelOnAnotherWristband() {
        FakeTagMemory other = FakeTagMemory.withUid(2);
        assertTrue(cashier.activate(other).isOk());
        assertTrue(cashier.topUp(other, 1000).isOk());

        assertTrue(stand.pay(tag, 450).isOk());
        assertEquals(Status.NOTHING_TO_CANCEL, stand.cancelLastPayment(other).status);
        assertEquals(1000, balanceOf(other));
    }

    @Test
    public void cannotCancelIfTheWristbandWasUsedElsewhereInTheMeantime() {
        assertTrue(stand.pay(tag, 450).isOk());
        // the guest goes to another stand and pays there
        WristbandService otherStand = new WristbandService(codec, 3, () -> now);
        assertTrue(otherStand.pay(tag, 200).isOk());

        assertEquals(Status.NOTHING_TO_CANCEL, stand.cancelLastPayment(tag).status);
        assertEquals(1350, balanceOf(tag));
    }

    @Test
    public void interruptedCancelIsAppliedOnlyOnce() {
        assertTrue(stand.pay(tag, 450).isOk());
        tag.failReadWhenWriteCountIs = tag.writeCount + 5; // write ok, verification lost
        assertEquals(Status.WRITE_INTERRUPTED, stand.cancelLastPayment(tag).status);

        Result retry = stand.cancelLastPayment(tag);
        assertEquals(Status.OK, retry.status);
        assertTrue(retry.recovered);
        assertEquals(2000, balanceOf(tag));
        assertEquals(Status.NOTHING_TO_CANCEL, stand.cancelLastPayment(tag).status);
    }

    // ---------------------------------------------------------------- FR-13 refund

    @Test
    public void refundGivesBackAllTheCredit() {
        assertTrue(stand.pay(tag, 450).isOk());
        Result refund = cashier.refundAll(tag);
        assertEquals(Status.OK, refund.status);
        assertEquals(1550, refund.amountCents);
        assertEquals(0, refund.balanceCents);
        assertEquals(0, balanceOf(tag));
    }

    @Test
    public void refundOfEmptyWristbandIsRefused() {
        assertTrue(cashier.refundAll(tag).isOk());
        assertEquals(Status.NOTHING_TO_REFUND, cashier.refundAll(tag).status);
    }

    @Test
    public void interruptedRefundIsNotPaidTwice() {
        tag.failReadWhenWriteCountIs = tag.writeCount + 5;
        assertEquals(Status.WRITE_INTERRUPTED, cashier.refundAll(tag).status);

        Result retry = cashier.refundAll(tag);
        assertEquals(Status.OK, retry.status);
        assertTrue(retry.recovered);
        assertEquals(2000, retry.amountCents); // the cashier gives back 20.00 once
        assertEquals(0, balanceOf(tag));
    }
}
