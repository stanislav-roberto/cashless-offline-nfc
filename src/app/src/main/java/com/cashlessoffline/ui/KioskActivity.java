package com.cashlessoffline.ui;

import android.os.Bundle;

import com.cashlessoffline.R;
import com.cashlessoffline.core.AppMode;
import com.cashlessoffline.core.WristbandService.Result;
import com.cashlessoffline.nfc.NtagTagMemory;

/**
 * KIOSK mode (self-service balance check, FR-05): the guest taps the wristband
 * and sees the balance. It only READS: nothing is ever written on the wristband.
 * After a few seconds the screen goes back to the waiting message.
 */
public class KioskActivity extends BaseNfcActivity {

    private static final long RESET_AFTER_MILLIS = 8000;

    private final Runnable resetScreen = () -> {
        showBalance(-1);
        showIdle();
    };

    @Override
    protected AppMode mode() {
        return AppMode.KIOSK;
    }

    @Override
    protected int modeNameRes() {
        return R.string.mode_kiosk;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kiosk);
        initCommonViews();
    }

    @Override
    protected void showIdle() {
        showStatus(getString(R.string.kiosk_prompt), COLOR_WAIT);
    }

    @Override
    protected Result handleTag(NtagTagMemory memory) {
        return service().readBalance(memory);
    }

    @Override
    protected void showResult(Result r) {
        if (!showCommonResult(r)) {
            showBalance(r.balanceCents);
            showStatus(getString(R.string.kiosk_your_balance), COLOR_OK);
        }
        findViewById(R.id.status_text).removeCallbacks(resetScreen);
        findViewById(R.id.status_text).postDelayed(resetScreen, RESET_AFTER_MILLIS);
    }

    @Override
    protected void onPause() {
        super.onPause();
        findViewById(R.id.status_text).removeCallbacks(resetScreen);
    }
}
