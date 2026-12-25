package com.cypheron.client.modules.world;

import com.cypheron.client.config.CypheronConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;

public class StructureRadarModule {
    public static String latestAlert = "";
    private static int timer = 0;

    public static void onClientTick(MinecraftClient client) {
        if (!CypheronConfig.structureRadar || client.player == null || client.world == null) {
            latestAlert = "";
            return;
        }
        if (timer-- > 0) return;
        timer = 40;

        BlockPos pPos = client.player.getBlockPos();
        final String[] biomeName = {"UNKNOWN"};
        client.world.getBiome(pPos).getKey().ifPresent(k -> biomeName[0] = k.getValue().getPath().toUpperCase());

        int trialCount = 0;
        BlockPos foundPos = null;
        String foundTag = "";
        double bestDist = Double.MAX_VALUE;

        for (int x = -24; x <= 24; x += 2) {
            for (int y = -24; y <= 24; y += 2) {
                for (int z = -24; z <= 24; z += 2) {
                    BlockPos pos = pPos.add(x, y, z);
                    String id = Registries.BLOCK.getId(client.world.getBlockState(pos).getBlock()).getPath();
                    if (id.contains("trial_spawner") || id.contains("vault") || id.contains("tuff_bricks") || id.contains("copper_grate")) {
                        trialCount++;
                        double d = pPos.getSquaredDistance(pos);
                        if (d < bestDist) { bestDist = d; foundPos = pos; foundTag = "TRIAL CHAMBER"; }
                    } else if ((id.equals("ancient_debris") || id.contains("diamond_ore")) && !foundTag.equals("TRIAL CHAMBER")) {
                        double d = pPos.getSquaredDistance(pos);
                        if (d < bestDist) { bestDist = d; foundPos = pos; foundTag = id.toUpperCase(); }
                    }
                }
            }
        }

        if (foundPos != null && (!foundTag.equals("TRIAL CHAMBER") || trialCount >= 3)) {
            latestAlert = String.format("§b[%s] §f%dm (X:%d Y:%d Z:%d)", foundTag, (int) Math.sqrt(bestDist), foundPos.getX(), foundPos.getY(), foundPos.getZ());
        } else {
            latestAlert = "§7[RADAR] Biome: §f" + biomeName[0];
        }
    }
}
