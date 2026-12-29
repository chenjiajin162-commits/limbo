package com.max2idea.android.limbo.machine;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class QemuPerformanceAdvisorTest {

    @Test
    public void adviseHighEndHostWithKvm() {
        QemuPerformanceAdvisor.HostProfile host =
                new QemuPerformanceAdvisor.HostProfile(8, 8192, 4096, true, true);
        QemuPerformanceAdvisor.Recommendation rec = QemuPerformanceAdvisor.advise(host, "x86_64");

        assertEquals(QemuPerformanceAdvisor.ACCEL_KVM, rec.accelMode);
        assertEquals(4, rec.recommendedCpuCores);
        assertEquals(1792, rec.recommendedRamMb);
        assertFalse(rec.enableMttcg);
        assertFalse(rec.notes.isEmpty());
    }

    @Test
    public void adviseMidRange64BitHostWithoutKvmEnablesMttcg() {
        QemuPerformanceAdvisor.HostProfile host =
                new QemuPerformanceAdvisor.HostProfile(8, 6144, 3072, true, false);
        QemuPerformanceAdvisor.Recommendation rec = QemuPerformanceAdvisor.advise(host, "x86_64");

        assertEquals(QemuPerformanceAdvisor.ACCEL_TCG, rec.accelMode);
        assertEquals(4, rec.recommendedCpuCores);
        assertTrue(rec.enableMttcg);
        assertEquals(1280, rec.recommendedRamMb);
    }

    @Test
    public void advise32BitHostCapsRamAndDisablesMttcg() {
        QemuPerformanceAdvisor.HostProfile host =
                new QemuPerformanceAdvisor.HostProfile(4, 4096, 4096, false, false);
        QemuPerformanceAdvisor.Recommendation rec = QemuPerformanceAdvisor.advise(host, "x86");

        assertEquals(QemuPerformanceAdvisor.ACCEL_TCG, rec.accelMode);
        assertEquals(1536, rec.recommendedRamMb);
        assertEquals(1, rec.recommendedCpuCores);
        assertFalse(rec.enableMttcg);
    }

    @Test
    public void adviseLowMemoryHostClampsToMinimum() {
        QemuPerformanceAdvisor.HostProfile host =
                new QemuPerformanceAdvisor.HostProfile(2, 1024, 300, true, false);
        QemuPerformanceAdvisor.Recommendation rec = QemuPerformanceAdvisor.advise(host, "arm");

        assertEquals(256, rec.recommendedRamMb);
        assertEquals(1, rec.recommendedCpuCores);
    }

    @Test
    public void adviseNonKvmArchUsesTcgEvenIfKvmPresent() {
        QemuPerformanceAdvisor.HostProfile host =
                new QemuPerformanceAdvisor.HostProfile(8, 8192, 4096, true, true);
        QemuPerformanceAdvisor.Recommendation rec = QemuPerformanceAdvisor.advise(host, "sparc");

        assertEquals(QemuPerformanceAdvisor.ACCEL_TCG, rec.accelMode);
        assertEquals(1, rec.recommendedCpuCores);
        assertFalse(rec.enableMttcg);
    }
}
