package com.venice.lagger;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.net.VpnService;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(60, 120, 60, 60);
        TextView t = new TextView(this);
        t.setTextSize(16f);
        t.setText("1) Permesso overlay\n2) Avvia: autorizza la VPN\n3) In partita premi LAG");
        ll.addView(t);

        Button perm = new Button(this);
        perm.setText("1. Permesso overlay");
        perm.setOnClickListener(v -> startActivity(new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()))));
        ll.addView(perm);

        Button go = new Button(this);
        go.setText("2. Avvia");
        go.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
                return;
            }
            Intent prep = VpnService.prepare(this);
            if (prep != null) startActivityForResult(prep, 1);
            else start();
        });
        ll.addView(go);

        setContentView(ll);
    }

    private void start() {
        startForegroundService(new Intent(this, OverlayService.class));
        finish();
    }

    @Override protected void onActivityResult(int rq, int res, Intent d) {
        super.onActivityResult(rq, res, d);
        if (rq == 1 && res == RESULT_OK) start();
    }
}
