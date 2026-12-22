package com.max2idea.android.limbo.machine;

public class MachineNetworkHelper {
    public static String getHostFwd() {
        Machine m = MachineController.getInstance().getMachine();
        return m != null ? m.getHostFwd() : "";
    }

    public static void setHostFwd(String hostFwd) {
        Machine m = MachineController.getInstance().getMachine();
        if (m != null) {
            m.setHostFwd(hostFwd);
        }
    }
}
