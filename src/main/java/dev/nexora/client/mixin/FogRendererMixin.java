package dev.nexora.client.mixin;

import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.feature.impl.FogFeature;
import net.minecraft.client.render.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies NEXORA fog to the actual world fog uniform and distance ranges. */
@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    private static boolean nexora$fogEnabled() {
        return FeatureManager.find("Fog").map(feature -> feature.isEnabled()).orElse(false);
    }

    private static float nexora$startScale() {
        return switch (FogFeature.getPreset()) {
            case SOFT -> 0.55f;
            case DENSE -> 0.30f;
            case COLD -> 0.40f;
            case DREAM -> 0.43f;
        };
    }

    private static float nexora$endScale() {
        return switch (FogFeature.getPreset()) {
            case SOFT -> 0.88f;
            case DENSE -> 0.54f;
            case COLD -> 0.70f;
            case DREAM -> 0.76f;
        };
    }

    @Inject(
            method = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V",
            at = @At("HEAD")
    )
    private void nexora$colorWorldFog(java.nio.ByteBuffer buffer, int bufPos, Vector4f fogColor,
                                      float environmentalStart, float environmentalEnd,
                                      float renderDistanceStart, float renderDistanceEnd,
                                      float skyEnd, float cloudEnd, CallbackInfo ci) {
        if (!nexora$fogEnabled()) return;
        int rgb = FogFeature.color();
        float red = ((rgb >> 16) & 255) / 255.0f;
        float green = ((rgb >> 8) & 255) / 255.0f;
        float blue = (rgb & 255) / 255.0f;
        fogColor.set(fogColor.x * 0.18f + red * 0.82f,
                fogColor.y * 0.18f + green * 0.82f,
                fogColor.z * 0.18f + blue * 0.82f, 1.0f);
    }

    @ModifyVariable(
            method = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 2
    )
    private float nexora$shortenFogStart(float original) {
        return nexora$fogEnabled() ? original * nexora$startScale() : original;
    }

    @ModifyVariable(
            method = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 3
    )
    private float nexora$shortenFogEnd(float original) {
        return nexora$fogEnabled() ? Math.max(12.0f, original * nexora$endScale()) : original;
    }

    @ModifyVariable(
            method = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 4
    )
    private float nexora$shortenSkyFog(float original) {
        return nexora$fogEnabled() ? Math.max(12.0f, original * nexora$endScale()) : original;
    }

    @ModifyVariable(
            method = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 5
    )
    private float nexora$shortenCloudFog(float original) {
        return nexora$fogEnabled() ? Math.max(12.0f, original * nexora$endScale()) : original;
    }
}
