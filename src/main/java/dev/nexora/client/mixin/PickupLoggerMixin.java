package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.hud.NexoraToast;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Logs only pickup events for the local client player. */
@Mixin(LivingEntity.class)
public abstract class PickupLoggerMixin {
    @Inject(method = "sendPickup", at = @At("HEAD"))
    private void nexra$logPickup(Entity item, int count, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if ((Object)this != client.player
                || !FeatureManager.find("Pickup Logger").map(Feature::isEnabled).orElse(false)
                || !(item instanceof ItemEntity itemEntity)) return;
        NexoraToast.show("NEXRA · PICKUP", itemEntity.getStack().getName().getString() + " ×" + count);
    }
}
