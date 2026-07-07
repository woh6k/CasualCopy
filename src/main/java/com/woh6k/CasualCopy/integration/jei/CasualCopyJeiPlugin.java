package com.woh6k.CasualCopy.integration.jei;

import com.woh6k.CasualCopy.CasualCopy;
import com.woh6k.CasualCopy.recipe.CasualSynthesizerRecipe;
import com.woh6k.CasualCopy.recipe.CasualSynthesizerRecipeManager;
import com.woh6k.CasualCopy.registry.ModBlocks;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

@JeiPlugin
public class CasualCopyJeiPlugin implements IModPlugin {
    public static final RecipeType<CasualSynthesizerRecipe> CASUAL_SYNTHESIZER = RecipeType.create(CasualCopy.MODID, "casual_synthesizing", CasualSynthesizerRecipe.class);
    public static final RecipeType<CasualSynthesizerStructureRecipe> CASUAL_SYNTHESIZER_STRUCTURE = RecipeType.create(CasualCopy.MODID, "casual_synthesizer_structure", CasualSynthesizerStructureRecipe.class);

    private static final ResourceLocation PLUGIN_UID = ResourceLocation.fromNamespaceAndPath(CasualCopy.MODID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new CasualSynthesizerJeiCategory(guiHelper));
        registration.addRecipeCategories(new CasualSynthesizerStructureJeiCategory(guiHelper));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(CASUAL_SYNTHESIZER, CasualSynthesizerRecipeManager.getRecipes());
        registration.addRecipes(CASUAL_SYNTHESIZER_STRUCTURE, List.of(CasualSynthesizerStructureRecipe.INSTANCE));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        ItemStack synthesizer = new ItemStack(ModBlocks.CASUAL_SYNTHESIZER.get());
        registration.addRecipeCatalyst(synthesizer, CASUAL_SYNTHESIZER);
        registration.addRecipeCatalyst(synthesizer, CASUAL_SYNTHESIZER_STRUCTURE);
    }

}
