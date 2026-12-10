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

    public static boolean hudEnabled = true, watermarkEnabled = true, islandEnabled = true;
    public static boolean showFps = true, showCoordinates = false, clickGuiBlur = true;
    public static boolean targetInfoEnabled = true, targetEspEnabled = true, weatherEnabled = false;
    public static float hudScale = 1.0f, hudOpacity = 0.88f;
    public static int hudX = 0, hudY = 0;
    public static int hudAccent = 0xFFB7A5FF;

    private ClientConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) { save(); return; }
        try {
            Data d = GSON.fromJson(Files.readString(FILE), Data.class);
            if (d == null) return;
            hudEnabled=d.hudEnabled; watermarkEnabled=d.watermarkEnabled; islandEnabled=d.islandEnabled;
            showFps=d.showFps; showCoordinates=d.showCoordinates; clickGuiBlur=d.clickGuiBlur;
            targetInfoEnabled=d.targetInfoEnabled; targetEspEnabled=d.targetEspEnabled; weatherEnabled=d.weatherEnabled;
            hudScale=clamp(d.hudScale,0.65f,1.6f); hudOpacity=clamp(d.hudOpacity,0.15f,1.0f);
            hudX=d.hudX; hudY=d.hudY; hudAccent=d.hudAccent;
        } catch (IOException | JsonParseException e) {
            System.err.println("[NEXORA] Could not load config: " + e.getMessage());
        }
    }

    public static void save() {
        Data d=new Data();
        d.hudEnabled=hudEnabled; d.watermarkEnabled=watermarkEnabled; d.islandEnabled=islandEnabled;
        d.showFps=showFps; d.showCoordinates=showCoordinates; d.clickGuiBlur=clickGuiBlur;
        d.targetInfoEnabled=targetInfoEnabled; d.targetEspEnabled=targetEspEnabled; d.weatherEnabled=weatherEnabled;
        d.hudScale=hudScale; d.hudOpacity=hudOpacity; d.hudX=hudX; d.hudY=hudY; d.hudAccent=hudAccent;
        try { Files.createDirectories(FILE.getParent()); Files.writeString(FILE,GSON.toJson(d)); }
        catch(IOException e) { System.err.println("[NEXORA] Could not save config: "+e.getMessage()); }
    }

    private static float clamp(float v,float min,float max) { return Math.max(min,Math.min(max,v)); }
    private static final class Data {
        boolean hudEnabled=true, watermarkEnabled=true, islandEnabled=true, showFps=true;
        boolean showCoordinates=false, clickGuiBlur=true, targetInfoEnabled=true, targetEspEnabled=true, weatherEnabled=false;
        float hudScale=1.0f, hudOpacity=0.88f;
        int hudX=0,hudY=0,hudAccent=0xFFB7A5FF;
    }
}