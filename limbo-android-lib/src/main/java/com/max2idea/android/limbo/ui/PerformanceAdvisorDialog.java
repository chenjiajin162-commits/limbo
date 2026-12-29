package com.max2idea.android.limbo.ui;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Build;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.max2idea.android.limbo.machine.QemuPerformanceAdvisor;

/**
 * Material 3 dialog displaying device-specific QEMU performance recommendations
 * computed by {@link QemuPerformanceAdvisor}, with an optional one-tap apply callback.
 */
public final class PerformanceAdvisorDialog {

    public interface OnApplyListener {
        void onApply(QemuPerformanceAdvisor.Recommendation recommendation);
    }

    private PerformanceAdvisorDialog() {
    }

    public static void show(Context context, String guestArch, OnApplyListener listener) {
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo memInfo = new ActivityManager.MemoryInfo();
        long totalRamMb = 0;
        long availRamMb = 0;
        if (am != null) {
            am.getMemoryInfo(memInfo);
            totalRamMb = memInfo.totalMem / (1024L * 1024L);
            availRamMb = memInfo.availMem / (1024L * 1024L);
        }

        boolean is64Bit = Build.SUPPORTED_64_BIT_ABIS != null && Build.SUPPORTED_64_BIT_ABIS.length > 0;
        QemuPerformanceAdvisor.HostProfile host =
                QemuPerformanceAdvisor.detectHostProfile(totalRamMb, availRamMb, is64Bit);
        QemuPerformanceAdvisor.Recommendation rec =
                QemuPerformanceAdvisor.advise(host, guestArch);

        StringBuilder msg = new StringBuilder();
        msg.append("Guest Architecture: ").append(guestArch == null ? "x86_64" : guestArch).append("\n\n");
        msg.append("Host Profile\n");
        msg.append("• CPU Cores: ").append(host.cpuCores).append("\n");
        msg.append("• RAM: ").append(host.availableRamMb).append(" MB free / ")
                .append(host.totalRamMb).append(" MB total\n");
        msg.append("• ABI: ").append(host.is64Bit ? "64-bit" : "32-bit").append("\n");
        msg.append("• /dev/kvm: ").append(host.kvmAvailable ? "Available" : "Unavailable").append("\n\n");

        msg.append("Recommended QEMU Settings\n");
        msg.append("• Acceleration: ").append(rec.accelMode.toUpperCase()).append("\n");
        msg.append("• Memory: ").append(rec.recommendedRamMb).append(" MB\n");
        msg.append("• vCPU Cores: ").append(rec.recommendedCpuCores).append("\n");
        msg.append("• MTTCG: ").append(rec.enableMttcg ? "Enabled" : "Disabled").append("\n");

        if (!rec.notes.isEmpty()) {
            msg.append("\nNotes\n");
            for (String note : rec.notes) {
                msg.append("• ").append(note).append("\n");
            }
        }

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(context)
                .setTitle("Performance Advisor")
                .setMessage(msg.toString().trim())
                .setNegativeButton(android.R.string.cancel, null);

        if (listener != null) {
            builder.setPositiveButton("Apply", (dialog, which) -> listener.onApply(rec));
        } else {
            builder.setPositiveButton(android.R.string.ok, null);
        }

        builder.show();
    }
}
