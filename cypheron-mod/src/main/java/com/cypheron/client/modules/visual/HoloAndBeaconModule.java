package com.cypheron.client.modules.visual;

import com.cypheron.client.config.CypheronConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;

public class HoloAndBeaconModule {
    public static BlockPos lastDeathPos = null;
    private static boolean wasDead = false;
    private static int trailTick = 0;

    public static void onClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null) return;

        // Track Death Coordinates
        if (client.player.isDead() && !wasDead) {
            lastDeathPos = client.player.getBlockPos();
            wasDead = true;
        } else if (!client.player.isDead()) {
            wasDead = false;
        }

        // Clear beacon pag malapit na (< 5 blocks)
        if (lastDeathPos != null && client.player.getBlockPos().isWithinDistance(lastDeathPos, 5.0)) {
            lastDeathPos = null;
        }

        // Cyber Cyan Holo-Trail
        if (CypheronConfig.holoTrail && (trailTick++ % 4 == 0)) {
            client.world.addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                client.player.getX(), client.player.getY() + 0.1, client.player.getZ(), 0, 0.01, 0);
        }
    }

    public static String getDeathBeaconText(MinecraftClient client) {
        if (!CypheronConfig.deathBeacon || lastDeathPos == null || client.player == null) return "";
        int dist = (int) Math.sqrt(client.player.getBlockPos().getSquaredDistance(lastDeathPos));
        return String.format("§6[DEATH BEACON] §f%dm (X:%d Y:%d Z:%d)", dist, lastDeathPos.getX(), lastDeathPos.getY(), lastDeathPos.getZ());
    }
}
