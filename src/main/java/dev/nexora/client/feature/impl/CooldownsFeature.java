package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles the live vanilla attack cooldown meter. */
public final class CooldownsFeature extends Feature {
    public CooldownsFeature() {
        super("Cooldowns", "Shows the current attack cooldown percentage", FeatureCategory.HUD, false);
    }
}
