package com.venice.lagger;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.net.VpnService;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.PrintWriter;
import java.io.StringWriter;

public class MainActivity extends Activity {
    private TextView st;
    private TextView err;
    private Button ov;
    private Button go;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        try {
            ui();
        } catch (Throwable t) {
            TextView tv = new TextView(this);
            tv.setText("ERRORE onCreate:\n" + trace(t));
            tv.setTextSize(11f);
            ScrollView sv = new ScrollView(this);
            sv.addView(tv);
            setContentView(sv);
        }
    }

    private void ui() {
        Thread.setDefaultUncaughtExceptionHandler((th, e) -> {
            try {
                getSharedPreferences("crash", 0).edit().putString("last", trace(e)).commit();
            } catch (Throwable x) { }
            android.os.Process.killProcess(android.os.Process.myPid());
            System.exit(10);
        });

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

        err = new TextView(this);
        err.setTextSize(10f);
        err.setPadding(0, 24, 0, 0);
        ll.addView(err);

        ScrollView sv = new ScrollView(this);
        sv.addView(ll);
        setContentView(sv);

        String last = getSharedPreferences("crash", 0).getString("last", "");
        if (last != null && last.length() > 0) {
            err.setText("ULTIMO CRASH:\n" + last);
            getSharedPreferences("crash", 0).edit().remove("last").commit();
        }
        refresh();
    }

    private static String trace(Throwable t) {
        StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));
        return sw.toString();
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
        try {
            if (!can()) {
                Toast.makeText(this, "Prima concedi il permesso overlay", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent p = VpnService.prepare(this);
            if (p != null) {
                startActivityForResult(p, 7);
                return;
            }
            launch();
        } catch (Throwable t) {
            err.setText("ERRORE avvio:\n" + trace(t));
        }
    }

    private void launch() {
        try {
            startForegroundService(new Intent(this, OverlayService.class));
            finish();
        } catch (Throwable t) {
            err.setText("ERRORE servizio:\n" + trace(t));
        }
    }

    @Override protected void onActivityResult(int r, int c, Intent d) {
        super.onActivityResult(r, c, d);
        if (r != 7) return;
        if (c == RESULT_OK) launch();
        else Toast.makeText(this, "VPN non autorizzata", Toast.LENGTH_LONG).show();
    }
}
