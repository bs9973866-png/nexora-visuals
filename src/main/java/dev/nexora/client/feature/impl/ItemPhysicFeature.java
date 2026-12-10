package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Removes the vanilla vertical bob offset from dropped item rendering. */
public final class ItemPhysicFeature extends Feature {
    public ItemPhysicFeature() {
        super("Item Physic", "Keeps dropped items visually stable without changing world physics", FeatureCategory.RENDER, false);
    }
}
