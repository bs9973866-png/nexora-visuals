package dev.nexora.client.hud;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.config.ClientConfig.Element;
import dev.nexora.client.render.NexoraText;
import dev.nexora.client.render.UiDraw;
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
            panel(c,0,0,126,31,e.opacity*ClientConfig.hudOpacity*syncPulse);UiDraw.rounded(c,6,5,20,20,6,alpha(ClientConfig.hudAccent,e.opacity*ClientConfig.hudOpacity));UiDraw.outline(c,6,5,20,20,alpha(0x88FFFFFF,e.opacity*ClientConfig.hudOpacity));c.fill(10,9,12,21,alpha(0xFFF7F8FC,e.opacity*ClientConfig.hudOpacity));c.fill(12,9,20,11,alpha(0xFFF7F8FC,e.opacity*ClientConfig.hudOpacity));c.fill(18,9,20,21,alpha(0xFFF7F8FC,e.opacity*ClientConfig.hudOpacity));c.fill(12,19,20,21,alpha(0xFFF7F8FC,e.opacity*ClientConfig.hudOpacity));c.drawText(mc.textRenderer,NexoraText.of("NEXORA"),32,7,e.color,false);c.drawText(mc.textRenderer,NexoraText.of("VISUALS"),32,19,alpha(0xFFB7BBC8,e.opacity*ClientConfig.hudOpacity),false);c.getMatrices().popMatrix();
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
            c.drawText(mc.textRenderer,NexoraText.of(health),10,23,alpha(0xFFB8B8BE,e.opacity*ClientConfig.hudOpacity),false);
            float ratio=target.getMaxHealth()<=0?0:target.getHealth()/target.getMaxHealth();int bw=w-20;
            c.fill(10,39,10+bw,42,alpha(0xFF343439,e.opacity));c.fill(10,39,10+Math.round(bw*MathHelper.clamp(ratio,0,1)),42,alpha(e.color,e.opacity*ClientConfig.hudOpacity));c.getMatrices().popMatrix();
        }
        if(ClientConfig.coordinates.visible&&ClientConfig.showCoordinates){
            Element e=ClientConfig.coordinates;String s=MathHelper.floor(mc.player.getX())+"  "+MathHelper.floor(mc.player.getY())+"  "+MathHelper.floor(mc.player.getZ());
            int w=mc.textRenderer.getWidth(s)+18,right=c.getScaledWindowWidth()-w-12;
            c.getMatrices().pushMatrix();c.getMatrices().translate(right+e.x,12+e.y);c.getMatrices().scale(e.scale*ClientConfig.hudScale*e.widthScale,e.scale*ClientConfig.hudScale*e.heightScale);
            panel(c,0,0,w,27,e.opacity*ClientConfig.hudOpacity);c.drawText(mc.textRenderer,NexoraText.of(s),9,9,e.color,false);c.getMatrices().popMatrix();
        }
        NexoraToast.render(c);
    }
    private static int alpha(int color,float opacity){return (Math.max(0,Math.min(255,Math.round(((color>>>24)&255)*opacity)))<<24)|(color&0xFFFFFF);}
    private static void panel(DrawContext c,int x,int y,int w,int h,float opacity){
        UiDraw.rounded(c,x,y,w,h,Math.min(10,h/2),alpha(0xE90D111A,opacity));
        UiDraw.outline(c,x,y,w,h,alpha(0x44FFFFFF,opacity));
        c.fill(x+10,y+1,x+w-10,y+2,alpha(0x55FFFFFF,opacity));
        c.fill(x+10,y+h-2,x+w-10,y+h-1,alpha(0x22FFFFFF,opacity));
    }
}