package com.woh6k.CasualCopy.menu;

import com.woh6k.CasualCopy.blockentity.VoidCopyMatrixBlockEntity;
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

public class VoidCopyMatrixMenu extends AbstractContainerMenu {
    private static final int MACHINE_SLOT_COUNT = VoidCopyMatrixBlockEntity.SLOT_COUNT;
    private static final int PLAYER_INVENTORY_START = MACHINE_SLOT_COUNT;
    private static final int PLAYER_INVENTORY_END = PLAYER_INVENTORY_START + 27;
    private static final int PLAYER_HOTBAR_START = PLAYER_INVENTORY_END;
    private static final int PLAYER_HOTBAR_END = PLAYER_HOTBAR_START + 9;

    private final Level level;
    private final VoidCopyMatrixBlockEntity blockEntity;
    private final ContainerData data;

    public VoidCopyMatrixMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(6));
    }

    public VoidCopyMatrixMenu(int containerId, Inventory playerInventory, VoidCopyMatrixBlockEntity blockEntity, ContainerData data) {
        super(ModMenus.VOID_COPY_MATRIX.get(), containerId);
        this.level = playerInventory.player.level();
        this.blockEntity = blockEntity;
        this.data = data;

        addMachineSlots(blockEntity);
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static VoidCopyMatrixBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof VoidCopyMatrixBlockEntity matrix) {
            return matrix;
        }
        throw new IllegalStateException("Void Copy Matrix block entity is missing.");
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
            } else if (ModItems.isCopyUpgrade(stack)) {
                if (!moveItemStackTo(stack, VoidCopyMatrixBlockEntity.UPGRADE_SLOT, VoidCopyMatrixBlockEntity.UPGRADE_SLOT + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (ModItems.isCatalyst(stack)) {
                if (!moveItemStackTo(stack, VoidCopyMatrixBlockEntity.CATALYST_SLOT, VoidCopyMatrixBlockEntity.CATALYST_SLOT + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(stack, VoidCopyMatrixBlockEntity.INPUT_SLOT, VoidCopyMatrixBlockEntity.INPUT_SLOT + 1, false)) {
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
        return blockEntity != null && level.getBlockState(blockEntity.getBlockPos()).is(ModBlocks.VOID_COPY_MATRIX.get())
                && player.distanceToSqr(blockEntity.getBlockPos().getX() + 0.5D, blockEntity.getBlockPos().getY() + 0.5D, blockEntity.getBlockPos().getZ() + 0.5D) <= 64.0D;
    }

    public int getScaledProgress(int width) {
        int progress = data.get(0);
        int maxProgress = data.get(1);
        if (progress <= 0 || maxProgress <= 0) {
            return 0;
        }
        return progress * width / maxProgress;
    }

    public VoidCopyMatrixBlockEntity.CopyStatus getStatus() {
        return VoidCopyMatrixBlockEntity.CopyStatus.byId(data.get(2));
    }

    public boolean isFreeMode() {
        return data.get(3) != 0;
    }

    public VoidCopyMatrixBlockEntity.CopyControlMode getControlMode() {
        return VoidCopyMatrixBlockEntity.CopyControlMode.byId(data.get(4));
    }

    public boolean isPowered() {
        return data.get(5) != 0;
    }

    public VoidCopyMatrixBlockEntity getBlockEntity() {
        return blockEntity;
    }

    private void addMachineSlots(VoidCopyMatrixBlockEntity blockEntity) {
        addSlot(new SlotItemHandler(blockEntity.getInventory(), VoidCopyMatrixBlockEntity.INPUT_SLOT, 66, 35));
        addSlot(new SlotItemHandler(blockEntity.getInventory(), VoidCopyMatrixBlockEntity.CATALYST_SLOT, 66, 58) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return ModItems.isCatalyst(stack);
            }
        });
        addSlot(new SlotItemHandler(blockEntity.getInventory(), VoidCopyMatrixBlockEntity.OUTPUT_SLOT, 144, 46) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        addSlot(new SlotItemHandler(blockEntity.getInventory(), VoidCopyMatrixBlockEntity.UPGRADE_SLOT, 22, 46) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return ModItems.isCopyUpgrade(stack);
            }
        });
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 30 + column * 18, 84 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(playerInventory, column, 30 + column * 18, 142));
        }
    }
}
