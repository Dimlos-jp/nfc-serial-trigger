package local.nfcserialtrigger;

import android.app.Activity;
import android.content.Intent;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Bundle;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Configuration screen. Opened from Tasker / MacroDroid to choose the card,
 * or from the launcher to check a card's serial.
 */
public class ConfigActivity extends Activity implements NfcAdapter.ReaderCallback {

    private NfcAdapter nfc;
    private EditText serialField;
    private TextView status;
    private boolean fromHost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        nfc = NfcAdapter.getDefaultAdapter(this);
        fromHost = "net.dinglisch.android.tasker.ACTION_EDIT_EVENT".equals(getIntent().getAction());

        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        TextView help = new TextView(this);
        help.setText(fromHost
                ? "Hold a card to the phone to set its serial.\nLeave the serial empty to trigger on any card."
                : "Hold a card to the phone to see its serial.\nTo use it, add this plugin as a trigger in MacroDroid or Tasker.");
        root.addView(help);

        serialField = new EditText(this);
        serialField.setHint("Serial (hex), empty = any card");
        serialField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        root.addView(serialField, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        status = new TextView(this);
        status.setPadding(0, pad, 0, pad);
        root.addView(status);

        if (fromHost) {
            Bundle config = getIntent().getBundleExtra(Plugin.EXTRA_BUNDLE);
            if (config != null) serialField.setText(config.getString(Plugin.KEY_FILTER, ""));

            Button save = new Button(this);
            save.setText("Save");
            save.setOnClickListener(v -> save());
            root.addView(save);
        }

        if (nfc == null) status.setText("This phone has no NFC.");
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (nfc == null) return;
        if (!nfc.isEnabled()) {
            status.setText("NFC is turned off. Turn it on in the phone's settings.");
            return;
        }
        nfc.enableReaderMode(this, this,
                NfcAdapter.FLAG_READER_NFC_A | NfcAdapter.FLAG_READER_NO_PLATFORM_SOUNDS, null);
        if (status.getText().length() == 0) status.setText("Waiting for a card...");
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (nfc != null) nfc.disableReaderMode(this);
    }

    @Override
    public void onTagDiscovered(Tag tag) {
        final String serial = Plugin.toHex(tag.getId());
        runOnUiThread(() -> {
            serialField.setText(serial);
            status.setText("Card read: " + serial + (fromHost ? "\nTap Save." : ""));
        });
    }

    private void save() {
        String filter = Plugin.normalize(serialField.getText().toString());

        Bundle config = new Bundle();
        config.putString(Plugin.KEY_FILTER, filter);

        Intent result = new Intent();
        result.putExtra(Plugin.EXTRA_BUNDLE, config);
        result.putExtra(Plugin.EXTRA_BLURB, filter.isEmpty() ? "Any card" : "Card " + filter);
        result.putExtra(Plugin.EXTRA_RELEVANT_VARIABLES, new String[] {
                Plugin.VAR_SERIAL + "\nSerial\nSerial number of the card that was read"
        });
        setResult(RESULT_OK, result);
        finish();
    }
}
