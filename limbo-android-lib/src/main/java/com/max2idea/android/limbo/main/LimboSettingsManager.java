package com.max2idea.android.limbo.main;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.InputType;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.limbo.emu.lib.R;
import com.max2idea.android.limbo.network.NetworkUtils;
import com.max2idea.android.limbo.toast.ToastUtils;
import com.max2idea.android.limbo.ui.ThemeHelper;

import java.util.HashSet;
import java.util.Set;

public class LimboSettingsManager extends AppCompatActivity {
    private static final String TAG = "LimboSettingsManager";

    // Theme & UI
    public static String getThemeMode(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getString("themeMode", "system");
    }

    public static boolean getDynamicColors(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getBoolean("dynamicColors", true);
    }

    public static String getDisplayScaleMode(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getString("displayScaleMode", "fit");
    }

    public static void setDisplayScaleMode(Context context, String mode) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putString("displayScaleMode", mode).apply();
    }

    public static boolean getShowFloatingOsd(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getBoolean("showFloatingOsd", true);
    }

    public static float getTrackpadSensitivity(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        try {
            return Integer.parseInt(prefs.getString("trackpadSensitivity", "100")) / 100f;
        } catch (NumberFormatException e) {
            return 1.0f;
        }
    }

    // DNS server
    static String getDNSServer(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getString("dnsServer", Config.defaultDNSServer);
    }

    public static void setDNSServer(Context context, String dnsServer) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putString("dnsServer", dnsServer).apply();
    }

    // Screen
    public static int getOrientationSetting(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return Integer.parseInt(prefs.getString("orientationPref", "0"));
    }

    public static boolean getAlwaysShowMenuToolbar(Context activity) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(activity);
        return prefs.getBoolean("AlwaysShowMenuToolbar", false);
    }

    public static boolean getFullscreen(Context activity) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(activity);
        return prefs.getBoolean("ShowFullscreen", true);
    }

    // updates
    public static boolean getPromptUpdateVersion(Context context) {
        if (!Config.enableSoftwareUpdates)
            return false;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getBoolean("updateVersionPrompt", Config.defaultCheckNewVersion);
    }

    public static void setPromptUpdateVersion(Context context, boolean value) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putBoolean("updateVersionPrompt", value).apply();
    }

    // advanced
    public static boolean getPrio(Context activity) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(activity);
        return prefs.getBoolean("HighPrio", false);
    }

    // files
    public static boolean getEnableLegacyFileManager(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getBoolean("EnableLegacyFileManager", false);
    }

    public static String getLastDir(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getString("lastDir", null);
    }

    public static void setLastDir(Context context, String imagesPath) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putString("lastDir", imagesPath).apply();
    }

    public static String getImagesDir(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getString("imagesDir", null);
    }

    public static void setImagesDir(Context context, String imagesPath) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putString("imagesDir", imagesPath).apply();
    }

    public static String getExportDir(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getString("exportDir", null);
    }

    public static void setExportDir(Context context, String imagesPath) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putString("exportDir", imagesPath).apply();
    }

    public static String getSharedDir(Context context) {
        String lastDir = Environment.getExternalStorageDirectory().getPath();
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getString("sharedDir", lastDir);
    }

    public static void setSharedDir(Context context, String lastDir) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putString("sharedDir", lastDir).apply();
    }

    // exit code
    public static int getExitCode(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getInt("exitCode", Config.EXIT_SUCCESS);
    }

    @SuppressLint("ApplySharedPref")
    public static void setExitCode(Context context, int exitCode) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putInt("exitCode", exitCode).commit();
    }

    public static boolean isFirstLaunch(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getBoolean("firstTime" + LimboApplication.getLimboVersionString(), true);
    }

    public static void setFirstLaunch(Context context) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putBoolean("firstTime" + LimboApplication.getLimboVersionString(), false).apply();
    }

    // Key Mapper
    public static Set<String> getKeyMappers(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getStringSet("keyMappers", new HashSet<>());
    }

    public static void setKeyMappers(Context context, Set<String> keyMappers) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putStringSet("keyMappers", keyMappers).apply();
    }

    public static int getKeyMapperSize(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return Integer.parseInt(prefs.getString("keyMapperSize", "3"));
    }

    // VNC
    public static boolean getVNCEnablePassword(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getBoolean("enableVNCPassword", false);
    }

    public static String getVNCPass(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getString("vncPass", "");
    }

    public static void setVNCPass(Context context, String value) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit().putString("vncPass", value).apply();
    }

    public static boolean getEnableExternalVNC(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getBoolean("enableExternalVNC", false);
    }

    // QMP
    public static boolean getEnableQmp(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getBoolean("enableQMP", true);
    }

    public static boolean getEnableExternalQMP(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getBoolean("enableExternalQMP", false);
    }

    public static boolean getImmersiveMode(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getBoolean("immersiveMode", false);
    }

    public static int getKeyPressDelay(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return Integer.parseInt(prefs.getString("keyPressDelay", "100"));
    }

    public static int getMouseButtonDelay(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return Integer.parseInt(prefs.getString("mouseButtonDelay", "100"));
    }

    public static boolean getEnableAaudio(Context activity) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(activity);
        return prefs.getBoolean("enableAaudio", false);
    }

    public static String getDiskCache(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getString("diskCachePref", context.getString(R.string.Default));
    }

    public static boolean getPreventMouseOutOfBounds(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getBoolean("preventMouseOutOfBounds", false);
    }

    public static boolean getIgnoreBreakpointInvalidation(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getBoolean("ignoreBreakpointInvalidation", false);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent data = new Intent();
        setResult(Config.SETTINGS_RETURN_CODE, data);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        MaterialToolbar toolbar = new MaterialToolbar(this);
        toolbar.setTitle(R.string.Settings);
        root.addView(toolbar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        android.widget.FrameLayout container = new android.widget.FrameLayout(this);
        container.setId(View.generateViewId());
        root.addView(container, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0, 1f));

        setContentView(root);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(container.getId(), new LimboSettingsFragment())
                    .commit();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public static class LimboSettingsFragment extends PreferenceFragmentCompat {
        @Override
        public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
            addPreferencesFromResource(R.xml.settings);
            if (Config.enableSoftwareUpdates)
                addPreferencesFromResource(R.xml.software_updates);
            if (Config.enableImmersiveMode)
                addPreferencesFromResource(R.xml.immersive);
            if (Build.VERSION.SDK_INT >= 26)
                addPreferencesFromResource(R.xml.aaudio);

            Preference themePref = findPreference("themeMode");
            if (themePref != null) {
                themePref.setOnPreferenceChangeListener((preference, newValue) -> {
                    requireActivity().runOnUiThread(() -> {
                        PreferenceManager.getDefaultSharedPreferences(requireContext())
                                .edit().putString("themeMode", String.valueOf(newValue)).apply();
                        ThemeHelper.applyNightMode(requireContext());
                    });
                    return true;
                });
            }

            Preference enableVncPass = findPreference("enableVNCPassword");
            if (enableVncPass != null) {
                enableVncPass.setOnPreferenceChangeListener((preference, newValue) -> {
                    if (Boolean.TRUE.equals(newValue)) {
                        promptVNCPass(requireActivity());
                    }
                    return true;
                });
            }

            Preference vncPass = findPreference("vncPass");
            if (vncPass != null) {
                vncPass.setOnPreferenceClickListener(preference -> {
                    promptVNCPass(requireActivity());
                    return true;
                });
            }
        }
    }

    public static void promptVNCPass(final Activity activity) {
        TextView textView = new TextView(activity);
        textView.setPadding(24, 16, 24, 16);
        textView.setText(activity.getString(R.string.vncServer) + ": " + NetworkUtils.getVNCAddress(activity)
                + ":" + Config.defaultVNCPort + "\n" + activity.getString(R.string.externalVNCWarning));

        final EditText passwdView = new EditText(activity);
        passwdView.setInputType(InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_PASSWORD | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        passwdView.setHint(R.string.Password);
        passwdView.setSingleLine();
        passwdView.setTag(false);
        passwdView.setTransformationMethod(new PasswordTransformationMethod());

        LinearLayout mLayout = new LinearLayout(activity);
        mLayout.setPadding(32, 16, 32, 16);
        mLayout.setOrientation(LinearLayout.VERTICAL);
        mLayout.addView(textView);
        mLayout.addView(passwdView);

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.VNCPassword)
                .setView(mLayout)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    if (passwdView.getText().toString().trim().isEmpty()) {
                        ToastUtils.toastShort(activity.getApplicationContext(), activity.getString(R.string.passwordCannotBeEmpty));
                    } else {
                        setVNCPass(activity, passwdView.getText().toString());
                    }
                })
                .setNegativeButton(R.string.Cancel, (d, w) -> setVNCPass(activity, null))
                .setNeutralButton("Show", null)
                .setOnCancelListener(d -> setVNCPass(activity, null))
                .create();
        dialog.show();

        Button showBtn = dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEUTRAL);
        if (showBtn != null) {
            showBtn.setOnClickListener(v -> {
                boolean shown = Boolean.TRUE.equals(passwdView.getTag());
                passwdView.setTransformationMethod(shown
                        ? new PasswordTransformationMethod()
                        : new HideReturnsTransformationMethod());
                passwdView.setTag(!shown);
                passwdView.setSelection(passwdView.getText().length());
            });
        }
    }
}
