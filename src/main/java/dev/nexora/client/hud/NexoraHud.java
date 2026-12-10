package dev.nexora.client.hud;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.config.ClientConfig.Element;
import dev.nexora.client.render.NexoraText;
import dev.nexora.client.render.UiDraw;
import dev.nexora.client.theme.NexraBrand;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.feature.impl.SyncAnimationsFeature;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;

public final class NexoraHud {
    private NexoraHud(){}
    public static void register(){HudRenderCallback.EVENT.register((ctx,tick)->render(ctx));}
    private static void render(DrawContext c){
        boolean sync=FeatureManager.find("Sync Animations").map(f->f.isEnabled()).orElse(false);
        float syncPulse=sync&&!ClientConfig.hudMotionReduction?(float)(0.94+0.06*Math.sin(SyncAnimationsFeature.phase(2.4f)*Math.PI*2.0)):1.0f;
        MinecraftClient mc=MinecraftClient.getInstance();
        if(!ClientConfig.hudEnabled||mc.options.hudHidden||mc.player==null)return;
        if(ClientConfig.watermarkEnabled&&ClientConfig.watermark.visible) {
            Element e=ClientConfig.watermark;c.getMatrices().pushMatrix();c.getMatrices().translate(12+e.x,12+e.y);c.getMatrices().scale(e.scale*ClientConfig.hudScale*e.widthScale,e.scale*ClientConfig.hudScale*e.heightScale);
            panel(c,0,0,126,31,e.opacity*ClientConfig.hudOpacity*syncPulse);UiDraw.rounded(c,6,5,20,20,6,alpha(ClientConfig.hudAccent,e.opacity*ClientConfig.hudOpacity));UiDraw.outline(c,6,5,20,20,alpha(0x88FFFFFF,e.opacity*ClientConfig.hudOpacity));NexraBrand.drawMark(c,10,9,12,alpha(0xFFFFF9FF,e.opacity*ClientConfig.hudOpacity));c.drawText(mc.textRenderer,NexoraText.of("NEXRA"),32,7,e.color,false);c.drawText(mc.textRenderer,NexoraText.of("VISUALS"),32,19,alpha(0xFFB7BBC8,e.opacity*ClientConfig.hudOpacity),false);c.getMatrices().popMatrix();
        }
        if(ClientConfig.islandEnabled&&ClientConfig.island.visible) {
            Element e=ClientConfig.island;String status=ClientConfig.showFps?mc.getCurrentFps()+" FPS":"VISUAL CLIENT";
            String ping=mc.getNetworkHandler()==null?"LOCAL":java.util.Optional.ofNullable(mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid())).map(e2->e2.getLatency()+" MS").orElse("LOCAL");
            status=status+"  ·  "+ping;
            int w=mc.textRenderer.getWidth(status)+42,center=c.getScaledWindowWidth()/2;
            c.getMatrices().pushMatrix();c.getMatrices().translate(center-w/2+e.x,12+e.y);c.getMatrices().scale(e.scale*ClientConfig.hudScale*e.widthScale,e.scale*ClientConfig.hudScale*e.heightScale);
            panel(c,0,0,w,31,e.opacity*ClientConfig.hudOpacity*syncPulse);UiDraw.rounded(c,9,9,7,7,4,alpha(ClientConfig.hudAccent,e.opacity*ClientConfig.hudOpacity));
            c.drawText(mc.textRenderer,NexoraText.of(status),23,11,e.color,false);c.getMatrices().popMatrix();
        }
        if(ClientConfig.targetInfoEnabled&&ClientConfig.targetInfo.visible&&mc.crosshairTarget instanceof EntityHitResult hit&&hit.getEntity() instanceof LivingEntity target&&target.isAlive()){
            Element e=ClientConfig.targetInfo;String name=target.getName().getString(),health=String.format(java.util.Locale.ROOT,"%.1f / %.1f HP",target.getHealth(),target.getMaxHealth());
            int w=Math.max(mc.textRenderer.getWidth(name),mc.textRenderer.getWidth(health))+24;
            c.getMatrices().pushMatrix();c.getMatrices().translate(12+e.x,c.getScaledWindowHeight()-58+e.y);c.getMatrices().scale(e.scale*ClientConfig.hudScale*e.widthScale,e.scale*ClientConfig.hudScale*e.heightScale);
            panel(c,0,0,w,46,e.opacity*ClientConfig.hudOpacity);c.drawText(mc.textRenderer,NexoraText.of(name),10,8,e.color,false);
            c.drawText(mc.textRenderer,NexoraText.of(health),10,23,alpha(0xFFD7C7F0,e.opacity*ClientConfig.hudOpacity),false);
            float ratio=target.getMaxHealth()<=0?0:target.getHealth()/target.getMaxHealth();int bw=w-20;
            c.fill(10,39,10+bw,42,alpha(0xFF694A91,e.opacity));c.fill(10,39,10+Math.round(bw*MathHelper.clamp(ratio,0,1)),42,alpha(e.color,e.opacity*ClientConfig.hudOpacity));c.getMatrices().popMatrix();
        }
        if(ClientConfig.coordinates.visible&&ClientConfig.showCoordinates){
            Element e=ClientConfig.coordinates;String s=MathHelper.floor(mc.player.getX())+"  "+MathHelper.floor(mc.player.getY())+"  "+MathHelper.floor(mc.player.getZ());
            int w=mc.textRenderer.getWidth(s)+18,right=c.getScaledWindowWidth()-w-12;
            c.getMatrices().pushMatrix();c.getMatrices().translate(right+e.x,12+e.y);c.getMatrices().scale(e.scale*ClientConfig.hudScale*e.widthScale,e.scale*ClientConfig.hudScale*e.heightScale);
            panel(c,0,0,w,27,e.opacity*ClientConfig.hudOpacity);c.drawText(mc.textRenderer,NexoraText.of(s),9,9,e.color,false);c.getMatrices().popMatrix();
        }
        renderUtilityHud(c,mc);
        NexoraToast.render(c);
    }

    private static void renderUtilityHud(DrawContext c,MinecraftClient mc){
        int y=46;
        if(FeatureManager.find("Armor Status").map(f->f.isEnabled()).orElse(false)){
            int pieces=0,damage=0;
            for(net.minecraft.item.ItemStack stack:mc.player.getArmorItems()){
                if(!stack.isEmpty()){pieces++;if(stack.isDamageable())damage+=Math.round(100f*(stack.getMaxDamage()-stack.getDamage())/stack.getMaxDamage());}
            }
            String value="ARMOR  "+pieces+"/4  ·  "+(pieces==0?"—":Math.round((float)damage/pieces)+"%");
            drawUtility(c,mc,value,12,y);y+=30;
        }
        if(FeatureManager.find("Potion Status").map(f->f.isEnabled()).orElse(false)){
            int effects=mc.player.getStatusEffects().size();
            drawUtility(c,mc,"EFFECTS  "+effects+" ACTIVE",12,y);y+=30;
        }
        if(FeatureManager.find("Direction HUD").map(f->f.isEnabled()).orElse(false)){
            String[] dirs={"S","SW","W","NW","N","NE","E","SE"};
            int index=Math.floorMod(Math.round(mc.player.getYaw()/45f)+4,8);
            drawUtility(c,mc,"HEADING  "+dirs[index],12,y);y+=30;
        }
        if(FeatureManager.find("Keystrokes").map(f->f.isEnabled()).orElse(false)){
            String keys=(mc.options.forwardKey.isPressed()?"W":"·")+" "+(mc.options.leftKey.isPressed()?"A":"·")+" "+(mc.options.backKey.isPressed()?"S":"·")+" "+(mc.options.rightKey.isPressed()?"D":"·")+"   "+(mc.options.jumpKey.isPressed()?"JUMP":"—");
            drawUtility(c,mc,"KEYS  "+keys,12,y);
        }
    }
    private static void drawUtility(DrawContext c,MinecraftClient mc,String value,int x,int y){
        int w=mc.textRenderer.getWidth(value)+18;
        UiDraw.rounded(c,x,y,w,24,7,0xD9271740);
        UiDraw.outline(c,x,y,w,24,0x557B59B3);
        c.drawText(mc.textRenderer,NexoraText.of(value),x+9,y+8,0xFFF0E9FF,false);
    }
    private static int alpha(int color,float opacity){return (Math.max(0,Math.min(255,Math.round(((color>>>24)&255)*opacity)))<<24)|(color&0xFFFFFF);}
    private static void panel(DrawContext c,int x,int y,int w,int h,float opacity){
        UiDraw.rounded(c,x,y,w,h,Math.min(10,h/2),alpha(0xE9271740,opacity));
        UiDraw.outline(c,x,y,w,h,alpha(0x557B59B3,opacity));
        c.fill(x+10,y+1,x+w-10,y+2,alpha(0x557B59B3,opacity));
        c.fill(x+10,y+h-2,x+w-10,y+h-1,alpha(0x337B59B3,opacity));
    }
}