package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;

/** Temporarily disables the vanilla vignette and restores the user's setting. */
public final class NoVignetteFeature extends Feature {
    private Boolean previous;

    public NoVignetteFeature() {
        super("No Vignette", "Disables the screen-edge vignette while enabled", FeatureCategory.RENDER, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options == null) return;
        if (previous == null) previous = client.options.getVignette().getValue();
        if (client.options.getVignette().getValue()) client.options.getVignette().setValue(false);
    }

    @Override protected void onEnable() {
        previous = MinecraftClient.getInstance().options.getVignette().getValue();
        tick();
    }

    @Override protected void onDisable() {
        if (previous == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) client.options.getVignette().setValue(previous);
        previous = null;
    }
}
