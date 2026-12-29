package com.max2idea.android.limbo.ui;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.max2idea.android.limbo.keyboard.KeyboardUtils;
import com.max2idea.android.limbo.main.LimboSDLActivity;
import com.max2idea.android.limbo.main.LimboSettingsManager;
import com.max2idea.android.limbo.toast.ToastUtils;

public class VirtualControlOverlay {

    private final LimboSDLActivity activity;
    private final RelativeLayout rootOverlay;
    private LinearLayout quickBar;
    private HorizontalScrollView pcKeysBar;
    private boolean expanded = false;
    private boolean pcKeysVisible = false;

    private boolean ctrlSticky = false;
    private boolean altSticky = false;
    private boolean shiftSticky = false;

    private TextView btnCtrl;
    private TextView btnAlt;
    private TextView btnShift;
    private TextView btnMouseMode;
    private TextView btnScaleMode;

    public VirtualControlOverlay(LimboSDLActivity activity, RelativeLayout parent) {
        this.activity = activity;

        rootOverlay = new RelativeLayout(activity);
        RelativeLayout.LayoutParams overlayParams = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        parent.addView(rootOverlay, overlayParams);

        // Top-right floating pill + quick bar
        LinearLayout topContainer = new LinearLayout(activity);
        topContainer.setOrientation(LinearLayout.VERTICAL);
        topContainer.setGravity(Gravity.END);
        RelativeLayout.LayoutParams topParams = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        topParams.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        topParams.addRule(RelativeLayout.ALIGN_PARENT_END);
        topParams.setMargins(16, 16, 16, 0);

        // Collapsed toggle pill
        TextView togglePill = createPillButton("OSD ▾", true);
        togglePill.setOnClickListener(v -> {
            expanded = !expanded;
            quickBar.setVisibility(expanded ? View.VISIBLE : View.GONE);
            togglePill.setText(expanded ? "OSD ▴" : "OSD ▾");
        });
        topContainer.addView(togglePill);

        quickBar = new LinearLayout(activity);
        quickBar.setOrientation(LinearLayout.HORIZONTAL);
        quickBar.setPadding(12, 10, 12, 10);
        quickBar.setBackground(createRoundedBg(0xCC111318, 28));
        quickBar.setVisibility(View.GONE);
        LinearLayout.LayoutParams qbParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        qbParams.topMargin = 8;

        TextView btnKbd = createChipButton("Keyboard", false);
        btnKbd.setOnClickListener(v -> {
            KeyboardUtils.showKeyboard(activity, true, activity.findViewById(com.limbo.emu.lib.R.id.sdl));
        });

        TextView btnPcKeys = createChipButton("PC Keys", false);
        btnPcKeys.setOnClickListener(v -> {
            pcKeysVisible = !pcKeysVisible;
            pcKeysBar.setVisibility(pcKeysVisible ? View.VISIBLE : View.GONE);
        });

        btnMouseMode = createChipButton(
                LimboSDLActivity.mouseMode == LimboSDLActivity.MouseMode.Trackpad ? "Trackpad" : "Direct",
                false
        );
        btnMouseMode.setOnClickListener(v -> {
            if (LimboSDLActivity.mouseMode == LimboSDLActivity.MouseMode.Trackpad) {
                LimboSDLActivity.mouseMode = LimboSDLActivity.MouseMode.TOUCHSCREEN;
                btnMouseMode.setText("Direct");
                ToastUtils.toastShort(activity, "Mouse: Direct Touch");
            } else {
                LimboSDLActivity.mouseMode = LimboSDLActivity.MouseMode.Trackpad;
                btnMouseMode.setText("Trackpad");
                ToastUtils.toastShort(activity, "Mouse: Trackpad");
            }
        });

        btnScaleMode = createChipButton("Scale: " + LimboSettingsManager.getDisplayScaleMode(activity).toUpperCase(), false);
        btnScaleMode.setOnClickListener(v -> cycleDisplayScale());

        TextView btnSnap = createChipButton("Snapshots", false);
        btnSnap.setOnClickListener(v -> SnapshotManagerDialog.show(activity));

        OsdProfileManager profileManager = new OsdProfileManager(activity);
        rootOverlay.setAlpha(profileManager.getOpacity());

        TextView btnMon = createChipButton("Monitor", false);
        btnMon.setOnClickListener(v -> VmMonitorDialog.show(activity));

        TextView btnAdvisor = createChipButton("Advisor", false);
        btnAdvisor.setOnClickListener(v -> PerformanceAdvisorDialog.show(activity, null, null));

        quickBar.addView(btnKbd);
        quickBar.addView(btnPcKeys);
        quickBar.addView(btnMouseMode);
        quickBar.addView(btnScaleMode);
        quickBar.addView(btnSnap);
        quickBar.addView(btnMon);
        quickBar.addView(btnAdvisor);

        HorizontalScrollView quickScroll = new HorizontalScrollView(activity);
        quickScroll.setHorizontalScrollBarEnabled(false);
        quickScroll.addView(quickBar);
        topContainer.addView(quickScroll, qbParams);

        rootOverlay.addView(topContainer, topParams);

        // Bottom PC Virtual Keys Bar
        pcKeysBar = new HorizontalScrollView(activity);
        pcKeysBar.setHorizontalScrollBarEnabled(false);
        pcKeysBar.setVisibility(View.GONE);
        pcKeysBar.setBackground(createRoundedBg(0xCC111318, 24));
        pcKeysBar.setPadding(12, 10, 12, 10);

        RelativeLayout.LayoutParams bottomParams = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        bottomParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        bottomParams.setMargins(16, 0, 16, 16);

        LinearLayout keysRow = new LinearLayout(activity);
        keysRow.setOrientation(LinearLayout.HORIZONTAL);

        btnCtrl = createChipButton("Ctrl", false);
        btnCtrl.setOnClickListener(v -> {
            ctrlSticky = !ctrlSticky;
            updateModifierStyle(btnCtrl, ctrlSticky);
        });

        btnAlt = createChipButton("Alt", false);
        btnAlt.setOnClickListener(v -> {
            altSticky = !altSticky;
            updateModifierStyle(btnAlt, altSticky);
        });

        btnShift = createChipButton("Shift", false);
        btnShift.setOnClickListener(v -> {
            shiftSticky = !shiftSticky;
            updateModifierStyle(btnShift, shiftSticky);
        });

        keysRow.addView(btnCtrl);
        keysRow.addView(btnAlt);
        keysRow.addView(btnShift);

        addKeyButton(keysRow, "Esc", KeyEvent.KEYCODE_ESCAPE);
        addKeyButton(keysRow, "Tab", KeyEvent.KEYCODE_TAB);
        addKeyButton(keysRow, "Win", KeyEvent.KEYCODE_META_LEFT);
        addKeyButton(keysRow, "Del", KeyEvent.KEYCODE_FORWARD_DEL);
        addKeyButton(keysRow, "←", KeyEvent.KEYCODE_DPAD_LEFT);
        addKeyButton(keysRow, "↑", KeyEvent.KEYCODE_DPAD_UP);
        addKeyButton(keysRow, "↓", KeyEvent.KEYCODE_DPAD_DOWN);
        addKeyButton(keysRow, "→", KeyEvent.KEYCODE_DPAD_RIGHT);

        TextView btnCAD = createChipButton("Ctrl+Alt+Del", true);
        btnCAD.setOnClickListener(v -> {
            activity.sendCtrlAlt(KeyEvent.KEYCODE_FORWARD_DEL);
            ToastUtils.toastShort(activity, "Sent Ctrl+Alt+Del");
        });
        keysRow.addView(btnCAD);

        for (int f = 1; f <= 12; f++) {
            addKeyButton(keysRow, "F" + f, KeyEvent.KEYCODE_F1 + (f - 1));
        }

        pcKeysBar.addView(keysRow);
        rootOverlay.addView(pcKeysBar, bottomParams);

        if (!LimboSettingsManager.getShowFloatingOsd(activity)) {
            rootOverlay.setVisibility(View.GONE);
        }
    }

