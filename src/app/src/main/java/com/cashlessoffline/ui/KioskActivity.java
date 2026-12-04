package com.cashlessoffline.ui;

import android.os.Bundle;
import android.view.View;

import com.cashlessoffline.R;
import com.cashlessoffline.core.AppMode;
import com.cashlessoffline.core.WristbandService.Result;
import com.cashlessoffline.nfc.NtagTagMemory;

/**
 * KIOSK mode (self-service balance check, FR-05): the guest taps the wristband
 * and sees the balance. It only READS: nothing is ever written on the wristband.
 * After a few seconds the screen goes back to the waiting message.
 * The Back button is disabled, so guests cannot leave the app (use ⚙ + PIN).
 */
public class KioskActivity extends BaseNfcActivity {

    private static final long RESET_AFTER_MILLIS = 8000;

    private View statusCard;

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
        statusCard = findViewById(R.id.status_card);
    }

    @Override
    protected void showIdle() {
        showStatus(getString(R.string.kiosk_prompt), Tone.WAIT);
    }

    @Override
    protected Result handleTag(NtagTagMemory memory) {
        return service().readBalance(memory);
    }

    @Override
    protected void showResult(Result r) {
        if (!showCommonResult(r)) {
            showBalance(r.balanceCents);
            showStatus(getString(R.string.ok_read), Tone.OK);
        }
        statusCard.removeCallbacks(resetScreen);
        statusCard.postDelayed(resetScreen, RESET_AFTER_MILLIS);
    }

    @Override
    protected void onPause() {
        super.onPause();
        statusCard.removeCallbacks(resetScreen);
    }

    /** Guests must not leave the kiosk: the organizer uses ⚙ + PIN. */
    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        // intentionally empty
    }
}
