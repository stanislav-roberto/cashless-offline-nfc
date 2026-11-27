package com.cashlessoffline.core;

import java.io.IOException;
import java.util.Arrays;

/**
 * All the operations on a wristband: activate, top up, pay, read balance.
 *
 * <h2>Two slots (A/B)</h2>
 * The wristband holds two copies of the record: slot A (pages 4-8) and slot B (pages 9-13).
 * The CURRENT record is the valid slot with the higher counter.
 * A new record is always written into the OTHER slot, then read back and verified.
 * If the guest pulls the wristband away during the write, the current slot is untouched,
 * so the balance is never corrupted (requirement NFR-03).
 *
 * <h2>No double charge</h2>
 * If the write is interrupted we do not know whether it was completed.
 * The service remembers the interrupted operation; when the same wristband is tapped again
 * for the same operation, it first checks whether the new record is already there and,
 * if so, confirms it instead of charging twice.
 *
 * This class has no Android code, so it is tested with JUnit on the PC.
 */
public final class WristbandService {

    public static final int SLOT_A_PAGE = 4;
    public static final int SLOT_B_PAGE = 9;
    private static final int PAGES_PER_SLOT = 5;

    /** FR-01: a top-up is between 1 and 100 euro. */
    public static final int MIN_TOP_UP_CENTS = 100;
    public static final int MAX_TOP_UP_CENTS = 10_000;
    /** FR-09: the balance can never exceed 150 euro. */
    public static final int MAX_BALANCE_CENTS = 15_000;

    public enum Operation { READ, ACTIVATE, TOP_UP, PAY }

    public enum Status {
        /** Operation completed and verified. */
        OK,
        /** No valid record: wristband not activated, modified, or from another event (FR-06). */
        INVALID_WRISTBAND,
        /** Activate was requested but the wristband is already active. */
        ALREADY_ACTIVE,
        /** FR-03: not enough credit for this payment. */
        INSUFFICIENT_BALANCE,
        /** The amount is outside the allowed range. */
        AMOUNT_NOT_ALLOWED,
        /** FR-09: the top-up would exceed the maximum balance. */
        BALANCE_LIMIT,
        /** The wristband moved away before reading: nothing was written. Tap again. */
        READ_ERROR,
        /** The wristband moved away during the write: tap again, the app will complete or confirm it. */
        WRITE_INTERRUPTED
    }

    /** Outcome of an operation, shown to the user. */
    public static final class Result {
        public final Status status;
        public final Operation operation;
        /** Balance after the operation, or the current balance if refused. -1 if unknown. */
        public final int balanceCents;
        public final int amountCents;
        /** True when OK comes from confirming an interrupted write (no second charge). */
        public final boolean recovered;

        Result(Status status, Operation operation, int balanceCents, int amountCents, boolean recovered) {
            this.status = status;
            this.operation = operation;
            this.balanceCents = balanceCents;
            this.amountCents = amountCents;
            this.recovered = recovered;
        }

        public boolean isOk() {
            return status == Status.OK;
        }

        @Override
        public String toString() {
            return operation + " -> " + status + " balance=" + balanceCents
                    + " amount=" + amountCents + (recovered ? " (recovered)" : "");
        }
    }

    /** What we read from the two slots. */
    private static final class State {
        WristbandRecord current;
        int targetPage = SLOT_A_PAGE;   // where the next record will be written
    }

    /** An operation whose write was interrupted, waiting for confirmation. */
    private static final class Pending {
        final byte[] uid;
        final Operation operation;
        final int amountCents;
        final int expectedCounter;
        final int expectedBalance;

        Pending(byte[] uid, Operation operation, int amountCents, int expectedCounter, int expectedBalance) {
            this.uid = uid.clone();
            this.operation = operation;
            this.amountCents = amountCents;
            this.expectedCounter = expectedCounter;
            this.expectedBalance = expectedBalance;
        }
    }

    private final RecordCodec codec;
    private final int deviceId;
    private Pending pending;

    public WristbandService(RecordCodec codec, int deviceId) {
        this.codec = codec;
        this.deviceId = deviceId;
    }

    // ------------------------------------------------------------------ public operations

    /** FR-05: reads the balance without writing anything (Kiosk mode). */
    public synchronized Result readBalance(TagMemory tag) {
        State state;
        try {
            state = readState(tag);
        } catch (IOException e) {
            return result(Status.READ_ERROR, Operation.READ, -1, 0);
        }
        clearPendingFor(tag.uid());
        if (state.current == null) {
            return result(Status.INVALID_WRISTBAND, Operation.READ, -1, 0);
        }
        return result(Status.OK, Operation.READ, state.current.balanceCents, 0);
    }

    /** FR-04: activates a new wristband with a balance of 0. */
    public synchronized Result activate(TagMemory tag) {
        State state;
        try {
            state = readState(tag);
        } catch (IOException e) {
            return result(Status.READ_ERROR, Operation.ACTIVATE, -1, 0);
        }
        Result recovered = recoverPending(tag.uid(), state, Operation.ACTIVATE, 0);
        if (recovered != null) {
            return recovered;
        }
        if (state.current != null) {
            return result(Status.ALREADY_ACTIVE, Operation.ACTIVATE, state.current.balanceCents, 0);
        }
        WristbandRecord first = new WristbandRecord(RecordCodec.FORMAT_VERSION, 0, 1, deviceId);
        return commit(tag, state, first, Operation.ACTIVATE, 0);
    }

