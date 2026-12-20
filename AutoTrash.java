package com.example.autonomous.module;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

import java.util.Set;

public class AutoTrash extends Module {
    public static final Set<Item> TRASH = Set.of(
        Items.ROTTEN_FLESH, Items.SPIDER_EYE, Items.POISONOUS_POTATO, Items.COBBLESTONE
    );

    public int delay = 4;
    private int timer;

    public AutoTrash() {
        super("AutoTrash", "Drops junk items from the inventory.");
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;
        if (mc.currentScreen != null) return;

        if (timer > 0) {
            timer--;
            return;
        }

        ScreenHandler handler = mc.player.playerScreenHandler;
        // Slots 9..35 = main inventory, 36..44 = hotbar.
        for (int i = 9; i <= 44; i++) {
            ItemStack stack = handler.getSlot(i).getStack();
            if (stack.isEmpty() || !TRASH.contains(stack.getItem())) continue;

            mc.interactionManager.clickSlot(handler.syncId, i, 1, SlotActionType.THROW, mc.player);
            timer = delay;
            return;
        }
    }
}
