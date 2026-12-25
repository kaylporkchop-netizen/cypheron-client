package net.kdt.pojavlaunch;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import androidx.preference.PreferenceManager;
import java.io.*;

public class CypheronAssetInstaller {
    public static void installAll(Context ctx) {
        try {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(ctx);
            if (!prefs.getBoolean("cypheron_v1_init", false)) {
                prefs.edit()
                    .putString("renderer", "opengles2")
                    .putInt("resolutionRatio", 80)
                    .putInt("allocation", 512)
                    .putBoolean("cypheron_v1_init", true)
                    .apply();
            }

            File mcDir = new File(Tools.DIR_GAME_NEW);
            if (!mcDir.exists()) mcDir.mkdirs();

            File profilesFile = new File(mcDir, "launcher_profiles.json");
            if (!profilesFile.exists()) {
                String defaultProfiles = "{\"profiles\":{\"cypheron_1_20_4\":{\"name\":\"Cypheron 1.20.4\",\"lastVersionId\":\"1.20.4\",\"javaArgs\":\"-Xmx512M -Xms256M\"}},\"selectedProfile\":\"cypheron_1_20_4\"}";
                try (FileOutputStream fos = new FileOutputStream(profilesFile)) {
                    fos.write(defaultProfiles.getBytes("UTF-8"));
                }
            }

            copyFolder(ctx.getAssets(), "cypheron_mods", new File(mcDir, "mods"));
            copyFolder(ctx.getAssets(), "cypheron_packs", new File(mcDir, "resourcepacks"));
            copyFolder(ctx.getAssets(), "cypheron_config", mcDir);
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
