package com.cashlessoffline.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import com.cashlessoffline.R;
import com.cashlessoffline.core.Money;
import com.cashlessoffline.core.TransactionLog;
import com.cashlessoffline.core.TransactionLog.Entry;
import com.cashlessoffline.core.TransactionLog.Summary;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * FR-07 / FR-10: shows the totals and the last transactions of this device,
 * exports the log as a CSV file (e.g. to Downloads or a USB stick) and deletes it.
 * Exporting uses the Android file picker, so it works offline.
 */
public class LogActivity extends Activity {

    private static final int REQUEST_EXPORT = 1;
    private static final int MAX_LINES_ON_SCREEN = 100;

    private TransactionLog log;
    private AppSettings settings;
    private TextView summaryText;
    private TextView cashExpectedText;
    private TextView netSalesText;
    private TextView entriesText;
    private TextView messageText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log);
        log = Services.log(this);
        settings = AppSettings.of(this);
        summaryText = findViewById(R.id.summary_text);
        cashExpectedText = findViewById(R.id.cash_expected_text);
        netSalesText = findViewById(R.id.net_sales_text);
        entriesText = findViewById(R.id.entries_text);
        messageText = findViewById(R.id.log_message);

        findViewById(R.id.button_export).setOnClickListener(v -> export());
        findViewById(R.id.button_clear_log).setOnClickListener(v -> new AlertDialog.Builder(this)
                .setMessage(R.string.clear_confirm)
                .setPositiveButton(R.string.button_clear_log, (d, w) -> clearLog())
                .setNegativeButton(android.R.string.cancel, null)
                .show());
        refresh();
    }

    private void refresh() {
        try {
            Summary s = log.summary();
            cashExpectedText.setText(Money.format(s.cashExpectedCents()));
            netSalesText.setText(Money.format(s.netSalesCents()));
            summaryText.setText(getString(R.string.summary_format,
                    s.topUps, Money.format(s.topUpCents),
                    s.payments, Money.format(s.paymentCents),
                    s.cancels, Money.format(s.cancelCents),
                    s.refunds, Money.format(s.refundCents),
                    s.activations));

            List<Entry> entries = log.readAll();
            if (entries.isEmpty()) {
                entriesText.setText(R.string.log_empty);
                return;
            }
            StringBuilder sb = new StringBuilder();
            int shown = 0;
            for (int i = entries.size() - 1; i >= 0 && shown < MAX_LINES_ON_SCREEN; i--, shown++) {
                Entry e = entries.get(i);
                sb.append(log.formatTime(e.timeMillis).substring(11))   // HH:mm:ss
                        .append("  ").append(operationName(e))
                        .append("  ").append(Money.format(e.amountCents))
                        .append("  → ").append(Money.format(e.balanceAfterCents))
                        .append("  #").append(e.wristbandId)
                        .append('\n');
            }
            entriesText.setText(sb.toString());
        } catch (IOException | RuntimeException e) {
            entriesText.setText(R.string.log_read_error);
        }
    }

    private String operationName(Entry e) {
        switch (e.operation) {
            case ACTIVATE:
                return getString(R.string.op_activate);
            case TOP_UP:
                return getString(R.string.op_top_up);
            case PAY:
                return getString(R.string.op_pay);
            case CANCEL_PAYMENT:
                return getString(R.string.op_cancel);
            case REFUND:
                return getString(R.string.op_refund);
            default:
                return e.operation.name();
        }
    }

    /** Opens the Android file picker to choose where to save the CSV. */
    private void export() {
        String date = new SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.ROOT).format(new Date());
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_TITLE, "cashless_device" + settings.deviceId() + "_" + date + ".csv");
        startActivityForResult(intent, REQUEST_EXPORT);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_EXPORT || resultCode != RESULT_OK || data == null) {
            return;
        }
        Uri uri = data.getData();
        if (uri == null) {
            return;
        }
        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out == null) {
                throw new IOException("Cannot open " + uri);
            }
            // the BOM makes Excel read accents (e.g. "Caffè") correctly
            out.write("﻿".getBytes(StandardCharsets.UTF_8));
            out.write(log.toCsv().getBytes(StandardCharsets.UTF_8));
            messageText.setTextColor(getColor(R.color.state_ok));
            messageText.setText(R.string.exported);
        } catch (IOException e) {
            messageText.setTextColor(getColor(R.color.state_error));
            messageText.setText(R.string.export_failed);
        }
    }

    private void clearLog() {
        try {
            log.clear();
        } catch (IOException e) {
            messageText.setTextColor(getColor(R.color.state_error));
            messageText.setText(R.string.log_read_error);
        }
        refresh();
    }
}
