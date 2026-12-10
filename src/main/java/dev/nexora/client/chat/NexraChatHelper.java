package dev.nexora.client.chat;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.hud.NexoraToast;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/** Local-only chat utility commands; no message is sent to the server. */
public final class NexraChatHelper {
    private NexraChatHelper() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("nexra")
                        .then(ClientCommandManager.literal("coords").executes(context -> coords()))
                        .then(ClientCommandManager.literal("dimension").executes(context -> dimension()))
                        .then(ClientCommandManager.literal("help").executes(context -> help()))));
    }

    private static boolean enabled() {
        return FeatureManager.find("Chat Helper").map(Feature::isEnabled).orElse(false);
    }

    private static int coords() {
        if (!enabled()) return disabled();
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return 0;
        String value = client.player.getBlockX() + " " + client.player.getBlockY() + " " + client.player.getBlockZ();
        client.keyboard.setClipboard(value);
        NexoraToast.show("NEXRA · CHAT HELPER", "Coordinates copied: " + value);
        return 1;
    }

    private static int dimension() {
        if (!enabled()) return disabled();
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return 0;
        NexoraToast.show("NEXRA · DIMENSION", client.world.getRegistryKey().getValue().toString());
        return 1;
    }

    private static int help() {
        if (!enabled()) return disabled();
        NexoraToast.show("NEXRA · COMMANDS", "/nexra coords · /nexra dimension · /nexra ping");
        return 1;
    }

    private static int disabled() {
        NexoraToast.show("NEXRA · CHAT HELPER", "Включи модуль Chat Helper");
        return 0;
    }
}
