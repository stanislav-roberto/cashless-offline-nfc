package com.cashlessoffline.ui;

import android.os.Bundle;
import android.widget.EditText;

import com.cashlessoffline.R;
import com.cashlessoffline.core.AppMode;
import com.cashlessoffline.core.Money;
import com.cashlessoffline.core.WristbandService.Operation;
import com.cashlessoffline.core.WristbandService.Result;
import com.cashlessoffline.core.WristbandService.Status;
import com.cashlessoffline.nfc.NtagTagMemory;

/**
 * CASHIER mode (entrance): activate wristbands, top up credit, refund at the exit.
 * The cashier chooses the operation first, then the guest taps the wristband.
 * After each successful operation the screen goes back to "check balance".
 */
public class CashierActivity extends BaseNfcActivity {

    // written on the UI thread, read on the NFC thread
    private volatile Operation armed = Operation.READ;
    private volatile int armedAmount = 0;

    private EditText amountInput;

    @Override
    protected AppMode mode() {
        return AppMode.CASHIER;
    }

    @Override
    protected int modeNameRes() {
        return R.string.mode_cashier;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cashier);
        initCommonViews();
        amountInput = findViewById(R.id.amount_input);

        findViewById(R.id.button_5).setOnClickListener(v -> amountInput.setText("5"));
        findViewById(R.id.button_10).setOnClickListener(v -> amountInput.setText("10"));
        findViewById(R.id.button_20).setOnClickListener(v -> amountInput.setText("20"));
        findViewById(R.id.button_50).setOnClickListener(v -> amountInput.setText("50"));

        findViewById(R.id.button_top_up).setOnClickListener(v -> {
            try {
                arm(Operation.TOP_UP, Money.parse(amountInput.getText().toString()));
            } catch (IllegalArgumentException e) {
                showStatus(getString(R.string.invalid_amount), Tone.ERROR);
            }
        });
        findViewById(R.id.button_activate).setOnClickListener(v -> arm(Operation.ACTIVATE, 0));
        findViewById(R.id.button_refund).setOnClickListener(v -> arm(Operation.REFUND, 0));
        findViewById(R.id.button_check).setOnClickListener(v -> arm(Operation.READ, 0));
    }

    private void arm(Operation operation, int amountCents) {
        armedAmount = amountCents;
        armed = operation;
        showIdle();
    }

    /** Back to "check balance" without changing the message on screen. */
    private void disarm() {
        armed = Operation.READ;
        armedAmount = 0;
    }

    @Override
    protected void showIdle() {
        switch (armed) {
            case ACTIVATE:
                showStatus(getString(R.string.tap_to_activate), Tone.WAIT);
                break;
            case TOP_UP:
                showStatus(getString(R.string.tap_to_top_up, Money.format(armedAmount)), Tone.WAIT);
                break;
            case REFUND:
                showStatus(getString(R.string.tap_to_refund), Tone.WAIT);
                break;
            default:
                showStatus(getString(R.string.tap_to_read), Tone.WAIT);
                break;
        }
    }

    @Override
    protected Result handleTag(NtagTagMemory memory) {
        switch (armed) {
            case ACTIVATE:
                return service().activate(memory);
            case TOP_UP:
                return service().topUp(memory, armedAmount);
            case REFUND:
                return service().refundAll(memory);
            default:
                return service().readBalance(memory);
        }
    }

    @Override
    protected void showResult(Result r) {
        if (showCommonResult(r)) {
            if (r.status == Status.INVALID_WRISTBAND || r.status == Status.AMOUNT_NOT_ALLOWED) {
                disarm();
            }
            return; // interrupted / read error: operation stays armed, tap again
        }
        switch (r.status) {
            case OK:
                showBalance(r.balanceCents);
                showStatus(successMessage(r), Tone.OK);
                if (r.operation == Operation.TOP_UP) {
                    amountInput.setText("");
                }
                disarm();
                break;
            case ALREADY_ACTIVE:
                showBalance(r.balanceCents);
                showStatus(getString(R.string.err_already_active), Tone.WARN);
                disarm();
                break;
            case BALANCE_LIMIT:
                showBalance(r.balanceCents);
                showStatus(getString(R.string.err_limit, Money.format(r.balanceCents)), Tone.ERROR);
                disarm();
                break;
            case NOTHING_TO_REFUND:
                showBalance(0);
                showStatus(getString(R.string.err_nothing_to_refund), Tone.WARN);
                disarm();
                break;
            default:
                showStatus(getString(R.string.tap_again), Tone.WARN);
                break;
        }
    }

    private String successMessage(Result r) {
        switch (r.operation) {
            case ACTIVATE:
                return getString(R.string.ok_activate);
            case TOP_UP:
                return getString(R.string.ok_top_up, Money.format(r.amountCents), Money.format(r.balanceCents));
            case REFUND:
                return getString(R.string.ok_refund, Money.format(r.amountCents));
            default:
                return getString(R.string.ok_read);
        }
    }
}
