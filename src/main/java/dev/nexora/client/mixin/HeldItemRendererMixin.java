package dev.nexora.client.mixin;

import dev.nexora.client.feature.impl.ViewModelFeature;
import dev.nexora.client.feature.impl.SwingAnimationFeature;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Inject(method="applyEquipOffset",at=@At("HEAD"))
    private void nexora$applyTransforms(MatrixStack matrices, Arm arm, float equipProgress, CallbackInfo ci) {
        if(ViewModelFeature.active) {
            matrices.translate(ViewModelFeature.offsetX,ViewModelFeature.offsetY,ViewModelFeature.offsetZ);
            float s=Math.max(0.35f,Math.min(1.75f,ViewModelFeature.scale));
            matrices.scale(s,s,s);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(ViewModelFeature.rotationX));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(ViewModelFeature.rotationY));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(ViewModelFeature.rotationZ));
        }
        if(SwingAnimationFeature.active) {
            float t=(System.nanoTime()%3_200_000_000L)/1_000_000_000.0f;
            float wave=(float)Math.sin(t*Math.PI*2.0f);
            float strength=SwingAnimationFeature.strength;
            matrices.translate(wave*0.009f,Math.abs(wave)*0.012f,0.0f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wave*1.1f*strength));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(Math.abs(wave)*0.8f*strength));
        }
    }
}