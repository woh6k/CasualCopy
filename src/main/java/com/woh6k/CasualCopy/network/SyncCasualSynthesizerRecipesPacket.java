package com.woh6k.CasualCopy.network;

import com.woh6k.CasualCopy.recipe.CasualSynthesizerRecipe;
import com.woh6k.CasualCopy.recipe.CasualSynthesizerRecipeManager;
import com.woh6k.CasualCopy.registry.ModRecipes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class SyncCasualSynthesizerRecipesPacket {
    private final List<CasualSynthesizerRecipe> recipes;

    public SyncCasualSynthesizerRecipesPacket(List<CasualSynthesizerRecipe> recipes) {
        this.recipes = List.copyOf(recipes);
    }

    public static void encode(SyncCasualSynthesizerRecipesPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.recipes.size());
        for (CasualSynthesizerRecipe recipe : packet.recipes) {
            buffer.writeResourceLocation(recipe.getId());
            ModRecipes.CASUAL_SYNTHESIZER_SERIALIZER.get().toNetwork(buffer, recipe);
        }
    }

    public static SyncCasualSynthesizerRecipesPacket decode(FriendlyByteBuf buffer) {
        int size = buffer.readVarInt();
        List<CasualSynthesizerRecipe> recipes = new ArrayList<>(size);
        for (int index = 0; index < size; index++) {
            ResourceLocation recipeId = buffer.readResourceLocation();
            recipes.add(ModRecipes.CASUAL_SYNTHESIZER_SERIALIZER.get().fromNetwork(recipeId, buffer));
        }
        return new SyncCasualSynthesizerRecipesPacket(recipes);
    }

    public static void handle(SyncCasualSynthesizerRecipesPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> CasualSynthesizerRecipeManager.replaceWithServerRecipes(packet.recipes));
        context.setPacketHandled(true);
    }
}
