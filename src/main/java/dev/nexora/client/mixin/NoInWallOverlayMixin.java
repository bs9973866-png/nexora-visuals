package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Removes only the screen-space in-wall texture. */
@Mixin(InGameOverlayRenderer.class)
public abstract class NoInWallOverlayMixin {
    @Inject(method = "renderInWallOverlay", at = @At("HEAD"), cancellable = true)
    private static void nexra$hideInWallOverlay(CallbackInfo ci) {
        if (FeatureManager.find("No In-Wall Overlay").map(Feature::isEnabled).orElse(false)) ci.cancel();
    }
}
