package com.max2idea.android.limbo.ui;

import android.content.Context;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Material 3 wizard dialog for creating a new virtual disk image (QCOW2 / RAW)
 * or triggering a SAF ISO/image import.
 */
public final class DiskImageWizardDialog {

    public static final class DiskImageSpec {
        public final String fileName;
        public final String format;
        public final int sizeMb;

        public DiskImageSpec(String fileName, String format, int sizeMb) {
            this.fileName = fileName;
            this.format = format;
            this.sizeMb = sizeMb;
        }
    }

    public interface OnWizardActionListener {
        void onCreateImage(DiskImageSpec spec);
        void onImportViaSaf();
    }

    private DiskImageWizardDialog() {
    }

    public static void show(Context context, OnWizardActionListener listener) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(20 * context.getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad / 2, pad, 0);

        TextView nameLabel = new TextView(context);
        nameLabel.setText("Image File Name");
        EditText nameInput = new EditText(context);
        nameInput.setHint("e.g. disk0");

        TextView formatLabel = new TextView(context);
        formatLabel.setText("Format");
        Spinner formatSpinner = new Spinner(context);
        String[] formats = new String[]{"qcow2", "raw", "img"};
        formatSpinner.setAdapter(new ArrayAdapter<>(context,
                android.R.layout.simple_spinner_dropdown_item, formats));

        TextView sizeLabel = new TextView(context);
        sizeLabel.setText("Size (MB)");
        EditText sizeInput = new EditText(context);
        sizeInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        sizeInput.setText("4096");

        layout.addView(nameLabel);
        layout.addView(nameInput);
        layout.addView(formatLabel);
        layout.addView(formatSpinner);
        layout.addView(sizeLabel);
        layout.addView(sizeInput);

        new MaterialAlertDialogBuilder(context)
                .setTitle("Create or Import Disk Image")
                .setView(layout)
                .setNeutralButton("Import ISO/Image", (d, w) -> {
                    if (listener != null) listener.onImportViaSaf();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Create", (d, w) -> {
                    String rawName = nameInput.getText().toString().trim();
                    if (rawName.isEmpty()) {
                        Toast.makeText(context, "Please enter a file name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int sizeMb;
                    try {
                        sizeMb = Integer.parseInt(sizeInput.getText().toString().trim());
                    } catch (NumberFormatException e) {
                        sizeMb = 0;
                    }
                    if (sizeMb < 64) {
                        Toast.makeText(context, "Minimum disk size is 64 MB", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String fmt = (String) formatSpinner.getSelectedItem();
                    String fileName = rawName.endsWith("." + fmt) ? rawName : rawName + "." + fmt;
                    if (listener != null) {
                        listener.onCreateImage(new DiskImageSpec(fileName, fmt, sizeMb));
                    }
                })
                .show();
    }
}
