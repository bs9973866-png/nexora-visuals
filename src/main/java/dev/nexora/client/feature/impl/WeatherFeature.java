package dev.nexora.client.feature.impl;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Weather is a local NEXORA simulation; vanilla world weather is never changed. */
public final class WeatherFeature extends Feature {
    public enum Weather { CLEAR, RAIN, SNOW, STORM, BLIZZARD }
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
