package dev.nexora.client.feature.impl;

import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import dev.nexora.client.hud.NexoraToast;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;

/** Reconnects to the last multiplayer server with a bounded retry count. */
public final class AutoReconnectFeature extends Feature {
    private static final int DELAY_TICKS = 100;
    private static final int MAX_ATTEMPTS = 2;
    private int countdown = -1;
    private int attempts;
    private ServerInfo target;

    public AutoReconnectFeature() {
        super("Auto Reconnect", "Retries the last server after an unexpected disconnect", FeatureCategory.SETTINGS, false);
    }

    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.world != null) {
            reset();
            return;
        }
        if (client.currentScreen instanceof ConnectScreen) return;
        if (!(client.currentScreen instanceof Screen screen) || !screen.getClass().getSimpleName().equals("DisconnectedScreen")) {
            reset();
            return;
        }
        if (target == null) target = client.getCurrentServerEntry();
        if (target == null || attempts >= MAX_ATTEMPTS) return;
        if (countdown < 0) {
            countdown = DELAY_TICKS;
            NexoraToast.show("NEXRA · RECONNECT", "Повторное подключение через 5 секунд");
        }
        if (--countdown <= 0) {
            attempts++;
            countdown = -1;
            ConnectScreen.connect(screen, client, ServerAddress.parse(target.address), target, false, null);
        }
    }

    private void reset() {
        countdown = -1;
        attempts = 0;
        target = null;
    }

    @Override protected void onDisable() { reset(); }
}
