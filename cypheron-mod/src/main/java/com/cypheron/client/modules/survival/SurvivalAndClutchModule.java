package com.cypheron.client.modules.survival;

import com.cypheron.client.config.CypheronConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;

public class SurvivalAndClutchModule {
    public static void onClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) return;

        // 1. Auto-Totem sa Offhand + Auto-Eat pag gutom
        if (CypheronConfig.survivalReflex) {
            if (client.player.getOffHandStack().getItem() != Items.TOTEM_OF_UNDYING) {
                for (int i = 9; i < 45; i++) {
                    if (client.player.getInventory().getStack(i < 36 ? i : i - 36).getItem() == Items.TOTEM_OF_UNDYING) {
                        client.interactionManager.clickSlot(client.player.playerScreenHandler.syncId, i, 0, SlotActionType.PICKUP, client.player);
                        client.interactionManager.clickSlot(client.player.playerScreenHandler.syncId, 45, 0, SlotActionType.PICKUP, client.player);
                        break;
                    }
                }
            }
            if (client.player.getHungerManager().getFoodLevel() <= 14 && !client.player.isUsingItem()) {
                for (int i = 0; i < 9; i++) {
                    if (client.player.getInventory().getStack(i).isFood()) {
                        client.player.getInventory().selectedSlot = i;
                        client.options.useKey.setPressed(true);
                        break;
                    }
                }
            }
        }

        // 2. Smart Clutch Swap (Water Bucket / Hay Bale / Slime / Powder Snow pag nahuhulog > 4.5b)
        if (CypheronConfig.clutchAssist && client.player.fallDistance > 4.5f) {
            for (int i = 0; i < 9; i++) {
                ItemStack s = client.player.getInventory().getStack(i);
                if (s.isOf(Items.WATER_BUCKET) || s.isOf(Items.HAY_BLOCK) || s.isOf(Items.SLIME_BLOCK) || s.isOf(Items.POWDER_SNOW_BUCKET)) {
                    client.player.getInventory().selectedSlot = i;
                    client.player.setPitch(88.0f);
                    break;
                }
            }
        }
    }

    // [K] Best Armor Quick-Equip
    public static void equipBestArmor(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) return;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (stack.getItem() instanceof ArmorItem armor) {
                EquipmentSlot slot = armor.getSlotType();
                ItemStack current = client.player.getEquippedStack(slot);
                if (current.isEmpty() || armor.getProtection() > ((ArmorItem) current.getItem()).getProtection()) {
                    int slotId = i < 9 ? i + 36 : i;
                    client.interactionManager.clickSlot(client.player.playerScreenHandler.syncId, slotId, 0, SlotActionType.QUICK_MOVE, client.player);
                }
            }
        }
    }

    // [R] Tactical Quick-Swap (Instant Ender Pearl Throw)
    public static void tacticalPearlSwap(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) return;
        int prevSlot = client.player.getInventory().selectedSlot;
        for (int i = 0; i < 9; i++) {
            if (client.player.getInventory().getStack(i).isOf(Items.ENDER_PEARL)) {
                client.player.getInventory().selectedSlot = i;
                client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
                client.player.swingHand(Hand.MAIN_HAND);
                client.player.getInventory().selectedSlot = prevSlot;
                break;
            }
        }
    }
}
