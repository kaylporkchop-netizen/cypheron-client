package com.cypheron.client.modules.world;

import com.cypheron.client.config.CypheronConfig;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

public class AutoMineModule {
    public static void onClientTick(MinecraftClient client) {
        if (!CypheronConfig.autoMine || client.player == null || client.world == null || client.interactionManager == null) return;
        if (client.currentScreen != null) return;

        BlockPos pPos = client.player.getBlockPos();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -1; dy <= 3; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    BlockState st = client.world.getBlockState(pPos.add(dx, dy, dz));
                    if (st.isOf(Blocks.LAVA) || st.isOf(Blocks.FIRE) || st.isOf(Blocks.SOUL_FIRE)) {
                        CypheronConfig.autoMine = false;
                        client.options.attackKey.setPressed(false);
                        client.options.forwardKey.setPressed(false);
                        return;
                    }
                }
            }
        }

        ItemStack held = client.player.getMainHandStack();
        if (held.isDamageable() && (held.getMaxDamage() - held.getDamage()) <= 10) {
            CypheronConfig.autoMine = false;
            client.options.attackKey.setPressed(false);
            return;
        }

        if (client.crosshairTarget instanceof BlockHitResult bhr) {
            BlockPos targetPos = bhr.getBlockPos();
            BlockState targetState = client.world.getBlockState(targetPos);
            if (!targetState.isAir() && targetState.getHardness(client.world, targetPos) >= 0) {
                selectBestTool(client, targetState);
                client.interactionManager.updateBlockBreakingProgress(targetPos, bhr.getSide());
                client.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }

    private static void selectBestTool(MinecraftClient client, BlockState state) {
        boolean needsShovel = state.isIn(BlockTags.SHOVEL_MINEABLE);
        for (int i = 0; i < 9; i++) {
            ItemStack s = client.player.getInventory().getStack(i);
            if (needsShovel && s.getItem() instanceof ShovelItem) {
                client.player.getInventory().selectedSlot = i; return;
            } else if (!needsShovel && s.getItem() instanceof PickaxeItem) {
                client.player.getInventory().selectedSlot = i; return;
            }
        }
    }
}
