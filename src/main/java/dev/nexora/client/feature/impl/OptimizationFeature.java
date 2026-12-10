package dev.nexora.client.feature.impl;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Real NEXORA-side performance controls; each option changes the corresponding renderer budget. */
public final class OptimizationFeature extends Feature {
    public enum Mode { FPS, PARTICLES, ESP, WEATHER, HUD }
    private final Mode mode;

    public OptimizationFeature(String name, String description, Mode mode) {
        super(name, description, FeatureCategory.SETTINGS, switch (mode) {
            case FPS -> ClientConfig.fpsBoost;
            case PARTICLES -> ClientConfig.particleOptimizer;
            case ESP -> ClientConfig.espOptimizer;
            case WEATHER -> ClientConfig.weatherLite;
            case HUD -> ClientConfig.hudMotionReduction;
        });
        this.mode = mode;
    }

    @Override protected void onEnable() { set(true); }
    @Override protected void onDisable() { set(false); }

    private void set(boolean value) {
        switch (mode) {
            case FPS -> ClientConfig.fpsBoost = value;
            case PARTICLES -> ClientConfig.particleOptimizer = value;
            case ESP -> ClientConfig.espOptimizer = value;
            case WEATHER -> ClientConfig.weatherLite = value;
            case HUD -> ClientConfig.hudMotionReduction = value;
        }
        ClientConfig.save();
    }
}
