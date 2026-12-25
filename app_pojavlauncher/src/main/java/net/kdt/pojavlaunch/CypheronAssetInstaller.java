package net.kdt.pojavlaunch;
import android.content.Context;
import android.content.res.AssetManager;
import java.io.*;

public class CypheronAssetInstaller {
    public static void installAll(Context ctx) {
        try {
            File mcDir = new File(Tools.DIR_GAME_NEW);
            if (!mcDir.exists()) mcDir.mkdirs();
            copyFolder(ctx.getAssets(), "cypheron_mods", new File(mcDir, "mods"));
            copyFolder(ctx.getAssets(), "cypheron_packs", new File(mcDir, "resourcepacks"));
            copyFolder(ctx.getAssets(), "cypheron_config", mcDir);
        } catch (Exception e) { e.printStackTrace(); }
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
