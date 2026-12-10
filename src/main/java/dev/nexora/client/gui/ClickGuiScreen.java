package dev.nexora.client.gui;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.feature.impl.*;
import dev.nexora.client.hud.NexoraToast;
import dev.nexora.client.render.NexoraText;
import dev.nexora.client.render.UiDraw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Compact NEXORA glass control deck. Left click toggles; right click opens module controls. */
public final class ClickGuiScreen extends Screen {
    private static final int W = 704, H = 438;
    private FeatureCategory selected = FeatureCategory.HUD;
    private int moduleScroll;
    private boolean enabledOnly;
    private double scale = 1.0;
    private int contentTop = 118;

    public ClickGuiScreen() { super(Text.literal("NEXORA")); }

    private double logicalX(double x) { return (x - width / 2.0) / scale + W / 2.0; }
    private double logicalY(double y) { return (y - height / 2.0) / scale + H / 2.0; }

    @Override public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        scale = Math.min(ClientConfig.clickGuiScale,
                Math.min((width - 24f) / W, (height - 24f) / H));
        scale = Math.max(0.55, scale);
        double hx = logicalX(mouseX), hy = logicalY(mouseY);
        c.fill(0, 0, width, height, ClientConfig.clickGuiBlur ? 0xB9000000 : 0x78000000);
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(width / 2f, height / 2f);
        c.getMatrices().scale((float)scale, (float)scale);
        c.getMatrices().translate(-W / 2f, -H / 2f);

        UiDraw.glass(c, 0, 0, W, H, 20, 1f, false);
        UiDraw.glass(c, 1, 1, W - 2, 62, 18, 1f, true);
        UiDraw.rounded(c, 18, 15, 31, 31, 10, 0xFFE6E8ED);
        c.drawText(textRenderer, NexoraText.of("N"), 29, 25, 0xFF11141A, false);
        c.drawText(textRenderer, NexoraText.of("NEXORA"), 61, 17, 0xFFF4F6FA, false);
        c.drawText(textRenderer, NexoraText.of("CONTROL DECK  /  LIQUID GLASS"), 61, 34, 0xFF8992A1, false);
        int enabled = (int)FeatureManager.all().stream().filter(Feature::isEnabled).count();
        UiDraw.badge(c, W - 172, 22, 70, "LIVE  " + enabled, 0x333D454F, 0xFFE6E8ED);
        UiDraw.rounded(c, W - 92, 21, 72, 26, 8, 0x332B313B);
        c.drawText(textRenderer, NexoraText.of("HUD EDIT"), W - 84, 30, 0xFFE6E8ED, false);

        // Category rail
        UiDraw.glass(c, 14, 76, 151, H - 94, 14, 0.88f, false);
        c.drawText(textRenderer, NexoraText.of("WORKSPACE"), 27, 91, 0xFF7F8998, false);
        int index = 0;
        for (FeatureCategory category : FeatureCategory.values()) {
            int y = 111 + index * 43;
            boolean active = category == selected;
            boolean hover = hx >= 21 && hx <= 157 && hy >= y && hy <= y + 34;
            if (active || hover) UiDraw.rounded(c, 21, y, 137, 34, 9,
                    active ? 0x553D4654 : 0x332D3541);
            if (active) UiDraw.rounded(c, 21, y + 7, 2, 20, 1, 0xFFE6E8ED);
            c.drawText(textRenderer, NexoraText.of(category.title()), 34, y + 11,
                    active ? 0xFFF5F6F8 : 0xFFA0A8B5, false);
            int total = FeatureManager.byCategory(category).size();
            int on = (int)FeatureManager.byCategory(category).stream().filter(Feature::isEnabled).count();
            UiDraw.badge(c, 116, y + 9, 34, on + "/" + total,
                    active ? 0x554F5968 : 0x33252B35, active ? 0xFFE6E8ED : 0xFF7D8795);
            index++;
        }
        UiDraw.glass(c, 24, H - 66, 130, 40, 10, 0.75f, false);
        c.drawText(textRenderer, NexoraText.of("RIGHT SHIFT"), 35, H - 54, 0xFFE0E4EA, false);
        c.drawText(textRenderer, NexoraText.of("CLOSE"), 35, H - 41, 0xFF788291, false);

