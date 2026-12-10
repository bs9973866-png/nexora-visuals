package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Shows the stored contents of a held container item. */
public final class ShulkerPreviewFeature extends Feature {
    public ShulkerPreviewFeature() {
        super("Shulker Preview", "Previews contents of a held shulker or container item", FeatureCategory.HUD, false);
    }
}
