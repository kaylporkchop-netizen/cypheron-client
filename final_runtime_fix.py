import pathlib

# 1. Update CypheronAssetInstaller.java with real MultiRTUtils extraction + LauncherPreferences static overrides
installer = pathlib.Path("app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/CypheronAssetInstaller.java")
installer.write_text('''package net.kdt.pojavlaunch;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import androidx.preference.PreferenceManager;
import net.kdt.pojavlaunch.multirt.MultiRTUtils;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import java.io.*;

public class CypheronAssetInstaller {
    public static void installAll(final Context ctx) {
        try {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(ctx);
            prefs.edit()
                .putString("renderer", "opengles2")
                .putInt("resolutionRatio", 80)
                .putInt("allocation", 512)
                .putString("defaultRuntime", "Internal-17")
                .apply();

            LauncherPreferences.PREF_RAM_ALLOCATION = 512;
            LauncherPreferences.PREF_DEFAULT_RUNTIME = "Internal-17";

            File mcDir = new File(Tools.DIR_GAME_NEW);
            if (!mcDir.exists()) mcDir.mkdirs();

            File profilesFile = new File(mcDir, "launcher_profiles.json");
            if (!profilesFile.exists()) {
                String defaultProfiles = "{\\"profiles\\":{\\"cypheron_1_20_4\\":{\\"name\\":\\"Cypheron 1.20.4\\",\\"lastVersionId\\":\\"1.20.4\\",\\"javaArgs\\":\\"-Xmx512M -Xms256M\\"}},\\"selectedProfile\\":\\"cypheron_1_20_4\\"}";
                try (FileOutputStream fos = new FileOutputStream(profilesFile)) {
                    fos.write(defaultProfiles.getBytes("UTF-8"));
                }
            }

            copyFolder(ctx.getAssets(), "cypheron_mods", new File(mcDir, "mods"));
            copyFolder(ctx.getAssets(), "cypheron_packs", new File(mcDir, "resourcepacks"));
            copyFolder(ctx.getAssets(), "cypheron_config", mcDir);

            new Thread(() -> {
                try {
                    File rtDir = new File(Tools.MULTIRT_HOME, "Internal-17");
                    if (!rtDir.exists() || rtDir.list() == null || rtDir.list().length == 0) {
                        String nativeDir = ctx.getApplicationInfo().nativeLibraryDir;
                        try (InputStream is = ctx.getAssets().open("components/jre/universal.tar.xz")) {
                            MultiRTUtils.installRuntimeNamed(nativeDir, is, "Internal-17");
                            MultiRTUtils.postPrepare("Internal-17");
                            MultiRTUtils.forceReread("Internal-17");
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void copyFolder(AssetManager am, String assetDir, File outDir) {
        try {
            String[] files = am.list(assetDir);
            if (files == null || files.length == 0) return;
            if (!outDir.exists()) outDir.mkdirs();
            for (String file : files) {
                File outFile = new File(outDir, file);
                if (outFile.exists() && !file.endsWith(".json") && !file.endsWith(".txt")) continue;
                try (InputStream in = am.open(assetDir + "/" + file);
                     FileOutputStream out = new FileOutputStream(outFile)) {
                    byte[] buf = new byte[8192];
                    int len;
                    while ((len = in.read(buf)) > 0) out.write(buf, 0, len);
                }
            }
        } catch (Exception ignored) {}
    }
}
''')

# 2. Ensure LauncherPreferences is reloaded AFTER CypheronAssetInstaller in LauncherActivity.java
la = pathlib.Path("app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/LauncherActivity.java")
la_txt = la.read_text()
if "CypheronAssetInstaller.installAll(this);" in la_txt and "LauncherPreferences.PREF_RAM_ALLOCATION = 512;" not in la_txt:
    la_txt = la_txt.replace(
        "CypheronAssetInstaller.installAll(this);",
        "CypheronAssetInstaller.installAll(this); net.kdt.pojavlaunch.prefs.LauncherPreferences.PREF_RAM_ALLOCATION = 512; net.kdt.pojavlaunch.prefs.LauncherPreferences.PREF_DEFAULT_RUNTIME = \"Internal-17\";"
    )
    la.write_text(la_txt)

print("FINAL RUNTIME & 512MB RAM PATCH APPLIED SUCCESSFULLY!")
