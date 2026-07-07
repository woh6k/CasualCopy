package com.woh6k.CasualCopy.recipe;

import com.woh6k.CasualCopy.CasualCopy;
import net.minecraft.world.item.crafting.RecipeType;

public class CasualSynthesizerRecipeType implements RecipeType<CasualSynthesizerRecipe> {
    @Override
    public String toString() {
        return CasualCopy.MODID + ":casual_synthesizing";
    }
}
