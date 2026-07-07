package com.woh6k.CasualCopy;

import com.mojang.logging.LogUtils;
import com.woh6k.CasualCopy.network.ModNetworking;
import com.woh6k.CasualCopy.registry.ModBlockEntities;
import com.woh6k.CasualCopy.registry.ModBlocks;
import com.woh6k.CasualCopy.registry.ModCreativeTabs;
import com.woh6k.CasualCopy.registry.ModItems;
import com.woh6k.CasualCopy.registry.ModMenus;
import com.woh6k.CasualCopy.registry.ModRecipes;
import com.woh6k.CasualCopy.util.VoidCopyConfig;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(CasualCopy.MODID)
public class CasualCopy {
    public static final String MODID = "casual_copy";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CasualCopy(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModNetworking.register();
        VoidCopyConfig.reload();
    }
}
