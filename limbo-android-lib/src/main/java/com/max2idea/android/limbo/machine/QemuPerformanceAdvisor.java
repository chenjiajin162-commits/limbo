package com.max2idea.android.limbo.machine;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Advises optimal and safe QEMU execution settings based on host device capabilities
 * and target guest architecture.
 */
public final class QemuPerformanceAdvisor {

    public static final String ACCEL_KVM = "kvm";
    public static final String ACCEL_TCG = "tcg";

    private static final String KVM_DEVICE_PATH = "/dev/kvm";
    private static final int MIN_RECOMMENDED_RAM_MB = 256;
    private static final int MAX_SAFE_RAM_MB = 4096;

    private QemuPerformanceAdvisor() {
    }

    /**
     * Snapshot of host hardware and virtualization capabilities.
     */
    public static final class HostProfile {
        public final int cpuCores;
        public final long totalRamMb;
        public final long availableRamMb;
        public final boolean is64Bit;
        public final boolean kvmAvailable;

        public HostProfile(int cpuCores, long totalRamMb, long availableRamMb,
                           boolean is64Bit, boolean kvmAvailable) {
            this.cpuCores = Math.max(1, cpuCores);
            this.totalRamMb = Math.max(0, totalRamMb);
            this.availableRamMb = Math.max(0, availableRamMb);
            this.is64Bit = is64Bit;
            this.kvmAvailable = kvmAvailable;
        }
    }

    /**
     * Recommended QEMU runtime configuration with human-readable notes.
     */
    public static final class Recommendation {
        public final int recommendedRamMb;
        public final int recommendedCpuCores;
        public final String accelMode;
        public final boolean enableMttcg;
        public final List<String> notes;

        public Recommendation(int recommendedRamMb, int recommendedCpuCores,
                              String accelMode, boolean enableMttcg, List<String> notes) {
            this.recommendedRamMb = recommendedRamMb;
            this.recommendedCpuCores = recommendedCpuCores;
            this.accelMode = accelMode;
            this.enableMttcg = enableMttcg;
            this.notes = Collections.unmodifiableList(new ArrayList<>(notes));
        }
    }

    /**
     * Probes the current runtime environment for basic host specs.
     */
    public static HostProfile detectHostProfile(long totalRamMb, long availableRamMb, boolean is64Bit) {
        int cores = Runtime.getRuntime().availableProcessors();
        boolean kvmReadable = isKvmDeviceAccessible(KVM_DEVICE_PATH);
        return new HostProfile(cores, totalRamMb, availableRamMb, is64Bit, kvmReadable);
    }

    /**
     * Checks whether the given KVM device path exists and is read/write accessible.
     */
    public static boolean isKvmDeviceAccessible(String devicePath) {
        if (devicePath == null || devicePath.isEmpty()) {
            return false;
        }
        File kvm = new File(devicePath);
        return kvm.exists() && kvm.canRead() && kvm.canWrite();
    }

    /**
     * Computes a safe, balanced QEMU recommendation for the given host and guest architecture.
     *
     * @param host      Detected host capabilities.
     * @param guestArch Target guest architecture (e.g. "x86_64", "x86", "arm", "ppc", "sparc").
     */
    public static Recommendation advise(HostProfile host, String guestArch) {
        if (host == null) {
            throw new IllegalArgumentException("host must not be null");
        }
        String arch = guestArch == null ? "x86_64" : guestArch.trim().toLowerCase();
        List<String> notes = new ArrayList<>();

        // 1. RAM recommendation: ~45% of available RAM (fallback to 35% of total RAM),
        //    rounded down to 128 MB steps and clamped to safe bounds.
        long baseRam = host.availableRamMb > 0
                ? (long) (host.availableRamMb * 0.45)
                : (long) (host.totalRamMb * 0.35);
        int ramMb = (int) ((baseRam / 128) * 128);
        if (ramMb < MIN_RECOMMENDED_RAM_MB) {
            ramMb = MIN_RECOMMENDED_RAM_MB;
            notes.add("Available memory is low; capped guest RAM at 256 MB minimum.");
        } else if (ramMb > MAX_SAFE_RAM_MB) {
            ramMb = MAX_SAFE_RAM_MB;
        }
        if (!host.is64Bit && ramMb > 1536) {
            ramMb = 1536;
            notes.add("32-bit host process detected; capped guest RAM at 1536 MB.");
        }

        // 2. Acceleration mode: use KVM only when accessible and arch matches typical KVM support.
        boolean kvmCapableArch = arch.startsWith("x86") || arch.startsWith("arm") || arch.startsWith("aarch64");
        String accel = (host.kvmAvailable && kvmCapableArch) ? ACCEL_KVM : ACCEL_TCG;
        if (ACCEL_KVM.equals(accel)) {
            notes.add("Hardware virtualization (/dev/kvm) is available and enabled.");
        } else {
            notes.add("Using TCG software emulation.");
        }

        // 3. CPU cores & MTTCG: leave headroom for Android UI/audio threads.
        int cpuCores;
        if (host.cpuCores >= 8) {
            cpuCores = 4;
        } else if (host.cpuCores >= 4) {
            cpuCores = 2;
        } else {
            cpuCores = 1;
        }

        boolean enableMttcg = ACCEL_TCG.equals(accel) && cpuCores > 1 && host.is64Bit
                && (arch.startsWith("x86") || arch.startsWith("arm") || arch.startsWith("aarch64"));
        if (enableMttcg) {
            notes.add("Multi-threaded TCG (MTTCG) recommended for better SMP performance.");
        } else if (ACCEL_TCG.equals(accel) && cpuCores > 1) {
            cpuCores = 1;
            notes.add("Single vCPU recommended for stability on this architecture/ABI under TCG.");
        }

        return new Recommendation(ramMb, cpuCores, accel, enableMttcg, notes);
    }
}
