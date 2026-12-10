package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Suppresses only the local tab-list rendering. */
@Mixin(InGameHud.class)
public abstract class NoPlayerListMixin {
    @Inject(method = "renderPlayerList", at = @At("HEAD"), cancellable = true)
    private void nexra$hidePlayerList(CallbackInfo ci) {
        if (FeatureManager.find("No Player List").map(Feature::isEnabled).orElse(false)) ci.cancel();
    }
}
