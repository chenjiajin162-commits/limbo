package com.max2idea.android.limbo.ui;

import java.util.ArrayList;
import java.util.List;

public class VmTemplate {
    public final String id;
    public final String title;
    public final String subtitle;
    public final String arch;
    public final String machineType;
    public final String cpu;
    public final int cpuNum;
    public final int memoryMb;
    public final String vga;
    public final String soundCard;
    public final String network;
    public final String networkCard;
    public final String hdaInterface;
    public final String mouse;
    public final boolean enableMttcg;
    public final boolean disableAcpi;
    public final boolean disableHpet;
    public final boolean disableTsc;

    public VmTemplate(
            String id,
            String title,
            String subtitle,
            String arch,
            String machineType,
            String cpu,
            int cpuNum,
            int memoryMb,
            String vga,
            String soundCard,
            String network,
            String networkCard,
            String hdaInterface,
            String mouse,
            boolean enableMttcg,
            boolean disableAcpi,
            boolean disableHpet,
            boolean disableTsc
    ) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.arch = arch;
        this.machineType = machineType;
        this.cpu = cpu;
        this.cpuNum = cpuNum;
        this.memoryMb = memoryMb;
        this.vga = vga;
        this.soundCard = soundCard;
        this.network = network;
        this.networkCard = networkCard;
        this.hdaInterface = hdaInterface;
        this.mouse = mouse;
        this.enableMttcg = enableMttcg;
        this.disableAcpi = disableAcpi;
        this.disableHpet = disableHpet;
        this.disableTsc = disableTsc;
    }

    public static List<VmTemplate> getDefaultTemplates() {
        List<VmTemplate> list = new ArrayList<>();
        list.add(new VmTemplate(
                "win10_11",
                "Windows 10 / 11 (x86_64)",
                "4 vCPU · 2048 MB RAM · Q35 · RTL8139 · HDA",
                "x86_64",
                "q35",
                "Haswell",
                4,
                2048,
                "std",
                "hda",
                "User",
                "e1000",
                "ide",
                "usb-tablet",
                true,
                false,
                false,
                true
        ));
        list.add(new VmTemplate(
                "win7_xp",
                "Windows XP / 7 (x86_64)",
                "2 vCPU · 1024 MB RAM · PC · AC97 · RTL8139",
                "x86_64",
                "pc",
                "qemu64",
                2,
                1024,
                "std",
                "ac97",
                "User",
                "rtl8139",
                "ide",
                "usb-tablet",
                true,
                false,
                false,
                true
        ));
        list.add(new VmTemplate(
                "linux_desktop",
                "Modern Linux (Ubuntu / Debian)",
                "4 vCPU · 2048 MB RAM · VirtIO · e1000 · Std VGA",
                "x86_64",
                "pc",
                "qemu64",
                4,
                2048,
                "std",
                "ac97",
                "User",
                "e1000",
                "virtio",
                "usb-tablet",
                true,
                false,
                false,
                true
        ));
        list.add(new VmTemplate(
                "light_linux_dos",
                "Lightweight Linux / FreeDOS",
                "1 vCPU · 256 MB RAM · IDE · SB16 · NE2000",
                "x86",
                "pc",
                "qemu32",
                1,
                256,
                "cirrus",
                "sb16",
                "User",
                "ne2k_pci",
                "ide",
                "ps2",
                false,
                false,
                false,
                true
        ));
        list.add(new VmTemplate(
                "arm64_virt",
                "ARM64 Linux (virt)",
                "4 vCPU · 2048 MB RAM · Cortex-A57 · VirtIO",
                "arm64",
                "virt",
                "cortex-a57",
                4,
                2048,
                "virtio-gpu-pci",
                "None",
                "User",
                "virtio-net-pci",
                "virtio",
                "usb-tablet",
                true,
                false,
                false,
                false
        ));
        return list;
    }
}
