package dev.nexora.client.emote;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.hud.NexoraToast;
import dev.nexora.client.render.NexoraParticleSystem;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

/** Local-only NEXRA emote commands; no chat message is sent to the server. */
public final class NexraEmoteManager {
    private NexraEmoteManager() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("nexra")
                        .then(ClientCommandManager.literal("emote")
                                .then(ClientCommandManager.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())
                                        .executes(context -> play(
                                                com.mojang.brigadier.arguments.StringArgumentType.getString(context, "name")))))));
    }

    private static int play(String requested) {
        if (!FeatureManager.find("Emotions").map(Feature::isEnabled).orElse(false)) {
            NexoraToast.show("NEXRA · EMOTES", "Включи модуль Emotions");
            return 0;
        }
        String emote = requested.toLowerCase(java.util.Locale.ROOT);
        if (!java.util.Set.of("wave", "heart", "spark").contains(emote)) {
            NexoraToast.show("NEXRA · EMOTES", "Доступно: wave, heart, spark");
            return 0;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return 0;
        Vec3d origin = new Vec3d(client.player.getX(), client.player.getY() + client.player.getHeight(), client.player.getZ());
        NexoraParticleSystem.hitBurst(origin);
        NexoraToast.show("NEXRA · EMOTE", "You: " + emote);
        return 1;
    }
}
