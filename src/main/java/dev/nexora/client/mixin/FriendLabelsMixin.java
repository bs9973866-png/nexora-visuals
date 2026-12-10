package dev.nexora.client.mixin;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.friend.NexraFriendManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds a friend badge to NEXRA player name tags. */
@Mixin(EntityRenderer.class)
public abstract class FriendLabelsMixin {
    @Inject(method = "renderLabelIfPresent(Lnet/minecraft/client/render/entity/state/EntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V", at = @At("HEAD"), require = 0)
    private void nexra$friendLabel(EntityRenderState state, net.minecraft.client.util.math.MatrixStack matrices,
                                   net.minecraft.client.render.command.OrderedRenderCommandQueue queue,
                                   net.minecraft.client.render.state.CameraRenderState cameraState, CallbackInfo ci) {
        if (!FeatureManager.find("Friend Labels").map(Feature::isEnabled).orElse(false)
                || !(state instanceof PlayerEntityRenderState) || state.displayName == null) return;
        String name = state.displayName.getString();
        if (name.startsWith("N ")) name = name.substring(2);
        if (!NexraFriendManager.isFriend(name)) return;
        MutableText badge = Text.literal("✦ ").styled(style -> style.withColor(0x63D6A6).withBold(true));
        state.displayName = badge.append(state.displayName);
    }
}
