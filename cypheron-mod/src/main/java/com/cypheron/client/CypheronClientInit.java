package com.cypheron.client;

import com.cypheron.client.config.CypheronConfig;
import com.cypheron.client.modules.combat.CombatAssistModule;
import com.cypheron.client.modules.movement.AutoBridgeModule;
import com.cypheron.client.modules.survival.SurvivalAndClutchModule;
import com.cypheron.client.modules.visual.HoloAndBeaconModule;
import com.cypheron.client.modules.world.AutoMineModule;
import com.cypheron.client.modules.world.StructureRadarModule;
import com.cypheron.client.ui.CypheronHubScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class CypheronClientInit implements ClientModInitializer {
    private static KeyBinding keyMenu, keyBridge, keyMine, keyRadar, keyTrigger, keyEsp, keySurvival, keyArmor, keyClutch, keyPearl, keyZoom, keyLegend, keyProfile;
    private static double savedFov = 95.0;
    private static boolean isZooming = false;

    @Override
    public void onInitializeClient() {
        CypheronConfig.load();

        keyMenu = reg("cypheron.menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        keyProfile = reg("cypheron.profile", GLFW.GLFW_KEY_F6);
        keyBridge = reg("cypheron.bridge", GLFW.GLFW_KEY_B);
        keyMine = reg("cypheron.mine", GLFW.GLFW_KEY_M);
        keyRadar = reg("cypheron.radar", GLFW.GLFW_KEY_J);
        keyTrigger = reg("cypheron.trigger", GLFW.GLFW_KEY_T);
        keyEsp = reg("cypheron.esp", GLFW.GLFW_KEY_Y);
        keySurvival = reg("cypheron.survival", GLFW.GLFW_KEY_G);
        keyArmor = reg("cypheron.armor", GLFW.GLFW_KEY_K);
        keyClutch = reg("cypheron.clutch", GLFW.GLFW_KEY_V);
        keyPearl = reg("cypheron.pearl", GLFW.GLFW_KEY_R);
        keyZoom = reg("cypheron.zoom", GLFW.GLFW_KEY_C);
        keyLegend = reg("cypheron.legend", GLFW.GLFW_KEY_H);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (keyMenu.wasPressed()) client.setScreen(new CypheronHubScreen());
            while (keyBridge.wasPressed()) { CypheronConfig.autoBridge = !CypheronConfig.autoBridge; ping(client, "Auto-Bridge", CypheronConfig.autoBridge); }
            while (keyMine.wasPressed()) { CypheronConfig.autoMine = !CypheronConfig.autoMine; ping(client, "Auto-Mine", CypheronConfig.autoMine); }
            while (keyRadar.wasPressed()) { CypheronConfig.structureRadar = !CypheronConfig.structureRadar; ping(client, "Trial/Biome Radar", CypheronConfig.structureRadar); }
            while (keyTrigger.wasPressed()) { CypheronConfig.triggerAssist = !CypheronConfig.triggerAssist; ping(client, "3.0b Trigger", CypheronConfig.triggerAssist); }
            while (keyEsp.wasPressed()) { CypheronConfig.entityEsp = !CypheronConfig.entityEsp; ping(client, "Entity ESP", CypheronConfig.entityEsp); }
            while (keySurvival.wasPressed()) { CypheronConfig.survivalReflex = !CypheronConfig.survivalReflex; ping(client, "Auto-Totem/Eat", CypheronConfig.survivalReflex); }
            while (keyClutch.wasPressed()) { CypheronConfig.clutchAssist = !CypheronConfig.clutchAssist; ping(client, "Smart Clutch", CypheronConfig.clutchAssist); }
            while (keyLegend.wasPressed()) { CypheronConfig.showKeyLegend = !CypheronConfig.showKeyLegend; }
            while (keyArmor.wasPressed()) { SurvivalAndClutchModule.equipBestArmor(client); ping(client, "Best Armor Equipped", true); }
            while (keyPearl.wasPressed()) { SurvivalAndClutchModule.tacticalPearlSwap(client); }
            while (keyProfile.wasPressed()) { cycleProfile(client); }

            // Smooth PC Zoom [C Hold]
            if (keyZoom.isPressed() && !isZooming) {
                savedFov = client.options.getFov().getValue();
                client.options.getFov().setValue(30);
                isZooming = true;
            } else if (!keyZoom.isPressed() && isZooming) {
                client.options.getFov().setValue((int) savedFov);
                isZooming = false;
            }

            // Run Active Modules
            AutoBridgeModule.onClientTick(client);
            AutoMineModule.onClientTick(client);
            StructureRadarModule.onClientTick(client);
            CombatAssistModule.onClientTick(client);
            SurvivalAndClutchModule.onClientTick(client);
            HoloAndBeaconModule.onClientTick(client);
        });

        // Clean KBM HUD Renderer (Zero Floating Clutter)
        HudRenderCallback.EVENT.register((ctx, delta) -> {
            MinecraftClient c = MinecraftClient.getInstance();
            if (c.player == null || c.options.hudHidden) return;

            int y = 6;
            ctx.drawTextWithShadow(c.textRenderer, "§b§lCYPHERON §r§8| §7FPS:" + c.getCurrentFps(), 6, y, 0xFFFFFF);
            y += 11;

            if (CypheronConfig.targetHud && !CombatAssistModule.targetInfo.isEmpty()) {
                ctx.drawCenteredTextWithShadow(c.textRenderer, CombatAssistModule.targetInfo, c.getWindow().getScaledWidth() / 2, 18, 0xFFFFFF);
            }
            if (!StructureRadarModule.latestAlert.isEmpty()) {
                ctx.drawTextWithShadow(c.textRenderer, StructureRadarModule.latestAlert, 6, y, 0xFFFFFF); y += 10;
            }
            String beacon = HoloAndBeaconModule.getDeathBeaconText(c);
            if (!beacon.isEmpty()) {
                ctx.drawTextWithShadow(c.textRenderer, beacon, 6, y, 0xFFFFFF); y += 10;
            }
            if (CypheronConfig.autoBridge) { ctx.drawTextWithShadow(c.textRenderer, "§b[BRIDGE: ON]", 6, y, 0x00E5FF); y += 10; }
            if (CypheronConfig.autoMine) { ctx.drawTextWithShadow(c.textRenderer, "§b[MINE: ON]", 6, y, 0x00E5FF); y += 10; }
            if (CypheronConfig.triggerAssist) { ctx.drawTextWithShadow(c.textRenderer, "§b[TRIGGER 3.0b: ON]", 6, y, 0x00E5FF); y += 10; }

            if (CypheronConfig.showKeyLegend) {
                int rx = c.getWindow().getScaledWidth() - 135;
                ctx.fill(rx - 4, 4, rx + 131, 118, 0xAA0D1117);
                ctx.drawTextWithShadow(c.textRenderer, "§b[R-SHIFT] §fHub + [?]", rx, 8, 0xFFFFFF);
                ctx.drawTextWithShadow(c.textRenderer, "§b[F6] §fSwitch Profile", rx, 19, 0xFFFFFF);
                ctx.drawTextWithShadow(c.textRenderer, "§b[B] §fAuto-Bridge", rx, 30, 0xFFFFFF);
                ctx.drawTextWithShadow(c.textRenderer, "§b[M] §fAuto-Mine", rx, 41, 0xFFFFFF);
                ctx.drawTextWithShadow(c.textRenderer, "§b[J] §fTrial/Biome Radar", rx, 52, 0xFFFFFF);
                ctx.drawTextWithShadow(c.textRenderer, "§b[T] §f3.0b Trigger", rx, 63, 0xFFFFFF);
                ctx.drawTextWithShadow(c.textRenderer, "§b[Y] §fEntity ESP", rx, 74, 0xFFFFFF);
                ctx.drawTextWithShadow(c.textRenderer, "§b[G/K] §fTotem/Armor", rx, 85, 0xFFFFFF);
                ctx.drawTextWithShadow(c.textRenderer, "§b[V/R/C] §fClutch/Pearl/Zoom", rx, 96, 0xFFFFFF);
                ctx.drawTextWithShadow(c.textRenderer, "§b[H] §fHide Legend", rx, 107, 0xFFFFFF);
            }
        });
    }

    private static KeyBinding reg(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(name, InputUtil.Type.KEYSYM, code, "Cypheron Client"));
    }

    private static void ping(MinecraftClient c, String name, boolean state) {
        CypheronConfig.save();
        if (c.player != null) {
            c.player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), 0.6f, state ? 1.5f : 0.8f);
            c.player.sendMessage(Text.literal("§b[Cypheron] §f" + name + ": " + (state ? "§aON" : "§cOFF")), true);
        }
    }

    private static void cycleProfile(MinecraftClient c) {
        CypheronConfig.activeProfile = (CypheronConfig.activeProfile + 1) % 3;
        if (CypheronConfig.activeProfile == 0) { // PVP
            CypheronConfig.targetHud = true; CypheronConfig.survivalReflex = true; CypheronConfig.autoMine = false;
            ping(c, "Profile -> PVP COMBAT", true);
        } else if (CypheronConfig.activeProfile == 1) { // MINING
            CypheronConfig.structureRadar = true; CypheronConfig.holoTrail = true; CypheronConfig.triggerAssist = false;
            ping(c, "Profile -> MINING & RADAR", true);
        } else { // CLEAN VANILLA
            CypheronConfig.autoBridge = false; CypheronConfig.autoMine = false; CypheronConfig.triggerAssist = false;
            CypheronConfig.entityEsp = false; CypheronConfig.structureRadar = false;
            ping(c, "Profile -> CLEAN VANILLA", false);
        }
    }
}
