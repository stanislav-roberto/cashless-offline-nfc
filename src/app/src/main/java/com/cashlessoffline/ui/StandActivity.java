package com.cashlessoffline.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.cashlessoffline.R;
import com.cashlessoffline.core.AppMode;
import com.cashlessoffline.core.Money;
import com.cashlessoffline.core.ProductList;
import com.cashlessoffline.core.ProductList.Product;
import com.cashlessoffline.core.WristbandService.Operation;
import com.cashlessoffline.core.WristbandService.Result;
import com.cashlessoffline.core.WristbandService.Status;
import com.cashlessoffline.nfc.NtagTagMemory;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * STAND mode (food and drink stands): build the order with the product buttons
 * (or type the total), press Charge, the guest taps the wristband.
 * The order summary shows "2 × Panino € 9,00".
 * The last payment can be cancelled within 2 minutes (FR-11).
 */
public class StandActivity extends BaseNfcActivity {

    private volatile Operation armed = Operation.READ;
    private volatile int armedAmount = 0;

    /** Product name -> quantity, in the order the products were pressed. */
    private final Map<String, Integer> orderQuantity = new LinkedHashMap<>();
    private final Map<String, Integer> orderPrice = new HashMap<>();

    private EditText amountInput;
    private TextView orderText;
    private LinearLayout productsContainer;
    private View productsEmpty;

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
        orderText = findViewById(R.id.order_text);
        productsContainer = findViewById(R.id.products_container);
        productsEmpty = findViewById(R.id.products_empty);

        findViewById(R.id.button_pay).setOnClickListener(v -> {
            try {
                arm(Operation.PAY, Money.parse(amountInput.getText().toString()));
            } catch (IllegalArgumentException e) {
                showStatus(getString(R.string.invalid_amount), Tone.ERROR);
            }
        });
        findViewById(R.id.button_clear).setOnClickListener(v -> {
            clearOrder();
            arm(Operation.READ, 0);
        });
        findViewById(R.id.button_cancel_payment).setOnClickListener(v -> {
            int amount = service().lastPaymentAmount();
            if (amount == 0) {
                showStatus(getString(R.string.err_nothing_to_cancel), Tone.WARN);
            } else {
                arm(Operation.CANCEL_PAYMENT, amount);
            }
        });
        findViewById(R.id.button_check).setOnClickListener(v -> arm(Operation.READ, 0));
        refreshOrder();
    }

    @Override
    protected void onResume() {
        super.onResume();
        buildProductButtons(); // products may have been changed in the settings
    }

    // ------------------------------------------------------------------ products and order

    /** One button per product, two per row. Each press adds the product to the order. */
    private void buildProductButtons() {
        productsContainer.removeAllViews();
        List<Product> products = ProductList.parse(settings.productsText());
        productsEmpty.setVisibility(products.isEmpty() ? View.VISIBLE : View.GONE);
        int gap = Math.round(6 * getResources().getDisplayMetrics().density);
        LinearLayout row = null;
        for (int i = 0; i < products.size(); i++) {
            if (i % 2 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                rowParams.topMargin = gap;
                productsContainer.addView(row, rowParams);
            }
            Product product = products.get(i);
            Button button = new Button(this, null, 0, R.style.Btn_Product);
            button.setText(product.name + "\n" + Money.format(product.priceCents));
            button.setOnClickListener(v -> addToOrder(product));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i % 2 == 1) {
                params.setMarginStart(gap);
            }
            row.addView(button, params);
        }
        if (products.size() % 2 == 1 && row != null) {
            // keep the last button half wide, like the others
            View filler = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, 0, 1f);
            params.setMarginStart(gap);
            row.addView(filler, params);
        }
    }

    private void addToOrder(Product product) {
        Integer quantity = orderQuantity.get(product.name);
        orderQuantity.put(product.name, quantity == null ? 1 : quantity + 1);
        orderPrice.put(product.name, product.priceCents);
        refreshOrder();
        amountInput.setText(Money.format(orderTotal()).replace("€ ", ""));
        if (armed != Operation.READ) {
            arm(Operation.READ, 0); // the order changed: press Charge again
        }
    }

    private int orderTotal() {
        int total = 0;
        for (Map.Entry<String, Integer> e : orderQuantity.entrySet()) {
            total += e.getValue() * orderPrice.get(e.getKey());
        }
        return total;
    }

    private void refreshOrder() {
        if (orderQuantity.isEmpty()) {
            orderText.setText(R.string.order_empty);
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : orderQuantity.entrySet()) {
            if (sb.length() > 0) {
                sb.append('\n');
            }
            int lineTotal = e.getValue() * orderPrice.get(e.getKey());
            sb.append(e.getValue()).append(" × ").append(e.getKey())
                    .append("   ").append(Money.format(lineTotal));
        }
        orderText.setText(sb.toString());
    }

    private void clearOrder() {
        orderQuantity.clear();
        orderPrice.clear();
        amountInput.setText("");
        refreshOrder();
    }

    // ------------------------------------------------------------------ NFC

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
                showStatus(getString(R.string.tap_to_pay, Money.format(armedAmount)), Tone.WAIT);
                break;
            case CANCEL_PAYMENT:
                showStatus(getString(R.string.tap_to_cancel, Money.format(armedAmount)), Tone.WAIT);
                break;
            default:
                showStatus(getString(R.string.stand_idle), Tone.WAIT);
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
                    showStatus(getString(R.string.ok_pay, Money.format(r.amountCents), Money.format(r.balanceCents)), Tone.OK);
                    clearOrder();
                } else if (r.operation == Operation.CANCEL_PAYMENT) {
                    showStatus(getString(R.string.ok_cancel, Money.format(r.amountCents), Money.format(r.balanceCents)), Tone.OK);
                } else {
                    showStatus(getString(R.string.ok_read), Tone.OK);
                }
                disarm();
                break;
            case INSUFFICIENT_BALANCE:
                showBalance(r.balanceCents);
                showStatus(getString(R.string.err_insufficient, Money.format(r.balanceCents)), Tone.ERROR);
                disarm();
                break;
            case NOTHING_TO_CANCEL:
                showBalance(r.balanceCents);
                showStatus(getString(R.string.err_nothing_to_cancel), Tone.WARN);
                disarm();
                break;
            default:
                showStatus(getString(R.string.tap_again), Tone.WARN);
                break;
        }
    }
}
