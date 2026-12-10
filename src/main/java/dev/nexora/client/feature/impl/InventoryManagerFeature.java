package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Toggles a compact inventory capacity and offhand status panel. */
public final class InventoryManagerFeature extends Feature {
    public InventoryManagerFeature() {
        super("Inventory Manager", "Shows inventory stack count, free slots and offhand item", FeatureCategory.HUD, false);
    }
}
