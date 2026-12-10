package dev.nexora.client.render;
import dev.nexora.client.feature.Feature;import dev.nexora.client.feature.FeatureManager;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;import net.minecraft.client.MinecraftClient;import net.minecraft.client.gui.DrawContext;import net.minecraft.util.math.MathHelper;
/** HUD renderers for the optional utility modules. */
public final class NexoraOverlayModules {
 private NexoraOverlayModules(){} public static void register(){HudRenderCallback.EVENT.register((ctx,tick)->render(ctx));}
 private static boolean on(String n){return FeatureManager.find(n).map(Feature::isEnabled).orElse(false);}
 private static void render(DrawContext c){MinecraftClient mc=MinecraftClient.getInstance();if(mc.player==null||mc.options.hudHidden)return;int sw=c.getScaledWindowWidth(),sh=c.getScaledWindowHeight();
  if(on("Custom Crosshair")){int x=sw/2,y=sh/2,col=0xFFE7DFFF;c.fill(x-7,y-1,x-3,y+1,col);c.fill(x+3,y-1,x+7,y+1,col);c.fill(x-1,y-7,x+1,y-3,col);c.fill(x-1,y+3,x+1,y+7,col);}
  int y=sh-112;if(on("Keystrokes")){int x=sw/2-38;key(c,"W",x+26,y,mc.options.forwardKey.isPressed());key(c,"A",x,y+27,mc.options.leftKey.isPressed());key(c,"S",x+26,y+27,mc.options.backKey.isPressed());key(c,"D",x+52,y+27,mc.options.rightKey.isPressed());key(c,"JUMP",x,y+54,mc.options.jumpKey.isPressed(),78);}
  if(on("Armor Status"))panel(c,12,sh-37,"ARMOR  "+mc.player.getArmor());
  if(on("Potion Status"))panel(c,12,sh-61,"EFFECTS  "+mc.player.getStatusEffects().size());
  if(on("Direction HUD")){float yaw=MathHelper.wrapDegrees(mc.player.getYaw());String dir=yaw>=-45&&yaw<45?"SOUTH":yaw>=45&&yaw<135?"WEST":yaw>=-135&&yaw< -45?"EAST":"NORTH";panel(c,sw/2-43,sh-29,dir+"  "+Math.round(yaw)+"°");}
 }
 private static void panel(DrawContext c,int x,int y,String s){int w=MinecraftClient.getInstance().textRenderer.getWidth(s)+18;UiDraw.rounded(c,x,y,w,20,7,0xD9101219);c.drawText(MinecraftClient.getInstance().textRenderer,NexoraText.of(s),x+9,y+6,0xFFF0EEFA,false);}
 private static void key(DrawContext c,String s,int x,int y,boolean down){key(c,s,x,y,down,24);}
 private static void key(DrawContext c,String s,int x,int y,boolean down,int w){UiDraw.rounded(c,x,y,w,23,6,down?0xFFB7A5FF:0xD91A1D27);int tw=MinecraftClient.getInstance().textRenderer.getWidth(s);c.drawText(MinecraftClient.getInstance().textRenderer,NexoraText.of(s),x+(w-tw)/2,y+7,down?0xFF15131D:0xFFE8E8F0,false);}
}