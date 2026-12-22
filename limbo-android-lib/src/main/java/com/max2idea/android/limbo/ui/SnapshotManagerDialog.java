package com.max2idea.android.limbo.ui;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.limbo.emu.lib.R;
import com.max2idea.android.limbo.machine.MachineController;
import com.max2idea.android.limbo.qmp.QmpClient;
import com.max2idea.android.limbo.toast.ToastUtils;

import org.json.JSONObject;

public class SnapshotManagerDialog {

    public static void show(Activity activity) {
        if (!MachineController.getInstance().isRunning()) {
            ToastUtils.toastShort(activity, "Start a VM first to manage live QMP snapshots.");
            return;
        }

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(48, 24, 48, 16);

        TextInputLayout tagLayout = new TextInputLayout(activity);
        tagLayout.setHint("Snapshot Name (e.g. clean-boot)");
        TextInputEditText tagInput = new TextInputEditText(activity);
        tagInput.setSingleLine(true);
        tagInput.setText("snap_" + (System.currentTimeMillis() % 10000));
        tagLayout.addView(tagInput);
        container.addView(tagLayout);

        TextView statusView = new TextView(activity);
        statusView.setPadding(0, 24, 0, 12);
        statusView.setText("Loading snapshots from QMP...");
        statusView.setTextSize(13f);

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(statusView);
        container.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 360));

        Handler handler = new Handler(Looper.getMainLooper());
        Runnable refreshSnapshots = () -> new Thread(() -> {
            String raw = QmpClient.listSnapshots();
            String formatted = parseQmpReturn(raw);
            handler.post(() -> statusView.setText(
                    TextUtils.isEmpty(formatted) ? "No snapshots found (requires qcow2 disk)." : formatted
            ));
        }).start();

        refreshSnapshots.run();

        new MaterialAlertDialogBuilder(activity)
                .setTitle("QMP Snapshot Manager")
                .setView(container)
                .setPositiveButton("Save Snapshot", (d, w) -> {
                    String tag = tagInput.getText() != null ? tagInput.getText().toString().trim() : "";
                    if (TextUtils.isEmpty(tag)) {
                        ToastUtils.toastShort(activity, "Snapshot name cannot be empty");
                        return;
                    }
                    ToastUtils.toastShort(activity, "Saving snapshot: " + tag);
                    new Thread(() -> {
                        String res = QmpClient.saveSnapshot(tag);
                        handler.post(() -> ToastUtils.toastShort(activity,
                                res != null && res.contains("error")
                                        ? "Snapshot error: " + parseQmpReturn(res)
                                        : "Snapshot saved: " + tag));
                    }).start();
                })
                .setNeutralButton("Load Snapshot", (d, w) -> {
                    String tag = tagInput.getText() != null ? tagInput.getText().toString().trim() : "";
                    if (TextUtils.isEmpty(tag)) {
                        ToastUtils.toastShort(activity, "Enter snapshot name to load");
                        return;
                    }
                    new Thread(() -> {
                        String res = QmpClient.loadSnapshot(tag);
                        handler.post(() -> ToastUtils.toastShort(activity,
                                res != null && res.contains("error")
                                        ? "Load failed: " + parseQmpReturn(res)
                                        : "Loaded snapshot: " + tag));
                    }).start();
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private static String parseQmpReturn(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "";
        StringBuilder out = new StringBuilder();
        for (String line : raw.split("\n")) {
            try {
                JSONObject obj = new JSONObject(line);
                if (obj.has("return")) {
                    out.append(obj.get("return").toString()).append("\n");
                } else if (obj.has("error")) {
                    out.append("Error: ").append(obj.get("error").toString()).append("\n");
                }
            } catch (Exception ignored) {
            }
        }
        return out.toString().trim();
    }
}
