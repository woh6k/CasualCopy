package com.woh6k.CasualCopy.blockentity;

import com.woh6k.CasualCopy.menu.CasualSynthesizerMenu;
import com.woh6k.CasualCopy.multiblock.CasualSynthesizerPattern;
import com.woh6k.CasualCopy.recipe.CasualSynthesizerRecipe;
import com.woh6k.CasualCopy.recipe.CasualSynthesizerRecipeManager;
import com.woh6k.CasualCopy.registry.ModBlockEntities;
import com.woh6k.CasualCopy.registry.ModItems;
import com.woh6k.CasualCopy.util.TranslationKeys;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.Optional;

public class CasualSynthesizerBlockEntity extends BlockEntity implements MenuProvider {
    public static final int INPUT_SLOT_1 = 0;
    public static final int INPUT_SLOT_2 = 1;
    public static final int OUTPUT_SLOT = 2;
    public static final int CONSUMABLE_SLOT = 3;
    public static final int SLOT_COUNT = 4;
    public static final int LOCKABLE_SLOT_COUNT = 3;
    private static final int STRUCTURE_CHECK_INTERVAL = 20;
    private static final int AUTOMATION_INTERVAL = 8;
    private static final int WORK_SOUND_INTERVAL = 24;
    private static final int DEFAULT_MAX_PROGRESS = 40;
    private static final int NO_LOCKED_ITEM = -1;
    private static final DustParticleOptions PURPLE_DUST = new DustParticleOptions(new Vector3f(0.55F, 0.08F, 1.0F), 1.15F);

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return switch (slot) {
                case INPUT_SLOT_1, INPUT_SLOT_2 -> true;
                case OUTPUT_SLOT -> false;
                case CONSUMABLE_SLOT -> ModItems.isCatalyst(stack);
                default -> false;
            };
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private LazyOptional<IItemHandler> itemHandler = LazyOptional.of(() -> inventory);
    private int progress;
    private int maxProgress = DEFAULT_MAX_PROGRESS;
    private boolean structureValid;
    private int structureCheckCooldown;
    private final boolean[] lockedSlots = new boolean[LOCKABLE_SLOT_COUNT];
    private final ItemStack[] lockedItems = new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> CasualSynthesizerBlockEntity.this.progress;
                case 1 -> CasualSynthesizerBlockEntity.this.maxProgress;
                case 2, 3, 4 -> CasualSynthesizerBlockEntity.this.lockedSlots[index - 2] ? 1 : 0;
                case 5, 6, 7 -> getLockedItemId(index - 5);
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> CasualSynthesizerBlockEntity.this.progress = value;
                case 1 -> CasualSynthesizerBlockEntity.this.maxProgress = value;
                case 2, 3, 4 -> CasualSynthesizerBlockEntity.this.lockedSlots[index - 2] = value != 0;
                case 5, 6, 7 -> CasualSynthesizerBlockEntity.this.lockedItems[index - 5] = itemStackFromId(value);
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return 8;
        }
    };

    public CasualSynthesizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CASUAL_SYNTHESIZER.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CasualSynthesizerBlockEntity blockEntity) {
        if (level.isClientSide) {
            return;
        }

        blockEntity.tickServer((ServerLevel) level);
    }

    private void tickServer(ServerLevel serverLevel) {
        if (structureCheckCooldown-- <= 0) {
            structureCheckCooldown = STRUCTURE_CHECK_INTERVAL;
            refreshStructure();
        }

        if (!structureValid) {
            resetProgress();
            return;
        }

        if (serverLevel.getGameTime() % AUTOMATION_INTERVAL == 0) {
            runAutomation();
        }

        Optional<CasualSynthesizerRecipe> recipe = getCurrentRecipe();
        if (recipe.isPresent() && canCraft(recipe.get())) {
            maxProgress = recipe.get().getMaxProgress();
            progress++;
            spawnWorkingParticles(serverLevel);
            playWorkingSound(serverLevel);

            if (progress >= maxProgress) {
                craft(recipe.get());
                playCraftCompleteSound(serverLevel);
                resetProgress();
            }
        } else {
            resetProgress();
        }
    }

    public boolean refreshStructure() {
        if (level == null) {
            structureValid = false;
            return false;
        }

        structureValid = CasualSynthesizerPattern.INSTANCE.isComplete(level, worldPosition);
        if (!structureValid) {
            resetProgress();
        }
        return structureValid;
    }

    public void invalidateStructureCache() {
        structureCheckCooldown = 0;
    }

    public void markStructureInvalid() {
        structureValid = false;
        structureCheckCooldown = 0;
        resetProgress();
    }

    public boolean isStructureValid() {
        return structureValid;
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public boolean isSlotLocked(int slot) {
        int lockIndex = getLockIndex(slot);
        return lockIndex >= 0 && lockedSlots[lockIndex];
    }

    public ItemStack getLockedItem(int slot) {
        int lockIndex = getLockIndex(slot);
        if (lockIndex < 0) {
            return ItemStack.EMPTY;
        }
        return lockedItems[lockIndex].copy();
    }

    public void toggleSlotLock(int slot) {
        int lockIndex = getLockIndex(slot);
        if (lockIndex < 0) {
            return;
        }

        if (lockedSlots[lockIndex]) {
            lockedSlots[lockIndex] = false;
            lockedItems[lockIndex] = ItemStack.EMPTY;
        } else {
            lockedSlots[lockIndex] = true;
            ItemStack currentStack = inventory.getStackInSlot(slot);
            lockedItems[lockIndex] = currentStack.isEmpty() ? ItemStack.EMPTY : currentStack.copyWithCount(1);
        }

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

    private Optional<CasualSynthesizerRecipe> getCurrentRecipe() {
        if (level == null) {
            return Optional.empty();
        }

        if (CasualSynthesizerRecipeManager.getRecipes().isEmpty()) {
            CasualSynthesizerRecipeManager.rebuildServerRecipes(level.getRecipeManager());
        }

        return CasualSynthesizerRecipeManager.findRecipe(createRecipeContainer());
    }

    private SimpleContainer createRecipeContainer() {
        SimpleContainer container = new SimpleContainer(SLOT_COUNT);
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            container.setItem(slot, inventory.getStackInSlot(slot));
        }
        return container;
    }

    private boolean canCraft(CasualSynthesizerRecipe recipe) {
        ItemStack result = recipe.getResultCopy();
        ItemStack output = inventory.getStackInSlot(OUTPUT_SLOT);

        return !result.isEmpty()
                && (output.isEmpty() || (ItemStack.isSameItemSameTags(output, result) && output.getCount() + result.getCount() <= output.getMaxStackSize()));
    }

    private void craft(CasualSynthesizerRecipe recipe) {
        ItemStack result = recipe.getResultCopy();
        ItemStack output = inventory.getStackInSlot(OUTPUT_SLOT);
        boolean[] inputsToConsume = recipe.getMatchedInputSlots(inventory.getStackInSlot(INPUT_SLOT_1), inventory.getStackInSlot(INPUT_SLOT_2));

        if (inputsToConsume[0]) {
            inventory.extractItem(INPUT_SLOT_1, 1, false);
        }
        if (inputsToConsume[1]) {
            inventory.extractItem(INPUT_SLOT_2, 1, false);
        }
        if (!recipe.getConsumable().isEmpty() && recipe.getConsumableCount() > 0) {
            inventory.extractItem(CONSUMABLE_SLOT, recipe.getConsumableCount(), false);
        }

        if (output.isEmpty()) {
            inventory.setStackInSlot(OUTPUT_SLOT, result);
        } else {
            output.grow(result.getCount());
            inventory.setStackInSlot(OUTPUT_SLOT, output);
        }
    }

    private void runAutomation() {
        if (level == null) {
            return;
        }

        BlockEntity above = level.getBlockEntity(worldPosition.above());
        if (above != null) {
            above.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN)
                    .ifPresent(this::moveOneItemIntoMachine);
        }

        BlockEntity below = level.getBlockEntity(worldPosition.below());
        if (below != null) {
            below.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP)
                    .ifPresent(this::moveOneOutputItem);
        }
    }

    private boolean moveOneItemIntoMachine(IItemHandler source) {
        for (int sourceSlot = 0; sourceSlot < source.getSlots(); sourceSlot++) {
            ItemStack sourceStack = source.extractItem(sourceSlot, 1, true);
            if (sourceStack.isEmpty()) {
                continue;
            }

            int targetSlot = findAutomationTargetSlot(sourceStack);
            if (targetSlot < 0) {
                continue;
            }

            ItemStack remainder = inventory.insertItem(targetSlot, sourceStack, true);
            if (remainder.getCount() < sourceStack.getCount()) {
                ItemStack extracted = source.extractItem(sourceSlot, sourceStack.getCount() - remainder.getCount(), false);
                inventory.insertItem(targetSlot, extracted, false);
                return true;
            }
        }

        return false;
    }

    private int findAutomationTargetSlot(ItemStack stack) {
        int[] candidateSlots = {CONSUMABLE_SLOT, INPUT_SLOT_1, INPUT_SLOT_2};
        for (int slot : candidateSlots) {
            if (isLockedAutomationMatch(slot, stack) && canInsertIntoSlot(slot, stack)) {
                return slot;
            }
        }
        for (int slot : candidateSlots) {
            if (!isSlotLocked(slot) && canInsertIntoSlot(slot, stack)) {
                return slot;
            }
        }
        return -1;
    }

    private boolean isLockedAutomationMatch(int slot, ItemStack stack) {
        if (!isSlotLocked(slot)) {
            return false;
        }

        ItemStack currentStack = inventory.getStackInSlot(slot);
        if (!currentStack.isEmpty()) {
            return true;
        }

        ItemStack lockedItem = getLockedItem(slot);
        return !lockedItem.isEmpty() && ItemStack.isSameItemSameTags(lockedItem, stack);
    }

    private boolean canInsertIntoSlot(int slot, ItemStack stack) {
        return inventory.isItemValid(slot, stack) && inventory.insertItem(slot, stack, true).getCount() < stack.getCount();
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

    private void spawnWorkingParticles(ServerLevel serverLevel) {
        long gameTime = serverLevel.getGameTime();
        if (gameTime % 2 != 0) {
            return;
        }

        double vortexX = worldPosition.getX() + 0.5D;
        double vortexY = worldPosition.getY() + 3.65D;
        double vortexZ = worldPosition.getZ() + 0.5D;
        spawnVortexParticles(serverLevel, gameTime, vortexX, vortexY, vortexZ);

        for (BlockPos rodPos : CasualSynthesizerPattern.INSTANCE.getLightningRodPositions(worldPosition)) {
            double rodX = rodPos.getX() + 0.5D;
            double rodY = rodPos.getY() + 1.05D;
            double rodZ = rodPos.getZ() + 0.5D;
            serverLevel.sendParticles(ParticleTypes.PORTAL, rodX, rodY, rodZ, 4, 0.12D, 0.1D, 0.12D, 0.02D);
            spawnRuneLinkParticles(serverLevel, gameTime, rodX, rodY, rodZ, vortexX, vortexY, vortexZ);
        }
    }

    private void playWorkingSound(ServerLevel serverLevel) {
        if (serverLevel.getGameTime() % WORK_SOUND_INTERVAL != 0) {
            return;
        }

        serverLevel.playSound(null, worldPosition, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.28F, 1.35F);
    }

    private void playCraftCompleteSound(ServerLevel serverLevel) {
        serverLevel.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.45F, 1.25F);
    }

    private void spawnVortexParticles(ServerLevel serverLevel, long gameTime, double centerX, double centerY, double centerZ) {
        double spin = gameTime * 0.28D;
        for (int point = 0; point < 4; point++) {
            double angle = spin + point * Math.PI * 0.5D;
            double heightOffset = Math.sin(spin + point) * 0.22D;
            double radius = 0.5D + point * 0.08D;
            double x = centerX + Math.cos(angle) * radius;
            double y = centerY + heightOffset;
            double z = centerZ + Math.sin(angle) * radius;
            serverLevel.sendParticles(PURPLE_DUST, x, y, z, 1, 0.025D, 0.025D, 0.025D, 0.0D);
        }

        serverLevel.sendParticles(ParticleTypes.PORTAL, centerX, centerY, centerZ, 3, 0.28D, 0.18D, 0.28D, 0.01D);
    }

    private void spawnRuneLinkParticles(ServerLevel serverLevel, long gameTime, double startX, double startY, double startZ, double endX, double endY, double endZ) {
        if (gameTime % 4 != 0) {
            return;
        }

        for (int segment = 1; segment <= 4; segment++) {
            if (serverLevel.random.nextFloat() < 0.45F) {
                continue;
            }

            double t = (segment + serverLevel.random.nextDouble() * 0.35D) / 5.0D;
            double sway = Math.sin(gameTime * 0.18D + segment * 1.7D) * 0.08D;
            double x = lerp(startX, endX, t) + sway;
            double y = lerp(startY, endY, t);
            double z = lerp(startZ, endZ, t) - sway;
            double motionX = (endX - startX) * 0.012D;
            double motionY = (endY - startY) * 0.012D;
            double motionZ = (endZ - startZ) * 0.012D;
            serverLevel.sendParticles(ParticleTypes.ENCHANT, x, y, z, 1, motionX, motionY, motionZ, 0.0D);
        }
    }

    private double lerp(double start, double end, double amount) {
        return start + (end - start) * amount;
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
        tag.putInt("MaxProgress", maxProgress);
        CompoundTag locksTag = new CompoundTag();
        for (int index = 0; index < LOCKABLE_SLOT_COUNT; index++) {
            CompoundTag lockTag = new CompoundTag();
            lockTag.putBoolean("Locked", lockedSlots[index]);
            if (!lockedItems[index].isEmpty()) {
                lockTag.put("Item", lockedItems[index].save(new CompoundTag()));
            }
            locksTag.put("Slot" + index, lockTag);
        }
        tag.put("SlotLocks", locksTag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        inventory.deserializeNBT(tag.getCompound("Inventory"));
        progress = tag.getInt("Progress");
        maxProgress = tag.contains("MaxProgress") ? tag.getInt("MaxProgress") : DEFAULT_MAX_PROGRESS;
        CompoundTag locksTag = tag.getCompound("SlotLocks");
        for (int index = 0; index < LOCKABLE_SLOT_COUNT; index++) {
            CompoundTag lockTag = locksTag.getCompound("Slot" + index);
            lockedSlots[index] = lockTag.getBoolean("Locked");
            lockedItems[index] = lockTag.contains("Item") ? ItemStack.of(lockTag.getCompound("Item")) : ItemStack.EMPTY;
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
        return Component.translatable(TranslationKeys.CASUAL_SYNTHESIZER_MENU);
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CasualSynthesizerMenu(containerId, playerInventory, this, data);
    }

    private int getLockedItemId(int lockIndex) {
        if (lockIndex < 0 || lockIndex >= lockedItems.length || lockedItems[lockIndex].isEmpty()) {
            return NO_LOCKED_ITEM;
        }
        return BuiltInRegistries.ITEM.getId(lockedItems[lockIndex].getItem());
    }

    private ItemStack itemStackFromId(int itemId) {
        if (itemId < 0) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(BuiltInRegistries.ITEM.byId(itemId));
    }

    private int getLockIndex(int slot) {
        return switch (slot) {
            case INPUT_SLOT_1 -> 0;
            case INPUT_SLOT_2 -> 1;
            case CONSUMABLE_SLOT -> 2;
            default -> -1;
        };
    }
}
