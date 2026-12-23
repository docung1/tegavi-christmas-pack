package com.tegavi.compat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Set;

public final class WaterFramesEntityCullingFix implements PreLaunchEntrypoint {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final String[] DEFAULT_BLOCK_ENTITY_WHITELIST = {
        "betterend:eternal_pedestal",
        "botania:falling_star",
        "botania:flame_ring",
        "botania:magic_missile",
        "create:hose_pulley",
        "create:rope_pulley",
        "minecraft:beacon"
    };

    private static final String[] WATERFRAMES_DISPLAYS = {
        "waterframes:frame",
        "waterframes:projector",
        "waterframes:tv",
        "waterframes:big_tv",
        "waterframes:tv_box"
    };

    @Override
    public void onPreLaunch() {
        Path configFile = FabricLoader.getInstance().getGameDir()
            .resolve("config")
            .resolve("entityculling.json");

        try {
            Files.createDirectories(configFile.getParent());

            boolean existed = Files.isRegularFile(configFile);
            JsonObject config;

            if (existed) {
                JsonElement parsed = JsonParser.parseString(
                    Files.readString(configFile, StandardCharsets.UTF_8)
                );
                if (!parsed.isJsonObject()) {
                    System.err.println("[Tegavi WaterFrames Fix] EntityCulling config is not a JSON object; leaving it untouched.");
                    return;
                }
                config = parsed.getAsJsonObject();
            } else {
                config = new JsonObject();
                config.addProperty("configVersion", 9);
            }

            JsonElement whitelistElement = config.get("blockEntityWhitelist");
            if (whitelistElement != null && !whitelistElement.isJsonArray()) {
                System.err.println("[Tegavi WaterFrames Fix] EntityCulling blockEntityWhitelist is not an array; leaving it untouched.");
                return;
            }

            JsonArray whitelist;
            boolean changed = false;

            if (whitelistElement == null) {
                whitelist = new JsonArray();
                for (String id : DEFAULT_BLOCK_ENTITY_WHITELIST) {
                    whitelist.add(id);
                }
                config.add("blockEntityWhitelist", whitelist);
                changed = true;
            } else {
                whitelist = whitelistElement.getAsJsonArray();
            }

            Set<String> existingIds = new HashSet<>();
            for (JsonElement element : whitelist) {
                if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
                    existingIds.add(element.getAsString());
                }
            }

            int added = 0;
            for (String id : WATERFRAMES_DISPLAYS) {
                if (existingIds.add(id)) {
                    whitelist.add(id);
                    changed = true;
                    added++;
                }
            }

            if (!changed) {
                return;
            }

            if (existed) {
                Path backup = configFile.resolveSibling("entityculling.json.before-waterframes.bak");
                if (!Files.exists(backup)) {
                    Files.copy(configFile, backup);
                }
            }

            Path temporaryFile = configFile.resolveSibling("entityculling.json.tegavi-tmp");
            Files.writeString(
                temporaryFile,
                GSON.toJson(config) + System.lineSeparator(),
                StandardCharsets.UTF_8
            );

            try {
                Files.move(
                    temporaryFile,
                    configFile,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporaryFile, configFile, StandardCopyOption.REPLACE_EXISTING);
            }

            System.out.println(
                "[Tegavi WaterFrames Fix] Added " + added
                    + " WaterFrames display type(s) to EntityCulling's block-entity whitelist."
            );
        } catch (Exception exception) {
            System.err.println("[Tegavi WaterFrames Fix] Could not update EntityCulling config; leaving gameplay settings unchanged.");
            exception.printStackTrace();
        }
    }
}
