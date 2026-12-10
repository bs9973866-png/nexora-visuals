package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;

/** Client-side sprint assist. It never sends synthetic movement packets. */
public final class AutoSprintFeature extends Feature {
    public AutoSprintFeature() {
        super("Auto Sprint", "Automatically sprint while moving on safe, eligible ground", FeatureCategory.SETTINGS, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        var player = client.player;
        boolean moving = player.getVelocity().horizontalLengthSquared() > 1.0E-4;
        boolean eligible = moving
                && player.isOnGround()
                && !player.isSneaking()
                && !player.isSubmergedInWater()
                && player.getHungerManager().getFoodLevel() > 6;
        player.setSprinting(eligible);
    }

    @Override
    protected void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) client.player.setSprinting(false);
    }
}
