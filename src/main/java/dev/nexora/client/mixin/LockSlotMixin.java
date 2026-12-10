package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.feature.impl.LockSlotFeature;
import net.minecraft.entity.player.PlayerInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Blocks local hotbar changes while the Lock Slot module is active. */
@Mixin(PlayerInventory.class)
public abstract class LockSlotMixin {
    @Inject(method = "setSelectedSlot", at = @At("HEAD"), cancellable = true)
    private void nexra$lockSelectedSlot(int slot, CallbackInfo ci) {
        if (FeatureManager.find("Lock Slot").map(Feature::isEnabled).orElse(false)
                && LockSlotFeature.blocksSlot(slot)) ci.cancel();
    }
}
