package com.max2idea.android.limbo.ui;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Arrays;
import java.util.List;

/**
 * Persists OSD virtual control overlay settings (opacity, scale, edit mode)
 * and provides built-in shortcut key combo profiles.
 */
public final class OsdProfileManager {

    private static final String PREFS_NAME = "limbo_osd_profiles";
    private static final String KEY_OPACITY = "osd_opacity";
    private static final String KEY_SCALE = "osd_scale";
    private static final String KEY_EDIT_MODE = "osd_edit_mode";
    private static final String KEY_ACTIVE_PROFILE = "osd_active_profile";

    public static final float MIN_OPACITY = 0.2f;
    public static final float MAX_OPACITY = 1.0f;
    public static final float MIN_SCALE = 0.6f;
    public static final float MAX_SCALE = 1.6f;

    public static final class ShortcutProfile {
        public final String id;
        public final String displayName;
        public final List<String> qcodes;

        public ShortcutProfile(String id, String displayName, List<String> qcodes) {
            this.id = id;
            this.displayName = displayName;
            this.qcodes = qcodes;
        }
    }

    public static final List<ShortcutProfile> DEFAULT_PROFILES = Arrays.asList(
            new ShortcutProfile("desktop", "Desktop (Ctrl+Alt+Del)",
                    Arrays.asList("ctrl", "alt", "delete")),
            new ShortcutProfile("switch", "Window Switch (Alt+Tab)",
                    Arrays.asList("alt", "tab")),
            new ShortcutProfile("tty", "Linux Console (Ctrl+Alt+F1)",
                    Arrays.asList("ctrl", "alt", "f1")),
            new ShortcutProfile("escape", "Escape / Pause",
                    Arrays.asList("esc"))
    );

    private final SharedPreferences prefs;

    public OsdProfileManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public float getOpacity() {
        return clamp(prefs.getFloat(KEY_OPACITY, 0.75f), MIN_OPACITY, MAX_OPACITY);
    }

    public void setOpacity(float opacity) {
        prefs.edit().putFloat(KEY_OPACITY, clamp(opacity, MIN_OPACITY, MAX_OPACITY)).apply();
    }

    public float getScale() {
        return clamp(prefs.getFloat(KEY_SCALE, 1.0f), MIN_SCALE, MAX_SCALE);
    }

    public void setScale(float scale) {
        prefs.edit().putFloat(KEY_SCALE, clamp(scale, MIN_SCALE, MAX_SCALE)).apply();
    }

    public boolean isEditModeEnabled() {
        return prefs.getBoolean(KEY_EDIT_MODE, false);
    }

    public void setEditModeEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_EDIT_MODE, enabled).apply();
    }

    public String getActiveProfileId() {
        return prefs.getString(KEY_ACTIVE_PROFILE, "desktop");
    }

    public void setActiveProfileId(String profileId) {
        if (profileId != null && !profileId.trim().isEmpty()) {
            prefs.edit().putString(KEY_ACTIVE_PROFILE, profileId.trim()).apply();
        }
    }

    public ShortcutProfile getActiveProfile() {
        String id = getActiveProfileId();
        for (ShortcutProfile p : DEFAULT_PROFILES) {
            if (p.id.equals(id)) {
                return p;
            }
        }
        return DEFAULT_PROFILES.get(0);
    }

    static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
