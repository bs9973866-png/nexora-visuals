package dev.nexora.client.gui;


import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureCategory;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.hud.NexoraToast;
import dev.nexora.client.feature.impl.ViewModelFeature;
import dev.nexora.client.feature.impl.WeatherFeature;
import dev.nexora.client.feature.impl.FogFeature;
import dev.nexora.client.feature.impl.SwingAnimationFeature;
import dev.nexora.client.feature.impl.WorldTweaksFeature;
import dev.nexora.client.render.NexoraText;
import dev.nexora.client.render.UiDraw;
import dev.nexora.client.theme.NexraBrand;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Responsive NEXRA control center. Mouse wheel changes and persists UI scale. */
public final class ClickGuiScreen extends Screen {
    private static final int W=620, H=410;
    private FeatureCategory selected=FeatureCategory.COMBAT;
    private int featureStartY;
    private int moduleScroll;
    private boolean enabledOnly;
    private double scale=1.0;

    public ClickGuiScreen(){super(Text.literal("NEXRA CONTROL CENTER"));}

    private double logicalX(double x){return (x-width/2.0)/scale+W/2.0;}
    private double logicalY(double y){return (y-height/2.0)/scale+H/2.0;}

    @Override public void render(DrawContext c,int mouseX,int mouseY,float delta){
        scale=ClientConfig.clickGuiScale;
        double hoverX=logicalX(mouseX),hoverY=logicalY(mouseY);
        c.fill(0,0,width,height,ClientConfig.clickGuiBlur?0xB8000000:0x78000000);
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(width/2f,height/2f);
        c.getMatrices().scale((float)scale,(float)scale);
        c.getMatrices().translate(-W/2f,-H/2f);

        UiDraw.rounded(c,0,0,W,H,20,0xF2211438);
        UiDraw.outline(c,0,0,W,H,0x557E58B8);
        UiDraw.rounded(c,3,3,W-6,H-6,18,0x18331A55);
        UiDraw.rounded(c,1,1,W-2,58,17,0xFF321B55);
        c.fill(1,48,W-1,59,0xFF321B55);
        c.fill(22,58,W-22,59,0x447A54B5);

        UiDraw.rounded(c,20,17,27,27,9,ClientConfig.clickGuiAccent);
        NexraBrand.drawMark(c,25,22,16,0xFFF5ECFF);
        c.drawText(textRenderer,NexoraText.of("NEXRA"),58,18,0xFFF7F0FF,false);
        c.drawText(textRenderer,NexoraText.of("ЦЕНТР УПРАВЛЕНИЯ"),58,34,0xFFC4A9E8,false);
        UiDraw.rounded(c,W-183,17,158,27,9,0xFF43266B);
        c.drawText(textRenderer,NexoraText.of("СТУДИЯ ВНЕШНЕГО ВИДА  ↗"),W-174,26,ClientConfig.clickGuiAccent,false);
        int activeCount=(int)FeatureManager.all().stream().filter(Feature::isEnabled).count();
        UiDraw.rounded(c,W-183,49,158,3,2,0xFF60418B);
        UiDraw.rounded(c,W-183,49,Math.max(3,158*activeCount/Math.max(1,FeatureManager.all().size())),3,2,ClientConfig.clickGuiAccent);

        UiDraw.rounded(c,18,76,145,H-98,12,0xFF28183F);
        int i=0;
        for(FeatureCategory category:FeatureCategory.values()){
            int iy=91+i*39;
            boolean active=category==selected;
            boolean hovered=hoverX>=26&&hoverX<=155&&hoverY>=iy-5&&hoverY<=iy+26;
            if(active||hovered)UiDraw.rounded(c,26,iy-5,129,31,8,active?0xFF4B2D70:0xFF392451);
            if(active)c.fill(26,iy+2,28,iy+20,ClientConfig.clickGuiAccent);
            c.drawText(textRenderer,NexoraText.of(category.title()),38,iy+5,
                    active?0xFFF7F0FF:0xFFD0BDEB,false);
            int total=FeatureManager.byCategory(category).size();
            int enabled=(int)FeatureManager.byCategory(category).stream().filter(Feature::isEnabled).count();
            c.drawText(textRenderer,NexoraText.of(enabled+"/"+total),124,iy+5,
                    active?ClientConfig.clickGuiAccent:0xFFA78ACD,false);
            i++;
        }

        int contentX=185;
        int enabledInCategory=(int)FeatureManager.byCategory(selected).stream().filter(Feature::isEnabled).count();
        c.drawText(textRenderer,NexoraText.of(selected.title().toUpperCase()+"  /  "+enabledInCategory+" ВКЛЮЧЕНО"),contentX,82,0xFFF7F0FF,false);
        c.drawText(textRenderer,NexoraText.of("Персональная панель визуальных эффектов"),contentX,100,0xFFBCA8D8,false);
        UiDraw.rounded(c,W-238,91,105,23,7,enabledOnly?0xFF54377D:0xFF302047);
        c.drawText(textRenderer,NexoraText.of(enabledOnly?"● ВКЛЮЧЁННЫЕ":"ВСЕ МОДУЛИ"),W-230,99,enabledOnly?ClientConfig.clickGuiAccent:0xFFE1D2F5,false);
        boolean anyEnabled=FeatureManager.byCategory(selected).stream().anyMatch(Feature::isEnabled);
        UiDraw.rounded(c,W-126,91,108,23,7,0xFF302047);
        c.drawText(textRenderer,NexoraText.of(anyEnabled?"ВЫКЛ. ВСЕ":"ВКЛ. ВСЕ"),W-111,99,0xFFE1D2F5,false);
        featureStartY=128;
        int row=0;
        var visibleFeatures=FeatureManager.byCategory(selected).stream().filter(f->!enabledOnly||f.isEnabled()).toList();
        int rows=(visibleFeatures.size()+1)/2;
        int maxScroll=Math.max(0,rows-3);
        moduleScroll=Math.max(0,Math.min(moduleScroll,maxScroll));
        for(Feature f:visibleFeatures.stream().skip(moduleScroll*2L).limit(6).toList()){
            int col=row%2, line=row/2;
            int cardX=contentX+col*207, cardY=featureStartY+line*75;
            if(cardY+65>H-48)break;
            int cardW=196;
            boolean hovered=hoverX>=cardX&&hoverX<=cardX+cardW&&hoverY>=cardY&&hoverY<=cardY+65;
            int cardColor=f.isEnabled()?(hovered?0xFF503276:0xFF392451):(hovered?0xFF34204D:0xFF28183C);
            UiDraw.rounded(c,cardX,cardY,cardW,65,11,cardColor);
            UiDraw.outline(c,cardX,cardY,cardW,65,f.isEnabled()?0x887C55B5:hovered?0x557C5BA8:0x337C5BA8);
            if(f.isEnabled())UiDraw.rounded(c,cardX+10,cardY+10,3,44,2,ClientConfig.clickGuiAccent);
            c.drawText(textRenderer,NexoraText.of(russianName(f.getName())),cardX+20,cardY+10,0xFFF1F3F8,false);
            String detail=russianDescription(f.getName());
            if(f instanceof WeatherFeature)detail="Погода: "+weatherName(WeatherFeature.getWeather())+" · ПКМ";
            else if(f instanceof WorldTweaksFeature)detail="Время: "+WorldTweaksFeature.getPreset()+" · ПКМ";
            else if(f instanceof ViewModelFeature)detail="Позиция / вращение · ПКМ";
            else if(f instanceof FogFeature)detail="Туман: "+fogName(FogFeature.getPreset())+" · ПКМ";
            else if(f instanceof SwingAnimationFeature)detail="Удар: "+swingName(SwingAnimationFeature.getMode())+" · ПКМ";
            c.drawText(textRenderer,NexoraText.of(detail.length()>28?detail.substring(0,27)+"…":detail),cardX+20,cardY+31,0xFF9299A8,false);
            UiDraw.rounded(c,cardX+cardW-39,cardY+43,27,14,8,f.isEnabled()?ClientConfig.clickGuiAccent:0xFF414753);
            UiDraw.rounded(c,f.isEnabled()?cardX+cardW-25:cardX+cardW-37,cardY+45,10,10,6,0xFFF3F4F7);
            row++;
        }
        if(maxScroll>0)c.drawText(textRenderer,NexoraText.of("СТРАНИЦА  "+(moduleScroll+1)+" / "+(maxScroll+1)),W-178,365,0xFF777F90,false);

        c.fill(20,H-39,W-20,H-38,0x447A54B5);
        c.drawText(textRenderer,NexoraText.of("RIGHT SHIFT  ЗАКРЫТЬ"),22,H-26,0xFFBCA8D8,false);
        c.drawText(textRenderer,NexoraText.of("HUD РЕДАКТОР  [H]"),W/2-64,H-26,ClientConfig.clickGuiAccent,false);
        c.drawText(textRenderer,NexoraText.of("МАСШТАБ  "+Math.round(scale*100)+"%"),W-185,H-26,0xFFBCA8D8,false);
        c.getMatrices().popMatrix();
    }

