package com.venice.lagger;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.net.VpnService;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private TextView st;
    private Button ov;
    private Button go;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setGravity(Gravity.CENTER);
        ll.setPadding(40, 40, 40, 40);

        TextView t = new TextView(this);
        t.setText("BrawlLagger");
        t.setTextSize(24);
        t.setGravity(Gravity.CENTER);
        ll.addView(t);

        st = new TextView(this);
        st.setTextSize(14);
        st.setGravity(Gravity.CENTER);
        st.setPadding(0, 24, 0, 24);
        ll.addView(st);

        ov = new Button(this);
        ov.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
            } catch (Exception e) {
                try { startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)); } catch (Exception e2) { }
            }
        });
        ll.addView(ov);

        go = new Button(this);
        go.setText("2) Avvia");
        go.setOnClickListener(v -> start());
        ll.addView(go);

        setContentView(ll);
        refresh();
    }

    @Override protected void onResume() {
        super.onResume();
        refresh();
    }

    private boolean can() {
        return Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this);
    }

    private void refresh() {
        boolean o = can();
        ov.setText(o ? "Overlay: CONCESSO (tocca per rivedere)" : "1) Concedi il permesso overlay");
        go.setEnabled(o);
        st.setText(o ? "Permesso ok, premi Avvia" : "Serve il permesso overlay per il pulsante flottante");
    }

    private void start() {
        if (!can()) {
            Toast.makeText(this, "Prima concedi il permesso overlay", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent p = VpnService.prepare(this);
            if (p != null) {
                startActivityForResult(p, 7);
                return;
            }
        } catch (Exception e) { }
        launch();
    }

    private void launch() {
        try {
            startForegroundService(new Intent(this, OverlayService.class));
        } catch (Exception e) {
            Toast.makeText(this, "Avvio fallito: " + e, Toast.LENGTH_LONG).show();
            return;
        }
        finish();
    }

    @Override protected void onActivityResult(int r, int c, Intent d) {
        super.onActivityResult(r, c, d);
        if (r != 7) return;
        if (c == RESULT_OK) launch();
        else Toast.makeText(this, "VPN non autorizzata", Toast.LENGTH_LONG).show();
    }
}
