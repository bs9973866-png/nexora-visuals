package dev.nexora.client.feature.impl;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

public final class HudFeature extends Feature {
    public HudFeature() {
        super("HUD", "Minimal NEXORA status overlay", FeatureCategory.HUD, ClientConfig.hudEnabled);
    }
    @Override protected void onEnable() { ClientConfig.hudEnabled = true; ClientConfig.save(); }
    @Override protected void onDisable() { ClientConfig.hudEnabled = false; ClientConfig.save(); }
}
