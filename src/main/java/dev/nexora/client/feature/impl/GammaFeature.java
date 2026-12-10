package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;

/** Client-side gamma boost with restoration of the user's original setting. */
public final class GammaFeature extends Feature {
    private Double previousGamma;

    public GammaFeature() {
        super("Gamma", "Temporarily raises client brightness while enabled", FeatureCategory.VISUALS, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options == null) return;
        if (previousGamma == null) previousGamma = client.options.getGamma().getValue();
        if (client.options.getGamma().getValue() < 1.0D) {
            client.options.getGamma().setValue(1.0D);
        }
    }

    @Override
    protected void onEnable() {
        previousGamma = MinecraftClient.getInstance().options.getGamma().getValue();
        tick();
    }

    @Override
    protected void onDisable() {
        if (previousGamma != null) {
            MinecraftClient.getInstance().options.getGamma().setValue(previousGamma);
            previousGamma = null;
        }
    }
}
