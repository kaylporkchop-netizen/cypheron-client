package com.cypheron.client.modules.combat;

import com.cypheron.client.config.CypheronConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

public class CombatAssistModule {
    public static String targetInfo = "";
    public static int comboCount = 0;
    private static int lastTargetId = -1;

    public static void onClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) return;

        for (Entity e : client.world.getEntities()) {
            if (e instanceof LivingEntity && e != client.player) {
                e.setGlowing(CypheronConfig.entityEsp && client.player.distanceTo(e) <= 48.0f);
            }
        }

        if (client.currentScreen != null || !(client.crosshairTarget instanceof EntityHitResult hit)) {
            targetInfo = "";
            return;
        }
        if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive() || target == client.player) return;

        double dist = client.player.distanceTo(target);
        if (target.getId() != lastTargetId) { lastTargetId = target.getId(); comboCount = 0; }
        targetInfo = String.format("§b%s §c❤%.1f §7| %.1fm | §e%dx", target.getName().getString(), target.getHealth(), dist, comboCount);

        if (dist > 3.0) return;

        if (CypheronConfig.autoMace && client.player.fallDistance > 3.0f) {
            for (int i = 0; i < 9; i++) {
                ItemStack s = client.player.getInventory().getStack(i);
                if (!s.isEmpty() && Registries.ITEM.getId(s.getItem()).getPath().contains("mace")) {
                    client.player.getInventory().selectedSlot = i;
                    break;
                }
            }
        }

        if (CypheronConfig.triggerAssist && client.player.getAttackCooldownProgress(0.5f) >= 0.95f) {
            client.interactionManager.attackEntity(client.player, target);
            client.player.swingHand(Hand.MAIN_HAND);
            comboCount++;
        }
    }
}
