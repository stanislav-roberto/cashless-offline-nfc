package com.cashlessoffline.ui;

import android.content.Context;

import com.cashlessoffline.core.EventKey;
import com.cashlessoffline.core.RecordCodec;
import com.cashlessoffline.core.TransactionLog;
import com.cashlessoffline.core.WristbandService;

import java.io.File;

/**
 * One shared WristbandService and TransactionLog for the whole app.
 * The service must survive when the screen is rotated or reopened, because it remembers
 * interrupted writes (no double charge) and the last payment (cancel).
 */
final class Services {

    private static WristbandService wristbands;
    private static String passphraseInUse;
    private static TransactionLog log;

    private Services() {
    }

    static synchronized WristbandService wristbands(Context context) {
        AppSettings settings = AppSettings.of(context);
        String passphrase = settings.passphrase();
        if (wristbands == null || !passphrase.equals(passphraseInUse)) {
            wristbands = new WristbandService(
                    new RecordCodec(EventKey.fromPassphrase(passphrase)), settings.deviceId());
            passphraseInUse = passphrase;
        }
        return wristbands;
    }

    static synchronized TransactionLog log(Context context) {
        if (log == null) {
            File file = new File(context.getApplicationContext().getFilesDir(), "transactions.csv");
            log = new TransactionLog(file);
        }
        return log;
    }
}
