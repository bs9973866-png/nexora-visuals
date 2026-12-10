package dev.nexora.client.feature.impl;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleTypes;

/** Local weather presentation. Multiplayer servers may overwrite client weather state. */
public final class WeatherFeature extends Feature {
    public enum Weather { CLEAR, RAIN, SNOW }
    private int ticks;
    private static Weather weather = Weather.CLEAR;

    public WeatherFeature() {
        super("Weather", "Local clear, rain and snowfall presets",
                FeatureCategory.VISUALS, ClientConfig.weatherEnabled);
    }

    public static Weather getWeather() { return weather; }

    public static void cycleWeather() {
        weather = Weather.values()[(weather.ordinal() + 1) % Weather.values().length];
        applyWeather();
    }

    public static void applyWeather() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;
        client.world.getLevelProperties().setRaining(weather == Weather.RAIN);
    }

    @Override protected void onEnable() {
        ClientConfig.weatherEnabled = true;
        ClientConfig.save();
        applyWeather();
    }

    @Override protected void onDisable() {
        ClientConfig.weatherEnabled = false;
        ClientConfig.save();
        weather = Weather.CLEAR;
        applyWeather();
    }

    public void tick() {
        if (!isEnabled() || weather != Weather.SNOW || ++ticks % 3 != 0) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;
        var player = client.player;
        for (int i = 0; i < 3; i++) {
            double x = player.getX() + (client.world.random.nextDouble() - 0.5) * 18.0;
            double y = player.getY() + 5.0 + client.world.random.nextDouble() * 8.0;
            double z = player.getZ() + (client.world.random.nextDouble() - 0.5) * 18.0;
            client.particleManager.addParticle(ParticleTypes.SNOWFLAKE, x, y, z,
                    (client.world.random.nextDouble() - 0.5) * 0.015, -0.025,
                    (client.world.random.nextDouble() - 0.5) * 0.015);
        }
    }
}
