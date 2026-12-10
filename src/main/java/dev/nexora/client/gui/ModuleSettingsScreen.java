package dev.nexora.client.gui;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import dev.nexora.client.hud.NexoraToast;
import dev.nexora.client.render.NexoraText;
import dev.nexora.client.render.UiDraw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Focused settings surface for non-weather, non-visual modules. */
public final class ModuleSettingsScreen extends Screen {
    private final Screen parent;
    private final Feature feature;
    private int left, top;

    public ModuleSettingsScreen(Screen parent, Feature feature) {
        super(Text.literal("NEXORA / " + feature.getName()));
        this.parent = parent;
        this.feature = feature;
    }

    private boolean hasHudControls() {
        return (feature.getCategory() == FeatureCategory.HUD && !feature.getName().equals("Weather HUD"))
                || feature.getName().equals("Target Info");
    }
    private boolean hasEspControls() {
        return feature.getName().equals("Target ESP")
                || feature.getName().equals("Target Highlight")
                || feature.getName().equals("Tracers");
    }
    private boolean hasCrosshairControls() {
        return feature.getName().equals("Custom Crosshair");
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0xB9000000);
        left = (width - 548) / 2;
        top = (height - 362) / 2;
        UiDraw.glass(c, left, top, 548, 362, 18, 1f, true);
        UiDraw.glass(c, left + 1, top + 1, 546, 66, 16, 1f, false);
        UiDraw.rounded(c, left + 19, top + 17, 30, 30, 10, 0xFFE6E8ED);
        c.drawText(textRenderer, NexoraText.of("N"), left + 29, top + 27, 0xFF11141A, false);
        c.drawText(textRenderer, NexoraText.of("MODULE SETTINGS"), left + 61, top + 18, 0xFF8792A0, false);
        c.drawText(textRenderer, NexoraText.of(feature.getName().toUpperCase()), left + 61, top + 35, 0xFFF4F6FA, false);

        UiDraw.glass(c, left + 20, top + 83, 508, 78, 12, 0.82f, feature.isEnabled());
        c.drawText(textRenderer, NexoraText.of("MODULE STATE"), left + 36, top + 99, 0xFF8994A2, false);
        c.drawText(textRenderer, NexoraText.of(feature.isEnabled() ? "ACTIVE" : "STANDBY"),
                left + 36, top + 119, feature.isEnabled() ? 0xFFE6E8ED : 0xFF9AA4B0, false);
        UiDraw.toggle(c, left + 474, top + 108, feature.isEnabled(), ClientConfig.clickGuiAccent);
        String description = feature.getDescription() == null ? "NEXORA module" : feature.getDescription();
        c.drawText(textRenderer, NexoraText.of(description.length() > 68
                ? description.substring(0, 67) + "…" : description),
                left + 36, top + 143, 0xFF929BA8, false);

