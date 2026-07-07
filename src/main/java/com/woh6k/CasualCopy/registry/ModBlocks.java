package com.woh6k.CasualCopy.registry;

import com.woh6k.CasualCopy.CasualCopy;
import com.woh6k.CasualCopy.block.CasualSynthesizerBlock;
import com.woh6k.CasualCopy.block.VoidCopyMatrixBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CasualCopy.MODID);

    public static final RegistryObject<Block> CASUAL_SYNTHESIZER = BLOCKS.register("casual_synthesizer",
            () -> new CasualSynthesizerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(4.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> VOID_COPY_MATRIX = BLOCKS.register("void_copy_matrix",
            () -> new VoidCopyMatrixBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(4.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    private ModBlocks() {
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
