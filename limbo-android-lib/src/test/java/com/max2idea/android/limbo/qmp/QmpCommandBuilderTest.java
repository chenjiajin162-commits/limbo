package com.max2idea.android.limbo.qmp;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class QmpCommandBuilderTest {

    @Test
    public void lifecycleCommandsMatchQmpSchema() {
        assertEquals("{ \"execute\": \"qmp_capabilities\" }", QmpCommandBuilder.capabilities());
        assertEquals("{ \"execute\": \"query-status\" }", QmpCommandBuilder.queryStatus());
        assertEquals("{ \"execute\": \"stop\" }", QmpCommandBuilder.pause());
        assertEquals("{ \"execute\": \"cont\" }", QmpCommandBuilder.resume());
        assertEquals("{ \"execute\": \"system_powerdown\" }", QmpCommandBuilder.powerDown());
        assertEquals("{ \"execute\": \"system_reset\" }", QmpCommandBuilder.reset());
    }

    @Test
    public void snapshotCommandsWrapHumanMonitor() {
        assertEquals(
                "{ \"execute\": \"human-monitor-command\", \"arguments\": { \"command-line\": \"savevm snap1\" } }",
                QmpCommandBuilder.saveSnapshot("snap1"));
        assertEquals(
                "{ \"execute\": \"human-monitor-command\", \"arguments\": { \"command-line\": \"loadvm snap1\" } }",
                QmpCommandBuilder.loadSnapshot("snap1"));
        assertEquals(
                "{ \"execute\": \"human-monitor-command\", \"arguments\": { \"command-line\": \"delvm snap1\" } }",
                QmpCommandBuilder.deleteSnapshot("snap1"));
        assertEquals(
                "{ \"execute\": \"human-monitor-command\", \"arguments\": { \"command-line\": \"info snapshots\" } }",
                QmpCommandBuilder.listSnapshots());
    }

    @Test
    public void changeMediumEscapesQuotesAndBackslashes() {
        String cmd = QmpCommandBuilder.changeMedium("ide1-cd0", "/storage/my \"os\"\\disk.iso");
        assertTrue(cmd.contains("\"device\": \"ide1-cd0\""));
        assertTrue(cmd.contains("\"target\": \"/storage/my \\\"os\\\"\\\\disk.iso\""));
    }

    @Test
    public void sendCtrlAltDelBuildsQcodeArray() {
        assertEquals(
                "{ \"execute\": \"send-key\", \"arguments\": { \"keys\": [ "
                        + "{ \"type\": \"qcode\", \"data\": \"ctrl\" }, "
                        + "{ \"type\": \"qcode\", \"data\": \"alt\" }, "
                        + "{ \"type\": \"qcode\", \"data\": \"delete\" } ] } }",
                QmpCommandBuilder.sendCtrlAltDel());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ejectDeviceRejectsBlankId() {
        QmpCommandBuilder.ejectDevice("   ");
    }
}
