package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;

/** Prevents accidental hotbar selection changes while enabled. */
public final class LockSlotFeature extends Feature {
    private static int lockedSlot = -1;

    public LockSlotFeature() {
        super("Lock Slot", "Locks the currently selected hotbar slot", FeatureCategory.SETTINGS, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (lockedSlot < 0 && client.player != null) lockedSlot = client.player.getInventory().getSelectedSlot();
    }

    public static boolean blocksSlot(int requestedSlot) {
        return lockedSlot >= 0 && requestedSlot != lockedSlot;
    }

    @Override protected void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        lockedSlot = client.player == null ? -1 : client.player.getInventory().getSelectedSlot();
    }

    @Override protected void onDisable() { lockedSlot = -1; }
}
