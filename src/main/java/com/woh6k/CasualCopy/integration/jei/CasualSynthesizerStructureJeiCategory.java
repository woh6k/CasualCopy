package com.woh6k.CasualCopy.integration.jei;

import com.woh6k.CasualCopy.registry.ModBlocks;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public class CasualSynthesizerStructureJeiCategory implements IRecipeCategory<CasualSynthesizerStructureRecipe> {
    private final IDrawable background;
    private final IDrawable icon;

    public CasualSynthesizerStructureJeiCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(170, 112);
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(Blocks.LIGHTNING_ROD));
    }

    @Override
    public RecipeType<CasualSynthesizerStructureRecipe> getRecipeType() {
        return CasualCopyJeiPlugin.CASUAL_SYNTHESIZER_STRUCTURE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.casual_copy.casual_synthesizer.structure");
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
    public void setRecipe(IRecipeLayoutBuilder builder, CasualSynthesizerStructureRecipe recipe, IFocusGroup focuses) {
        ItemStack gold = new ItemStack(Blocks.GOLD_BLOCK);
        ItemStack core = new ItemStack(ModBlocks.CASUAL_SYNTHESIZER.get());
        ItemStack rod = new ItemStack(Blocks.LIGHTNING_ROD);

        addCrossLayer(builder, gold, core, 106, 8);
        addRodLayer(builder, rod, 106, 72);
    }

    private void addCrossLayer(IRecipeLayoutBuilder builder, ItemStack armStack, ItemStack centerStack, int startX, int startY) {
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, startX + 22, startY).addItemStack(armStack);
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, startX, startY + 22).addItemStack(armStack);
        if (!centerStack.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, startX + 22, startY + 22).addItemStack(centerStack);
        }
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, startX + 44, startY + 22).addItemStack(armStack);
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, startX + 22, startY + 44).addItemStack(armStack);
    }

    private void addRodLayer(IRecipeLayoutBuilder builder, ItemStack rod, int startX, int startY) {
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, startX + 22, startY).addItemStack(rod);
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, startX, startY + 22).addItemStack(rod);
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, startX + 44, startY + 22).addItemStack(rod);
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, startX + 22, startY + 38).addItemStack(rod);
    }

    @Override
    public void draw(CasualSynthesizerStructureRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        guiGraphics.drawString(Minecraft.getInstance().font, Component.translatable("jei.casual_copy.casual_synthesizer.layer1_title"), 6, 8, 0xFF404040, false);
        guiGraphics.drawString(Minecraft.getInstance().font, Component.translatable("jei.casual_copy.casual_synthesizer.layer1_desc"), 6, 20, 0xFF606060, false);
        guiGraphics.drawString(Minecraft.getInstance().font, Component.translatable("jei.casual_copy.casual_synthesizer.layer2_title"), 6, 68, 0xFF404040, false);
        guiGraphics.drawString(Minecraft.getInstance().font, Component.translatable("jei.casual_copy.casual_synthesizer.layer2_desc"), 6, 80, 0xFF606060, false);
    }
}
