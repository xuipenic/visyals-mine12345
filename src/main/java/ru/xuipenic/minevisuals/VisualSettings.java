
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
    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir().resolve("mine-visuals-100.json");

    public static boolean showFps = true;
    public static boolean showCoordinates = true;
    public static boolean showClock = false;

    public static boolean showHealth = true;
    public static boolean showArmor = true;
    public static boolean showHunger = true;
    public static boolean showExperience = true;
    public static boolean showDirection = true;
    public static boolean showBiome = true;
    public static boolean showWeather = true;
    public static boolean showWorldTime = true;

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

            showHealth = getBoolean(json, "showHealth", true);
            showArmor = getBoolean(json, "showArmor", true);
            showHunger = getBoolean(json, "showHunger", true);
            showExperience = getBoolean(json, "showExperience", true);
            showDirection = getBoolean(json, "showDirection", true);
            showBiome = getBoolean(json, "showBiome", true);
            showWeather = getBoolean(json, "showWeather", true);
            showWorldTime = getBoolean(json, "showWorldTime", true);

        } catch (Exception exception) {
            System.err.println("[MINE VISUALS] Settings load error: "
                    + exception.getMessage());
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

        json.addProperty("showHealth", showHealth);
        json.addProperty("showArmor", showArmor);
        json.addProperty("showHunger", showHunger);
        json.addProperty("showExperience", showExperience);
        json.addProperty("showDirection", showDirection);
        json.addProperty("showBiome", showBiome);
        json.addProperty("showWeather", showWeather);
        json.addProperty("showWorldTime", showWorldTime);

        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(json));
        } catch (IOException exception) {
            System.err.println("[MINE VISUALS] Settings save error: "
                    + exception.getMessage());
        }
    }
}
