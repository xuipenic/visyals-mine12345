package ru.xuipenic.minevisuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class VisualSettings {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mine-visuals-100.json");

    public static boolean showFps = true;
    public static boolean showCoordinates = true;
    public static boolean showClock = false;

    private VisualSettings() {}

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        try {
            JsonObject json = GSON.fromJson(Files.readString(FILE), JsonObject.class);
            if (json == null) return;
            showFps = getBoolean(json, "showFps", true);
            showCoordinates = getBoolean(json, "showCoordinates", true);
            showClock = getBoolean(json, "showClock", false);
        } catch (Exception exception) {
            System.err.println("[MINE VISUALS] Could not load settings: " + exception.getMessage());
        }
    }

    private static boolean getBoolean(JsonObject json, String key, boolean fallback) {
        return json.has(key) ? json.get(key).getAsBoolean() : fallback;
    }

    public static void save() {
        JsonObject json = new JsonObject();
        json.addProperty("showFps", showFps);
        json.addProperty("showCoordinates", showCoordinates);
        json.addProperty("showClock", showClock);
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(json));
        } catch (IOException exception) {
            System.err.println("[MINE VISUALS] Could not save settings: " + exception.getMessage());
        }
    }
}
