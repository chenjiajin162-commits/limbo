package com.max2idea.android.limbo.ui;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Material 3 wizard dialog for configuring a shared folder mount
 * using either Virtual FAT (vvfat) or 9p virtfs.
 */
public final class SharedFolderWizardDialog {

    public static final String MODE_VVFAT = "vvfat";
    public static final String MODE_VIRTFS_9P = "virtfs-9p";

    public static final class SharedFolderConfig {
        public final String mode;
        public final String mountTag;
        public final boolean readOnly;

        public SharedFolderConfig(String mode, String mountTag, boolean readOnly) {
            this.mode = mode;
            this.mountTag = mountTag;
            this.readOnly = readOnly;
        }
    }

    public interface OnSharedFolderConfiguredListener {
        void onPickFolder(SharedFolderConfig config);
    }

    private SharedFolderWizardDialog() {
    }

    public static void show(Context context, OnSharedFolderConfiguredListener listener) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(20 * context.getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad / 2, pad, 0);

        TextView modeLabel = new TextView(context);
        modeLabel.setText("Sharing Mode");
        Spinner modeSpinner = new Spinner(context);
        String[] modes = new String[]{"Virtual FAT (vvfat)", "9p virtfs (Linux guest)"};
        modeSpinner.setAdapter(new ArrayAdapter<>(context,
                android.R.layout.simple_spinner_dropdown_item, modes));

        TextView tagLabel = new TextView(context);
        tagLabel.setText("Mount Tag (9p only)");
        EditText tagInput = new EditText(context);
        tagInput.setText("hostshare");

        CheckBox readOnlyBox = new CheckBox(context);
        readOnlyBox.setText("Read-only");
        readOnlyBox.setChecked(false);

        layout.addView(modeLabel);
        layout.addView(modeSpinner);
        layout.addView(tagLabel);
        layout.addView(tagInput);
        layout.addView(readOnlyBox);

        new MaterialAlertDialogBuilder(context)
                .setTitle("Shared Folder Wizard")
                .setView(layout)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Select Folder", (d, w) -> {
                    String mode = modeSpinner.getSelectedItemPosition() == 1
                            ? MODE_VIRTFS_9P : MODE_VVFAT;
                    String tag = tagInput.getText().toString().trim();
                    if (tag.isEmpty()) tag = "hostshare";
                    if (listener != null) {
                        listener.onPickFolder(new SharedFolderConfig(
                                mode, tag, readOnlyBox.isChecked()));
                    }
                })
                .show();
    }
}