    /** FR-01 / FR-09: adds credit. */
    public synchronized Result topUp(TagMemory tag, int amountCents) {
        if (amountCents < MIN_TOP_UP_CENTS || amountCents > MAX_TOP_UP_CENTS) {
            return result(Status.AMOUNT_NOT_ALLOWED, Operation.TOP_UP, -1, amountCents);
        }
        State state;
        try {
            state = readState(tag);
        } catch (IOException e) {
            return result(Status.READ_ERROR, Operation.TOP_UP, -1, amountCents);
        }
        Result recovered = recoverPending(tag.uid(), state, Operation.TOP_UP, amountCents);
        if (recovered != null) {
            return recovered;
        }
        if (state.current == null) {
            return result(Status.INVALID_WRISTBAND, Operation.TOP_UP, -1, amountCents);
        }
        int balance = state.current.balanceCents;
        if (balance + amountCents > MAX_BALANCE_CENTS) {
            return result(Status.BALANCE_LIMIT, Operation.TOP_UP, balance, amountCents);
        }
        return commit(tag, state, state.current.next(balance + amountCents, deviceId),
                Operation.TOP_UP, amountCents);
    }

    /** FR-02 / FR-03: deducts the order amount. */
    public synchronized Result pay(TagMemory tag, int amountCents) {
        if (amountCents <= 0 || amountCents > MAX_BALANCE_CENTS) {
            return result(Status.AMOUNT_NOT_ALLOWED, Operation.PAY, -1, amountCents);
        }
        State state;
        try {
            state = readState(tag);
        } catch (IOException e) {
            return result(Status.READ_ERROR, Operation.PAY, -1, amountCents);
        }
        Result recovered = recoverPending(tag.uid(), state, Operation.PAY, amountCents);
        if (recovered != null) {
            return recovered;
        }
        if (state.current == null) {
            return result(Status.INVALID_WRISTBAND, Operation.PAY, -1, amountCents);
        }
        int balance = state.current.balanceCents;
        if (balance < amountCents) {
            return result(Status.INSUFFICIENT_BALANCE, Operation.PAY, balance, amountCents);
        }
        return commit(tag, state, state.current.next(balance - amountCents, deviceId),
                Operation.PAY, amountCents);
    }

    /** True if an interrupted write is waiting to be confirmed. */
    public synchronized boolean hasPendingWrite() {
        return pending != null;
    }

    // ------------------------------------------------------------------ internals

    /** Reads both slots (pages 4-15 with 3 reads) and finds the current record. */
    private State readState(TagMemory tag) throws IOException {
        byte[] uid = tag.uid();
        byte[] memory = new byte[48];
        System.arraycopy(read16(tag, 4), 0, memory, 0, 16);
        System.arraycopy(read16(tag, 8), 0, memory, 16, 16);
        System.arraycopy(read16(tag, 12), 0, memory, 32, 16);

        int size = RecordCodec.RECORD_SIZE;
        WristbandRecord a = codec.decode(uid, Arrays.copyOfRange(memory, 0, size));
        WristbandRecord b = codec.decode(uid, Arrays.copyOfRange(memory, size, 2 * size));

        State state = new State();
        if (a != null && (b == null || a.counter > b.counter)) {
            state.current = a;
            state.targetPage = SLOT_B_PAGE;
        } else if (b != null) {
            state.current = b;
            state.targetPage = SLOT_A_PAGE;
        }
        return state;
    }

    private static byte[] read16(TagMemory tag, int page) throws IOException {
        byte[] data = tag.read4Pages(page);
        if (data == null || data.length < 16) {
            throw new IOException("Short read at page " + page);
        }
        return data;
    }

    /** Writes the new record in the free slot, reads it back and verifies it. */
    private Result commit(TagMemory tag, State state, WristbandRecord next,
                          Operation operation, int amountCents) {
        byte[] uid = tag.uid();
        byte[] bytes = codec.encode(uid, next);
        // remember the operation BEFORE writing: if anything fails we can recover it
        pending = new Pending(uid, operation, amountCents, next.counter, next.balanceCents);
        try {
            for (int i = 0; i < PAGES_PER_SLOT; i++) {
                tag.writePage(state.targetPage + i, Arrays.copyOfRange(bytes, i * 4, i * 4 + 4));
            }
            State after = readState(tag);
            if (after.current != null
                    && after.current.counter == next.counter
                    && after.current.balanceCents == next.balanceCents) {
                pending = null;
                return result(Status.OK, operation, next.balanceCents, amountCents);
            }
        } catch (IOException e) {
            // fall through: we do not know if the write was completed
        }
        return result(Status.WRITE_INTERRUPTED, operation, -1, amountCents);
    }

    /**
     * If this wristband had an interrupted write, checks whether it was actually completed.
     *
     * @return OK (recovered) if the same operation was already applied; otherwise null
     *         and the requested operation continues normally
     */
    private Result recoverPending(byte[] uid, State state, Operation operation, int amountCents) {
        if (pending == null || !Arrays.equals(pending.uid, uid)) {
            return null;
        }
        Pending p = pending;
        pending = null;
        boolean applied = state.current != null
                && state.current.counter == p.expectedCounter
                && state.current.balanceCents == p.expectedBalance;
        if (applied && p.operation == operation && p.amountCents == amountCents) {
            return new Result(Status.OK, operation, p.expectedBalance, amountCents, true);
        }
        return null;
    }

    private void clearPendingFor(byte[] uid) {
        if (pending != null && Arrays.equals(pending.uid, uid)) {
            pending = null;
        }
    }

    private static Result result(Status status, Operation operation, int balance, int amount) {
        return new Result(status, operation, balance, amount, false);
    }
}
