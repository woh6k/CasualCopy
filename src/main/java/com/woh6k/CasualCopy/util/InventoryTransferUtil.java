package com.woh6k.CasualCopy.util;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

public class InventoryTransferUtil {
    private InventoryTransferUtil() {
    }

    public static boolean moveOneItemIntoMachine(IItemHandler source, ItemStackHandler target, int... targetSlots) {
        for (int sourceSlot = 0; sourceSlot < source.getSlots(); sourceSlot++) {
            ItemStack sourceStack = source.extractItem(sourceSlot, 1, true);
            if (sourceStack.isEmpty()) {
                continue;
            }

            ItemStack remainder = insertIntoSlots(target, sourceStack, targetSlots);
            if (remainder.getCount() < sourceStack.getCount()) {
                ItemStack extracted = source.extractItem(sourceSlot, sourceStack.getCount() - remainder.getCount(), false);
                insertIntoSlots(target, extracted, targetSlots);
                return true;
            }
        }

        return false;
    }

    public static boolean moveOneItemFromMachine(ItemStackHandler source, int sourceSlot, IItemHandler target) {
        ItemStack sourceStack = source.extractItem(sourceSlot, 1, true);
        if (sourceStack.isEmpty()) {
            return false;
        }

        ItemStack remainder = insertIntoHandler(target, sourceStack);
        if (remainder.getCount() < sourceStack.getCount()) {
            ItemStack extracted = source.extractItem(sourceSlot, sourceStack.getCount() - remainder.getCount(), false);
            insertIntoHandler(target, extracted);
            return true;
        }

        return false;
    }

    private static ItemStack insertIntoSlots(ItemStackHandler target, ItemStack stack, int... targetSlots) {
        ItemStack remainder = stack.copy();
        for (int targetSlot : targetSlots) {
            remainder = target.insertItem(targetSlot, remainder, false);
            if (remainder.isEmpty()) {
                return ItemStack.EMPTY;
            }
        }
        return remainder;
    }

    private static ItemStack insertIntoHandler(IItemHandler target, ItemStack stack) {
        ItemStack remainder = stack.copy();
        for (int targetSlot = 0; targetSlot < target.getSlots(); targetSlot++) {
            remainder = target.insertItem(targetSlot, remainder, false);
            if (remainder.isEmpty()) {
                return ItemStack.EMPTY;
            }
        }
        return remainder;
    }
}
