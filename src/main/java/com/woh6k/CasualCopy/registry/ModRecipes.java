package com.woh6k.CasualCopy.registry;

import com.woh6k.CasualCopy.CasualCopy;
import com.woh6k.CasualCopy.recipe.CasualSynthesizerRecipeType;
import com.woh6k.CasualCopy.recipe.CasualSynthesizerRecipeSerializer;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, CasualCopy.MODID);
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, CasualCopy.MODID);

    public static final RegistryObject<CasualSynthesizerRecipeType> CASUAL_SYNTHESIZER_TYPE = RECIPE_TYPES.register("casual_synthesizing", CasualSynthesizerRecipeType::new);
    public static final RegistryObject<CasualSynthesizerRecipeSerializer> CASUAL_SYNTHESIZER_SERIALIZER = RECIPE_SERIALIZERS.register("casual_synthesizing", CasualSynthesizerRecipeSerializer::new);

    private ModRecipes() {
    }

    public static void register(IEventBus eventBus) {
        RECIPE_TYPES.register(eventBus);
        RECIPE_SERIALIZERS.register(eventBus);
    }
}
