package dev.nexora.client.render;
import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.Feature;
import dev.nexora.client.feature.FeatureManager;
import dev.nexora.client.feature.impl.WeatherFeature;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import java.util.ArrayDeque;
import java.util.Deque;
/** Compact, independently toggleable NEXORA HUD utilities. */
public final class NexoraOverlayModules {
 private static final Deque<Integer> FPS_HISTORY=new ArrayDeque<>();private static int historyClock;
 private NexoraOverlayModules(){}
 public static void register(){HudRenderCallback.EVENT.register((ctx,tick)->render(ctx));}
 private static boolean on(String n){return FeatureManager.find(n).map(Feature::isEnabled).orElse(false);}
 private static void render(DrawContext c){
  MinecraftClient mc=MinecraftClient.getInstance();if(mc.player==null||mc.world==null||mc.options.hudHidden)return;
  int sw=c.getScaledWindowWidth(),sh=c.getScaledWindowHeight();
  if(on("Custom Crosshair")){int x=sw/2,y=sh/2,col=ClientConfig.clickGuiAccent;int arm=Math.round(ClientConfig.crosshairSize);int gap=Math.max(2,arm/2);c.fill(x-arm,y-1,x-gap,y+1,col);c.fill(x+gap,y-1,x+arm,y+1,col);c.fill(x-1,y-arm,x+1,y-gap,col);c.fill(x-1,y+gap,x+1,y+arm,col);}
  int y=sh-112;
  if(on("Keystrokes")){int x=sw/2-38;key(c,"W",x+26,y,mc.options.forwardKey.isPressed());key(c,"A",x,y+27,mc.options.leftKey.isPressed());key(c,"S",x+26,y+27,mc.options.backKey.isPressed());key(c,"D",x+52,y+27,mc.options.rightKey.isPressed());key(c,"JUMP",x,y+54,mc.options.jumpKey.isPressed(),78);}
  if(on("Armor Status"))panel(c,12,sh-37,"ARMOR  "+mc.player.getArmor());
  if(on("Potion Status"))panel(c,12,sh-61,"EFFECTS  "+mc.player.getStatusEffects().size());
  if(on("Direction HUD")){float yaw=MathHelper.wrapDegrees(mc.player.getYaw());String dir=yaw>=-45&&yaw<45?"SOUTH":yaw>=45&&yaw<135?"WEST":yaw>=-135&&yaw< -45?"EAST":"NORTH";panel(c,sw/2-43,sh-29,dir+"  "+Math.round(yaw)+"°");}
  if(on("Ping HUD")&&mc.getNetworkHandler()!=null){var e=mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());if(e!=null)panel(c,12,sh-85,"PING  "+e.getLatency()+" ms");}
  if(on("Clock HUD")){long t=Math.floorMod(mc.world.getTimeOfDay(),24000L);int h=(int)(t/1000+6)%24,m=(int)((t%1000)*60/1000);panel(c,sw-112,12,String.format("%02d:%02d  DAY %d",h,m,mc.world.getTimeOfDay()/24000+1));}
  if(on("Biome HUD")){String b=mc.world.getBiome(mc.player.getBlockPos()).getKey().map(k->k.getValue().getPath().replace('_',' ').toUpperCase()).orElse("UNKNOWN");panel(c,12,12,"BIOME  "+b);}
  if(on("Totem Counter")){int n=0;for(int i=0;i<mc.player.getInventory().size();i++){var st=mc.player.getInventory().getStack(i);if(st.isOf(Items.TOTEM_OF_UNDYING))n+=st.getCount();}panel(c,12,sh-109,"TOTEMS  "+n);}
  if(on("Item Durability")){var st=mc.player.getMainHandStack();if(st.isDamageable()){int p=Math.round((st.getMaxDamage()-st.getDamage())*100f/st.getMaxDamage());panel(c,sw-145,sh-36,"DURABILITY  "+p+"%");}}
  if(on("Weather HUD"))panel(c,sw-150,38,"NEXORA  "+WeatherFeature.getWeather().name());
  if(on("Entity Distance")){
   var nearby=mc.world.getOtherEntities(mc.player,mc.player.getBoundingBox().expand(20),
      e->e instanceof net.minecraft.entity.LivingEntity living&&living.isAlive()).stream()
      .sorted(java.util.Comparator.comparingDouble(e->e.squaredDistanceTo(mc.player))).limit(3).toList();
   int row=62;
   for(var entity:nearby){panel(c,sw-142,row,entity.getName().getString()+"  "+String.format("%.1fm",Math.sqrt(entity.squaredDistanceTo(mc.player))));row+=23;}
  }
  if(on("Low Health Alert")&&mc.player.getHealth()<=6f){c.fill(0,0,sw,3,0xDFFF465F);c.fill(0,sh-3,sw,sh,0xDFFF465F);c.fill(0,0,3,sh,0xDFFF465F);c.fill(sw-3,0,sw,sh,0xDFFF465F);panel(c,sw/2-53,sh/2+25,"LOW HEALTH");}
  if(on("FPS Graph"))fpsGraph(c,sw-112,sh-66,100,48,mc);
 }
 private static void fpsGraph(DrawContext c,int x,int y,int w,int h,MinecraftClient mc){if(++historyClock%3==0){FPS_HISTORY.addLast(mc.getCurrentFps());while(FPS_HISTORY.size()>w/2)FPS_HISTORY.removeFirst();}UiDraw.rounded(c,x-6,y-6,w+12,h+12,7,0xB9101219);int i=0;for(int fps:FPS_HISTORY){int bh=Math.max(2,Math.min(h,(int)(fps/240f*h)));c.fill(x+i*2,y+h-bh,x+i*2+1,y+h,ClientConfig.clickGuiAccent);i++;}c.drawText(mc.textRenderer,NexoraText.of("FPS "+mc.getCurrentFps()),x,y-3,0xFFFFFFFF,false);}
 private static void panel(DrawContext c,int x,int y,String s){
  var renderer=MinecraftClient.getInstance().textRenderer;
  int w=renderer.getWidth(s)+22;
  UiDraw.glass(c,x,y,w,23,8,ClientConfig.hudOpacity,false);
  c.fill(x+8,y+20,x+w-8,y+21,UiDraw.alpha(ClientConfig.hudAccent,ClientConfig.hudOpacity*.35f));
  c.drawText(renderer,NexoraText.of(s),x+10,y+7,
      UiDraw.alpha(0xFFE8EBF0,ClientConfig.hudOpacity),false);
 }
 private static void key(DrawContext c,String s,int x,int y,boolean down){key(c,s,x,y,down,24);}
 private static void key(DrawContext c,String s,int x,int y,boolean down,int w){
  UiDraw.glass(c,x,y,w,23,6,ClientConfig.hudOpacity,down);
  if(down)UiDraw.rounded(c,x+2,y+2,w-4,19,5,UiDraw.alpha(ClientConfig.hudAccent,ClientConfig.hudOpacity*.86f));
  int tw=MinecraftClient.getInstance().textRenderer.getWidth(s);
  c.drawText(MinecraftClient.getInstance().textRenderer,NexoraText.of(s),x+(w-tw)/2,y+7,
      down?0xFF15181E:UiDraw.alpha(0xFFE8EBF0,ClientConfig.hudOpacity),false);
 }
}
