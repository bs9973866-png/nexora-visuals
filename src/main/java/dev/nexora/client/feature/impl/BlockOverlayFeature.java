package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Shows the name and coordinates of the block under the crosshair. */
public final class BlockOverlayFeature extends Feature {
    public BlockOverlayFeature() {
        super("Block Overlay", "Displays targeted block name and coordinates", FeatureCategory.HUD, false);
    }
}
