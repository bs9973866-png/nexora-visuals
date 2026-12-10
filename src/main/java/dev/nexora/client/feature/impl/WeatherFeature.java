package dev.nexora.client.feature.impl;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Weather is a local NEXORA simulation; vanilla world weather is never changed. */
public final class WeatherFeature extends Feature {
    public enum Weather { CLEAR, RAIN, SNOW, STORM, BLIZZARD }
    public enum Quality { PERFORMANCE, BALANCED, CINEMATIC }
    private static Weather weather = Weather.CLEAR;

    public WeatherFeature() {
        super("Weather", "NEXORA rain, snowfall, storm and blizzard simulation",
                FeatureCategory.VISUALS, ClientConfig.weatherEnabled);
    }

    public static Weather getWeather() { return weather; }

    public static void cycleWeather() {
        weather = Weather.values()[(weather.ordinal() + 1) % Weather.values().length];
    }

    public static void setWeather(Weather next) {
        weather = next == null ? Weather.CLEAR : next;
    }

    public static Quality getQuality() {
        if (ClientConfig.weatherLite && ClientConfig.particleOptimizer && ClientConfig.fpsBoost)
            return Quality.PERFORMANCE;
        if (!ClientConfig.weatherLite && !ClientConfig.particleOptimizer && !ClientConfig.fpsBoost
                && ClientConfig.particleDensity >= 120) return Quality.CINEMATIC;
        return Quality.BALANCED;
    }

    public static void cycleQuality() {
        Quality next = switch (getQuality()) {
            case PERFORMANCE -> Quality.BALANCED;
            case BALANCED -> Quality.CINEMATIC;
            case CINEMATIC -> Quality.PERFORMANCE;
        };
        switch (next) {
            case PERFORMANCE -> {
                ClientConfig.fpsBoost = true;
                ClientConfig.particleOptimizer = true;
                ClientConfig.weatherLite = true;
                ClientConfig.particleDensity = 45;
                ClientConfig.customParticles = false;
            }
            case BALANCED -> {
                ClientConfig.fpsBoost = false;
                ClientConfig.particleOptimizer = false;
                ClientConfig.weatherLite = true;
                ClientConfig.particleDensity = 85;
                ClientConfig.customParticles = true;
            }
            case CINEMATIC -> {
                ClientConfig.fpsBoost = false;
                ClientConfig.particleOptimizer = false;
                ClientConfig.weatherLite = false;
                ClientConfig.particleDensity = 150;
                ClientConfig.customParticles = true;
            }
        }
        ClientConfig.save();
    }

    @Override protected void onEnable() {
        ClientConfig.weatherEnabled = true;
        ClientConfig.save();
    }

    @Override protected void onDisable() {
        ClientConfig.weatherEnabled = false;
        weather = Weather.CLEAR;
        ClientConfig.save();
    }
}
