package com.woh6k.CasualCopy.registry;

import com.woh6k.CasualCopy.CasualCopy;
import com.woh6k.CasualCopy.util.TranslationKeys;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CasualCopy.MODID);

    public static final RegistryObject<CreativeModeTab> CASUAL_COPY = CREATIVE_TABS.register("casual_copy",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable(TranslationKeys.CREATIVE_TAB))
                    .icon(() -> new ItemStack(ModItems.CASUAL_SYNTHESIZER.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.CASUAL_SYNTHESIZER.get());
                        output.accept(ModItems.VOID_COPY_MATRIX.get());
                        output.accept(ModItems.ORDINARY_CATALYST.get());
                        output.accept(ModItems.KALEIDOSCOPIC_CATALYST.get());
                        output.accept(ModItems.PRIMORDIAL_CATALYST.get());
                        output.accept(ModItems.ADVANCED_COPY_COMPONENT.get());
                        output.accept(ModItems.CREATIVE_COPY_COMPONENT.get());
                        output.accept(ModItems.VOID_RECONSTRUCTION_UNIT.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus eventBus) {
        CREATIVE_TABS.register(eventBus);
    }
}
