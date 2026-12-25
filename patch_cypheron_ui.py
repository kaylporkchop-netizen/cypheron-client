import pathlib

# 1. Custom Cypheron Client Vector App Logo (Obsidian + Cyber Cyan + Warm Amber)
ic_fg = pathlib.Path("app_pojavlauncher/src/main/res/drawable/ic_launcher_foreground.xml")
if ic_fg.exists():
    ic_fg.write_text('''<vector xmlns:android="http://android.com"
    android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#0B0F17" android:pathData="M0,0h108v108h-108z"/>
    <path android:fillColor="#00E5FF" android:pathData="M54,22 L80,37 L80,71 L54,86 L28,71 L28,37 Z M54,32 L37,42 L37,66 L54,76 L71,66 L71,60 L62,60 L62,62 L54,67 L46,62 L46,46 L54,41 L62,46 L62,48 L71,48 L71,42 Z"/>
    <path android:fillColor="#FFB300" android:pathData="M54,48 L60,54 L54,60 L48,54 Z"/>
</vector>''')

ic_bg = pathlib.Path("app_pojavlauncher/src/main/res/values/ic_launcher_background.xml")
if ic_bg.exists():
    ic_bg.write_text('''<resources><color name="ic_launcher_background">#0B0F17</color></resources>''')

# 2. Replace fragment_launcher.xml with Clean Cypheron Client UI (No Wiki/Discord/Clutter)
layout_xml = pathlib.Path("app_pojavlauncher/src/main/res/layout/fragment_launcher.xml")
layout_xml.write_text('''<?xml version="1.0" encoding="utf-8"?>
<RelativeLayout xmlns:android="http://android.com"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#0B0F17"
    android:padding="24dp">

    <!-- Hidden Pojav Legacy Views so zero Java references break -->
    <LinearLayout android:layout_width="0dp" android:layout_height="0dp" android:visibility="gone">
        <Button android:id="@+id/news_button" android:layout_width="wrap_content" android:layout_height="wrap_content"/>
        <Button android:id="@+id/discord_button" android:layout_width="wrap_content" android:layout_height="wrap_content"/>
        <Button android:id="@+id/install_jar_button" android:layout_width="wrap_content" android:layout_height="wrap_content"/>
        <Button android:id="@+id/share_logs_button" android:layout_width="wrap_content" android:layout_height="wrap_content"/>
        <Button android:id="@+id/open_files_button" android:layout_width="wrap_content" android:layout_height="wrap_content"/>
        <ImageButton android:id="@+id/edit_profile_button" android:layout_width="wrap_content" android:layout_height="wrap_content"/>
        <net.kdt.pojavlaunch.mcVersionSpinner android:id="@+id/mc_version_spinner" android:layout_width="wrap_content" android:layout_height="wrap_content"/>
    </LinearLayout>

    <!-- Cypheron Header -->
    <LinearLayout
        android:id="@+id/cypheron_header"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:gravity="center_horizontal"
        android:layout_marginTop="28dp">

        <ImageView
            android:layout_width="76dp"
            android:layout_height="76dp"
            android:src="@drawable/ic_launcher_foreground"
            android:contentDescription="Cypheron Logo"/>

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="CYPHERON CLIENT"
            android:textColor="#00E5FF"
            android:textSize="26sp"
            android:textStyle="bold"
            android:letterSpacing="0.12"
            android:layout_marginTop="8dp"/>

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="JAVA 1.20.4  •  FPS BOOSTED  •  BY GLYMIE"
            android:textColor="#FFB300"
            android:textSize="11sp"
            android:textStyle="bold"
            android:layout_marginTop="4dp"/>
    </LinearLayout>

    <!-- Center Glass Card -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_centerInParent="true"
        android:orientation="vertical"
        android:background="#131B2B"
        android:padding="20dp">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="PLAYER USERNAME"
            android:textColor="#8FA3BF"
            android:textSize="11sp"
            android:textStyle="bold"/>

        <EditText
            android:id="@+id/cypheron_username_input"
            android:layout_width="match_parent"
            android:layout_height="48dp"
            android:layout_marginTop="6dp"
            android:background="#0B0F17"
            android:hint="Enter MC Username (e.g. GLYMIE)"
            android:textColor="#FFFFFF"
            android:textColorHint="#4A5B75"
            android:paddingStart="14dp"
            android:paddingEnd="14dp"
            android:singleLine="true"
            android:textSize="15sp"/>

        <Button
            android:id="@+id/custom_control_button"
            android:layout_width="match_parent"
            android:layout_height="44dp"
            android:layout_marginTop="14dp"
            android:backgroundTint="#1E293B"
            android:text="4-FINGER HUD / CONTROLS EDITOR"
            android:textColor="#00E5FF"
            android:textSize="12sp"
            android:textStyle="bold"/>
    </LinearLayout>

    <!-- Bottom Launch Button -->
    <Button
        android:id="@+id/play_button"
        android:layout_width="match_parent"
        android:layout_height="58dp"
        android:layout_alignParentBottom="true"
        android:layout_marginBottom="12dp"
        android:backgroundTint="#00E5FF"
        android:text="PLAY CYPHERON 1.20.4"
        android:textColor="#0B0F17"
        android:textSize="16sp"
        android:textStyle="bold"/>

</RelativeLayout>
''')

# 3. Auto-configure Holy GL4ES + 80% resolution + Username save in MainMenuFragment.java
mmf = pathlib.Path("app_pojavlauncher/src/main/java/net/kdt/pojavlaunch/fragments/MainMenuFragment.java")
code = mmf.read_text()
if "cypheron_username_input" not in code:
    inject = '''
        android.widget.EditText userField = view.findViewById(R.id.cypheron_username_input);
        android.content.SharedPreferences prefs = androidx.preference.PreferenceManager.getDefaultSharedPreferences(requireContext());
        if (prefs.getString("renderer", "").isEmpty()) {
            prefs.edit().putString("renderer", "opengles2").putInt("resolutionRatio", 80).apply();
        }
        String savedUser = prefs.getString("cypheron_last_user", "GLYMIE");
        if (userField != null) userField.setText(savedUser);
'''
    code = code.replace("mPlayButton.setOnClickListener(v -> ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true));",
        inject + '''
        mPlayButton.setOnClickListener(v -> {
            String u = (userField != null && userField.getText().toString().trim().length() > 0)
                ? userField.getText().toString().trim() : "GLYMIE";
            prefs.edit().putString("cypheron_last_user", u).apply();
            try {
                net.kdt.pojavlaunch.value.MinecraftAccount acc = new net.kdt.pojavlaunch.value.MinecraftAccount();
                acc.username = u;
                acc.accessToken = "0";
                acc.clientToken = "0";
                acc.profileId = java.util.UUID.nameUUIDFromBytes(("OfflinePlayer:" + u).getBytes()).toString();
                acc.save(u);
                net.kdt.pojavlaunch.prefs.LauncherPreferences.DEFAULT_PREF.edit().putString(net.kdt.pojavlaunch.prefs.LauncherPreferences.PREF_KEY_CURRENT_PROFILE, u).apply();
            } catch (Exception ignored) {}
            ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true);
        });''')
    mmf.write_text(code)

print("CYPHERON UI & LOGO PATCHED SUCCESSFULLY!")