        // Module workspace
        int x = 181;
        c.drawText(textRenderer, NexoraText.of(selected.title().toUpperCase()), x, 83, 0xFFF4F6FA, false);
        int total = FeatureManager.byCategory(selected).size();
        int active = (int)FeatureManager.byCategory(selected).stream().filter(Feature::isEnabled).count();
        c.drawText(textRenderer, NexoraText.of(active + " ACTIVE  /  " + total + " MODULES"),
                x, 99, 0xFF8B95A3, false);
        UiDraw.glass(c, W - 235, 78, 214, 31, 9, 0.72f, false);
        UiDraw.rounded(c, W - 229, 83, 101, 21, 7, enabledOnly ? 0x665B6574 : 0x222E3540);
        c.drawText(textRenderer, NexoraText.of(enabledOnly ? "ENABLED ONLY" : "ALL MODULES"),
                W - 221, 90, enabledOnly ? 0xFFF1F3F6 : 0xFFA0A8B5, false);
        c.drawText(textRenderer, NexoraText.of("SCROLL TO BROWSE"), W - 119, 90, 0xFF737E8D, false);

        contentTop = 118;
        var modules = FeatureManager.byCategory(selected).stream()
                .filter(f -> !enabledOnly || f.isEnabled()).toList();
        int rows = (modules.size() + 1) / 2;
        int maxScroll = Math.max(0, rows - 3);
        moduleScroll = Math.max(0, Math.min(moduleScroll, maxScroll));
        int row = 0;
        for (Feature feature : modules.stream().skip(moduleScroll * 2L).limit(6).toList()) {
            int col = row % 2, line = row / 2;
            int cx = x + col * 254, cy = contentTop + line * 81;
            if (cy + 72 > H - 68) break;
            boolean hover = hx >= cx && hx <= cx + 244 && hy >= cy && hy <= cy + 72;
            UiDraw.glass(c, cx, cy, 244, 72, 12, hover ? 1f : 0.86f, feature.isEnabled());
            if (feature.isEnabled()) UiDraw.rounded(c, cx + 10, cy + 11, 2, 48, 1, 0xFFE6E8ED);
            c.drawText(textRenderer, NexoraText.of(russianName(feature.getName())),
                    cx + 21, cy + 10, 0xFFF1F3F6, false);
            String description = shortDescription(feature);
            c.drawText(textRenderer, NexoraText.of(description.length() > 31
                    ? description.substring(0, 30) + "…" : description),
                    cx + 21, cy + 28, 0xFF929BA8, false);
            UiDraw.badge(c, cx + 20, cy + 49, feature.isEnabled() ? 48 : 57,
                    feature.isEnabled() ? "ACTIVE" : "STANDBY",
                    feature.isEnabled() ? 0x443E5551 : 0x33363D48,
                    feature.isEnabled() ? 0xFFD9E7E2 : 0xFF9AA3AF);
            UiDraw.toggle(c, cx + 201, cy + 11, feature.isEnabled(), ClientConfig.clickGuiAccent);
            c.drawText(textRenderer, NexoraText.of("⚙"), cx + 211, cy + 50, 0xFFADB6C2, false);
            row++;
        }
        if (maxScroll > 0) {
            UiDraw.badge(c, W - 134, H - 62, 112, (moduleScroll + 1) + " / " + (maxScroll + 1),
                    0x332E3540, 0xFFAEB7C4);
        }
        UiDraw.glass(c, 180, H - 57, W - 202, 34, 9, 0.62f, false);
        c.drawText(textRenderer, NexoraText.of("LMB  TOGGLE     ⚙  SETTINGS     RMB  QUICK ACTION"),
                194, H - 45, 0xFF9CA6B3, false);
        c.drawText(textRenderer, NexoraText.of("F8  HUD STUDIO"), W - 162, H - 45,
                0xFFE0E4EA, false);
        c.getMatrices().popMatrix();
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        double mx = logicalX(click.x()), my = logicalY(click.y());
        int button = click.button();
        if (button == 0 && mx >= W - 100 && my >= 12 && my <= 60) {
            MinecraftClient.getInstance().setScreen(new HudEditorScreen(this)); return true;
        }
        if (button == 0 && mx >= W - 235 && my >= 78 && my <= 110) {
            enabledOnly = !enabledOnly; moduleScroll = 0; return true;
        }
        int i = 0;
        for (FeatureCategory category : FeatureCategory.values()) {
            int y = 111 + i * 43;
            if (mx >= 20 && mx <= 160 && my >= y && my <= y + 35) {
                selected = category; moduleScroll = 0; return true;
            }
            i++;
        }
        int row = 0;
        for (Feature feature : FeatureManager.byCategory(selected).stream()
                .filter(f -> !enabledOnly || f.isEnabled()).skip(moduleScroll * 2L).limit(6).toList()) {
            int col = row % 2, line = row / 2, cx = 181 + col * 254, cy = contentTop + line * 81;
            if (cy + 72 > H - 68) break;
            if (mx >= cx && mx <= cx + 244 && my >= cy && my <= cy + 72) {
                boolean gearClick = button == 0 && mx >= cx + 195 && my >= cy + 43;
                if (gearClick && feature instanceof ViewModelFeature) {
                    MinecraftClient.getInstance().setScreen(new ViewModelSettingsScreen());
                    return true;
                }
                if (gearClick && (selected == FeatureCategory.VISUALS
                        || feature instanceof FogFeature
                        || feature instanceof SwingAnimationFeature
                        || feature instanceof WeatherFeature
                        || feature instanceof WorldTweaksFeature
                        || feature.getName().equals("Weather HUD"))) return true;
                if (gearClick && selected != FeatureCategory.VISUALS
                        && !(feature instanceof FogFeature)
                        && !(feature instanceof SwingAnimationFeature)
                        && !(feature instanceof WeatherFeature)
                        && !(feature instanceof WorldTweaksFeature)
                        && !feature.getName().equals("Weather HUD")) {
                    MinecraftClient.getInstance().setScreen(new ModuleSettingsScreen(this, feature));
                    return true;
                }
                if (button == 0) {
                    feature.toggle();
                    NexoraToast.show("NEXORA  /  " + russianName(feature.getName()),
                            feature.isEnabled() ? "Модуль активирован" : "Модуль отключён");
                    ClientConfig.save();
                } else if (button == 1) {
                    if (feature instanceof WeatherFeature) {
                        WeatherFeature.cycleWeather();
                        NexoraToast.show("ПОГОДА", "Режим: " + WeatherFeature.getWeather());
                    } else if (feature instanceof FogFeature) {
                        FogFeature.cyclePreset();
                        NexoraToast.show("АТМОСФЕРА", "Профиль тумана изменён");
                    } else if (feature instanceof SwingAnimationFeature) {
                        SwingAnimationFeature.cycleMode();
                        NexoraToast.show("АНИМАЦИИ", "Стиль взмаха изменён");
                    } else if (feature instanceof WorldTweaksFeature) {
                        WorldTweaksFeature.cyclePreset();
                        NexoraToast.show("МИР", "Профиль атмосферы изменён");
                    } else if (feature instanceof ViewModelFeature) {
                        MinecraftClient.getInstance().setScreen(new ViewModelSettingsScreen());
                    } else if (selected != FeatureCategory.VISUALS && !feature.getName().equals("Weather HUD")) {
                        MinecraftClient.getInstance().setScreen(new ModuleSettingsScreen(this, feature));
                    }
                    ClientConfig.save();
                }
                return true;
            }
            row++;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        double lx = logicalX(mouseX), ly = logicalY(mouseY);
        if (lx >= 175 && ly >= 116 && ly <= H - 64) {
            int count = (int)FeatureManager.byCategory(selected).stream()
                    .filter(f -> !enabledOnly || f.isEnabled()).count();
            int max = Math.max(0, (count + 1) / 2 - 3);
            moduleScroll = Math.max(0, Math.min(max, moduleScroll + (verticalAmount < 0 ? 1 : -1)));
        } else {
            ClientConfig.clickGuiScale = ClientConfig.clamp(
                    ClientConfig.clickGuiScale + (verticalAmount > 0 ? 0.05f : -0.05f), 0.75f, 1.25f);
            ClientConfig.save();
        }
        return true;
    }

