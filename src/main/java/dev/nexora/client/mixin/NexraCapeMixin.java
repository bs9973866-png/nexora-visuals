package dev.nexora.client.mixin;

import dev.nexora.client.feature.FeatureManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.CapeFeatureRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo.TextureAssetInfo;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies the original NEXRA cape texture to the local player's cape layer. */
@Mixin(CapeFeatureRenderer.class)
public abstract class NexraCapeMixin {
    private static final Identifier NEXRA_CAPE =
            Identifier.of("nexra", "textures/cape/nexra_cape.png");

    @Inject(
            method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/PlayerEntityRenderState;FF)V",
            at = @At("HEAD"),
            require = 0
    )
    private void nexra$applyCape(
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light,
            PlayerEntityRenderState state,
            float limbAngle,
            float limbDistance,
            CallbackInfo ci
    ) {
        if (!FeatureManager.find("Nexra Cape").map(feature -> feature.isEnabled()).orElse(false)) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || state.playerName == null
                || !state.playerName.getString().equals(client.player.getName().getString())) return;

        SkinTextures skin = state.skinTextures;
        if (skin == null) return;

        state.capeVisible = true;
        state.skinTextures = new SkinTextures(
                skin.body(),
                new TextureAssetInfo(NEXRA_CAPE, NEXRA_CAPE),
                skin.elytra(),
                skin.model(),
                skin.secure()
        );
    }
}
