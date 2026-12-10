package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;

/** Temporarily overrides one vanilla visual accessibility option and restores it. */
public final class NoNauseaFeature extends Feature {
    private Double previous;

    public NoNauseaFeature() {
        super("No Nausea", "Disables nausea and screen distortion effects", FeatureCategory.RENDER, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options == null) return;
        if (previous == null) previous = client.options.getDistortionEffectScale().getValue();
        if (client.options.getDistortionEffectScale().getValue() > 0.0) client.options.getDistortionEffectScale().setValue(0.0);
    }

    @Override protected void onEnable() {
        previous = MinecraftClient.getInstance().options.getDistortionEffectScale().getValue();
        tick();
    }

    @Override protected void onDisable() {
        if (previous == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) client.options.getDistortionEffectScale().setValue(previous);
        previous = null;
    }
}
