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

    @Override protected void onServiceConnected() {
        inst = this;
        run = true;
        if (worker == null) {
            worker = new Thread(new Runnable() { public void run() { loop(); } });
            worker.start();
        }
    }

    private void loop() {
        int side = 0;
        long lastAim = 0;
        while (run) {
            try { Thread.sleep(40); } catch (Exception e) { break; }
            long now = System.currentTimeMillis();
            if (aim && now - lastAim > 230) {
                lastAim = now;
                tap(0.86f, 0.80f);
            }
            if (dodge) {
                side = 1 - side;
                if (side == 0) swipe(-0.09f);
                else swipe(0.09f);
                try { Thread.sleep(220); } catch (Exception e) { break; }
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

    private void tap(float fx, float fy) {
        Path p = new Path();
        p.moveTo(w() * fx, h() * fy);
        GestureDescription.StrokeDescription s = new GestureDescription.StrokeDescription(p, 0, 50);
        final GestureDescription g = new GestureDescription.Builder().addStroke(s).build();
        main.post(new Runnable() { public void run() {
            try { dispatchGesture(g, null, null); } catch (Exception e) { }
        } });
    }

    private void swipe(float dx) {
        float cx = w() * 0.16f;
        float cy = h() * 0.82f;
        float r = w() * Math.abs(dx);
        float ex = cx - r;
        if (dx > 0) ex = cx + r;
        Path p = new Path();
        p.moveTo(cx, cy);
        p.lineTo(ex, cy);
        GestureDescription.StrokeDescription s = new GestureDescription.StrokeDescription(p, 0, 170);
        final GestureDescription g = new GestureDescription.Builder().addStroke(s).build();
        main.post(new Runnable() { public void run() {
            try { dispatchGesture(g, null, null); } catch (Exception e) { }
        } });
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) { }

    @Override public void onInterrupt() { }

    @Override public void onDestroy() {
        run = false;
        inst = null;
        super.onDestroy();
    }
}
