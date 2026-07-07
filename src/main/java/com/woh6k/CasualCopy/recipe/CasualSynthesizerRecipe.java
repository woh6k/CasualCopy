package com.woh6k.CasualCopy.recipe;

import com.woh6k.CasualCopy.registry.ModBlocks;
import com.woh6k.CasualCopy.registry.ModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class CasualSynthesizerRecipe implements Recipe<SimpleContainer> {
    private final ResourceLocation id;
    private final Ingredient input1;
    private final Ingredient input2;
    private final Ingredient consumable;
    private final int consumableCount;
    private final ItemStack result;
    private final int maxProgress;

    public CasualSynthesizerRecipe(ResourceLocation id, ItemStack result, int maxProgress) {
        this(id, Ingredient.EMPTY, Ingredient.EMPTY, Ingredient.EMPTY, 1, result, maxProgress);
    }

    public CasualSynthesizerRecipe(ResourceLocation id, Ingredient input1, Ingredient input2, Ingredient consumable, int consumableCount, ItemStack result, int maxProgress) {
        this.id = id;
        this.input1 = input1;
        this.input2 = input2;
        this.consumable = consumable;
        this.consumableCount = consumable.isEmpty() ? 0 : Math.max(1, consumableCount);
        this.result = result;
        this.maxProgress = maxProgress;
    }

    @Override
    public boolean matches(SimpleContainer container, Level level) {
        if (!isValidRecipeShape()) {
            return false;
        }

        return matchesInputs(container.getItem(0), container.getItem(1))
                && matchesConsumable(container.getItem(3));
    }

    public boolean[] getMatchedInputSlots(ItemStack slot1, ItemStack slot2) {
        if (!matchesInputs(slot1, slot2)) {
            return new boolean[]{false, false};
        }

        if (input1.isEmpty()) {
            return new boolean[]{input2.test(slot1), input2.test(slot2)};
        }
        if (input2.isEmpty()) {
            return new boolean[]{input1.test(slot1), input1.test(slot2)};
        }
        if (input1.test(slot1) && input2.test(slot2)) {
            return new boolean[]{true, true};
        }
        return new boolean[]{true, true};
    }

    public boolean isValidRecipeShape() {
        return (!input1.isEmpty() || !input2.isEmpty()) && !result.isEmpty();
    }

    private boolean matchesInputs(ItemStack slot1, ItemStack slot2) {
        if (input1.isEmpty() && input2.isEmpty()) {
            return false;
        }

        if (input1.isEmpty()) {
            return (input2.test(slot1) && slot2.isEmpty()) || (input2.test(slot2) && slot1.isEmpty());
        }
        if (input2.isEmpty()) {
            return (input1.test(slot1) && slot2.isEmpty()) || (input1.test(slot2) && slot1.isEmpty());
        }

        return (input1.test(slot1) && input2.test(slot2)) || (input1.test(slot2) && input2.test(slot1));
    }

    private boolean matchesConsumable(ItemStack stack) {
        return consumable.isEmpty() || (consumable.test(stack) && stack.getCount() >= consumableCount);
    }

    @Override
    public ItemStack assemble(SimpleContainer container, RegistryAccess registryAccess) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return result.copy();
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModBlocks.CASUAL_SYNTHESIZER.get());
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CASUAL_SYNTHESIZER_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.CASUAL_SYNTHESIZER_TYPE.get();
    }

    public int getMaxProgress() {
        return maxProgress;
    }

    public ItemStack getResultCopy() {
        return result.copy();
    }

    public Ingredient getInput1() {
        return input1;
    }

    public Ingredient getInput2() {
        return input2;
    }

    public Ingredient getConsumable() {
        return consumable;
    }

    public int getConsumableCount() {
        return consumableCount;
    }
}
