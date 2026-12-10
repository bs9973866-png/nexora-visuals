package dev.nexora.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nexora.json");

    public static boolean hudEnabled = true;
    public static boolean watermarkEnabled = true;
    public static boolean islandEnabled = true;
    public static boolean showFps = true;
    public static boolean showCoordinates = false;
    public static boolean clickGuiBlur = true;
    public static boolean targetInfoEnabled = true;
    public static boolean targetEspEnabled = true;
    public static boolean weatherEnabled = false;
    public static float hudScale = 1.0f;

    private ClientConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        try {
            Data data = GSON.fromJson(Files.readString(FILE), Data.class);
            if (data == null) return;
            hudEnabled = data.hudEnabled;
            watermarkEnabled = data.watermarkEnabled;
            islandEnabled = data.islandEnabled;
            showFps = data.showFps;
            showCoordinates = data.showCoordinates;
            clickGuiBlur = data.clickGuiBlur;
            targetInfoEnabled = data.targetInfoEnabled;
            targetEspEnabled = data.targetEspEnabled;
            weatherEnabled = data.weatherEnabled;
            hudScale = Math.max(0.65f, Math.min(1.5f, data.hudScale));
        } catch (IOException | JsonParseException exception) {
            System.err.println("[NEXORA] Could not load config: " + exception.getMessage());
        }
    }

    public static void save() {
        Data data = new Data();
        data.hudEnabled = hudEnabled;
        data.watermarkEnabled = watermarkEnabled;
        data.islandEnabled = islandEnabled;
        data.showFps = showFps;
        data.showCoordinates = showCoordinates;
        data.clickGuiBlur = clickGuiBlur;
        data.targetInfoEnabled = targetInfoEnabled;
        data.targetEspEnabled = targetEspEnabled;
        data.weatherEnabled = weatherEnabled;
        data.hudScale = hudScale;
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException exception) {
            System.err.println("[NEXORA] Could not save config: " + exception.getMessage());
        }
    }

    private static final class Data {
        boolean hudEnabled = true;
        boolean watermarkEnabled = true;
        boolean islandEnabled = true;
        boolean showFps = true;
        boolean showCoordinates = false;
        boolean clickGuiBlur = true;
        boolean targetInfoEnabled = true;
        boolean targetEspEnabled = true;
        boolean weatherEnabled = false;
        float hudScale = 1.0f;
    }
}
