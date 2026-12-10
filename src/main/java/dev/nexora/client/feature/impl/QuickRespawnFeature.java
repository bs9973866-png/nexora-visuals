package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;

/** Sends one normal vanilla respawn request while the death screen is open. */
public final class QuickRespawnFeature extends Feature {
    private boolean requested;

    public QuickRespawnFeature() {
        super("Quick Respawn", "Automatically requests respawn from the death screen", FeatureCategory.SETTINGS, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !client.player.isDead()) {
            requested = false;
            return;
        }
        if (!requested && client.currentScreen instanceof DeathScreen) {
            requested = true;
            client.player.requestRespawn();
        }
    }

    @Override protected void onDisable() { requested = false; }
}
