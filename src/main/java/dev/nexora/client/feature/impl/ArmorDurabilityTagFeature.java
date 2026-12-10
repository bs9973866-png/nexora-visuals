package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles per-piece armor durability percentages in the NEXRA HUD. */
public final class ArmorDurabilityTagFeature extends Feature {
    public ArmorDurabilityTagFeature() {
        super("Armor Durability Tag", "Shows remaining durability for each equipped armor piece", FeatureCategory.HUD, false);
    }
}
