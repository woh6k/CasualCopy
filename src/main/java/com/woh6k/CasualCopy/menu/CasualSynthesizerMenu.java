package com.woh6k.CasualCopy.menu;

import com.woh6k.CasualCopy.blockentity.CasualSynthesizerBlockEntity;
import com.woh6k.CasualCopy.registry.ModBlocks;
import com.woh6k.CasualCopy.registry.ModItems;
import com.woh6k.CasualCopy.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.SlotItemHandler;

public class CasualSynthesizerMenu extends AbstractContainerMenu {
    private static final int MACHINE_SLOT_COUNT = CasualSynthesizerBlockEntity.SLOT_COUNT;
    private static final int PLAYER_INVENTORY_START = MACHINE_SLOT_COUNT;
    private static final int PLAYER_INVENTORY_END = PLAYER_INVENTORY_START + 27;
    private static final int PLAYER_HOTBAR_START = PLAYER_INVENTORY_END;
    private static final int PLAYER_HOTBAR_END = PLAYER_HOTBAR_START + 9;

    private final Level level;
    private final CasualSynthesizerBlockEntity blockEntity;
    private final ContainerData data;

    public CasualSynthesizerMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(8));
    }

    public CasualSynthesizerMenu(int containerId, Inventory playerInventory, CasualSynthesizerBlockEntity blockEntity, ContainerData data) {
        super(ModMenus.CASUAL_SYNTHESIZER.get(), containerId);
        this.level = playerInventory.player.level();
        this.blockEntity = blockEntity;
        this.data = data;

        addMachineSlots(blockEntity);
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static CasualSynthesizerBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof CasualSynthesizerBlockEntity casualSynthesizerBlockEntity) {
            return casualSynthesizerBlockEntity;
        }
        throw new IllegalStateException("Casual Synthesizer block entity is missing.");
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);

        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();

            if (index < MACHINE_SLOT_COUNT) {
                if (!moveItemStackTo(stack, PLAYER_INVENTORY_START, PLAYER_HOTBAR_END, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (ModItems.isCatalyst(stack)) {
                if (!moveItemStackTo(stack, CasualSynthesizerBlockEntity.CONSUMABLE_SLOT, CasualSynthesizerBlockEntity.CONSUMABLE_SLOT + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(stack, CasualSynthesizerBlockEntity.INPUT_SLOT_1, CasualSynthesizerBlockEntity.INPUT_SLOT_2 + 1, false)) {
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return blockEntity != null && level.getBlockState(blockEntity.getBlockPos()).is(ModBlocks.CASUAL_SYNTHESIZER.get())
                && blockEntity.isStructureValid()
                && player.distanceToSqr(blockEntity.getBlockPos().getX() + 0.5D, blockEntity.getBlockPos().getY() + 0.5D, blockEntity.getBlockPos().getZ() + 0.5D) <= 64.0D;
    }

    public int getProgress() {
        return data.get(0);
    }

    public int getMaxProgress() {
        return data.get(1);
    }

    public int getScaledProgress(int width) {
        int progress = getProgress();
        int maxProgress = getMaxProgress();
        if (progress <= 0 || maxProgress <= 0) {
            return 0;
        }
        return progress * width / maxProgress;
    }

    public boolean isSlotLocked(int slot) {
        return switch (slot) {
            case CasualSynthesizerBlockEntity.INPUT_SLOT_1 -> data.get(2) != 0;
            case CasualSynthesizerBlockEntity.INPUT_SLOT_2 -> data.get(3) != 0;
            case CasualSynthesizerBlockEntity.CONSUMABLE_SLOT -> data.get(4) != 0;
            default -> false;
        };
    }

    public int getLockedItemId(int slot) {
        return switch (slot) {
            case CasualSynthesizerBlockEntity.INPUT_SLOT_1 -> data.get(5);
            case CasualSynthesizerBlockEntity.INPUT_SLOT_2 -> data.get(6);
            case CasualSynthesizerBlockEntity.CONSUMABLE_SLOT -> data.get(7);
            default -> -1;
        };
    }

    public CasualSynthesizerBlockEntity getBlockEntity() {
        return blockEntity;
    }

    private void addMachineSlots(CasualSynthesizerBlockEntity blockEntity) {
        addSlot(new SlotItemHandler(blockEntity.getInventory(), CasualSynthesizerBlockEntity.INPUT_SLOT_1, 35, 35));
        addSlot(new SlotItemHandler(blockEntity.getInventory(), CasualSynthesizerBlockEntity.INPUT_SLOT_2, 70, 35));
        addSlot(new SlotItemHandler(blockEntity.getInventory(), CasualSynthesizerBlockEntity.OUTPUT_SLOT, 125, 46) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        addSlot(new SlotItemHandler(blockEntity.getInventory(), CasualSynthesizerBlockEntity.CONSUMABLE_SLOT, 35, 57) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return ModItems.isCatalyst(stack);
            }
        });
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(playerInventory, column, 8 + column * 18, 142));
        }
    }
}
