package dev.nexora.client.mixin;

import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.feature.impl.FogFeature;
import net.minecraft.client.render.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/** Applies NEXORA fog to the actual world fog uniform, not world-space decals. */
@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @ModifyArgs(
            method = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V",
            at = @At("HEAD")
    )
    private void nexora$applyWorldFog(Args args) {
        if (!FeatureManager.find("Fog").map(feature -> feature.isEnabled()).orElse(false)) return;

        int rgb = FogFeature.color();
        float red = ((rgb >> 16) & 255) / 255.0f;
        float green = ((rgb >> 8) & 255) / 255.0f;
        float blue = (rgb & 255) / 255.0f;
        Vector4f color = (Vector4f) args.get(2);
        color.set(color.x * 0.18f + red * 0.82f,
                color.y * 0.18f + green * 0.82f,
                color.z * 0.18f + blue * 0.82f, 1.0f);

        int viewDistanceChunks = Math.max(2, (Integer) args.get(1));
        float vanillaEnd = (Float) args.get(6);
        float presetScale = switch (FogFeature.getPreset()) {
            case SOFT -> 0.88f;
            case DENSE -> 0.54f;
            case COLD -> 0.70f;
            case DREAM -> 0.76f;
        };
        float end = Math.min(vanillaEnd, viewDistanceChunks * 16.0f * presetScale);
        float startScale = switch (FogFeature.getPreset()) {
            case SOFT -> 0.62f;
            case DENSE -> 0.28f;
            case COLD -> 0.42f;
            case DREAM -> 0.46f;
        };
        float start = Math.min((Float) args.get(5), end * startScale);
        args.set(5, Math.max(4.0f, start));
        args.set(6, Math.max(8.0f, end));
        args.set(7, Math.min((Float) args.get(7), end));
        args.set(8, Math.min((Float) args.get(8), end));
    }
}
