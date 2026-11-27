package com.cashlessoffline.core;

import com.cashlessoffline.core.WristbandService.Operation;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * FR-07 / FR-10: local log of every operation that changed a balance, saved on the device
 * as a CSV file (one line per operation). Works with no internet connection.
 *
 * The CSV uses ';' as separator and ',' for decimals, so it opens correctly in Italian Excel.
 * No personal data is stored: only the chip ID of the wristband (NFR-05).
 */
public final class TransactionLog {

    public static final String HEADER =
            "timestamp;device_id;operation;wristband_id;amount_eur;balance_after_eur";
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ROOT);

    /** One line of the log. */
    public static final class Entry {
        public final long timeMillis;
        public final int deviceId;
        public final Operation operation;
        public final String wristbandId;
        public final int amountCents;
        public final int balanceAfterCents;

        public Entry(long timeMillis, int deviceId, Operation operation, String wristbandId,
                     int amountCents, int balanceAfterCents) {
            this.timeMillis = timeMillis;
            this.deviceId = deviceId;
            this.operation = operation;
            this.wristbandId = wristbandId;
            this.amountCents = amountCents;
            this.balanceAfterCents = balanceAfterCents;
        }

        String toCsvLine(ZoneId zone) {
            LocalDateTime time = LocalDateTime.ofInstant(Instant.ofEpochMilli(timeMillis), zone);
            return String.join(";",
                    TIME_FORMAT.format(time),
                    String.valueOf(deviceId),
                    operation.name(),
                    wristbandId,
                    euro(amountCents),
                    euro(balanceAfterCents));
        }

        static Entry fromCsvLine(String line, ZoneId zone) {
            String[] f = line.split(";", -1);
            if (f.length != 6) {
                throw new IllegalArgumentException("Bad log line: " + line);
            }
            long millis = LocalDateTime.parse(f[0], TIME_FORMAT).atZone(zone).toInstant().toEpochMilli();
            return new Entry(millis, Integer.parseInt(f[1]), Operation.valueOf(f[2]), f[3],
                    Money.parseAllowZero(f[4]), Money.parseAllowZero(f[5]));
        }
    }

    /** Totals for the organizer at the end of the event. */
    public static final class Summary {
        public int topUps, topUpCents;
        public int payments, paymentCents;
        public int cancels, cancelCents;
        public int refunds, refundCents;
        public int activations;

        /** Cash that must be in the cashier box: top-ups minus refunds. */
        public int cashExpectedCents() {
            return topUpCents - refundCents;
        }

        /** Real sales of the stands: payments minus cancelled payments. */
        public int netSalesCents() {
            return paymentCents - cancelCents;
        }
    }

    private final File file;
    private final ZoneId zone;

    public TransactionLog(File file) {
        this(file, ZoneId.systemDefault());
    }

    public TransactionLog(File file, ZoneId zone) {
        this.file = file;
        this.zone = zone;
    }

    /** Adds one line at the end of the file (the header is written the first time). */
    public synchronized void append(Entry entry) throws IOException {
        boolean isNew = !file.exists() || file.length() == 0;
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file, true), StandardCharsets.UTF_8)) {
            if (isNew) {
                w.write(HEADER);
                w.write('\n');
            }
            w.write(entry.toCsvLine(zone));
            w.write('\n');
        }
    }

    /** All entries, oldest first. */
    public synchronized List<Entry> readAll() throws IOException {
        List<Entry> entries = new ArrayList<>();
        if (!file.exists()) {
            return entries;
        }
        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            boolean first = true;
            while ((line = r.readLine()) != null) {
                if (first) {
                    first = false;
                    continue; // header
                }
                if (!line.trim().isEmpty()) {
                    entries.add(Entry.fromCsvLine(line, zone));
                }
            }
        }
        return entries;
    }

    /** The whole file as text, ready to be exported (FR-10). */
    public synchronized String toCsv() throws IOException {
        StringBuilder sb = new StringBuilder(HEADER).append('\n');
        for (Entry e : readAll()) {
            sb.append(e.toCsvLine(zone)).append('\n');
        }
        return sb.toString();
    }

    public synchronized Summary summary() throws IOException {
        Summary s = new Summary();
        for (Entry e : readAll()) {
            switch (e.operation) {
                case TOP_UP:
                    s.topUps++;
                    s.topUpCents += e.amountCents;
                    break;
                case PAY:
                    s.payments++;
                    s.paymentCents += e.amountCents;
                    break;
                case CANCEL_PAYMENT:
                    s.cancels++;
                    s.cancelCents += e.amountCents;
                    break;
                case REFUND:
                    s.refunds++;
                    s.refundCents += e.amountCents;
                    break;
                case ACTIVATE:
                    s.activations++;
                    break;
                default:
                    break;
            }
        }
        return s;
    }

    /** Deletes the log (after it has been exported). */
    public synchronized void clear() throws IOException {
        if (file.exists() && !file.delete()) {
            throw new IOException("Cannot delete " + file);
        }
    }

    /** Formats a time for the screen. */
    public String formatTime(long millis) {
        return TIME_FORMAT.format(LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), zone));
    }

    private static String euro(int cents) {
        return String.format(Locale.ROOT, "%d,%02d", cents / 100, cents % 100);
    }
}
