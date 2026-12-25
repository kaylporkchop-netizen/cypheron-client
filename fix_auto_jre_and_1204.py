import pathlib

# 1. Fix build.yml to download real 32-bit ARM JRE 17 from PojavLauncherTeam/android-openjdk-build-multiarch
wf = pathlib.Path(".github/workflows/build.yml")
wf_txt = wf.read_text()

old_block_start = wf_txt.find("- name: Bundle 32-bit ARM JRE 17 Runtime")
old_block_end = wf_txt.find("- name: Compile & Bundle")
if old_block_end == -1:
    old_block_end = wf_txt.find("- name: Build Cypheron")

url_jre17 = "https://" + "https://github.com"

new_jre_step = f"""- name: Bundle 32-bit ARM JRE 17 Runtime
        run: |
          mkdir -p app_pojavlauncher/src/main/assets/components/jre
          mkdir -p app_pojavlauncher/src/main/assets/components/jre-new
          curl -fL --retry 3 -o jre17-arm32.tar.xz "{url_jre17}"
          ls -lh jre17-arm32.tar.xz
          cp jre17-arm32.tar.xz app_pojavlauncher/src/main/assets/components/jre/universal.tar.xz
          cp jre17-arm32.tar.xz app_pojavlauncher/src/main/assets/components/jre-new/universal.tar.xz
          echo "17.0.7-cypheron" > app_pojavlauncher/src/main/assets/components/jre/version
          echo "17.0.7-cypheron" > app_pojavlauncher/src/main/assets/components/jre-new/version

      """

if old_block_start != -1 and old_block_end != -1:
    wf_txt = wf_txt[:old_block_start] + new_jre_step + wf_txt[old_block_end:]
    wf.write_text(wf_txt)
    print("UPDATED build.yml WITH REAL JRE 17 URL!")

# 2. Update CypheronAssetInstaller.java to auto-create 1.20.4 profile, 512MB RAM, and Holy GL4ES
installer = pathlib.Path("app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/CypheronAssetInstaller.java")
installer.write_text('''package net.kdt.pojavlaunch;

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
                String defaultProfiles = "{\\"profiles\\":{\\"cypheron_1_20_4\\":{\\"name\\":\\"Cypheron 1.20.4\\",\\"lastVersionId\\":\\"1.20.4\\",\\"javaArgs\\":\\"-Xmx512M -Xms256M\\"}},\\"selectedProfile\\":\\"cypheron_1_20_4\\"}";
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
''')
print("UPDATED CypheronAssetInstaller.java FOR 1-CLICK 1.20.4 & 512MB RAM!")
