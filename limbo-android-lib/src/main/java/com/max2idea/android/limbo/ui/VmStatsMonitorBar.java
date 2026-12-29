package com.max2idea.android.limbo.ui;

import android.app.ActivityManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.max2idea.android.limbo.main.LimboApplication;

/**
 * Lightweight floating runtime status bar displaying QEMU version,
 * estimated RAM usage, and frame rate counter.
 */
public final class VmStatsMonitorBar {

    private static final long REFRESH_INTERVAL_MS = 1000L;

    private final Context context;
    private final TextView statsView;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean running = false;
    private int currentFps = 0;

    private final Runnable refreshTask = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            updateStats();
            handler.postDelayed(this, REFRESH_INTERVAL_MS);
        }
    };

    public VmStatsMonitorBar(Context context, RelativeLayout parent) {
        this.context = context;
        this.statsView = new TextView(context);
        this.statsView.setTextColor(Color.WHITE);
        this.statsView.setTextSize(11);
        this.statsView.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        this.statsView.setGravity(Gravity.CENTER_VERTICAL);
        int padH = dp(context, 10);
        int padV = dp(context, 4);
        this.statsView.setPadding(padH, padV, padH, padV);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xAA111318);
        bg.setCornerRadius(dp(context, 14));
        this.statsView.setBackground(bg);

        RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        lp.addRule(RelativeLayout.ALIGN_PARENT_START);
        lp.setMargins(dp(context, 12), dp(context, 12), 0, 0);
        parent.addView(this.statsView, lp);

        updateStats();
    }

    public void setFps(int fps) {
        this.currentFps = Math.max(0, fps);
    }

    public void setVisible(boolean visible) {
        statsView.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    public void start() {
        if (running) return;
        running = true;
        handler.post(refreshTask);
    }

    public void stop() {
        running = false;
        handler.removeCallbacks(refreshTask);
    }

    private void updateStats() {
        String qemuVer = LimboApplication.getQemuVersionString();
        if (qemuVer == null || qemuVer.isEmpty()) {
            qemuVer = "2.9.1";
        }
        long usedMb = 0;
        long totalMb = 0;
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (am != null) {
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            totalMb = mi.totalMem / (1024L * 1024L);
            usedMb = (mi.totalMem - mi.availMem) / (1024L * 1024L);
        }
        statsView.setText("QEMU " + qemuVer + "  |  " + currentFps + " FPS  |  RAM "
                + usedMb + "/" + totalMb + " MB");
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }
}
