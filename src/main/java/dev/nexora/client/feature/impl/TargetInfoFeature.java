package dev.nexora.client.feature.impl;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;

public final class TargetInfoFeature extends Feature {
    public TargetInfoFeature() {
        super("Target Info", "Compact information for the current crosshair target", ClientConfig.targetInfoEnabled);
    }

    @Override
    protected void onEnable() { ClientConfig.targetInfoEnabled = true; ClientConfig.save(); }

    @Override
    protected void onDisable() { ClientConfig.targetInfoEnabled = false; ClientConfig.save(); }
}
