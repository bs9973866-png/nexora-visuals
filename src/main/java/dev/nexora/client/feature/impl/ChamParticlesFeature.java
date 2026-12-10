package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import dev.nexora.client.render.NexoraParticleSystem;

/** Ambient accents rendered by NEXORA's own HUD particle layer. */
public final class ChamParticlesFeature extends Feature {
    private int ticks;
    public ChamParticlesFeature() {
        super("ChamParticles", "NEXORA ambient particle accents", FeatureCategory.VISUALS, false);
    }
    public void tick() {
        if (!isEnabled() || ++ticks % 8 != 0) return;
        NexoraParticleSystem.ambientAccent();
    }
}
