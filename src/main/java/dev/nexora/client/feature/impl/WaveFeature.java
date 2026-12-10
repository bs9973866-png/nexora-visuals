package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import dev.nexora.client.render.NexoraParticleSystem;

/** Adds a subtle expanding ground ring at regular intervals. */
public final class WaveFeature extends Feature {
    private int clock;
    public WaveFeature() {
        super("Wave", "Creates a periodic expanding wave around your feet", FeatureCategory.RENDER, false);
    }
    public void tick() {
        if (++clock >= 24) { clock = 0; NexoraParticleSystem.ambientWave(); }
    }
    @Override protected void onDisable() { clock = 0; }
}
