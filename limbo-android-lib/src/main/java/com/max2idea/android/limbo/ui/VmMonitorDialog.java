package com.max2idea.android.limbo.ui;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.limbo.emu.lib.R;
import com.max2idea.android.limbo.files.FileUtils;
import com.max2idea.android.limbo.machine.Machine;
import com.max2idea.android.limbo.machine.MachineController;
import com.max2idea.android.limbo.main.Config;
import com.max2idea.android.limbo.toast.ToastUtils;

public class VmMonitorDialog {

    public static void show(Activity activity) {
        ActivityManager am = (ActivityManager) activity.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo memInfo = new ActivityManager.MemoryInfo();
        if (am != null) {
            am.getMemoryInfo(memInfo);
        }

        long availMb = memInfo.availMem / (1024 * 1024);
        long totalMb = memInfo.totalMem / (1024 * 1024);
        Runtime rt = Runtime.getRuntime();
        long jvmUsedMb = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);

        Machine machine = MachineController.getInstance().getMachine();
        String vmSummary = machine == null
                ? "No VM selected"
                : String.format("VM: %s | Arch: %s | CPU: %d x %s | RAM: %d MB | Status: %s",
                machine.getName(),
                machine.getArch(),
                machine.getCpuNum(),
                machine.getCpu(),
                machine.getMemory(),
                MachineController.getInstance().getCurrStatus().name());

        String stats = vmSummary
                + "\nHost RAM Available: " + availMb + " MB / " + totalMb + " MB"
                + "\nApp JVM Heap Used: " + jvmUsedMb + " MB | Host CPU Cores: " + rt.availableProcessors();

        String rawLog = Config.logFilePath != null ? FileUtils.getFileContents(Config.logFilePath) : "";
        if (rawLog.length() > 16000) {
            rawLog = "...(truncated)...\n" + rawLog.substring(rawLog.length() - 16000);
        }
        final String finalLog = rawLog.isEmpty() ? "(No log output yet. Start a VM to capture logs.)" : rawLog;

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(36, 20, 36, 12);

        TextView statsView = new TextView(activity);
        statsView.setText(stats);
        statsView.setTextSize(12.5f);
        statsView.setPadding(0, 0, 0, 16);
        root.addView(statsView);

        TextView logView = new TextView(activity);
        logView.setText(finalLog);
        logView.setTypeface(Typeface.MONOSPACE);
        logView.setTextSize(11f);
        logView.setTextIsSelectable(true);

        ScrollView scrollView = new ScrollView(activity);
        scrollView.addView(logView);
        root.addView(scrollView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 520));

        new MaterialAlertDialogBuilder(activity)
                .setTitle("Performance & Log Monitor")
                .setView(root)
                .setPositiveButton("Copy Logs", (d, w) -> {
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("Limbo Logs", stats + "\n\n" + finalLog));
                        ToastUtils.toastShort(activity, "Logs copied to clipboard");
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }
}