    private void addKeyButton(LinearLayout parent, String label, int keyCode) {
        TextView btn = createChipButton(label, false);
        btn.setOnClickListener(v -> sendWithModifiers(keyCode));
        parent.addView(btn);
    }

    private void sendWithModifiers(int keyCode) {
        if (ctrlSticky || altSticky || shiftSticky) {
            java.util.List<Integer> codes = new java.util.ArrayList<>();
            if (ctrlSticky) codes.add(KeyEvent.KEYCODE_CTRL_LEFT);
            if (altSticky) codes.add(KeyEvent.KEYCODE_ALT_LEFT);
            if (shiftSticky) codes.add(KeyEvent.KEYCODE_SHIFT_LEFT);
            codes.add(keyCode);
            int[] arr = new int[codes.size()];
            for (int i = 0; i < codes.size(); i++) arr[i] = codes.get(i);
            activity.sendKeys(arr);

            ctrlSticky = false;
            altSticky = false;
            shiftSticky = false;
            updateModifierStyle(btnCtrl, false);
            updateModifierStyle(btnAlt, false);
            updateModifierStyle(btnShift, false);
        } else {
            activity.sendKeys(new int[]{keyCode});
        }
    }

    private void cycleDisplayScale() {
        String current = LimboSettingsManager.getDisplayScaleMode(activity);
        String next;
        if ("fit".equals(current)) {
            next = "stretch";
        } else if ("stretch".equals(current)) {
            next = "native";
        } else {
            next = "fit";
        }
        LimboSettingsManager.setDisplayScaleMode(activity, next);
        btnScaleMode.setText("Scale: " + next.toUpperCase());
        ToastUtils.toastShort(activity, "Display Scale: " + next.toUpperCase());
    }

    private TextView createPillButton(String text, boolean accent) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(12f);
        tv.setPadding(24, 12, 24, 12);
        tv.setBackground(createRoundedBg(accent ? 0xCC1E5EFF : 0xCC222630, 32));
        return tv;
    }

    private TextView createChipButton(String text, boolean accent) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(12f);
        tv.setPadding(22, 12, 22, 12);
        tv.setBackground(createRoundedBg(accent ? 0xCC1E5EFF : 0x33FFFFFF, 20));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(6, 0, 6, 0);
        tv.setLayoutParams(lp);
        return tv;
    }

    private void updateModifierStyle(TextView tv, boolean active) {
        tv.setBackground(createRoundedBg(active ? 0xCC1E5EFF : 0x33FFFFFF, 20));
    }

    private GradientDrawable createRoundedBg(int color, int radiusPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(radiusPx);
        return gd;
    }

    public void setVisible(boolean visible) {
        rootOverlay.setVisibility(visible ? View.VISIBLE : View.GONE);
    }
}
