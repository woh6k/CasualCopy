package com.woh6k.CasualCopy.integration.jei;

import com.woh6k.CasualCopy.recipe.CasualSynthesizerRecipe;
import com.woh6k.CasualCopy.registry.ModBlocks;
import com.woh6k.CasualCopy.util.TranslationKeys;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class CasualSynthesizerJeiCategory implements IRecipeCategory<CasualSynthesizerRecipe> {
    private final IDrawable background;
    private final IDrawable icon;

    public CasualSynthesizerJeiCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(150, 58);
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.CASUAL_SYNTHESIZER.get()));
    }

    @Override
    public RecipeType<CasualSynthesizerRecipe> getRecipeType() {
        return CasualCopyJeiPlugin.CASUAL_SYNTHESIZER;
    }

    @Override
    public Component getTitle() {
        return Component.translatable(TranslationKeys.CASUAL_SYNTHESIZER_MENU);
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CasualSynthesizerRecipe recipe, IFocusGroup focuses) {
        if (!recipe.getInput1().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 12, 18).addIngredients(recipe.getInput1());
        }
        if (!recipe.getInput2().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 34, 18).addIngredients(recipe.getInput2());
        }
        if (!recipe.getConsumable().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 56, 18).addIngredients(recipe.getConsumable());
        }
        builder.addSlot(RecipeIngredientRole.OUTPUT, 118, 18).addItemStack(recipe.getResultCopy());
    }

    @Override
    public void draw(CasualSynthesizerRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        guiGraphics.fill(82, 24, 108, 28, 0xFF7A42B8);
    }
}