    private static String shortDescription(Feature f) {
        return switch (f.getName()) {
            case "Keystrokes" -> "Показывает нажатия клавиш";
            case "Armor Status" -> "Состояние экипированной брони";
            case "Potion Status" -> "Активные эффекты зелий";
            case "Direction HUD" -> "Компас и направление взгляда";
            case "Ping HUD" -> "Задержка соединения с сервером";
            case "FPS Graph" -> "История частоты кадров";
            case "Clock HUD" -> "Игровое время и номер дня";
            case "Biome HUD" -> "Название текущего биома";
            case "Totem Counter" -> "Количество тотемов в инвентаре";
            case "Item Durability" -> "Износ предмета в руке";
            case "Low Health Alert" -> "Предупреждение о низком HP";
            case "Coordinates" -> "Координаты игрока";
            case "FPS Counter" -> "Текущая частота кадров";
            case "Target Info" -> "Информация о цели под прицелом";
            case "Target ESP" -> "Контур сущности под прицелом";
            case "Tracers" -> "Линии к ближайшим сущностям";
            case "Entity Distance" -> "Расстояние до ближайших целей";
            case "Target Highlight" -> "Акцент на выбранной цели";
            case "Custom Crosshair" -> "Минималистичный центральный прицел";
            case "Weather" -> "Локальная симуляция погоды";
            case "Fog" -> "Мягкие слои тумана";
            case "World Tweaks" -> "Локальная атмосфера мира";
            case "View Model" -> "Позиция и вращение предмета";
            case "Swing Animation" -> "Профили анимации удара";
            case "Blur + Bloom + Glow" -> "Размытие и свечение интерфейса";
            case "FPS Boost" -> "Снижение нагрузки клиента";
            case "Particle Optimizer" -> "Контроль бюджета частиц";
            case "ESP Optimizer" -> "Оптимизация поиска целей";
            case "Weather Lite" -> "Облегчённый рендер погоды";
            case "HUD Motion Reduction" -> "Сдержанные анимации HUD";
            default -> f.getDescription() == null ? "Модуль NEXORA" : f.getDescription();
        };
    }

