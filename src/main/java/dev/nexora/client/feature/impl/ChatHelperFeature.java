package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;

/** Enables NEXRA local chat utility commands. */
public final class ChatHelperFeature extends Feature {
    public ChatHelperFeature() {
        super("Chat Helper", "Enables local coordinate and dimension utility commands", FeatureCategory.SETTINGS, false);
    }
}
