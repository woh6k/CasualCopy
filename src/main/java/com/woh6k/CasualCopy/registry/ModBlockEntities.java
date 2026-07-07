package com.woh6k.CasualCopy.registry;

import com.woh6k.CasualCopy.CasualCopy;
import com.woh6k.CasualCopy.blockentity.CasualSynthesizerBlockEntity;
import com.woh6k.CasualCopy.blockentity.VoidCopyMatrixBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, CasualCopy.MODID);

    public static final RegistryObject<BlockEntityType<CasualSynthesizerBlockEntity>> CASUAL_SYNTHESIZER = BLOCK_ENTITIES.register("casual_synthesizer",
            () -> BlockEntityType.Builder.of(CasualSynthesizerBlockEntity::new, ModBlocks.CASUAL_SYNTHESIZER.get()).build(null));

    public static final RegistryObject<BlockEntityType<VoidCopyMatrixBlockEntity>> VOID_COPY_MATRIX = BLOCK_ENTITIES.register("void_copy_matrix",
            () -> BlockEntityType.Builder.of(VoidCopyMatrixBlockEntity::new, ModBlocks.VOID_COPY_MATRIX.get()).build(null));

    private ModBlockEntities() {
    }

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
