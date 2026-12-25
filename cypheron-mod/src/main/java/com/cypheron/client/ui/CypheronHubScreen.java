package com.cypheron.client.ui;

import com.cypheron.client.config.CypheronConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public class CypheronHubScreen extends Screen {
    private String hoveredHelpText = "Pindutin ang [?] sa kanan ng module para makita ang gamit at hotkey.";

    private static class ModuleEntry {
        final String name, keyLabel, helpTip;
        final BooleanSupplier getter;
        final Runnable toggler;

        ModuleEntry(String name, String keyLabel, String helpTip, BooleanSupplier getter, Runnable toggler) {
            this.name = name; this.keyLabel = keyLabel; this.helpTip = helpTip;
            this.getter = getter; this.toggler = toggler;
        }
    }

    private final List<ModuleEntry> entries = new ArrayList<>();

    public CypheronHubScreen() {
        super(Text.literal("Cypheron Module Hub"));
        entries.add(new ModuleEntry("Auto-Bridge (Air)", "B",
            "Naglalagay ng block sa ilalim ng paa sa mataas/hangin. Auto-refill at Safe-Sneak stop pag 0 blocks.",
            () -> CypheronConfig.autoBridge, () -> CypheronConfig.autoBridge = !CypheronConfig.autoBridge));
        entries.add(new ModuleEntry("Universal Auto-Mine", "M",
            "Nagmimina ng Overworld & Nether ores/blocks. Hihinto pag may Lava sa taas/gilid o bangin.",
            () -> CypheronConfig.autoMine, () -> CypheronConfig.autoMine = !CypheronConfig.autoMine));
        entries.add(new ModuleEntry("Trial & Biome Radar", "J",
            "Naghahanap ng Trial Chambers, Ancient Debris, Diamonds, at kasalukuyang Biome.",
            () -> CypheronConfig.structureRadar, () -> CypheronConfig.structureRadar = !CypheronConfig.structureRadar));
        entries.add(new ModuleEntry("3.0b Trigger Assist", "T",
            "Kusang humahampas sa kalaban sa crosshair (3.0b reach) pag puno na ang 1.9+ cooldown.",
            () -> CypheronConfig.triggerAssist, () -> CypheronConfig.triggerAssist = !CypheronConfig.triggerAssist));
        entries.add(new ModuleEntry("Auto-Mace Smash", "AUTO",
            "Pag nahuhulog (>3 blocks) at may target sa ilalim, kusang ililipat sa Mace bago bumagsak.",
            () -> CypheronConfig.autoMace, () -> CypheronConfig.autoMace = !CypheronConfig.autoMace));
        entries.add(new ModuleEntry("Entity & Chest ESP", "Y",
            "Naglalagay ng glowing outline sa mga players at mobs sa paligid.",
            () -> CypheronConfig.entityEsp, () -> CypheronConfig.entityEsp = !CypheronConfig.entityEsp));
        entries.add(new ModuleEntry("Target HUD & Combo", "HUD",
            "Ipinapakita ang HP, armor, distance, at combo count ng kalaban sa itaas ng screen.",
            () -> CypheronConfig.targetHud, () -> CypheronConfig.targetHud = !CypheronConfig.targetHud));
        entries.add(new ModuleEntry("Auto-Totem & Eat", "G",
            "Kusang naglalagay ng Totem sa offhand pag low HP at kumakain pag gutom.",
            () -> CypheronConfig.survivalReflex, () -> CypheronConfig.survivalReflex = !CypheronConfig.survivalReflex));
        entries.add(new ModuleEntry("Smart Clutch Assist", "V",
            "Kusang nagpapalit sa Water Bucket/Hay Bale/Slime kapag nahuhulog sa mataas.",
            () -> CypheronConfig.clutchAssist, () -> CypheronConfig.clutchAssist = !CypheronConfig.clutchAssist));
        entries.add(new ModuleEntry("Cyber Holo-Trail", "TRAIL",
            "Nag-iiwan ng Cyber Cyan particle trail sa nilalakaran para hindi maligaw sa kuweba/Nether.",
            () -> CypheronConfig.holoTrail, () -> CypheronConfig.holoTrail = !CypheronConfig.holoTrail));
        entries.add(new ModuleEntry("Amber Death Beacon", "BEACON",
            "Naglalagay ng laser beam at distance marker sa eksaktong pinagkamatayan mo.",
            () -> CypheronConfig.deathBeacon, () -> CypheronConfig.deathBeacon = !CypheronConfig.deathBeacon));
        entries.add(new ModuleEntry("Clean PvP Viewport", "VIEW",
            "No-Hurt-Cam anti-shake at Wide PC Viewport optimization.",
            () -> CypheronConfig.noHurtCam, () -> CypheronConfig.noHurtCam = !CypheronConfig.noHurtCam));
    }

    @Override
    protected void init() {
        int startX = (this.width - 340) / 2;
        int startY = 34;
        for (int i = 0; i < entries.size(); i++) {
            ModuleEntry entry = entries.get(i);
            int bx = startX + ((i % 2) * 172);
            int by = startY + ((i / 2) * 23);
            this.addDrawableChild(ButtonWidget.builder(getLabel(entry), btn -> {
                entry.toggler.run();
                CypheronConfig.save();
                btn.setMessage(getLabel(entry));
            }).dimensions(bx, by, 144, 19).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("?"), btn ->
                hoveredHelpText = "[" + entry.name + " | Key: " + entry.keyLabel + "] " + entry.helpTip
            ).dimensions(bx + 146, by, 20, 19).build());
        }
    }

    private Text getLabel(ModuleEntry entry) {
        return Text.literal(entry.name + " [" + (entry.getter.getAsBoolean() ? "§bON" : "§7OFF") + "§r]");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int panelW = 356, panelH = 212;
        int px = (this.width - panelW) / 2, py = 12;
        context.fill(px, py, px + panelW, py + panelH, 0xCC0D1117);
        context.drawBorder(px, py, panelW, panelH, 0xFF00E5FF);
        context.drawCenteredTextWithShadow(this.textRenderer,
            "§b§lCYPHERON CLIENT §r§7| KBM Module Hub [R-Shift to Close]", this.width / 2, py + 7, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
        context.fill(px + 6, py + panelH - 28, px + panelW - 6, py + panelH - 6, 0xE6161B22);
        context.drawWrappedText(this.textRenderer, Text.literal("§e[?] §f" + hoveredHelpText), px + 10, py + panelH - 24, panelW - 20, 0xE6EDF3, false);
    }

    @Override
    public boolean shouldPause() { return false; }
}
