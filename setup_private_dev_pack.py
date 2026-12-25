import os, json, shutil, re

base = os.path.expanduser("~/cypheron-client")
app_main = os.path.join(base, "app_pojavlauncher/src/main")
mods_dir = os.path.join(app_main, "assets/cypheron_mods")
cfg_dir = os.path.join(app_main, "assets/cypheron_config")
java_pkg = os.path.join(app_main, "java/net/kdt/pojavlaunch")

# 1. Enable Meteor Client automatically for Private Dev testing (rename .jar.disabled -> .jar)
for fname in os.listdir(mods_dir):
    if fname.endswith(".jar.disabled"):
        old_p = os.path.join(mods_dir, fname)
        new_p = os.path.join(mods_dir, fname.replace(".jar.disabled", ".jar"))
        shutil.move(old_p, new_p)
        print(f"[✓] Activated for Private Dev Pack: {os.path.basename(new_p)}")

# 2. Organize Clean Categorized Settings Layout with [ ? ] Tips
organized_hub = {
    "edition": "PRIVATE_DEV_PACK_V1",
    "auto_extract_all": True,
    "categories": [
        {
            "category_name": "1. FPS & ULTRA-LIGHT PVP CORE",
            "items": [
                {
                    "id": "fps_engine",
                    "label": "Sodium + Lithium + FerriteCore",
                    "enabled": True,
                    "help": "[ ? ] CORE FPS ENGINE: Nagpapataas ng FPS at nagbabawas ng RAM usage sa 32-bit at 64-bit phones."
                },
                {
                    "id": "ultralight_pack",
                    "label": "Zero-Smoke PvP Pack + ModernFix + Noisium",
                    "enabled": True,
                    "help": "[ ? ] ULTRA-LIGHT PVP: Tinatanggal ang usok ng End Crystal/TNT at pinapagaan ang chunk loading sa gitna ng laban."
                }
            ]
        },
        {
            "category_name": "2. MARLOW PVP REFLEX & AUTO-SWITCH",
            "items": [
                {
                    "id": "auto_switch_hit",
                    "label": "Auto-Switch Hit (Sword <-> Axe Shield Break)",
                    "enabled": True,
                    "help": "[ ? ] SHIELD BREAKER COMBO: Kusang nagpapalit sa Axe kapag naka-shield ang kalaban at bumabalik agad sa Sword."
                },
                {
                    "id": "wtap_sprint_reset",
                    "label": "Auto W-Tap Sprint Reset + Crystal Optimizer",
                    "enabled": True,
                    "help": "[ ? ] KNOCKBACK & CPvP COMBO: Nire-reset ang sprint sa bawat palo para malakas ang knockback at zero-delay ang Crystal placement."
                }
            ]
        },
        {
            "category_name": "3. UTILITY SUITE (LUMINA-STYLE)",
            "items": [
                {
                    "id": "meteor_client",
                    "label": "Meteor Client 1.20.4 (ClickGUI & Modules)",
                    "enabled": True,
                    "help": "[ ? ] UTILITY CLIENT: Buksan sa loob ng laro gamit ang Right-Shift button para sa KillAura, Scaffold, AutoTotem, at ESP."
                }
            ]
        }
    ]
}

with open(os.path.join(cfg_dir, "cypheron_modules_guide.json"), "w", encoding="utf-8") as f:
    json.dump(organized_hub, f, indent=2, ensure_ascii=False)

# 3. Create Java Asset Auto-Extractor (CypheronAssetInstaller.java)
installer_java = os.path.join(java_pkg, "CypheronAssetInstaller.java")
with open(installer_java, "w", encoding="utf-8") as f:
    f.write("""package net.kdt.pojavlaunch;

import android.content.Context;
import android.content.res.AssetManager;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class CypheronAssetInstaller {
    public static void installAll(Context ctx) {
        try {
            File mcDir = new File(Tools.DIR_GAME_NEW);
            if (!mcDir.exists()) mcDir.mkdirs();

            copyAssetFolder(ctx.getAssets(), "cypheron_mods", new File(mcDir, "mods"));
            copyAssetFolder(ctx.getAssets(), "cypheron_packs", new File(mcDir, "resourcepacks"));
            copyAssetFolder(ctx.getAssets(), "cypheron_config", mcDir);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void copyAssetFolder(AssetManager am, String assetDir, File outDir) {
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
                    while ((len = in.read(buf)) > 0) {
                        out.write(buf, 0, len);
                    }
                }
            }
        } catch (Exception ignored) {}
    }
}
""")

# 4. Hook CypheronAssetInstaller.installAll(this) into LauncherActivity.java
launcher_java = os.path.join(java_pkg, "LauncherActivity.java")
if os.path.exists(launcher_java):
    with open(launcher_java, "r", encoding="utf-8", errors="ignore") as f:
        code = f.read()
    if "CypheronAssetInstaller.installAll" not in code and "super.onCreate(" in code:
        code = re.sub(
            r'(super\.onCreate\([^)]*\);)',
            r'\1\n        new Thread(() -> CypheronAssetInstaller.installAll(this)).start();',
            code,
            count=1
        )
        with open(launcher_java, "w", encoding="utf-8") as f:
            f.write(code)
        print("[✓] Wired CypheronAssetInstaller into LauncherActivity.java!")

print("\n[✓] PRIVATE DEV PACK READY! All mods & organized settings auto-install on launch.")
