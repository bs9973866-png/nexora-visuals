package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import dev.nexora.client.mixin.GameRendererAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

/** Activates NEXORA's multi-pass GPU bloom and glow post-effect pipeline. */
public final class PostFxFeature extends Feature {
    public PostFxFeature() {
        super("Blur + Bloom + Glow", "Multi-target GPU blur, bloom extraction and glow composite",
                FeatureCategory.RENDER, false);
    }

    @Override
    protected void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        ((GameRendererAccessor) client.gameRenderer).nexora$setPostProcessor(
                Identifier.of("nexora", "nexora_fx"));
    }

    @Override
    protected void onDisable() {
        MinecraftClient.getInstance().gameRenderer.clearPostProcessor();
    }
}
