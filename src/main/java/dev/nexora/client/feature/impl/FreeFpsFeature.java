package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;

/** Temporarily raises the client frame-rate cap and restores the prior value. */
public final class FreeFpsFeature extends Feature {
    private Integer previousLimit;

    public FreeFpsFeature() {
        super("Free FPS", "Raises the local frame-rate limit while enabled", FeatureCategory.SETTINGS, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options == null) return;
        if (previousLimit == null) previousLimit = client.options.getMaxFps().getValue();
        if (client.options.getMaxFps().getValue() < 260) client.options.getMaxFps().setValue(260);
    }

    @Override protected void onEnable() {
        previousLimit = MinecraftClient.getInstance().options.getMaxFps().getValue();
        tick();
    }

    @Override protected void onDisable() {
        if (previousLimit == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) client.options.getMaxFps().setValue(previousLimit);
        previousLimit = null;
    }
}
