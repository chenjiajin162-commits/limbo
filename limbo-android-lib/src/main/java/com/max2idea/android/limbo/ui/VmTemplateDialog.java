package com.max2idea.android.limbo.ui;

import android.app.Activity;
import android.text.TextUtils;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.limbo.emu.lib.R;
import com.max2idea.android.limbo.machine.MachineTemplateHelper;
import com.max2idea.android.limbo.toast.ToastUtils;

import java.util.List;

public class VmTemplateDialog {

    public interface OnTemplateCreatedListener {
        void onTemplateCreated(String machineName);
    }

    public static void show(Activity activity, OnTemplateCreatedListener listener) {
        List<VmTemplate> templates = VmTemplate.getDefaultTemplates();

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(48, 24, 48, 16);

        TextInputLayout nameLayout = new TextInputLayout(activity);
        nameLayout.setHint("VM Name");
        TextInputEditText nameInput = new TextInputEditText(activity);
        nameInput.setSingleLine(true);
        nameInput.setText("My-VM-" + (System.currentTimeMillis() % 1000));
        nameLayout.addView(nameInput);
        container.addView(nameLayout);

        TextView header = new TextView(activity);
        header.setText("Select Hardware Preset:");
        header.setPadding(0, 28, 0, 12);
        header.setTextSize(14f);
        container.addView(header);

        RadioGroup radioGroup = new RadioGroup(activity);
        for (int i = 0; i < templates.size(); i++) {
            VmTemplate t = templates.get(i);
            RadioButton rb = new RadioButton(activity);
            rb.setId(i + 100);
            rb.setText(t.title + "\n" + t.subtitle);
            rb.setPadding(12, 16, 12, 16);
            radioGroup.addView(rb, new RadioGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            if (i == 0) {
                rb.setChecked(true);
            }
        }
        container.addView(radioGroup);

        ScrollView scrollView = new ScrollView(activity);
        scrollView.addView(container);

        new MaterialAlertDialogBuilder(activity)
                .setTitle("Create VM from Template")
                .setView(scrollView)
                .setPositiveButton("Create", (dialog, which) -> {
                    String vmName = nameInput.getText() != null
                            ? nameInput.getText().toString().trim()
                            : "";
                    if (TextUtils.isEmpty(vmName)) {
                        ToastUtils.toastShort(activity, "Please enter a VM name");
                        return;
                    }
                    int checkedId = radioGroup.getCheckedRadioButtonId();
                    int index = Math.max(0, checkedId - 100);
                    VmTemplate selected = templates.get(Math.min(index, templates.size() - 1));
                    boolean ok = MachineTemplateHelper.createFromTemplate(vmName, selected);
                    if (ok) {
                        ToastUtils.toastShort(activity, "Created VM: " + vmName);
                        if (listener != null) {
                            listener.onTemplateCreated(vmName);
                        }
                    }
                })
                .setNegativeButton(R.string.Cancel, null)
                .show();
    }
}
