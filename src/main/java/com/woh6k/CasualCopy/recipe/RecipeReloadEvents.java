package com.woh6k.CasualCopy.recipe;

import com.woh6k.CasualCopy.CasualCopy;
import com.woh6k.CasualCopy.network.ModNetworking;
import com.woh6k.CasualCopy.network.SyncCasualSynthesizerRecipesPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = CasualCopy.MODID)
public class RecipeReloadEvents {
    private RecipeReloadEvents() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        CasualSynthesizerRecipeManager.rebuildServerRecipes(event.getServer().getRecipeManager());
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        CasualSynthesizerRecipeManager.rebuildServerRecipes(event.getPlayerList().getServer().getRecipeManager());
        if (event.getPlayer() != null) {
            sendRecipes(event.getPlayer());
        } else {
            event.getPlayerList().getPlayers().forEach(RecipeReloadEvents::sendRecipes);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            sendRecipes(serverPlayer);
        }
    }

    private static void sendRecipes(ServerPlayer player) {
        ModNetworking.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new SyncCasualSynthesizerRecipesPacket(CasualSynthesizerRecipeManager.getRecipes()));
    }
}
