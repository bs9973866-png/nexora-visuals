package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import dev.nexora.client.render.NexoraParticleSystem;

/** Adds sparse floating 3D accent cubes around the local player. */
public final class CubesFeature extends Feature {
    private int clock;
    public CubesFeature() {
        super("Cubes", "Spawns floating violet 3D cubes around you", FeatureCategory.RENDER, false);
    }
    public void tick() {
        if (++clock >= 7) { clock = 0; NexoraParticleSystem.cubePulse(); }
    }
    @Override protected void onDisable() { clock = 0; }
}
