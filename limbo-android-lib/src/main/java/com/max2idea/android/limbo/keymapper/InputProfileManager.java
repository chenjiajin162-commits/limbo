package com.max2idea.android.limbo.keymapper;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Arrays;
import java.util.List;

/**
 * Manages physical gamepad and Bluetooth keyboard mapping profiles.
 */
public final class InputProfileManager {

    private static final String PREFS_NAME = "limbo_input_profiles";
    private static final String KEY_ACTIVE_PROFILE = "active_input_profile";

    public static final class InputProfile {
        public final String id;
        public final String displayName;
        public final String description;

        public InputProfile(String id, String displayName, String description) {
            this.id = id;
            this.displayName = displayName;
            this.description = description;
        }
    }

    public static final List<InputProfile> BUILT_IN_PROFILES = Arrays.asList(
            new InputProfile("standard_pc", "Standard PC",
                    "Direct Bluetooth keyboard passthrough with default mouse mapping"),
            new InputProfile("fps_wasd", "FPS / WASD",
                    "Left stick mapped to W/A/S/D, shoulders mapped to mouse buttons"),
            new InputProfile("retro_pad", "Retro Gamepad",
                    "D-pad mapped to Arrow keys, A/B mapped to Enter/Space")
    );

    private final SharedPreferences prefs;

    public InputProfileManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getActiveProfileId() {
        return prefs.getString(KEY_ACTIVE_PROFILE, "standard_pc");
    }

    public void setActiveProfileId(String profileId) {
        if (profileId != null && !profileId.trim().isEmpty()) {
            prefs.edit().putString(KEY_ACTIVE_PROFILE, profileId.trim()).apply();
        }
    }

    public InputProfile getActiveProfile() {
        String id = getActiveProfileId();
        for (InputProfile profile : BUILT_IN_PROFILES) {
            if (profile.id.equals(id)) {
                return profile;
            }
        }
        return BUILT_IN_PROFILES.get(0);
    }
}
