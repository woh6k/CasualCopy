package com.woh6k.CasualCopy.registry;

import com.woh6k.CasualCopy.CasualCopy;
import com.woh6k.CasualCopy.menu.CasualSynthesizerMenu;
import com.woh6k.CasualCopy.menu.VoidCopyMatrixMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, CasualCopy.MODID);

    public static final RegistryObject<MenuType<CasualSynthesizerMenu>> CASUAL_SYNTHESIZER = MENUS.register("casual_synthesizer",
            () -> IForgeMenuType.create(CasualSynthesizerMenu::new));

    public static final RegistryObject<MenuType<VoidCopyMatrixMenu>> VOID_COPY_MATRIX = MENUS.register("void_copy_matrix",
            () -> IForgeMenuType.create(VoidCopyMatrixMenu::new));

    private ModMenus() {
    }

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
