package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;

/** Temporarily overrides one vanilla visual accessibility option and restores it. */
public final class NoDarknessFeature extends Feature {
    private Double previous;

    public NoDarknessFeature() {
        super("No Darkness", "Disables the darkness effect scale", FeatureCategory.RENDER, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options == null) return;
        if (previous == null) previous = client.options.getDarknessEffectScale().getValue();
        if (client.options.getDarknessEffectScale().getValue() > 0.0) client.options.getDarknessEffectScale().setValue(0.0);
    }

    @Override protected void onEnable() {
        previous = MinecraftClient.getInstance().options.getDarknessEffectScale().getValue();
        tick();
    }

    @Override protected void onDisable() {
        if (previous == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) client.options.getDarknessEffectScale().setValue(previous);
        previous = null;
    }
}
