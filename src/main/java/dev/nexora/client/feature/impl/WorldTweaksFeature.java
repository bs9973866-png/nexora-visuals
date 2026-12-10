package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;

/** Client-side world presentation controls. Changes only local client world properties. */
public final class WorldTweaksFeature extends Feature {
    public enum Preset { DEFAULT, DAY, SUNSET, NIGHT, MOONLIT }
    private static Preset preset = Preset.DEFAULT;
    private static long previousTime = Long.MIN_VALUE;

    public WorldTweaksFeature() {
        super("World Tweaks", "Client-side time, gamma and atmosphere controls",
                FeatureCategory.VISUALS, false);
    }

    public static Preset getPreset() { return preset; }

    public static void cyclePreset() {
        preset = Preset.values()[(preset.ordinal() + 1) % Preset.values().length];
        apply();
    }

    public static void apply() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;
        long time = switch (preset) {
            case DAY -> 1000L;
            case SUNSET -> 12000L;
            case NIGHT -> 18000L;
            case MOONLIT -> 23000L;
            default -> previousTime == Long.MIN_VALUE ? client.world.getTimeOfDay() : previousTime;
        };
        if (preset != Preset.DEFAULT) {
            if (previousTime == Long.MIN_VALUE) previousTime = client.world.getTimeOfDay();
            client.world.getLevelProperties().setTimeOfDay(time);
        } else if (previousTime != Long.MIN_VALUE) {
            client.world.getLevelProperties().setTimeOfDay(previousTime);
            previousTime = Long.MIN_VALUE;
        }
    }

    @Override protected void onEnable() { apply(); }
    @Override protected void onDisable() {
        preset = Preset.DEFAULT;
        apply();
    }
}
