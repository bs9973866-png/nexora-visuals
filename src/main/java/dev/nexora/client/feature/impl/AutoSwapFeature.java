package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;

/** Selects the fastest suitable tool already present in the hotbar while mining. */
public final class AutoSwapFeature extends Feature {
    public AutoSwapFeature() {
        super("Auto Swap", "Chooses the best hotbar tool for the block being mined", FeatureCategory.SETTINGS, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.options == null
                || client.currentScreen != null || !client.options.attackKey.isPressed()
                || !(client.crosshairTarget instanceof BlockHitResult hit)) return;

        var state = client.world.getBlockState(hit.getBlockPos());
        var inventory = client.player.getInventory();
        int selected = inventory.getSelectedSlot();
        float bestSpeed = inventory.getStack(selected).getMiningSpeedMultiplier(state);
        int bestSlot = selected;

        for (int slot = 0; slot < 9; slot++) {
            var stack = inventory.getStack(slot);
            if (stack.isEmpty()) continue;
            float speed = stack.getMiningSpeedMultiplier(state);
            if (speed > bestSpeed + 0.05f) {
                bestSpeed = speed;
                bestSlot = slot;
            }
        }

        if (bestSlot != selected) inventory.setSelectedSlot(bestSlot);
    }
}
