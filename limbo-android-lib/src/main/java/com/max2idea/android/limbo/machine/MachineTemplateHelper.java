package com.max2idea.android.limbo.machine;

import com.max2idea.android.limbo.ui.VmTemplate;

public class MachineTemplateHelper {

    public static boolean createFromTemplate(String machineName, VmTemplate template) {
        MachineController controller = MachineController.getInstance();
        if (!controller.createVM(machineName)) {
            return false;
        }
        Machine machine = controller.getMachine();
        if (machine == null || template == null) {
            return false;
        }
        machine.setArch(template.arch);
        machine.setMachineType(template.machineType);
        machine.setCpu(template.cpu);
        machine.setCpuNum(template.cpuNum);
        machine.setMemory(template.memoryMb);
        machine.setVga(template.vga);
        machine.setSoundCard(template.soundCard);
        machine.setNetwork(template.network);
        machine.setNetworkCard(template.networkCard);
        machine.setHdaInterface(template.hdaInterface);
        machine.setMouse(template.mouse);
        machine.setEnableMTTCG(template.enableMttcg ? 1 : 0);
        machine.setDisableACPI(template.disableAcpi ? 1 : 0);
        machine.setDisableHPET(template.disableHpet ? 1 : 0);
        machine.setDisableTSC(template.disableTsc ? 1 : 0);
        machine.setEnableCDROM(true);
        return true;
    }
}
