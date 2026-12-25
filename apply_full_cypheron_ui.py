import os, glob, re

base = os.path.expanduser("~/cypheron-client/app_pojavlauncher/src/main")
res_dir = os.path.join(base, "res")
drawable_dir = os.path.join(res_dir, "drawable")
os.makedirs(drawable_dir, exist_ok=True)

# 1. Designer Multi-Layer Cypheron Vector Icon (Obsidian + Cyber Cyan + Warm Amber)
with open(os.path.join(drawable_dir, "ic_cypheron_bg.xml"), "w") as f:
    f.write('''<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://android.com"
    android:width="108dp" android:height="108dp"
    android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#080B12" android:pathData="M0,0h108v108h-108z"/>
    <path android:fillColor="#0F172A" android:pathData="M54,8 L94,31 L94,77 L54,100 L14,77 L14,31 Z"/>
    <path android:strokeColor="#1E293B" android:strokeWidth="2"
          android:pathData="M54,12 L90,33 L90,75 L54,96 L18,75 L18,33 Z"/>
</vector>''')

with open(os.path.join(drawable_dir, "ic_cypheron_fg.xml"), "w") as f:
    f.write('''<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://android.com"
    android:width="108dp" android:height="108dp"
    android:viewportWidth="108" android:viewportHeight="108">
    <!-- Outer Cyber Cyan Arc -->
    <path android:fillColor="#00E5FF"
          android:pathData="M73,33 L63,42 C58,38 51,37 45,40 C38,43 34,48 34,54 C34,60 38,65 45,68 C51,71 58,70 63,66 L73,75 C65,82 53,85 41,81 C29,77 22,66 22,54 C22,42 29,31 41,27 C53,23 65,26 73,33 Z"/>
    <!-- Inner Glow Accent -->
    <path android:fillColor="#38BDF8"
          android:pathData="M43,34 C33,38 28,46 28,54 C28,62 33,70 43,74 L45,70 C37,67 33,61 33,54 C33,47 37,41 45,38 Z"/>
    <!-- Warm Amber Core Play Triangle -->
    <path android:fillColor="#FFB300"
          android:pathData="M55,46 L68,54 L55,62 Z"/>
</vector>''')

# 2. Clean Splash Screen Background (No Pojav Logo)
with open(os.path.join(drawable_dir, "cypheron_splash_bg.xml"), "w") as f:
    f.write('''<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://android.com">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="#080B12"/>
        </shape>
    </item>
    <item android:drawable="@drawable/ic_cypheron_fg"
          android:width="140dp" android:height="140dp"
          android:gravity="center"/>
</layer-list>''')

# 3. Override all Pojav logo drawables if present
for old_logo in glob.glob(os.path.join(res_dir, "drawable*", "*pojav*")):
    if old_logo.endswith(".xml"):
        with open(old_logo, "w") as f:
            f.write('''<?xml version="1.0" encoding="utf-8"?>
<bitmap xmlns:android="http://android.com" android:src="@drawable/ic_cypheron_fg"/>''')

# 4. Inspect LauncherActivity.java & MainActivity.java signatures for safe auto-boot injection
java_base = os.path.join(base, "java/net/kdt/pojavlaunch")
for fname in ("LauncherActivity.java", "MainActivity.java"):
    fpath = os.path.join(java_base, fname)
    if os.path.exists(fpath):
        with open(fpath, "r", encoding="utf-8", errors="ignore") as f:
            lines = f.readlines()
        print(f"=== {fname} ({len(lines)} lines) ===")
        for i, line in enumerate(lines[:45]):
            print(f"{i+1}: {line.rstrip()}")

print("\n[✓] Designer Cypheron Logo & Splash UI applied!")
