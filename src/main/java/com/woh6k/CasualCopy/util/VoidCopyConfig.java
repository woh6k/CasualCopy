package com.woh6k.CasualCopy.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.woh6k.CasualCopy.CasualCopy;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class VoidCopyConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path COPY_CONFIG_DIR = FMLPaths.CONFIGDIR.get().resolve("CasualCopy").resolve("copy");
    private static final Path MODE_FILE = COPY_CONFIG_DIR.resolve("copy_mode.json");
    private static final Path BLACKLIST_FILE = COPY_CONFIG_DIR.resolve("blacklist.json");
    private static final String DEFAULT_BLACKLIST_ENTRY = CasualCopy.MODID + ":void_copy_matrix";

    private static CopyMode copyMode = CopyMode.SAFE;
    private static Set<ResourceLocation> blacklist = Set.of();
    private static boolean loaded;

    private VoidCopyConfig() {
    }

    public static void ensureLoaded() {
        if (!loaded) {
            reload();
        }
    }

    public static void reload() {
        try {
            createDefaults();
            copyMode = readMode();
            blacklist = readBlacklist();
            loaded = true;
        } catch (IOException exception) {
            CasualCopy.LOGGER.error("Failed to load void copy config.", exception);
            copyMode = CopyMode.SAFE;
            ResourceLocation defaultEntry = ResourceLocation.tryParse(DEFAULT_BLACKLIST_ENTRY);
            blacklist = defaultEntry == null ? Set.of() : Set.of(defaultEntry);
            loaded = true;
        }
    }

    public static boolean isFreeMode() {
        ensureLoaded();
        return copyMode == CopyMode.FREE;
    }

    public static boolean isBlacklisted(ResourceLocation itemId) {
        ensureLoaded();
        return blacklist.contains(itemId);
    }

    private static void createDefaults() throws IOException {
        Files.createDirectories(COPY_CONFIG_DIR);

        if (Files.notExists(MODE_FILE)) {
            JsonObject mode = new JsonObject();
            mode.addProperty("mode", "safe");
            mode.addProperty("comment", "Use \"safe\" to block container BlockEntity items, or \"free\" to allow all non-blacklisted items.");
            Files.writeString(MODE_FILE, GSON.toJson(mode), StandardCharsets.UTF_8);
        }

        if (Files.notExists(BLACKLIST_FILE)) {
            JsonObject blacklistObject = new JsonObject();
            JsonArray items = new JsonArray();
            items.add(DEFAULT_BLACKLIST_ENTRY);
            blacklistObject.add("items", items);
            blacklistObject.addProperty("comment", "Items in this list cannot be copied by the Void Copy Matrix.");
            Files.writeString(BLACKLIST_FILE, GSON.toJson(blacklistObject), StandardCharsets.UTF_8);
        }
    }

    private static CopyMode readMode() throws IOException {
        try (Reader reader = Files.newBufferedReader(MODE_FILE, StandardCharsets.UTF_8)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            String mode = json.has("mode") ? json.get("mode").getAsString().toLowerCase(Locale.ROOT) : "safe";
            return "free".equals(mode) ? CopyMode.FREE : CopyMode.SAFE;
        }
    }

    private static Set<ResourceLocation> readBlacklist() throws IOException {
        Set<ResourceLocation> result = new HashSet<>();
        try (Reader reader = Files.newBufferedReader(BLACKLIST_FILE, StandardCharsets.UTF_8)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            if (!json.has("items") || !json.get("items").isJsonArray()) {
                return Set.copyOf(result);
            }

            for (JsonElement element : json.getAsJsonArray("items")) {
                if (!element.isJsonPrimitive()) {
                    continue;
                }

                ResourceLocation itemId = ResourceLocation.tryParse(element.getAsString());
                if (itemId != null) {
                    result.add(itemId);
                }
            }
        }
        return Set.copyOf(result);
    }

    private enum CopyMode {
        SAFE,
        FREE
    }
}
