package com.cashlessoffline.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.cashlessoffline.core.TransactionLog.Entry;
import com.cashlessoffline.core.TransactionLog.Summary;
import com.cashlessoffline.core.WristbandService.Operation;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.ZoneId;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** T-09: every operation is written in the log and exported as CSV (FR-07, FR-10). */
public class TransactionLogTest {

    private static final ZoneId ROME = ZoneId.of("Europe/Rome");
    private File file;
    private TransactionLog log;

    @Before
    public void setUp() throws IOException {
        file = Files.createTempFile("log", ".csv").toFile();
        assertTrue(file.delete()); // start with no file, like a new device
        log = new TransactionLog(file, ROME);
    }

    @After
    public void tearDown() {
        file.delete();
    }

    @Test
    public void t09_tenTransactionsGiveTenRowsAndCorrectTotals() throws IOException {
        long t = 1_795_000_000_000L;
        log.append(new Entry(t, 1, Operation.ACTIVATE, "04A1B2C3D4E5F6", 0, 0));
        log.append(new Entry(t + 1000, 1, Operation.TOP_UP, "04A1B2C3D4E5F6", 2000, 2000));
        for (int i = 0; i < 6; i++) {
            log.append(new Entry(t + 2000 + i, 2, Operation.PAY, "04A1B2C3D4E5F6", 250, 1750 - i * 250));
        }
        log.append(new Entry(t + 3000, 2, Operation.CANCEL_PAYMENT, "04A1B2C3D4E5F6", 250, 750));
        log.append(new Entry(t + 4000, 1, Operation.REFUND, "04A1B2C3D4E5F6", 750, 0));

        List<Entry> all = log.readAll();
        assertEquals(10, all.size());
        assertEquals(Operation.TOP_UP, all.get(1).operation);
        assertEquals(2000, all.get(1).amountCents);
        assertEquals(t + 1000, all.get(1).timeMillis);

        String csv = log.toCsv();
        String[] lines = csv.split("\n");
        assertEquals(11, lines.length); // header + 10 rows
        assertEquals(TransactionLog.HEADER, lines[0]);
        assertTrue(lines[2].contains(";TOP_UP;04A1B2C3D4E5F6;20,00;20,00"));

        Summary s = log.summary();
        assertEquals(1, s.activations);
        assertEquals(2000, s.topUpCents);
        assertEquals(6, s.payments);
        assertEquals(1500, s.paymentCents);
        assertEquals(250, s.cancelCents);
        assertEquals(750, s.refundCents);
        assertEquals(1250, s.cashExpectedCents()); // 20.00 in, 7.50 back
        assertEquals(1250, s.netSalesCents());     // 15.00 sold, 2.50 cancelled
    }

    @Test
    public void emptyLogHasOnlyTheHeader() throws IOException {
        assertEquals(0, log.readAll().size());
        assertEquals(TransactionLog.HEADER + "\n", log.toCsv());
    }

    @Test
    public void clearDeletesEverything() throws IOException {
        log.append(new Entry(0, 1, Operation.TOP_UP, "04", 100, 100));
        log.clear();
        assertEquals(0, log.readAll().size());
    }
}
