package dev.nexora.client.gui;


import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.feature.impl.ViewModelFeature;
import dev.nexora.client.feature.impl.WeatherFeature;
import dev.nexora.client.feature.impl.FogFeature;
import dev.nexora.client.feature.impl.SwingAnimationFeature;
import dev.nexora.client.feature.impl.WorldTweaksFeature;
import dev.nexora.client.render.NexoraText;
import dev.nexora.client.render.UiDraw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Responsive NEXORA control center. Mouse wheel changes and persists UI scale. */
public final class ClickGuiScreen extends Screen {
    private static final int W=620, H=410;
    private FeatureCategory selected=FeatureCategory.COMBAT;
    private int featureStartY;
    private int moduleScroll;
    private double scale=1.0;

    public ClickGuiScreen(){super(Text.literal("NEXORA CONTROL CENTER"));}

    private double logicalX(double x){return (x-width/2.0)/scale+W/2.0;}
    private double logicalY(double y){return (y-height/2.0)/scale+H/2.0;}

    @Override public void render(DrawContext c,int mouseX,int mouseY,float delta){
        scale=ClientConfig.clickGuiScale;
        c.fill(0,0,width,height,ClientConfig.clickGuiBlur?0xA9000000:0x70000000);
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(width/2f,height/2f);
        c.getMatrices().scale((float)scale,(float)scale);
        c.getMatrices().translate(-W/2f,-H/2f);

        UiDraw.rounded(c,0,0,W,H,18,0xF20D0F14);
        UiDraw.outline(c,0,0,W,H,0x45FFFFFF);
        UiDraw.rounded(c,1,1,W-2,58,17,0xFF151821);
        c.fill(1,48,W-1,59,0xFF151821);
        c.fill(22,58,W-22,59,0x24FFFFFF);

        UiDraw.rounded(c,20,17,27,27,9,ClientConfig.clickGuiAccent);
        c.drawText(textRenderer,NexoraText.of("N"),28,24,0xFF101116,false);
        c.drawText(textRenderer,NexoraText.of("NEXORA"),58,18,0xFFF5F6FA,false);
        c.drawText(textRenderer,NexoraText.of("ЦЕНТР УПРАВЛЕНИЯ"),58,34,0xFF888E9D,false);
        c.drawText(textRenderer,NexoraText.of("ВНЕШНИЙ ВИД  ↗"),W-175,25,ClientConfig.clickGuiAccent,false);

        UiDraw.rounded(c,18,76,145,H-98,12,0xFF12151C);
        int i=0;
        for(FeatureCategory category:FeatureCategory.values()){
            int iy=91+i*39;
            boolean active=category==selected;
            if(active)UiDraw.rounded(c,26,iy-5,129,31,8,0xFF292E3B);
            if(active)c.fill(26,iy+2,28,iy+20,ClientConfig.clickGuiAccent);
            c.drawText(textRenderer,NexoraText.of(category.title()),38,iy+5,
                    active?0xFFF5F6FA:0xFF9298A7,false);
            i++;
        }

        int contentX=185;
        c.drawText(textRenderer,NexoraText.of(selected.title().toUpperCase()),contentX,82,0xFFF5F6FA,false);
        c.drawText(textRenderer,NexoraText.of("Управление визуальными модулями и эффектами"),contentX,100,0xFF858C9B,false);
        c.drawText(textRenderer,NexoraText.of("ЛКМ  ВКЛ/ВЫКЛ     ПКМ  РЕЖИМ"),W-224,101,0xFF777F90,false);
        featureStartY=128;
        int row=0;
        var visibleFeatures=FeatureManager.byCategory(selected);
        int maxScroll=Math.max(0,visibleFeatures.size()-5);
        moduleScroll=Math.max(0,Math.min(moduleScroll,maxScroll));
        for(Feature f:visibleFeatures.stream().skip(moduleScroll).toList()){
            int ry=featureStartY+row*51;
            if(ry+43>H-48)break;
            UiDraw.rounded(c,contentX,ry,W-contentX-20,43,9,
                    f.isEnabled()?0xFF202633:0xFF171B23);
            if(f.isEnabled())UiDraw.rounded(c,contentX+9,ry+10,3,23,2,ClientConfig.clickGuiAccent);
            c.drawText(textRenderer,NexoraText.of(russianName(f.getName())),contentX+21,ry+7,0xFFF1F3F8,false);
            String detail=russianDescription(f.getName());
            if(f instanceof WeatherFeature)detail="Погода: "+weatherName(WeatherFeature.getWeather())+"  · ПКМ сменить";
            else if(f instanceof WorldTweaksFeature)detail="Время: "+WorldTweaksFeature.getPreset()+"  · ПКМ сменить";
            else if(f instanceof ViewModelFeature)detail="Позиция / вращение / масштаб  · ПКМ настройки";
            else if(f instanceof FogFeature)detail="Туман: "+fogName(FogFeature.getPreset())+"  · ПКМ сменить";
            else if(f instanceof SwingAnimationFeature)detail="Удар: "+swingName(SwingAnimationFeature.getMode())+"  · ПКМ сменить";
            c.drawText(textRenderer,NexoraText.of(detail),contentX+21,ry+24,0xFF9299A8,false);
            int sx=W-55;
            UiDraw.rounded(c,sx,ry+14,27,15,8,f.isEnabled()?ClientConfig.clickGuiAccent:0xFF414753);
            UiDraw.rounded(c,f.isEnabled()?sx+14:sx+2,ry+16,11,11,6,0xFFF3F4F7);
            row++;
        }
        if(maxScroll>0){
            c.drawText(textRenderer,NexoraText.of("ПРОКРУТКА  "+(moduleScroll+1)+"/"+visibleFeatures.size()),W-178,365,0xFF777F90,false);
        }

        c.fill(20,H-39,W-20,H-38,0x24FFFFFF);
        c.drawText(textRenderer,NexoraText.of("RIGHT SHIFT  ЗАКРЫТЬ"),22,H-26,0xFF858C9B,false);
        c.drawText(textRenderer,NexoraText.of("HUD РЕДАКТОР  [H]"),W/2-64,H-26,ClientConfig.clickGuiAccent,false);
        c.drawText(textRenderer,NexoraText.of("МАСШТАБ  "+Math.round(scale*100)+"%"),W-185,H-26,0xFF858C9B,false);
        c.getMatrices().popMatrix();
    }

