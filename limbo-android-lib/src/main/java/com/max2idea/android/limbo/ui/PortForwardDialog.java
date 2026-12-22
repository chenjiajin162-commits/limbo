package com.max2idea.android.limbo.ui;

import android.app.Activity;
import android.text.TextUtils;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.limbo.emu.lib.R;
import com.max2idea.android.limbo.machine.MachineNetworkHelper;
import com.max2idea.android.limbo.toast.ToastUtils;

import java.util.ArrayList;
import java.util.List;

public class PortForwardDialog {

    public interface OnHostFwdSavedListener {
        void onHostFwdSaved(String hostFwdString);
    }

    public static List<String> parseRules(String hostFwd) {
        List<String> rules = new ArrayList<>();
        if (hostFwd == null || hostFwd.trim().isEmpty()) return rules;
        for (String part : hostFwd.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                rules.add(trimmed);
            }
        }
        return rules;
    }

    public static String formatRule(String proto, int hostPort, int guestPort) {
        return proto.toLowerCase() + "::" + hostPort + "-:" + guestPort;
    }

    public static String joinRules(List<String> rules) {
        if (rules == null || rules.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rules.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(rules.get(i));
        }
        return sb.toString();
    }

    public static void show(Activity activity, OnHostFwdSavedListener listener) {
        List<String> rules = parseRules(MachineNetworkHelper.getHostFwd());

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(40, 20, 40, 12);

        LinearLayout inputRow = new LinearLayout(activity);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);

        Spinner protoSpinner = new Spinner(activity);
        protoSpinner.setAdapter(new ArrayAdapter<>(activity,
                android.R.layout.simple_spinner_dropdown_item, new String[]{"tcp", "udp"}));
        inputRow.addView(protoSpinner, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextInputLayout hostLayout = new TextInputLayout(activity);
        hostLayout.setHint("Host");
        TextInputEditText hostEdit = new TextInputEditText(activity);
        hostEdit.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        hostEdit.setText("2222");
        hostLayout.addView(hostEdit);
        inputRow.addView(hostLayout, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextInputLayout guestLayout = new TextInputLayout(activity);
        guestLayout.setHint("Guest");
        TextInputEditText guestEdit = new TextInputEditText(activity);
        guestEdit.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        guestEdit.setText("22");
        guestLayout.addView(guestEdit);
        inputRow.addView(guestLayout, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        root.addView(inputRow);

        ArrayAdapter<String> listAdapter = new ArrayAdapter<>(activity,
                android.R.layout.simple_list_item_1, rules);

        LinearLayout quickRow = new LinearLayout(activity);
        quickRow.setOrientation(LinearLayout.HORIZONTAL);
        quickRow.setPadding(0, 12, 0, 12);

        Button addBtn = new Button(activity);
        addBtn.setText("+ Add Rule");
        addBtn.setOnClickListener(v -> {
            try {
                String proto = protoSpinner.getSelectedItem().toString();
                int hp = Integer.parseInt(hostEdit.getText().toString().trim());
                int gp = Integer.parseInt(guestEdit.getText().toString().trim());
                String rule = formatRule(proto, hp, gp);
                if (!rules.contains(rule)) {
                    rules.add(rule);
                    listAdapter.notifyDataSetChanged();
                }
            } catch (Exception e) {
                ToastUtils.toastShort(activity, "Enter valid port numbers");
            }
        });

        Button sshPreset = new Button(activity);
        sshPreset.setText("SSH");
        sshPreset.setOnClickListener(v -> {
            String r = formatRule("tcp", 2222, 22);
            if (!rules.contains(r)) {
                rules.add(r);
                listAdapter.notifyDataSetChanged();
            }
        });

        Button rdpPreset = new Button(activity);
        rdpPreset.setText("RDP");
        rdpPreset.setOnClickListener(v -> {
            String r = formatRule("tcp", 3389, 3389);
            if (!rules.contains(r)) {
                rules.add(r);
                listAdapter.notifyDataSetChanged();
            }
        });

        quickRow.addView(addBtn);
        quickRow.addView(sshPreset);
        quickRow.addView(rdpPreset);
        root.addView(quickRow);

        ListView listView = new ListView(activity);
        listView.setAdapter(listAdapter);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            rules.remove(position);
            listAdapter.notifyDataSetChanged();
            ToastUtils.toastShort(activity, "Removed rule");
        });
        root.addView(listView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 320));

        new MaterialAlertDialogBuilder(activity)
                .setTitle("Port Forwarding (Tap rule to remove)")
                .setView(root)
                .setPositiveButton("Save", (d, w) -> {
                    String joined = joinRules(rules);
                    MachineNetworkHelper.setHostFwd(joined);
                    if (listener != null) {
                        listener.onHostFwdSaved(joined);
                    }
                    ToastUtils.toastShort(activity, "Saved hostfwd: " + (joined.isEmpty() ? "None" : joined));
                })
                .setNegativeButton(R.string.Cancel, null)
                .show();
    }
}
