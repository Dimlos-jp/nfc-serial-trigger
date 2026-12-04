package local.nfcserialtrigger;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

/** Answers the host: satisfied only for a tag read that matches the configured serial. */
public class QueryReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        setResultCode(Plugin.RESULT_UNSATISFIED);

        Bundle config = intent.getBundleExtra(Plugin.EXTRA_BUNDLE);
        Bundle passThrough = intent.getBundleExtra(Plugin.EXTRA_PASS_THROUGH);
        if (config == null || passThrough == null) return; // not triggered by a tag read

        String serial = Plugin.normalize(passThrough.getString(Plugin.KEY_SERIAL));
        if (serial.isEmpty()) return;

        String filter = Plugin.normalize(config.getString(Plugin.KEY_FILTER));
        if (!filter.isEmpty() && !filter.equals(serial)) return;

        Bundle vars = new Bundle();
        vars.putString(Plugin.VAR_SERIAL, serial);
        getResultExtras(true).putBundle(Plugin.EXTRA_VARIABLES, vars);
        setResultCode(Plugin.RESULT_SATISFIED);
    }
}
