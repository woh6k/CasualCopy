package com.woh6k.CasualCopy.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.jetbrains.annotations.Nullable;

public class CasualSynthesizerRecipeSerializer implements RecipeSerializer<CasualSynthesizerRecipe> {
    @Override
    public CasualSynthesizerRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
        Ingredient input1 = getOptionalIngredient(json, "input1");
        Ingredient input2 = getOptionalIngredient(json, "input2");
        Ingredient consumable = getOptionalIngredient(json, "consumable");
        int consumableCount = GsonHelper.getAsInt(json, "consumable_count", 1);
        ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
        int time = GsonHelper.getAsInt(json, "time", 40);
        CasualSynthesizerRecipe recipe = new CasualSynthesizerRecipe(recipeId, input1, input2, consumable, consumableCount, result, time);
        if (!recipe.isValidRecipeShape()) {
            throw new JsonParseException("Casual Synthesizer recipe must have at least one input and a non-empty result.");
        }
        return recipe;
    }

    @Nullable
    @Override
    public CasualSynthesizerRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
        Ingredient input1 = Ingredient.fromNetwork(buffer);
        Ingredient input2 = Ingredient.fromNetwork(buffer);
        Ingredient consumable = Ingredient.fromNetwork(buffer);
        int consumableCount = buffer.readVarInt();
        ItemStack result = buffer.readItem();
        int time = buffer.readVarInt();
        return new CasualSynthesizerRecipe(recipeId, input1, input2, consumable, consumableCount, result, time);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, CasualSynthesizerRecipe recipe) {
        recipe.getInput1().toNetwork(buffer);
        recipe.getInput2().toNetwork(buffer);
        recipe.getConsumable().toNetwork(buffer);
        buffer.writeVarInt(recipe.getConsumableCount());
        buffer.writeItem(recipe.getResultCopy());
        buffer.writeVarInt(recipe.getMaxProgress());
    }

    private static Ingredient getOptionalIngredient(JsonObject json, String key) {
        if (!json.has(key)) {
            return Ingredient.EMPTY;
        }

        JsonElement element = json.get(key);
        if (element == null || element.isJsonNull()) {
            return Ingredient.EMPTY;
        }
        if (element.isJsonObject() && element.getAsJsonObject().entrySet().isEmpty()) {
            return Ingredient.EMPTY;
        }
        if (element.isJsonArray() && element.getAsJsonArray().isEmpty()) {
            return Ingredient.EMPTY;
        }
        return Ingredient.fromJson(element);
    }
}
