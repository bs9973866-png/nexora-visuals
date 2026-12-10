package dev.nexora.client.mixin;

import dev.nexora.client.feature.FeatureManager;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.text.MutableText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the NEXRA monogram to player labels without changing their actual names. */
@Mixin(EntityRenderer.class)
public abstract class NexraNametagMixin {
    @Inject(
            method = "renderLabelIfPresent(Lnet/minecraft/client/render/entity/state/EntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
            at = @At("HEAD"),
            require = 0
    )
    private void nexra$brandPlayerLabel(
            EntityRenderState state,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            CameraRenderState cameraState,
            CallbackInfo ci
    ) {
        if (!FeatureManager.find("Nexra Name Tags").map(feature -> feature.isEnabled()).orElse(false)) return;
        if (!(state instanceof PlayerEntityRenderState) || state.displayName == null) return;
        String label = state.displayName.getString();
        if (label.startsWith("N ")) return;
        MutableText brand = Text.literal("N ")
                .styled(style -> style.withColor(0xB58CFF).withBold(true));
        state.displayName = brand.append(state.displayName);
    }
}
