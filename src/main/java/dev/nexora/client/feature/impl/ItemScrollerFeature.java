package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Enables explicit Shift + scroll quick-move inventory transfers. */
public final class ItemScrollerFeature extends Feature {
    public ItemScrollerFeature() {
        super("Item Scroller", "Quick-moves the hovered inventory stack with Shift + mouse wheel", FeatureCategory.SETTINGS, false);
    }
}
