package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import dev.nexora.client.hud.NexoraToast;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.EquipmentSlot;

/** Warns once when an equipped armor piece crosses durability thresholds. */
public final class ArmorNotifierFeature extends Feature {
    private final int[] lastStage = {-1, -1, -1, -1};

    public ArmorNotifierFeature() {
        super("Armor Notifier", "Notifies when equipped armor becomes critically worn", FeatureCategory.HUD, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        EquipmentSlot[] armorSlots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int slot = 0; slot < armorSlots.length; slot++) {
            ItemStack stack = client.player.getEquippedStack(armorSlots[slot]);
            if (stack.isEmpty() || !stack.isDamageable()) {
                lastStage[slot] = -1;
                continue;
            }
            int remaining = Math.max(0, Math.round(100f * (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage()));
            int stage = remaining <= 5 ? 3 : remaining <= 10 ? 2 : remaining <= 25 ? 1 : 0;
            if (stage > 0 && stage > lastStage[slot]) {
                String level = stage == 3 ? "КРИТИЧЕСКИЙ ИЗНОС" : stage == 2 ? "ОСТАЛОСЬ МАЛО ПРОЧНОСТИ" : "ИЗНОС БРОНИ";
                NexoraToast.show("NEXRA · БРОНЯ", stack.getName().getString() + " · " + remaining + "% · " + level);
            }
            lastStage[slot] = stage;
        }
    }

    @Override protected void onDisable() {
        java.util.Arrays.fill(lastStage, -1);
    }
}
