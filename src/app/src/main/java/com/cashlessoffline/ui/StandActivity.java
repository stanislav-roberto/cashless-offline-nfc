package com.cashlessoffline.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.cashlessoffline.R;
import com.cashlessoffline.core.AppMode;
import com.cashlessoffline.core.Money;
import com.cashlessoffline.core.ProductList;
import com.cashlessoffline.core.ProductList.Product;
import com.cashlessoffline.core.WristbandService.Operation;
import com.cashlessoffline.core.WristbandService.Result;
import com.cashlessoffline.core.WristbandService.Status;
import com.cashlessoffline.nfc.NtagTagMemory;

import java.util.List;

/**
 * STAND mode (food and drink stands): build the order with the product buttons
 * (or type the amount), press Charge, the guest taps the wristband.
 * The last payment can be cancelled within 2 minutes (FR-11).
 */
public class StandActivity extends BaseNfcActivity {

    private volatile Operation armed = Operation.READ;
    private volatile int armedAmount = 0;

    private EditText amountInput;
    private LinearLayout productsContainer;

    @Override
    protected AppMode mode() {
        return AppMode.STAND;
    }

    @Override
    protected int modeNameRes() {
        return R.string.mode_stand;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stand);
        initCommonViews();
        amountInput = findViewById(R.id.amount_input);
        productsContainer = findViewById(R.id.products_container);

        findViewById(R.id.button_pay).setOnClickListener(v -> {
            try {
                arm(Operation.PAY, Money.parse(amountInput.getText().toString()));
            } catch (IllegalArgumentException e) {
                showStatus(getString(R.string.invalid_amount), COLOR_ERROR);
            }
        });
        findViewById(R.id.button_clear).setOnClickListener(v -> {
            amountInput.setText("");
            arm(Operation.READ, 0);
        });
        findViewById(R.id.button_cancel_payment).setOnClickListener(v -> {
            int amount = service().lastPaymentAmount();
            if (amount == 0) {
                showStatus(getString(R.string.err_nothing_to_cancel), COLOR_WARN);
            } else {
                arm(Operation.CANCEL_PAYMENT, amount);
            }
        });
        findViewById(R.id.button_check).setOnClickListener(v -> arm(Operation.READ, 0));
    }

    @Override
    protected void onResume() {
        super.onResume();
        buildProductButtons(); // products may have been changed in the settings
    }

    /** One button per product, two per row. Each press adds the price to the order. */
    private void buildProductButtons() {
        productsContainer.removeAllViews();
        List<Product> products = ProductList.parse(settings.productsText());
        LinearLayout row = null;
        for (int i = 0; i < products.size(); i++) {
            if (i % 2 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                productsContainer.addView(row);
            }
            Product product = products.get(i);
            Button button = new Button(this);
            button.setText(product.name + "\n" + Money.format(product.priceCents));
            button.setAllCaps(false);
            button.setOnClickListener(v -> addToOrder(product.priceCents));
            row.addView(button, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        }
    }

    private void addToOrder(int priceCents) {
        int current;
        try {
            current = Money.parseAllowZero(amountInput.getText().toString());
        } catch (IllegalArgumentException e) {
            current = 0; // empty or invalid field: start a new order
        }
        int total = current + priceCents;
        amountInput.setText(Money.format(total).replace("€ ", ""));
    }

    private void arm(Operation operation, int amountCents) {
        armedAmount = amountCents;
        armed = operation;
        showIdle();
    }

    private void disarm() {
        armed = Operation.READ;
        armedAmount = 0;
    }

    @Override
    protected void showIdle() {
        switch (armed) {
            case PAY:
                showStatus(getString(R.string.tap_to_pay, Money.format(armedAmount)), COLOR_WAIT);
                break;
            case CANCEL_PAYMENT:
                showStatus(getString(R.string.tap_to_cancel, Money.format(armedAmount)), COLOR_WAIT);
                break;
            default:
                showStatus(getString(R.string.stand_idle), COLOR_WAIT);
                break;
        }
    }

    @Override
    protected Result handleTag(NtagTagMemory memory) {
        switch (armed) {
            case PAY:
                return service().pay(memory, armedAmount);
            case CANCEL_PAYMENT:
                return service().cancelLastPayment(memory);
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
            return; // interrupted / read error: stays armed, tap again
        }
        switch (r.status) {
            case OK:
                showBalance(r.balanceCents);
                if (r.operation == Operation.PAY) {
                    showStatus(getString(R.string.ok_pay, Money.format(r.amountCents)), COLOR_OK);
                    amountInput.setText("");
                } else if (r.operation == Operation.CANCEL_PAYMENT) {
                    showStatus(getString(R.string.ok_cancel, Money.format(r.amountCents)), COLOR_OK);
                } else {
                    showStatus(getString(R.string.ok_read), COLOR_OK);
                }
                disarm();
                break;
            case INSUFFICIENT_BALANCE:
                showBalance(r.balanceCents);
                showStatus(getString(R.string.err_insufficient, Money.format(r.balanceCents)), COLOR_ERROR);
                disarm();
                break;
            case NOTHING_TO_CANCEL:
                showBalance(r.balanceCents);
                showStatus(getString(R.string.err_nothing_to_cancel), COLOR_WARN);
                disarm();
                break;
            default:
                showStatus(getString(R.string.tap_again), COLOR_WARN);
                break;
        }
    }
}
