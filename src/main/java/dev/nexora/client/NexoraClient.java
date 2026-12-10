package dev.nexora.client;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.gui.ClickGuiScreen;
import dev.nexora.client.gui.HudEditorScreen;
import dev.nexora.client.gui.AppearanceScreen;
import dev.nexora.client.render.NexoraOverlayModules;
import dev.nexora.client.hud.NexoraHud;
import dev.nexora.client.hud.NexoraToast;
import dev.nexora.client.feature.impl.WeatherFeature;
import dev.nexora.client.feature.impl.HitCounterFeature;
import dev.nexora.client.feature.impl.TrailsFeature;
import dev.nexora.client.render.WorldEspRenderer;
import dev.nexora.client.render.NexoraParticleSystem;
import dev.nexora.client.marker.NexraMarkerManager;
import dev.nexora.client.friend.NexraFriendManager;
import dev.nexora.client.render.NexraCosmeticRenderer;
import dev.nexora.client.render.ProjectilePredictionRenderer;
import dev.nexora.client.emote.NexraEmoteManager;
import dev.nexora.client.chat.NexraChatHelper;
import dev.nexora.client.macro.NexraMacroManager;
import dev.nexora.client.events.NexraEventManager;
import dev.nexora.client.speech.NexraSpeechBubbleManager;
import dev.nexora.client.lyrics.NexraLyricsManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class NexoraClient implements ClientModInitializer {
    public static final String MOD_ID = "nexora";
    private static KeyBinding openGuiKey;
    private static KeyBinding openHudEditorKey;
    private static KeyBinding openAppearanceKey;
    private static KeyBinding weatherQualityKey;
    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of(MOD_ID, "general"));

    @Override
    public void onInitializeClient() {
        ClientConfig.load();
        FeatureManager.initialize();
        HitCounterFeature.register();
        NexoraParticleSystem.register();

        openAppearanceKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nexora.appearance", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F9, CATEGORY));

        openHudEditorKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nexora.hud_editor", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F8, CATEGORY));

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nexora.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                CATEGORY
        ));

        weatherQualityKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nexora.weather_quality", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F10, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            FeatureManager.tick();
            NexoraParticleSystem.tick();
            NexoraToast.tick();
            while (weatherQualityKey.wasPressed()) {
                WeatherFeature.cycleQuality();
                String quality = switch (WeatherFeature.getQuality()) {
                    case PERFORMANCE -> "Производительность";
                    case BALANCED -> "Баланс";
                    case CINEMATIC -> "Кинематографично";
                };
                NexoraToast.show("NEXRA · ПОГОДА", "Качество: " + quality);
            }
            while (openAppearanceKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new AppearanceScreen());
            }
            while (openHudEditorKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new HudEditorScreen());
            }
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                }
            }
        });

        NexoraHud.register();
        NexraMarkerManager.register();
        NexraFriendManager.register();
        NexoraOverlayModules.register();
        WorldEspRenderer.register();
        TrailsFeature.register();
        NexraCosmeticRenderer.register();
        ProjectilePredictionRenderer.register();
        NexraEmoteManager.register();
        NexraChatHelper.register();
        NexraMacroManager.register();
        NexraEventManager.register();
        NexraSpeechBubbleManager.register();
        NexraLyricsManager.register();
    }
}
