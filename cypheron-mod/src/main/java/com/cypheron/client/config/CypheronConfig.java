package com.cypheron.client.config;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.Path;
import java.util.Properties;

public class CypheronConfig {
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("cypheron_client.properties");

    public static boolean autoBridge = false;
    public static boolean autoMine = false;
    public static boolean structureRadar = false;
    public static boolean triggerAssist = false;
    public static boolean autoMace = true;
    public static boolean entityEsp = false;
    public static boolean targetHud = true;
    public static boolean survivalReflex = true;
    public static boolean clutchAssist = true;
    public static boolean holoTrail = false;
    public static boolean deathBeacon = true;
    public static boolean noHurtCam = true;
    public static boolean compactHand = true;
    public static boolean showKeyLegend = false;
    public static int activeProfile = 0; // 0 = PVP, 1 = MINING, 2 = CLEAN VANILLA

    public static void save() {
        Properties props = new Properties();
        props.setProperty("autoBridge", String.valueOf(autoBridge));
        props.setProperty("autoMine", String.valueOf(autoMine));
        props.setProperty("structureRadar", String.valueOf(structureRadar));
        props.setProperty("triggerAssist", String.valueOf(triggerAssist));
        props.setProperty("autoMace", String.valueOf(autoMace));
        props.setProperty("entityEsp", String.valueOf(entityEsp));
        props.setProperty("targetHud", String.valueOf(targetHud));
        props.setProperty("survivalReflex", String.valueOf(survivalReflex));
        props.setProperty("clutchAssist", String.valueOf(clutchAssist));
        props.setProperty("holoTrail", String.valueOf(holoTrail));
        props.setProperty("deathBeacon", String.valueOf(deathBeacon));
        props.setProperty("noHurtCam", String.valueOf(noHurtCam));
        props.setProperty("compactHand", String.valueOf(compactHand));
        props.setProperty("activeProfile", String.valueOf(activeProfile));

        try (OutputStream out = new FileOutputStream(CONFIG_PATH.toFile())) {
            props.store(out, "Cypheron Client Configuration");
        } catch (IOException ignored) {}
    }

    public static void load() {
        File file = CONFIG_PATH.toFile();
        if (!file.exists()) {
            save();
            return;
        }
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(file)) {
            props.load(in);
            autoBridge = Boolean.parseBoolean(props.getProperty("autoBridge", "false"));
            autoMine = Boolean.parseBoolean(props.getProperty("autoMine", "false"));
            structureRadar = Boolean.parseBoolean(props.getProperty("structureRadar", "false"));
            triggerAssist = Boolean.parseBoolean(props.getProperty("triggerAssist", "false"));
            autoMace = Boolean.parseBoolean(props.getProperty("autoMace", "true"));
            entityEsp = Boolean.parseBoolean(props.getProperty("entityEsp", "false"));
            targetHud = Boolean.parseBoolean(props.getProperty("targetHud", "true"));
            survivalReflex = Boolean.parseBoolean(props.getProperty("survivalReflex", "true"));
            clutchAssist = Boolean.parseBoolean(props.getProperty("clutchAssist", "true"));
            holoTrail = Boolean.parseBoolean(props.getProperty("holoTrail", "false"));
            deathBeacon = Boolean.parseBoolean(props.getProperty("deathBeacon", "true"));
            noHurtCam = Boolean.parseBoolean(props.getProperty("noHurtCam", "true"));
            compactHand = Boolean.parseBoolean(props.getProperty("compactHand", "true"));
            activeProfile = Integer.parseInt(props.getProperty("activeProfile", "0"));
        } catch (Exception ignored) {}
    }
}
