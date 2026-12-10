package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** First-person hand/item transform settings consumed by the renderer mixin. */
public final class ViewModelFeature extends Feature {
    public enum Preset { DEFAULT, COMPACT, LOW, WIDE }
    public static boolean active;
    public static float offsetX = 0.0f;
    public static float offsetY = 0.0f;
    public static float offsetZ = 0.0f;
    public static float scale = 1.0f;
    private static Preset preset = Preset.DEFAULT;

    public ViewModelFeature() {
        super("View Model", "First-person item position and scale",
                FeatureCategory.RENDER, false);
    }

    public static Preset getPreset() { return preset; }

    public static void cyclePreset() {
        preset = Preset.values()[(preset.ordinal() + 1) % Preset.values().length];
        switch (preset) {
            case DEFAULT -> resetValues();
            case COMPACT -> { offsetX = 0.04f; offsetY = -0.03f; offsetZ = -0.04f; scale = 0.88f; }
            case LOW -> { offsetX = 0.02f; offsetY = -0.10f; offsetZ = -0.02f; scale = 0.96f; }
            case WIDE -> { offsetX = 0.10f; offsetY = 0.01f; offsetZ = 0.02f; scale = 1.08f; }
        }
    }

    @Override protected void onEnable() { active = true; }
    @Override protected void onDisable() { active = false; }

    public static void reset() {
        preset = Preset.DEFAULT;
        resetValues();
    }

    private static void resetValues() {
        offsetX = 0.0f; offsetY = 0.0f; offsetZ = 0.0f; scale = 1.0f;
    }
}
