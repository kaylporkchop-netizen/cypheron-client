package com.cypheron.client.modules.movement;

import com.cypheron.client.config.CypheronConfig;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class AutoBridgeModule {
    private static int cooldown = 0;

    public static void onClientTick(MinecraftClient client) {
        if (!CypheronConfig.autoBridge || client.player == null || client.world == null || client.interactionManager == null) return;
        if (cooldown > 0) cooldown--;

        BlockPos belowPos = BlockPos.ofFloored(client.player.getX(), client.player.getY() - 0.5, client.player.getZ());
        boolean isOverAir = client.world.getBlockState(belowPos).isAir()
            && !client.player.isTouchingWater() && !client.player.isClimbing();

        if (!isOverAir) return;

        int slot = findBlockSlot(client);
        if (slot == -1) {
            client.options.sneakKey.setPressed(true);
            client.player.setVelocity(0, client.player.getVelocity().y, 0);
            return;
        }

        if (client.player.getInventory().selectedSlot != slot) {
            client.player.getInventory().selectedSlot = slot;
        }

        if (cooldown == 0) {
            Direction[] dirs = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN};
            for (Direction d : dirs) {
                BlockPos neighbor = belowPos.offset(d);
                if (!client.world.getBlockState(neighbor).isAir()) {
                    Direction face = d.getOpposite();
                    Vec3d hitVec = Vec3d.ofCenter(neighbor).add(Vec3d.of(face.getVector()).multiply(0.5));
                    BlockHitResult hit = new BlockHitResult(hitVec, face, neighbor, false);
                    ActionResult res = client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
                    if (res.isAccepted()) {
                        client.player.swingHand(Hand.MAIN_HAND);
                        cooldown = 1;
                        break;
                    }
                }
            }
        }
    }

    private static int findBlockSlot(MinecraftClient client) {
        int cur = client.player.getInventory().selectedSlot;
        if (isSolidBlock(client.player.getInventory().getStack(cur))) return cur;
        for (int i = 0; i < 9; i++) {
            if (isSolidBlock(client.player.getInventory().getStack(i))) return i;
        }
        return -1;
    }

    private static boolean isSolidBlock(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem bi)) return false;
        BlockState state = bi.getBlock().getDefaultState();
        return state.isOpaque();
    }
}
