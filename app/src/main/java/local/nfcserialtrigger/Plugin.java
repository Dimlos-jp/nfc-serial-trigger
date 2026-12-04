package local.nfcserialtrigger;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

/** Constants and helpers for the Locale / Tasker plugin protocol. */
final class Plugin {
    private Plugin() {}

    // Locale API
    static final String ACTION_REQUEST_QUERY = "com.twofortyfouram.locale.intent.action.REQUEST_QUERY";
    static final String EXTRA_BUNDLE = "com.twofortyfouram.locale.intent.extra.BUNDLE";
    static final String EXTRA_BLURB = "com.twofortyfouram.locale.intent.extra.BLURB";
    static final String EXTRA_ACTIVITY = "com.twofortyfouram.locale.intent.extra.ACTIVITY";
    static final int RESULT_SATISFIED = 16;
    static final int RESULT_UNSATISFIED = 17;

    // Tasker extensions
    static final String EXTRA_PASS_THROUGH = "net.dinglisch.android.tasker.extras.PASS_THROUGH_DATA";
    static final String KEY_MESSAGE_ID = "net.dinglisch.android.tasker.MESSAGE_ID";
    static final String EXTRA_VARIABLES = "net.dinglisch.android.tasker.extras.VARIABLES";
    static final String EXTRA_RELEVANT_VARIABLES = "net.dinglisch.android.tasker.RELEVANT_VARIABLES";

    // Our own keys
    static final String KEY_FILTER = "local.nfcserialtrigger.FILTER";
    static final String KEY_SERIAL = "local.nfcserialtrigger.SERIAL";
    static final String VAR_SERIAL = "%nfc_serial";

    /** Upper-case hex without separators, e.g. "04A1B2C3D4E580". */
    static String normalize(String s) {
        if (s == null) return "";
        return s.replaceAll("[^0-9A-Fa-f]", "").toUpperCase();
    }

    static String toHex(byte[] id) {
        StringBuilder sb = new StringBuilder();
        for (byte b : id) sb.append(String.format("%02X", b));
        return sb.toString();
    }

    /** Tells every listening host (Tasker, MacroDroid) that a tag was read. */
    static void requestQuery(Context context, String serial) {
        Intent intent = new Intent(ACTION_REQUEST_QUERY);
        intent.putExtra(EXTRA_ACTIVITY, ConfigActivity.class.getName());
        Bundle passThrough = new Bundle();
        passThrough.putString(KEY_SERIAL, serial);
        passThrough.putInt(KEY_MESSAGE_ID, (int) (Math.random() * Integer.MAX_VALUE) + 1);
        intent.putExtra(EXTRA_PASS_THROUGH, passThrough);
        context.sendBroadcast(intent);
    }
}
