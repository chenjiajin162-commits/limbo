package com.max2idea.android.limbo;

import com.max2idea.android.limbo.qmp.QmpClient;
import com.max2idea.android.limbo.ui.PortForwardDialog;
import com.max2idea.android.limbo.ui.VmTemplate;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class LimboModernFeaturesTest {

    @Test
    public void testVmTemplatesAvailableAndValid() {
        List<VmTemplate> templates = VmTemplate.getDefaultTemplates();
        assertNotNull(templates);
        assertTrue(templates.size() >= 5);
        for (VmTemplate t : templates) {
            assertNotNull(t.id);
            assertFalse(t.title.isEmpty());
            assertTrue(t.cpuNum >= 1);
            assertTrue(t.memoryMb >= 256);
        }
    }

    @Test
    public void testPortForwardFormatAndParse() {
        String ssh = PortForwardDialog.formatRule("TCP", 2222, 22);
        assertEquals("tcp::2222-:22", ssh);

        String rdp = PortForwardDialog.formatRule("udp", 3389, 3389);
        assertEquals("udp::3389-:3389", rdp);

        String joined = PortForwardDialog.joinRules(Arrays.asList(ssh, rdp));
        assertEquals("tcp::2222-:22,udp::3389-:3389", joined);
    }

    @Test
    public void testQmpHumanMonitorAndSendKeyCommands() {
        String hmp = QmpClient.getHumanMonitorCommand("savevm \"snap1\"");
        assertTrue(hmp.contains("human-monitor-command"));
        assertTrue(hmp.contains("savevm \\\"snap1\\\""));

        String statusCmd = QmpClient.getStateCommand();
        assertTrue(statusCmd.contains("query-status"));

        String blockCmd = QmpClient.getQueryBlockCommand();
        assertTrue(blockCmd.contains("query-block"));
    }
}
