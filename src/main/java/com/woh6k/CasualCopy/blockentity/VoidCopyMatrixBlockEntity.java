package com.woh6k.CasualCopy.blockentity;

import com.woh6k.CasualCopy.menu.VoidCopyMatrixMenu;
import com.woh6k.CasualCopy.registry.ModBlockEntities;
import com.woh6k.CasualCopy.registry.ModItems;
import com.woh6k.CasualCopy.util.TranslationKeys;
import com.woh6k.CasualCopy.util.VoidCopyConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class VoidCopyMatrixBlockEntity extends BlockEntity implements MenuProvider {
    public static final int INPUT_SLOT = 0;
    public static final int CATALYST_SLOT = 1;
    public static final int OUTPUT_SLOT = 2;
    public static final int UPGRADE_SLOT = 3;
    public static final int SLOT_COUNT = 4;
    public static final int DEFAULT_MAX_PROGRESS = 1200;
    private static final int ADVANCED_MAX_PROGRESS = 600;
    private static final int CREATIVE_MAX_PROGRESS = 40;
    private static final int AUTOMATION_INTERVAL = 8;
    private static final int WORK_SOUND_INTERVAL = 30;
    private static final DustParticleOptions NORMAL_COPY_DUST = new DustParticleOptions(new Vector3f(0.55F, 0.08F, 1.0F), 1.0F);
    private static final DustParticleOptions ADVANCED_COPY_DUST = new DustParticleOptions(new Vector3f(0.08F, 0.85F, 1.0F), 1.0F);

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return switch (slot) {
                case INPUT_SLOT -> true;
                case CATALYST_SLOT -> ModItems.isCatalyst(stack);
                case OUTPUT_SLOT -> false;
                case UPGRADE_SLOT -> ModItems.isCopyUpgrade(stack);
                default -> false;
            };
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == INPUT_SLOT || slot == UPGRADE_SLOT ? 1 : super.getSlotLimit(slot);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            syncToClient();
        }
    };

    private LazyOptional<IItemHandler> itemHandler = LazyOptional.of(() -> inventory);
    private int progress;
    private int status = CopyStatus.IDLE.id;
    private CopyControlMode controlMode = CopyControlMode.ALWAYS;
    private boolean redstonePulseConsumed;
    private boolean redstonePulseLatched;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> VoidCopyMatrixBlockEntity.this.progress;
                case 1 -> VoidCopyMatrixBlockEntity.this.getMaxProgress();
                case 2 -> VoidCopyMatrixBlockEntity.this.status;
                case 3 -> VoidCopyConfig.isFreeMode() ? 1 : 0;
                case 4 -> VoidCopyMatrixBlockEntity.this.controlMode.id;
                case 5 -> VoidCopyMatrixBlockEntity.this.isPowered() ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> VoidCopyMatrixBlockEntity.this.progress = value;
                case 2 -> VoidCopyMatrixBlockEntity.this.status = value;
                case 4 -> VoidCopyMatrixBlockEntity.this.controlMode = CopyControlMode.byId(value);
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return 6;
        }
    };

    public VoidCopyMatrixBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VOID_COPY_MATRIX.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, VoidCopyMatrixBlockEntity blockEntity) {
        if (level.isClientSide) {
            blockEntity.tickClient();
            return;
        }

        blockEntity.tickServer();
    }

    private void tickServer() {
        int previousStatus = status;
        boolean powered = isPowered();
        if (!powered && !redstonePulseLatched) {
            redstonePulseConsumed = false;
        }

        if (level != null && level.getGameTime() % AUTOMATION_INTERVAL == 0) {
            moveOneOutputItemBelow();
        }

        CopyStatus currentStatus = getCopyStatus();
        if (currentStatus == CopyStatus.READY) {
            currentStatus = applyControlMode(powered);
        }

        status = currentStatus.id;
        if (currentStatus != CopyStatus.READY) {
            redstonePulseLatched = false;
            resetProgress();
            if (status != previousStatus) {
                syncToClient();
            }
            return;
        }

        progress++;
        playWorkingSound();
        if (progress == 1 || status != previousStatus) {
            syncToClient();
        }
        if (progress >= getMaxProgress()) {
            copyInputItem();
            playCopyCompleteSound();
            if (controlMode == CopyControlMode.REDSTONE_PULSE) {
                redstonePulseLatched = false;
                redstonePulseConsumed = true;
            }
            resetProgress();
            syncToClient();
        }
        setChanged();
    }

    private void tickClient() {
        if (level == null || !isCopyingForEffects()) {
            return;
        }

        long gameTime = level.getGameTime();
        if (gameTime % 2 != 0) {
            return;
        }

        DustParticleOptions dust = isAdvancedCopyEffect() ? ADVANCED_COPY_DUST : NORMAL_COPY_DUST;
        double centerX = worldPosition.getX() + 0.5D;
        double centerY = worldPosition.getY() + 2.15D;
        double centerZ = worldPosition.getZ() + 0.5D;
        double spin = gameTime * 0.22D;
        for (int index = 0; index < 5; index++) {
            double angle = spin + index * Math.PI * 0.4D;
            double radius = 0.55D + (index % 2) * 0.18D;
            double x = centerX + Math.cos(angle) * radius;
            double y = centerY + Math.sin(spin + index) * 0.12D;
            double z = centerZ + Math.sin(angle) * radius;
            level.addParticle(dust, x, y, z, 0.0D, 0.01D, 0.0D);
        }
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public ItemStack getRenderedInputItem() {
        return inventory.getStackInSlot(INPUT_SLOT).copy();
    }

    public boolean isCopyingForEffects() {
        return status == CopyStatus.READY.id
                && progress > 0
                && !inventory.getStackInSlot(INPUT_SLOT).isEmpty()
                && !inventory.getStackInSlot(UPGRADE_SLOT).is(ModItems.CREATIVE_COPY_COMPONENT.get());
    }

    public boolean isAdvancedCopyEffect() {
        return inventory.getStackInSlot(UPGRADE_SLOT).is(ModItems.ADVANCED_COPY_COMPONENT.get());
    }

    public void cycleControlMode() {
        controlMode = controlMode.next();
        redstonePulseConsumed = false;
        redstonePulseLatched = false;
        resetProgress();
        setChanged();
    }

    public void dropInventory() {
        if (level == null || level.isClientSide) {
            return;
        }

        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
                inventory.setStackInSlot(slot, ItemStack.EMPTY);
            }
        }
    }

    private CopyStatus getCopyStatus() {
        ItemStack input = inventory.getStackInSlot(INPUT_SLOT);
        if (input.isEmpty()) {
            return CopyStatus.MISSING_INPUT;
        }

        if (isBlacklisted(input)) {
            return CopyStatus.BLACKLISTED;
        }

        if (!VoidCopyConfig.isFreeMode() && isContainerBlockEntityItem(input)) {
            return CopyStatus.BLOCKED_CONTAINER;
        }

        CopyPlan copyPlan = getCopyPlan();
        ItemStack catalyst = inventory.getStackInSlot(CATALYST_SLOT);
        if (!catalyst.is(copyPlan.catalystItem().getItem())) {
            return CopyStatus.MISSING_REQUIRED_CATALYST;
        }

        ItemStack copy = input.copyWithCount(1);
        ItemStack output = inventory.getStackInSlot(OUTPUT_SLOT);
        if (!canOutput(copy, output)) {
            return CopyStatus.OUTPUT_BLOCKED;
        }

        return CopyStatus.READY;
    }

    private boolean isBlacklisted(ItemStack stack) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return VoidCopyConfig.isBlacklisted(itemId);
    }

    private boolean isContainerBlockEntityItem(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem blockItem) || !(blockItem.getBlock() instanceof EntityBlock entityBlock)) {
            return false;
        }

        BlockEntity blockEntity = entityBlock.newBlockEntity(BlockPos.ZERO, blockItem.getBlock().defaultBlockState());
        return blockEntity instanceof Container;
    }

    private boolean canOutput(ItemStack copy, ItemStack output) {
        return output.isEmpty()
                || (ItemStack.isSameItemSameTags(output, copy) && output.getCount() + copy.getCount() <= output.getMaxStackSize());
    }

    private CopyStatus applyControlMode(boolean powered) {
        if (controlMode == CopyControlMode.ALWAYS) {
            return CopyStatus.READY;
        }

        if (controlMode == CopyControlMode.REDSTONE_HELD) {
            return powered ? CopyStatus.READY : CopyStatus.WAITING_REDSTONE;
        }

        if (!redstonePulseLatched && powered && !redstonePulseConsumed) {
            redstonePulseLatched = true;
        }
        return redstonePulseLatched ? CopyStatus.READY : CopyStatus.WAITING_REDSTONE;
    }

    private boolean isPowered() {
        return level != null && level.hasNeighborSignal(worldPosition);
    }

    private void playWorkingSound() {
        if (level == null || level.getGameTime() % WORK_SOUND_INTERVAL != 0 || isCreativeCopyMode()) {
            return;
        }

        if (isAdvancedCopyEffect()) {
            level.playSound(null, worldPosition, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.28F, 1.45F);
        } else {
            level.playSound(null, worldPosition, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 0.25F, 1.15F);
        }
    }

    private void playCopyCompleteSound() {
        if (level == null || isCreativeCopyMode()) {
            return;
        }

        float pitch = isAdvancedCopyEffect() ? 1.55F : 1.05F;
        level.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.45F, pitch);
    }

    private boolean isCreativeCopyMode() {
        return inventory.getStackInSlot(UPGRADE_SLOT).is(ModItems.CREATIVE_COPY_COMPONENT.get());
    }

    private void copyInputItem() {
        ItemStack input = inventory.getStackInSlot(INPUT_SLOT);
        ItemStack output = inventory.getStackInSlot(OUTPUT_SLOT);
        ItemStack copy = input.copyWithCount(1);

        inventory.extractItem(CATALYST_SLOT, 1, false);
        if (output.isEmpty()) {
            inventory.setStackInSlot(OUTPUT_SLOT, copy);
        } else {
            output.grow(copy.getCount());
            inventory.setStackInSlot(OUTPUT_SLOT, output);
        }
    }

    private boolean moveOneOutputItemBelow() {
        if (level == null) {
            return false;
        }

        BlockEntity below = level.getBlockEntity(worldPosition.below());
        if (below == null) {
            return false;
        }

        return below.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP)
                .map(this::moveOneOutputItem)
                .orElse(false);
    }

    private boolean moveOneOutputItem(IItemHandler target) {
        ItemStack sourceStack = inventory.extractItem(OUTPUT_SLOT, 1, true);
        if (sourceStack.isEmpty()) {
            return false;
        }

        ItemStack remainder = insertIntoHandler(target, sourceStack);
        if (remainder.getCount() < sourceStack.getCount()) {
            ItemStack extracted = inventory.extractItem(OUTPUT_SLOT, sourceStack.getCount() - remainder.getCount(), false);
            insertIntoHandler(target, extracted);
            return true;
        }

        return false;
    }

    private ItemStack insertIntoHandler(IItemHandler target, ItemStack stack) {
        ItemStack remainder = stack.copy();
        for (int targetSlot = 0; targetSlot < target.getSlots(); targetSlot++) {
            remainder = target.insertItem(targetSlot, remainder, false);
            if (remainder.isEmpty()) {
                return ItemStack.EMPTY;
            }
        }
        return remainder;
    }

    private int getMaxProgress() {
        return getCopyPlan().maxProgress();
    }

    private CopyPlan getCopyPlan() {
        ItemStack upgrade = inventory.getStackInSlot(UPGRADE_SLOT);
        if (upgrade.is(ModItems.CREATIVE_COPY_COMPONENT.get())) {
            return new CopyPlan(new ItemStack(ModItems.ORDINARY_CATALYST.get()), CREATIVE_MAX_PROGRESS);
        }
        if (upgrade.is(ModItems.ADVANCED_COPY_COMPONENT.get())) {
            return new CopyPlan(new ItemStack(ModItems.KALEIDOSCOPIC_CATALYST.get()), ADVANCED_MAX_PROGRESS);
        }
        return new CopyPlan(new ItemStack(ModItems.PRIMORDIAL_CATALYST.get()), DEFAULT_MAX_PROGRESS);
    }

    private void resetProgress() {
        if (progress != 0) {
            progress = 0;
            setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inventory", inventory.serializeNBT());
        tag.putInt("Progress", progress);
        tag.putInt("Status", status);
        tag.putInt("ControlMode", controlMode.id);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        inventory.deserializeNBT(tag.getCompound("Inventory"));
        if (inventory.getSlots() < SLOT_COUNT) {
            inventory.setSize(SLOT_COUNT);
        }
        progress = tag.getInt("Progress");
        status = tag.getInt("Status");
        controlMode = CopyControlMode.byId(tag.getInt("ControlMode"));
        redstonePulseConsumed = false;
        redstonePulseLatched = false;
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        load(tag);
    }

    private void syncToClient() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemHandler.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        itemHandler = LazyOptional.of(() -> inventory);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return itemHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(TranslationKeys.VOID_COPY_MATRIX_MENU);
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new VoidCopyMatrixMenu(containerId, playerInventory, this, data);
    }

    public enum CopyStatus {
        IDLE(0, "status.casual_copy.void_copy_matrix.idle"),
        READY(1, "status.casual_copy.void_copy_matrix.ready"),
        MISSING_INPUT(2, "status.casual_copy.void_copy_matrix.missing_input"),
        MISSING_REQUIRED_CATALYST(3, "status.casual_copy.void_copy_matrix.missing_required_catalyst"),
        OUTPUT_BLOCKED(4, "status.casual_copy.void_copy_matrix.output_blocked"),
        BLACKLISTED(5, "status.casual_copy.void_copy_matrix.blacklisted"),
        BLOCKED_CONTAINER(6, "status.casual_copy.void_copy_matrix.blocked_container"),
        WAITING_REDSTONE(7, "status.casual_copy.void_copy_matrix.waiting_redstone");

        private final int id;
        private final String translationKey;

        CopyStatus(int id, String translationKey) {
            this.id = id;
            this.translationKey = translationKey;
        }

        public String getTranslationKey() {
            return translationKey;
        }

        public static CopyStatus byId(int id) {
            for (CopyStatus status : values()) {
                if (status.id == id) {
                    return status;
                }
            }
            return IDLE;
        }
    }

    public enum CopyControlMode {
        ALWAYS(0, "tooltip.casual_copy.void_copy_matrix.control.always"),
        REDSTONE_PULSE(1, "tooltip.casual_copy.void_copy_matrix.control.redstone_pulse"),
        REDSTONE_HELD(2, "tooltip.casual_copy.void_copy_matrix.control.redstone_held");

        private final int id;
        private final String translationKey;

        CopyControlMode(int id, String translationKey) {
            this.id = id;
            this.translationKey = translationKey;
        }

        public String getTranslationKey() {
            return translationKey;
        }

        public CopyControlMode next() {
            return switch (this) {
                case ALWAYS -> REDSTONE_PULSE;
                case REDSTONE_PULSE -> REDSTONE_HELD;
                case REDSTONE_HELD -> ALWAYS;
            };
        }

        public static CopyControlMode byId(int id) {
            for (CopyControlMode mode : values()) {
                if (mode.id == id) {
                    return mode;
                }
            }
            return ALWAYS;
        }
    }

    private record CopyPlan(ItemStack catalystItem, int maxProgress) {
    }
}