    @Override public boolean mouseClicked(Click click,boolean doubled){
        double mx=logicalX(click.x()),my=logicalY(click.y());
        int button=click.button();
        if(button==0&&mx>=W-190&&mx<=W-15&&my>=12&&my<=52){MinecraftClient.getInstance().setScreen(new AppearanceScreen(this));return true;}
        if(button==0&&mx>=W/2-75&&mx<=W/2+75&&my>=H-38&&my<=H-12){MinecraftClient.getInstance().setScreen(new HudEditorScreen());return true;}
        if(button!=0&&button!=1)return super.mouseClicked(click,doubled);
        if(button==0&&mx>=15&&mx<=52&&my>=12&&my<=52){
            int[] accents={0xFFB7A5FF,0xFF71D6C2,0xFF78A9FF,0xFFFFA86B,0xFFFF7EAA,0xFFE6D879};
            int next=0;
            for(int n=0;n<accents.length;n++)if(accents[n]==ClientConfig.clickGuiAccent)next=(n+1)%accents.length;
            ClientConfig.clickGuiAccent=accents[next];
            ClientConfig.save();
            return true;
        }
        int i=0;
        for(FeatureCategory category:FeatureCategory.values()){
            int iy=91+i*39;
            if(mx>=22&&mx<=158&&my>=iy-7&&my<=iy+27){selected=category;return true;}
            i++;
        }
        int row=0;
        for(Feature f:FeatureManager.byCategory(selected).stream().skip(moduleScroll).toList()){
            int ry=featureStartY+row*51;
            if(ry+43>H-48)break;
            if(mx>=180&&mx<=W-15&&my>=ry&&my<=ry+43){
                if(button==0)f.toggle();
                else if(f instanceof WeatherFeature)WeatherFeature.cycleWeather();
                else if(f instanceof FogFeature)FogFeature.cyclePreset();
                else if(f instanceof SwingAnimationFeature)SwingAnimationFeature.cycleMode();
                else if(f instanceof WorldTweaksFeature)WorldTweaksFeature.cyclePreset();
                else if(f instanceof ViewModelFeature)MinecraftClient.getInstance().setScreen(new ViewModelSettingsScreen());
                ClientConfig.save();
                return true;
            }
            row++;
        }
        return super.mouseClicked(click,doubled);
    }

