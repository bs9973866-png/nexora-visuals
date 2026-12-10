package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Removes only the screen-space portal overlay. */
@Mixin(InGameHud.class)
public abstract class NoPortalOverlayMixin {
    @Inject(method = "renderPortalOverlay", at = @At("HEAD"), cancellable = true)
    private void nexra$hidePortalOverlay(CallbackInfo ci) {
        if (FeatureManager.find("No Portal Overlay").map(Feature::isEnabled).orElse(false)) ci.cancel();
    }
}
