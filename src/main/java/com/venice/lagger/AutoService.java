package com.venice.lagger;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.accessibility.AccessibilityEvent;

public class AutoService extends AccessibilityService {
    public static volatile AutoService inst;
    public volatile boolean aim = false;
    public volatile boolean dodge = false;
    private final Handler main = new Handler(Looper.getMainLooper());
    private Thread worker;
    private volatile boolean run = true;
    private volatile boolean dir = false;

    @Override protected void onServiceConnected() {
        inst = this;
        run = true;
        if (worker == null) {
            worker = new Thread(new Runnable() { public void run() { loop(); } });
            worker.start();
        }
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (Exception e) { }
    }

    private void loop() {
        long lastSuper = 0;
        while (run) {
            boolean d = dodge;
            boolean a = aim;
            if (!d && !a) { sleep(40); continue; }
            if (d) {
                boolean sup = a && System.currentTimeMillis() - lastSuper > 7000L;
                if (sup) lastSuper = System.currentTimeMillis();
                combo(a, sup);
                sleep(2640);
            } else {
                tap();
                sleep(150);
            }
        }
    }

    private int w() {
        DisplayMetrics d = getResources().getDisplayMetrics();
        return d.widthPixels;
    }

    private int h() {
        DisplayMetrics d = getResources().getDisplayMetrics();
        return d.heightPixels;
    }

    private void send(GestureDescription g) {
        main.post(new Runnable() { public void run() {
            try { dispatchGesture(g, null, null); } catch (Exception e) { }
        } });
    }

    private void tap() {
        Path p = new Path();
        p.moveTo(w() - 165f, h() - 190f);
        GestureDescription.StrokeDescription s = new GestureDescription.StrokeDescription(p, 0, 45);
        send(new GestureDescription.Builder().addStroke(s).build());
    }

    private void combo(boolean withAim, boolean superShot) {
        GestureDescription.Builder b = new GestureDescription.Builder();

        Path circle = new Path();
        circle.addCircle(195f, h() - 195f, 95f, dir ? Path.Direction.CW : Path.Direction.CCW);
        dir = !dir;
        b.addStroke(new GestureDescription.StrokeDescription(circle, 0, 2600));

        if (withAim) {
            long t = 120;
            while (t < 2450) {
                Path p = new Path();
                p.moveTo(w() - 165f, h() - 190f);
                b.addStroke(new GestureDescription.StrokeDescription(p, t, 45));
                t += 170;
            }
            if (superShot) {
                Path s = new Path();
                s.moveTo(w() - 150f, h() - 395f);
                b.addStroke(new GestureDescription.StrokeDescription(s, 320, 45));
            }
        }

        send(b.build());
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) { }

    @Override public void onInterrupt() { }

    @Override public void onDestroy() {
        run = false;
        inst = null;
        super.onDestroy();
    }
}
