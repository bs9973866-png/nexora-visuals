package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import dev.nexora.client.hud.NexoraToast;
import net.minecraft.client.MinecraftClient;
import java.util.HashSet;
import java.util.Set;

/** Warns once when a finite-duration potion effect has 30 seconds left. */
public final class EffectRemindFeature extends Feature {
    private final Set<String> notified = new HashSet<>();

    public EffectRemindFeature() {
        super("Effect Remind", "Notifies once when an active effect is about to expire", FeatureCategory.HUD, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        Set<String> active = new HashSet<>();
        for (var effect : client.player.getStatusEffects()) {
            int ticks = effect.getDuration();
            if (ticks < 0) continue;
            String name = effect.getEffectType().value().getName().getString();
            active.add(name);
            if (ticks <= 600 && notified.add(name)) {
                NexoraToast.show("NEXRA · EFFECT", name + " · осталось меньше 30 секунд");
            }
        }
        notified.retainAll(active);
    }

    @Override protected void onDisable() { notified.clear(); }
}
