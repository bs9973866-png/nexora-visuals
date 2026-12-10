package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;

/** Temporarily overrides one vanilla visual accessibility option and restores it. */
public final class NoFovEffectFeature extends Feature {
    private Double previous;

    public NoFovEffectFeature() {
        super("No FOV Effect", "Disables gameplay FOV modifiers", FeatureCategory.RENDER, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options == null) return;
        if (previous == null) previous = client.options.getFovEffectScale().getValue();
        if (client.options.getFovEffectScale().getValue() > 0.0) client.options.getFovEffectScale().setValue(0.0);
    }

    @Override protected void onEnable() {
        previous = MinecraftClient.getInstance().options.getFovEffectScale().getValue();
        tick();
    }

    @Override protected void onDisable() {
        if (previous == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) client.options.getFovEffectScale().setValue(previous);
        previous = null;
    }
}