        if (hasHudControls()) {
            UiDraw.glass(c, left + 20, top + 176, 508, 116, 12, 0.82f, false);
            c.drawText(textRenderer, NexoraText.of("HUD PRESENTATION"), left + 36, top + 191, 0xFFF0F2F5, false);
            c.drawText(textRenderer, NexoraText.of("SCALE"), left + 36, top + 218, 0xFF9AA4B0, false);
            UiDraw.badge(c, left + 152, top + 213, 58,
                    Math.round(ClientConfig.hudScale * 100) + "%", 0x333F4855, 0xFFE6E8ED);
            c.drawText(textRenderer, NexoraText.of("−"), left + 224, top + 216, 0xFFE6E8ED, false);
            c.drawText(textRenderer, NexoraText.of("+"), left + 254, top + 216, 0xFFE6E8ED, false);
            c.drawText(textRenderer, NexoraText.of("OPACITY"), left + 306, top + 218, 0xFF9AA4B0, false);
            UiDraw.badge(c, left + 393, top + 213, 58,
                    Math.round(ClientConfig.hudOpacity * 100) + "%", 0x333F4855, 0xFFE6E8ED);
            c.drawText(textRenderer, NexoraText.of("−"), left + 463, top + 216, 0xFFE6E8ED, false);
            c.drawText(textRenderer, NexoraText.of("+"), left + 493, top + 216, 0xFFE6E8ED, false);
            c.drawText(textRenderer, NexoraText.of("ELEMENT POSITION AND INDIVIDUAL SIZE"),
                    left + 36, top + 259, 0xFF7E8997, false);
            UiDraw.badge(c, left + 36, top + 270, 145, "OPEN HUD STUDIO",
                    0x443E4856, 0xFFE6E8ED);
        } else if (hasEspControls()) {
            UiDraw.glass(c, left + 20, top + 176, 508, 116, 12, 0.82f, false);
            c.drawText(textRenderer, NexoraText.of("TARGETING PRECISION"), left + 36, top + 191, 0xFFF0F2F5, false);
            c.drawText(textRenderer, NexoraText.of("RANGE"), left + 36, top + 219, 0xFF9AA4B0, false);
            float rangeP = (ClientConfig.targetEspRange - 8f) / 56f;
            UiDraw.rounded(c, left + 145, top + 221, 245, 5, 3, 0x553E4854);
            UiDraw.rounded(c, left + 145, top + 221, Math.max(3, (int)(245 * rangeP)), 5, 3, 0xFFE6E8ED);
            UiDraw.badge(c, left + 398, top + 212, 67,
                    Math.round(ClientConfig.targetEspRange) + " BLK", 0x33434D5A, 0xFFE6E8ED);
            UiDraw.badge(c, left + 472, top + 212, 22, "−", 0x443E4856, 0xFFE6E8ED);
            UiDraw.badge(c, left + 499, top + 212, 22, "+", 0x443E4856, 0xFFE6E8ED);
            c.drawText(textRenderer, NexoraText.of("LINE WEIGHT"), left + 36, top + 256, 0xFF9AA4B0, false);
            float thickP = (ClientConfig.targetEspThickness - 0.5f) / 2.5f;
            UiDraw.rounded(c, left + 145, top + 258, 245, 5, 3, 0x553E4854);
            UiDraw.rounded(c, left + 145, top + 258, Math.max(3, (int)(245 * thickP)), 5, 3, 0xFFE6E8ED);
            UiDraw.badge(c, left + 398, top + 249, 67,
                    String.format(java.util.Locale.ROOT, "%.1f PX", ClientConfig.targetEspThickness),
                    0x33434D5A, 0xFFE6E8ED);
            UiDraw.badge(c, left + 472, top + 249, 22, "−", 0x443E4856, 0xFFE6E8ED);
            UiDraw.badge(c, left + 499, top + 249, 22, "+", 0x443E4856, 0xFFE6E8ED);
        } else if (hasCrosshairControls()) {
            UiDraw.glass(c, left + 20, top + 176, 508, 116, 12, 0.82f, false);
            c.drawText(textRenderer, NexoraText.of("RETICLE SIZE"), left + 36, top + 191, 0xFFF0F2F5, false);
            float sizeP = (ClientConfig.crosshairSize - 3f) / 11f;
            UiDraw.rounded(c, left + 145, top + 222, 245, 5, 3, 0x553E4854);
            UiDraw.rounded(c, left + 145, top + 222, Math.max(3, (int)(245 * sizeP)), 5, 3, 0xFFE6E8ED);
            UiDraw.badge(c, left + 398, top + 213, 67,
                    Math.round(ClientConfig.crosshairSize) + " PX", 0x33434D5A, 0xFFE6E8ED);
            UiDraw.badge(c, left + 472, top + 213, 22, "−", 0x443E4856, 0xFFE6E8ED);
            UiDraw.badge(c, left + 499, top + 213, 22, "+", 0x443E4856, 0xFFE6E8ED);
            c.drawText(textRenderer, NexoraText.of("A restrained center reticle, scaled independently from the HUD."),
                    left + 36, top + 260, 0xFF7F8997, false);
        } else {
            UiDraw.glass(c, left + 20, top + 176, 508, 116, 12, 0.72f, false);
            c.drawText(textRenderer, NexoraText.of("MODULE PROFILE"), left + 36, top + 192, 0xFFF0F2F5, false);
            c.drawText(textRenderer, NexoraText.of("This module currently exposes its enable state here."),
                    left + 36, top + 220, 0xFF9AA4B0, false);
            c.drawText(textRenderer, NexoraText.of("Its existing runtime behavior is preserved."),
                    left + 36, top + 241, 0xFF7F8997, false);
        }