    @Override public boolean mouseScrolled(double mouseX,double mouseY,double horizontalAmount,double verticalAmount){
        double lx=logicalX(mouseX),ly=logicalY(mouseY);
        if(lx>=180&&ly>=120&&ly<=H-45){int max=Math.max(0,FeatureManager.byCategory(selected).size()-5);moduleScroll=Math.max(0,Math.min(max,moduleScroll+(verticalAmount<0?1:-1)));return true;}
        ClientConfig.clickGuiScale=ClientConfig.clamp(ClientConfig.clickGuiScale+(verticalAmount>0?0.05f:-0.05f),0.75f,1.35f);
        scale=ClientConfig.clickGuiScale;
        ClientConfig.save();
        return true;
    }


    private static String russianName(String name) {
        return switch(name) {
            case "Target ESP" -> "Подсветка сущностей";
            case "Jump Circles" -> "Круги прыжка";
            case "Swing Animation" -> "Анимация удара";
            case "Weather" -> "Погода";
            case "Fog" -> "Туман";
            case "World Tweaks" -> "Атмосфера мира";
            case "View Model" -> "Модель руки";
            case "Blur + Bloom + Glow" -> "Размытие + свечение";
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
            case "Custom Crosshair" -> "Свой прицел";
            case "Keystrokes" -> "Клавиши";
            case "Armor Status" -> "Броня";
            case "Potion Status" -> "Эффекты зелий";
            case "Direction HUD" -> "Направление";
            default -> name;
        };
    }
    private static String russianDescription(String name) {
        return switch(name) {
            case "Fog" -> "Объёмные слои тумана вокруг игрока";
            case "Weather" -> "Локальные эффекты дождя и снегопада";
            case "Jump Circles" -> "Многослойная ударная волна при прыжке";
            case "Swing Animation" -> "Настраиваемая анимация взмаха предметом";
            case "World Tweaks" -> "Локальная настройка времени и атмосферы";
            case "Tracers" -> "Линии до ближайших сущностей";
            case "Target Highlight" -> "Выделение сущности под прицелом";
            default -> "Визуальный модуль NEXORA";
        };
    }
    private static String weatherName(WeatherFeature.Weather w) {
        return switch(w) { case CLEAR -> "Ясно"; case RAIN -> "Дождь"; case SNOW -> "Снег"; case STORM -> "Шторм"; case BLIZZARD -> "Метель"; };
    }
    private static String fogName(FogFeature.Preset p) {
        return switch(p) { case SOFT -> "Лёгкий"; case DENSE -> "Густой"; case COLD -> "Холодный"; case DREAM -> "Мягкий"; };
    }
    private static String swingName(SwingAnimationFeature.Mode m) {
        return switch(m) { case CLASSIC -> "Классика"; case SNAP -> "Резкий"; case FLOW -> "Плавный"; case ORBIT -> "Орбита"; case HEAVY -> "Тяжёлый"; };
    }

    @Override public boolean shouldPause(){return false;}
    @Override public void close(){ClientConfig.save();super.close();}
}
