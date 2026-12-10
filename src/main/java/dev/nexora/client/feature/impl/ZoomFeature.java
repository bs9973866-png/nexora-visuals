package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;

/** Reversible client-side zoom; restores the user's configured FOV on disable. */
public final class ZoomFeature extends Feature {
    private Double previousFov;

    public ZoomFeature() {
        super("Zoom", "Smoothly narrows the client field of view while enabled", FeatureCategory.VISUALS, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options == null) return;
        if (previousFov == null) previousFov = client.options.getFov().getValue().doubleValue();
        int current = client.options.getFov().getValue();
        if (current > 30) client.options.getFov().setValue(Math.max(30, current - 4));
    }

    @Override protected void onEnable() {
        previousFov = MinecraftClient.getInstance().options.getFov().getValue().doubleValue();
        tick();
    }

    @Override protected void onDisable() {
        if (previousFov == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) client.options.getFov().setValue(previousFov.intValue());
        previousFov = null;
    }
}