    @Override public boolean mouseClicked(Click click,boolean doubled){
        double mx=logicalX(click.x()),my=logicalY(click.y());
        int button=click.button();
        if(button==0&&mx>=W-190&&mx<=W-15&&my>=12&&my<=52){MinecraftClient.getInstance().setScreen(new AppearanceScreen(this));return true;}
        if(button==0&&my>=90&&my<=117&&mx>=W-240&&mx<=W-15){
            if(mx<=W-130){enabledOnly=!enabledOnly;moduleScroll=0;}
            else{
                boolean enable=FeatureManager.byCategory(selected).stream().noneMatch(Feature::isEnabled);
                for(Feature feature:FeatureManager.byCategory(selected))feature.setEnabled(enable);
                NexoraToast.show("NEXRA · "+selected.title(),enable?"Все модули включены":"Все модули выключены");
                ClientConfig.save();
            }
            return true;
        }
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
            if(mx>=22&&mx<=158&&my>=iy-7&&my<=iy+27){selected=category;moduleScroll=0;return true;}
            i++;
        }
        int row=0;
        for(Feature f:FeatureManager.byCategory(selected).stream().filter(f->!enabledOnly||f.isEnabled()).skip(moduleScroll*2L).limit(6).toList()){
            int col=row%2,line=row/2,cardX=185+col*207,ry=featureStartY+line*75;
            if(ry+65>H-48)break;
            if(mx>=cardX&&mx<=cardX+196&&my>=ry&&my<=ry+65){
                if(button==0){
                    f.toggle();
                    NexoraToast.show("NEXRA · "+russianName(f.getName()),f.isEnabled()?"Модуль включён":"Модуль выключен");
                } else if(f instanceof WeatherFeature){
                    WeatherFeature.cycleWeather();
                    NexoraToast.show("ПОГОДА", "Режим: "+weatherName(WeatherFeature.getWeather()));
                } else if(f instanceof FogFeature){
                    FogFeature.cyclePreset();
                    NexoraToast.show("АТМОСФЕРА", "Профиль тумана изменён");
                } else if(f instanceof SwingAnimationFeature){
                    SwingAnimationFeature.cycleMode();
                    NexoraToast.show("АНИМАЦИИ", "Стиль взмаха изменён");
                } else if(f instanceof WorldTweaksFeature){
                    WorldTweaksFeature.cyclePreset();
                    NexoraToast.show("МИР", "Профиль атмосферы изменён");
                } else if(f instanceof ViewModelFeature){
                    MinecraftClient.getInstance().setScreen(new ViewModelSettingsScreen());
                }
                ClientConfig.save();
                return true;
            }
            row++;
        }
        return super.mouseClicked(click,doubled);
    }

    @Override public boolean mouseScrolled(double mouseX,double mouseY,double horizontalAmount,double verticalAmount){
        double lx=logicalX(mouseX),ly=logicalY(mouseY);
        if(lx>=180&&ly>=120&&ly<=H-45){int count=(int)FeatureManager.byCategory(selected).stream().filter(f->!enabledOnly||f.isEnabled()).count();int max=Math.max(0,(count+1)/2-3);moduleScroll=Math.max(0,Math.min(max,moduleScroll+(verticalAmount<0?1:-1)));return true;}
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
            case "Nexra Cape" -> "Плащ NEXRA";
            case "Nexra Name Tags" -> "Теги NEXRA";
            case "Nexra Markers" -> "Метки мира";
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
            case "FPS Boost" -> "Снижает нагрузку рендера NEXRA";
            case "Particle Optimizer" -> "Адаптивный бюджет погоды и эффектов";
            case "ESP Optimizer" -> "Уменьшает радиус и кэширует цели";
            case "Weather Lite" -> "Снижает плотность эффектов погоды";
            case "HUD Motion Reduction" -> "Отключает необязательные пульсации";
            case "Nexra Cape" -> "Фирменный фиолетовый плащ";
            case "Nexra Name Tags" -> "Монограмма NEXRA у имён игроков";
            case "Nexra Markers" -> "Сохраняет точки мира и показывает расстояние";
            default -> "Визуальный модуль NEXRA";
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
