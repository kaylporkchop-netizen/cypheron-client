import os, glob, re

base = os.path.expanduser("~/cypheron-client/app_pojavlauncher/src/main")
res_dir = os.path.join(base, "res")

# 1. Replace app_name in strings.xml
for xml_path in glob.glob(os.path.join(res_dir, "values*", "strings.xml")):
    with open(xml_path, "r", encoding="utf-8", errors="ignore") as f:
        txt = f.read()
    txt = re.sub(r'<string name="app_name">.*?</string>', '<string name="app_name">Cypheron Client</string>', txt)
    with open(xml_path, "w", encoding="utf-8") as f:
        f.write(txt)

# 2. Create custom Cypheron Vector Icon (Obsidian + Cyber Cyan + Warm Amber)
drawable_dir = os.path.join(res_dir, "drawable")
os.makedirs(drawable_dir, exist_ok=True)

with open(os.path.join(drawable_dir, "ic_cypheron_bg.xml"), "w") as f:
    f.write('''<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://android.com"
    android:width="108dp" android:height="108dp"
    android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#0B0F17" android:pathData="M0,0h108v108h-108z"/>
    <path android:fillColor="#111827" android:pathData="M14,14h80v80h-80z"/>
</vector>''')

with open(os.path.join(drawable_dir, "ic_cypheron_fg.xml"), "w") as f:
    f.write('''<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://android.com"
    android:width="108dp" android:height="108dp"
    android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#00E5FF"
          android:pathData="M72,34 L62,42 C58,38 52,37 46,39 C39,42 35,48 35,54 C35,60 39,66 46,69 C52,71 58,70 62,66 L72,74 C65,81 54,84 42,80 C30,76 23,66 23,54 C23,42 30,32 42,28 C54,24 65,27 72,34 Z"/>
    <path android:fillColor="#FFB300"
          android:pathData="M56,48 L66,54 L56,60 Z"/>
</vector>''')

# 3. Override Adaptive Icons (mipmap-anydpi-v26)
anydpi = os.path.join(res_dir, "mipmap-anydpi-v26")
os.makedirs(anydpi, exist_ok=True)
for icon_name in ("ic_launcher.xml", "ic_launcher_round.xml"):
    with open(os.path.join(anydpi, icon_name), "w") as f:
        f.write('''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://android.com">
    <background android:drawable="@drawable/ic_cypheron_bg"/>
    <foreground android:drawable="@drawable/ic_cypheron_fg"/>
</adaptive-icon>''')

print("[✓] Cypheron Client Name & Obsidian/Cyan Logo applied!")
