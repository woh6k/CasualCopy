package com.woh6k.CasualCopy.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.woh6k.CasualCopy.CasualCopy;
import com.woh6k.CasualCopy.registry.ModRecipes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public class CasualSynthesizerRecipeManager {
    private static final Path CONFIG_RECIPE_DIR = FMLPaths.CONFIGDIR.get().resolve("CasualCopy").resolve("recipes");
    private static final String EXAMPLE_FILE_NAME = "example_gold_ingot.json";
    private static final List<CasualSynthesizerRecipe> RECIPES = new ArrayList<>();

    private CasualSynthesizerRecipeManager() {
    }

    public static synchronized void rebuildServerRecipes(RecipeManager recipeManager) {
        ensureConfigDirectory();

        Map<ResourceLocation, CasualSynthesizerRecipe> mergedRecipes = new LinkedHashMap<>();
        recipeManager.getAllRecipesFor(ModRecipes.CASUAL_SYNTHESIZER_TYPE.get()).stream()
                .sorted(Comparator.comparing(recipe -> recipe.getId().toString()))
                .forEach(recipe -> mergedRecipes.put(recipe.getId(), recipe));

        for (CasualSynthesizerRecipe recipe : loadConfigRecipes()) {
            mergedRecipes.put(recipe.getId(), recipe);
        }

        RECIPES.clear();
        RECIPES.addAll(mergedRecipes.values());
        CasualCopy.LOGGER.info("Loaded {} Casual Synthesizer recipes (datapack + config).", RECIPES.size());
    }

    public static synchronized void replaceWithServerRecipes(List<CasualSynthesizerRecipe> recipes) {
        RECIPES.clear();
        RECIPES.addAll(recipes);
        CasualCopy.LOGGER.info("Synced {} Casual Synthesizer recipes from server.", RECIPES.size());
    }

    public static synchronized List<CasualSynthesizerRecipe> getRecipes() {
        return Collections.unmodifiableList(new ArrayList<>(RECIPES));
    }

    public static synchronized Optional<CasualSynthesizerRecipe> findRecipe(SimpleContainer container) {
        return RECIPES.stream()
                .filter(recipe -> recipe.matches(container, null))
                .findFirst();
    }

    private static List<CasualSynthesizerRecipe> loadConfigRecipes() {
        List<CasualSynthesizerRecipe> recipes = new ArrayList<>();

        try (Stream<Path> paths = Files.list(CONFIG_RECIPE_DIR)) {
            paths.filter(path -> Files.isRegularFile(path) && path.getFileName().toString().endsWith(".json"))
                    .sorted()
                    .forEach(path -> recipes.addAll(loadConfigRecipes(path)));
        } catch (IOException exception) {
            CasualCopy.LOGGER.error("Failed to scan Casual Synthesizer config recipes in {}", CONFIG_RECIPE_DIR, exception);
        }

        return recipes;
    }

    private static List<CasualSynthesizerRecipe> loadConfigRecipes(Path path) {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            if (json.has("recipes")) {
                return loadMultiRecipeFile(path, json);
            }
            return List.of(loadConfigRecipe(path, json, 0));
        } catch (Exception exception) {
            CasualCopy.LOGGER.error("Failed to load Casual Synthesizer config recipe {}", path, exception);
            return List.of();
        }
    }

    private static List<CasualSynthesizerRecipe> loadMultiRecipeFile(Path path, JsonObject json) {
        JsonArray recipeArray = json.getAsJsonArray("recipes");
        List<CasualSynthesizerRecipe> recipes = new ArrayList<>();

        for (int index = 0; index < recipeArray.size(); index++) {
            JsonElement element = recipeArray.get(index);
            if (!element.isJsonObject()) {
                CasualCopy.LOGGER.error("Skipped Casual Synthesizer config recipe {} entry {} because it is not a JSON object.", path, index);
                continue;
            }

            try {
                recipes.add(loadConfigRecipe(path, element.getAsJsonObject(), index));
            } catch (Exception exception) {
                CasualCopy.LOGGER.error("Failed to load Casual Synthesizer config recipe {} entry {}", path, index, exception);
            }
        }

        return recipes;
    }

    private static CasualSynthesizerRecipe loadConfigRecipe(Path path, JsonObject json, int index) {
        ResourceLocation recipeId = ResourceLocation.fromNamespaceAndPath(CasualCopy.MODID, "config/" + sanitizeFileName(path.getFileName().toString()) + "_" + index);
        return ModRecipes.CASUAL_SYNTHESIZER_SERIALIZER.get().fromJson(recipeId, json);
    }

    private static void writeFileIfMissing(String fileName, String content) throws IOException {
        Path path = CONFIG_RECIPE_DIR.resolve(fileName);
        if (Files.notExists(path)) {
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                writer.write(content);
            }
        }
    }

    private static void ensureConfigDirectory() {
        try {
            Files.createDirectories(CONFIG_RECIPE_DIR);
            writeFileIfMissing(EXAMPLE_FILE_NAME, """
                    {
                      "type": "casual_copy:casual_synthesizing",
                      "input1": {
                        "item": "minecraft:copper_ingot"
                      },
                      "input2": {
                        "item": "minecraft:coal"
                      },
                      "consumable": {
                        "item": "casual_copy:ordinary_catalyst"
                      },
                      "consumable_count": 1,
                      "time": 40,
                      "result": {
                        "item": "minecraft:amethyst_shard",
                        "count": 1
                      }
                    }
                    """);
            writeFileIfMissing("example_multiple_recipes.json", """
                    {
                      "recipes": [
                        {
                          "type": "casual_copy:casual_synthesizing",
                          "input1": {
                            "item": "minecraft:iron_ingot"
                          },
                          "consumable": {
                            "item": "casual_copy:ordinary_catalyst"
                          },
                          "consumable_count": 1,
                          "time": 40,
                          "result": {
                            "item": "minecraft:gold_ingot",
                            "count": 1
                          }
                        },
                        {
                          "type": "casual_copy:casual_synthesizing",
                          "input1": {
                            "item": "minecraft:redstone"
                          },
                          "input2": {
                            "item": "minecraft:lapis_lazuli"
                          },
                          "time": 80,
                          "result": {
                            "item": "minecraft:emerald",
                            "count": 1
                          }
                        }
                      ]
                    }
                    """);
        } catch (IOException exception) {
            CasualCopy.LOGGER.error("Failed to prepare Casual Synthesizer config recipe directory {}", CONFIG_RECIPE_DIR, exception);
        }
    }

    private static String sanitizeFileName(String fileName) {
        String name = fileName.endsWith(".json") ? fileName.substring(0, fileName.length() - 5) : fileName;
        return name.toLowerCase()
                .replaceAll("[^a-z0-9_./-]", "_")
                .replace('\\', '/');
    }
}
