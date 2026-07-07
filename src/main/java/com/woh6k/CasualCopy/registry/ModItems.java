package com.woh6k.CasualCopy.registry;

import com.woh6k.CasualCopy.CasualCopy;
import com.woh6k.CasualCopy.item.VoidReconstructionUnitItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CasualCopy.MODID);

    public static final RegistryObject<Item> CASUAL_SYNTHESIZER = ITEMS.register("casual_synthesizer",
            () -> new BlockItem(ModBlocks.CASUAL_SYNTHESIZER.get(), new Item.Properties()));

    public static final RegistryObject<Item> VOID_COPY_MATRIX = ITEMS.register("void_copy_matrix",
            () -> new BlockItem(ModBlocks.VOID_COPY_MATRIX.get(), new Item.Properties()));

    public static final RegistryObject<Item> ORDINARY_CATALYST = ITEMS.register("ordinary_catalyst",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> KALEIDOSCOPIC_CATALYST = ITEMS.register("kaleidoscopic_catalyst",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> PRIMORDIAL_CATALYST = ITEMS.register("primordial_catalyst",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> ADVANCED_COPY_COMPONENT = ITEMS.register("advanced_copy_component",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> CREATIVE_COPY_COMPONENT = ITEMS.register("creative_copy_component",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> VOID_RECONSTRUCTION_UNIT = ITEMS.register("void_reconstruction_unit",
            () -> new VoidReconstructionUnitItem(new Item.Properties()));

    private ModItems() {
    }

    public static boolean isCatalyst(ItemStack stack) {
        return stack.is(ORDINARY_CATALYST.get())
                || stack.is(KALEIDOSCOPIC_CATALYST.get())
                || stack.is(PRIMORDIAL_CATALYST.get());
    }

    public static boolean isCopyUpgrade(ItemStack stack) {
        return stack.is(ADVANCED_COPY_COMPONENT.get())
                || stack.is(CREATIVE_COPY_COMPONENT.get());
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
