package com.woh6k.CasualCopy.screen;

import com.woh6k.CasualCopy.CasualCopy;
import com.woh6k.CasualCopy.registry.ModBlockEntities;
import com.woh6k.CasualCopy.registry.ModMenus;
import com.woh6k.CasualCopy.renderer.VoidCopyMatrixRenderer;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@Mod.EventBusSubscriber(modid = CasualCopy.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientScreens {
    private ClientScreens() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenus.CASUAL_SYNTHESIZER.get(), CasualSynthesizerScreen::new);
            MenuScreens.register(ModMenus.VOID_COPY_MATRIX.get(), VoidCopyMatrixScreen::new);
            BlockEntityRenderers.register(ModBlockEntities.VOID_COPY_MATRIX.get(), VoidCopyMatrixRenderer::new);
        });
    }
}