    private static String russianName(String name) {
        return switch (name) {
            case "Target ESP" -> "Подсветка сущностей";
            case "Jump Circles" -> "Круги прыжка";
            case "Swing Animation" -> "Анимация удара";
            case "Weather" -> "Погода";
            case "Fog" -> "Туман";
            case "World Tweaks" -> "Атмосфера мира";
            case "View Model" -> "Модель руки";
            case "Blur + Bloom + Glow" -> "Размытие и свечение";
            case "Sync Animations" -> "Синхронизация анимаций";
            case "Ping HUD" -> "Пинг";
            case "FPS Graph" -> "График FPS";
            case "Clock HUD" -> "Часы";
            case "Biome HUD" -> "Биом";
            case "Totem Counter" -> "Счётчик тотемов";
            case "Item Durability" -> "Прочность предмета";
            case "Low Health Alert" -> "Низкое здоровье";
            case "Weather HUD" -> "Индикатор погоды";
            case "Tracers" -> "Трассеры";
            case "Entity Distance" -> "Дистанция до сущностей";
            case "Target Highlight" -> "Выделение цели";
            case "FPS Boost" -> "Ускорение FPS";
            case "Particle Optimizer" -> "Оптимизация частиц";
            case "ESP Optimizer" -> "Оптимизация ESP";
            case "Weather Lite" -> "Лёгкая погода";
            case "HUD Motion Reduction" -> "Меньше анимаций HUD";
            case "Custom Crosshair" -> "Свой прицел";
            case "Keystrokes" -> "Клавиши";
            case "Armor Status" -> "Броня";
            case "Potion Status" -> "Эффекты зелий";
            case "Direction HUD" -> "Направление";
            default -> name;
        };
    }

    @Override public boolean shouldPause() { return false; }
    @Override public void close() { ClientConfig.save(); super.close(); }
}