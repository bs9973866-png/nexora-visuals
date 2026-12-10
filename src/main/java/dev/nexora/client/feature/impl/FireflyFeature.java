package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import dev.nexora.client.render.NexoraParticleSystem;

/** Adds sparse violet ambient particles around the local player. */
public final class FireflyFeature extends Feature {
    private int clock;

    public FireflyFeature() {
        super("Firefly", "Spawns subtle floating violet fireflies around you", FeatureCategory.RENDER, false);
    }

    public void tick() {
        if (++clock >= 8) {
            clock = 0;
            NexoraParticleSystem.fireflyPulse();
        }
    }

    @Override protected void onDisable() { clock = 0; }
}
