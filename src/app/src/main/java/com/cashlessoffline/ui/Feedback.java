package com.cashlessoffline.ui;

import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.VibrationEffect;
import android.os.Vibrator;

/**
 * Sound + vibration after every tap, so the volunteer knows the result
 * without looking at the screen (noisy festival, queue in front of the stand).
 * Can be switched off in the settings.
 */
final class Feedback {

    private static final int VOLUME = 80; // 0..100

    private final ToneGenerator tone;
    private final Vibrator vibrator;
    private final boolean enabled;

    Feedback(Context context, boolean enabled) {
        this.enabled = enabled;
        ToneGenerator generator = null;
        if (enabled) {
            try {
                generator = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, VOLUME);
            } catch (RuntimeException e) {
                generator = null; // some devices refuse: we just stay silent
            }
        }
        this.tone = generator;
        this.vibrator = context.getSystemService(Vibrator.class);
    }

    /** Operation completed: one short beep, one short vibration. */
    void success() {
        play(ToneGenerator.TONE_PROP_ACK, 150);
        vibrate(new long[]{0, 60});
    }

    /** Operation refused: low tone, two vibrations. */
    void error() {
        play(ToneGenerator.TONE_PROP_NACK, 300);
        vibrate(new long[]{0, 120, 80, 120});
    }

    /** Tap again: one medium beep. */
    void warning() {
        play(ToneGenerator.TONE_PROP_BEEP2, 200);
        vibrate(new long[]{0, 200});
    }

    void release() {
        if (tone != null) {
            tone.release();
        }
    }

    private void play(int toneType, int durationMs) {
        if (enabled && tone != null) {
            tone.startTone(toneType, durationMs);
        }
    }

    private void vibrate(long[] pattern) {
        if (enabled && vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1));
        }
    }
}
