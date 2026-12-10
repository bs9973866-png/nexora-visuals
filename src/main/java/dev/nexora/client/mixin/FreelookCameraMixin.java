package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.feature.impl.FreelookFeature;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/** Applies independent freelook angles to the render camera only. */
@Mixin(Camera.class)
public abstract class FreelookCameraMixin {
    @ModifyArgs(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"))
    private void nexra$applyFreelook(Args args) {
        if (!FeatureManager.find("Freelook").map(Feature::isEnabled).orElse(false)
                || !FreelookFeature.isActive()) return;
        args.set(0, FreelookFeature.getCameraYaw());
        args.set(1, FreelookFeature.getCameraPitch());
    }
}
