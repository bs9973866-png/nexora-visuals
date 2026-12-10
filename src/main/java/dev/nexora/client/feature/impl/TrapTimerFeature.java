package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

/** Measures how long the local player remains enclosed by nearby solid blocks. */
public final class TrapTimerFeature extends Feature {
    private static int trappedTicks;

    public TrapTimerFeature() {
        super("Trap Timer", "Shows how long you have been enclosed by nearby blocks", FeatureCategory.HUD, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) { trappedTicks = 0; return; }
        BlockPos origin = client.player.getBlockPos();
        int feet = 0;
        int head = 0;
        int[][] sides = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] side : sides) {
            BlockPos feetPos = origin.add(side[0], 0, side[1]);
            BlockPos headPos = feetPos.up();
            if (!client.world.getBlockState(feetPos).getCollisionShape(client.world, feetPos).isEmpty()) feet++;
            if (!client.world.getBlockState(headPos).getCollisionShape(client.world, headPos).isEmpty()) head++;
        }
        if (feet >= 3 && head >= 2) trappedTicks++;
        else trappedTicks = 0;
    }

    public static int getTrappedTicks() { return trappedTicks; }

    @Override protected void onDisable() { trappedTicks = 0; }
}
