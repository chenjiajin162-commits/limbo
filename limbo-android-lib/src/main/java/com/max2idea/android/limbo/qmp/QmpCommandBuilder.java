package com.max2idea.android.limbo.qmp;

/**
 * Builds properly escaped QMP (QEMU Machine Protocol) JSON command payloads
 * for lifecycle control, snapshots, removable media hot-swap, and key events.
 */
public final class QmpCommandBuilder {

    private QmpCommandBuilder() {
    }

    public static String capabilities() {
        return "{ \"execute\": \"qmp_capabilities\" }";
    }

    public static String queryStatus() {
        return "{ \"execute\": \"query-status\" }";
    }

    public static String pause() {
        return "{ \"execute\": \"stop\" }";
    }

    public static String resume() {
        return "{ \"execute\": \"cont\" }";
    }

    public static String powerDown() {
        return "{ \"execute\": \"system_powerdown\" }";
    }

    public static String reset() {
        return "{ \"execute\": \"system_reset\" }";
    }

    public static String quit() {
        return "{ \"execute\": \"quit\" }";
    }

    public static String humanMonitorCommand(String commandLine) {
        if (commandLine == null || commandLine.trim().isEmpty()) {
            throw new IllegalArgumentException("commandLine must not be empty");
        }
        return "{ \"execute\": \"human-monitor-command\", \"arguments\": { \"command-line\": \""
                + escapeJson(commandLine.trim()) + "\" } }";
    }

    public static String saveSnapshot(String name) {
        return humanMonitorCommand("savevm " + sanitizeToken(name, "snapshot name"));
    }

    public static String loadSnapshot(String name) {
        return humanMonitorCommand("loadvm " + sanitizeToken(name, "snapshot name"));
    }

    public static String deleteSnapshot(String name) {
        return humanMonitorCommand("delvm " + sanitizeToken(name, "snapshot name"));
    }

    public static String listSnapshots() {
        return humanMonitorCommand("info snapshots");
    }

    public static String ejectDevice(String deviceId) {
        String id = sanitizeToken(deviceId, "deviceId");
        return "{ \"execute\": \"eject\", \"arguments\": { \"device\": \""
                + escapeJson(id) + "\" } }";
    }

    public static String changeMedium(String deviceId, String targetPath) {
        String id = sanitizeToken(deviceId, "deviceId");
        if (targetPath == null || targetPath.trim().isEmpty()) {
            throw new IllegalArgumentException("targetPath must not be empty");
        }
        return "{ \"execute\": \"change\", \"arguments\": { \"device\": \""
                + escapeJson(id) + "\", \"target\": \"" + escapeJson(targetPath.trim()) + "\" } }";
    }

    public static String sendKeyCombo(String... qcodes) {
        if (qcodes == null || qcodes.length == 0) {
            throw new IllegalArgumentException("at least one qcode is required");
        }
        StringBuilder keys = new StringBuilder();
        for (int i = 0; i < qcodes.length; i++) {
            String code = sanitizeToken(qcodes[i], "qcode");
            if (i > 0) {
                keys.append(", ");
            }
            keys.append("{ \"type\": \"qcode\", \"data\": \"").append(escapeJson(code)).append("\" }");
        }
        return "{ \"execute\": \"send-key\", \"arguments\": { \"keys\": [ " + keys + " ] } }";
    }

    public static String sendCtrlAltDel() {
        return sendKeyCombo("ctrl", "alt", "delete");
    }

    private static String sanitizeToken(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " must not be empty");
        }
        return value.trim();
    }

    /**
     * Minimal RFC 8259 JSON string escaper so this helper stays pure Java with no Android deps.
     */
    static String escapeJson(String input) {
        StringBuilder out = new StringBuilder(input.length() + 8);
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            switch (c) {
                case '\\':
                    out.append("\\\\");
                    break;
                case '"':
                    out.append("\\\"");
                    break;
                case '\b':
                    out.append("\\b");
                    break;
                case '\f':
                    out.append("\\f");
                    break;
                case '\n':
                    out.append("\\n");
                    break;
                case '\r':
                    out.append("\\r");
                    break;
                case '\t':
                    out.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                    break;
            }
        }
        return out.toString();
    }
}
