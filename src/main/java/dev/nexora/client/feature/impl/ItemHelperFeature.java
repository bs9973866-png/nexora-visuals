package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles held-item information in the NEXRA HUD. */
public final class ItemHelperFeature extends Feature {
    public ItemHelperFeature() {
        super("Item Helper", "Shows held-item name, stack count and durability", FeatureCategory.HUD, false);
    }
}
