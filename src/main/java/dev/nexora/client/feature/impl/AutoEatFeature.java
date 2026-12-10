package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.util.Hand;

/** Starts normal vanilla item use when the player is hungry and already holding food. */
public final class AutoEatFeature extends Feature {
    public AutoEatFeature() {
        super("Auto Eat", "Uses held food automatically when hunger is low", FeatureCategory.SETTINGS, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.interactionManager == null
                || client.currentScreen != null || client.player.isUsingItem()
                || client.player.getHungerManager().getFoodLevel() >= 18) return;

        if (client.player.getMainHandStack().get(DataComponentTypes.FOOD) != null) {
            client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
        } else if (client.player.getOffHandStack().get(DataComponentTypes.FOOD) != null) {
            client.interactionManager.interactItem(client.player, Hand.OFF_HAND);
        }
    }
}
