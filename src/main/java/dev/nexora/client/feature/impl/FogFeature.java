package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Local NEXORA mist layers; does not alter server or vanilla weather. */
public final class FogFeature extends Feature {
    public enum Preset { SOFT, DENSE, COLD, DREAM }
    private static Preset preset = Preset.SOFT;
    public FogFeature() {
        super("Fog", "Custom layered NEXORA world mist", FeatureCategory.RENDER, false);
    }
    public static Preset getPreset() { return preset; }
    public static void cyclePreset() { preset = Preset.values()[(preset.ordinal()+1)%Preset.values().length]; }
    public static float density() {
        return switch (preset) {
            case SOFT -> 0.55f;
            case DENSE -> 1.0f;
            case COLD -> 0.72f;
            case DREAM -> 0.62f;
        };
    }
    public static int color() {
        return switch (preset) {
            case SOFT -> 0xD9E5ECF2;
            case DENSE -> 0xD5DCE5ED;
            case COLD -> 0xD9D9F0F5;
            case DREAM -> 0xD9E9E0F7;
        };
    }
}