        c.drawText(textRenderer, NexoraText.of("RIGHT CLICK A MODULE CARD TO OPEN THIS PANEL"),
                left + 22, top + 326, 0xFF75808E, false);
        UiDraw.badge(c, left + 435, top + 316, 92, "ESC  /  BACK",
                0x33333B47, 0xFFD8DDE4);
        super.render(c, mx, my, delta);
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        double x = click.x(), y = click.y();
        if (click.button() == 0 && x >= left + 465 && x <= left + 520 && y >= top + 96 && y <= top + 144) {
            feature.toggle();
            ClientConfig.save();
            NexoraToast.show("NEXORA / " + feature.getName(),
                    feature.isEnabled() ? "Модуль активирован" : "Модуль отключён");
            return true;
        }
        if (click.button() == 0 && hasHudControls() && x >= left + 25 && x <= left + 200
                && y >= top + 265 && y <= top + 290) {
            MinecraftClient.getInstance().setScreen(new HudEditorScreen(this));
            return true;
        }
        if (click.button() == 0 && hasHudControls() && y >= top + 205 && y <= top + 239) {
            if (x >= left + 215 && x <= left + 280) {
                ClientConfig.hudScale = ClientConfig.clamp(ClientConfig.hudScale
                        + (x < left + 244 ? -0.05f : 0.05f), 0.5f, 2f);
            } else if (x >= left + 455 && x <= left + 520) {
                ClientConfig.hudOpacity = ClientConfig.clamp(ClientConfig.hudOpacity
                        + (x < left + 484 ? -0.05f : 0.05f), 0.1f, 1f);
            } else return super.mouseClicked(click, doubled);
            ClientConfig.save();
            return true;
        }
        if (click.button() == 0 && hasEspControls()) {
            if (y >= top + 205 && y <= top + 239 && x >= left + 465) {
                ClientConfig.targetEspRange = ClientConfig.clamp(ClientConfig.targetEspRange
                        + (x < left + 495 ? -2f : 2f), 8f, 64f);
            } else if (y >= top + 242 && y <= top + 276 && x >= left + 465) {
                ClientConfig.targetEspThickness = ClientConfig.clamp(ClientConfig.targetEspThickness
                        + (x < left + 495 ? -0.1f : 0.1f), 0.5f, 3f);
            } else return super.mouseClicked(click, doubled);
            ClientConfig.save();
            return true;
        }
        if (click.button() == 0 && hasCrosshairControls()
                && y >= top + 205 && y <= top + 245 && x >= left + 465) {
            ClientConfig.crosshairSize = ClientConfig.clamp(ClientConfig.crosshairSize
                    + (x < left + 495 ? -0.5f : 0.5f), 3f, 14f);
            ClientConfig.save();
            return true;
        }
        if (click.button() == 0 && y >= top + 310 && x >= left + 420) {
            close(); return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean keyPressed(net.minecraft.client.input.KeyInput input) {
        if (input.key() == 256) { close(); return true; }
        return super.keyPressed(input);
    }
    @Override public boolean shouldPause() { return false; }
    @Override public void close() {
        ClientConfig.save();
        if (client != null) client.setScreen(parent);
    }
}