package dev.nexora.client.gui;
import dev.nexora.client.config.ClientConfig;import dev.nexora.client.render.NexoraText;import dev.nexora.client.render.UiDraw;import dev.nexora.client.theme.NexraBrand;
import net.minecraft.client.gui.Click;import net.minecraft.client.gui.DrawContext;import net.minecraft.client.gui.screen.Screen;import net.minecraft.text.Text;
/** Global appearance controls wired to live render settings. */
public final class AppearanceScreen extends Screen {
 private int page;private final Screen parent;private static final int[] COLORS={0xFFB7A5FF,0xFF71D6C2,0xFF78A9FF,0xFFFFA86B,0xFFFF7EAA,0xFFE6D879};
 public AppearanceScreen(){this(null);}
 public AppearanceScreen(Screen parent){super(Text.literal("NEXRA APPEARANCE"));this.parent=parent;}
 @Override public void render(DrawContext c,int mx,int my,float d){c.fill(0,0,width,height,0xC9000000);int w=500,h=330,x=(width-w)/2,y=(height-h)/2;UiDraw.rounded(c,x,y,w,h,18,0xF2211438);UiDraw.outline(c,x,y,w,h,0x557E58B8);
  NexraBrand.drawMark(c,x+22,y+19,14,ClientConfig.clickGuiAccent);c.drawText(textRenderer,NexoraText.of("APPEARANCE STUDIO"),x+43,y+19,0xFFF7F0FF,false);c.drawText(textRenderer,NexoraText.of("Tune the NEXRA interface"),x+22,y+38,0xFFBCA8D8,false);
  String[] tabs={"INTERFACE","HUD","EFFECTS"};for(int i=0;i<3;i++){int tx=x+22+i*145;UiDraw.rounded(c,tx,y+67,133,28,8,page==i?0xFF4B2D70:0xFF28183F);c.drawText(textRenderer,NexoraText.of(tabs[i]),tx+14,y+77,page==i?ClientConfig.clickGuiAccent:0xFFD0BDEB,false);}
  String[] labels=page==0?new String[]{"GUI SCALE","ACCENT COLOR","PANEL ROUNDNESS"}:page==1?new String[]{"HUD SCALE","HUD OPACITY","HUD ACCENT"}:new String[]{"CUSTOM PARTICLES","BACKDROP DIM","PARTICLE DENSITY"};
  for(int i=0;i<3;i++){int ry=y+116+i*54;UiDraw.rounded(c,x+22,ry,w-44,43,9,0xFF30204B);c.drawText(textRenderer,NexoraText.of(labels[i]),x+36,ry+16,0xFFF1E8FF,false);
   String val=page==0?(i==0?Math.round(ClientConfig.clickGuiScale*100)+"%":i==1?"CLICK TO CYCLE":ClientConfig.appearanceRoundness+" PX"):page==1?(i==0?Math.round(ClientConfig.hudScale*100)+"%":i==1?Math.round(ClientConfig.hudOpacity*100)+"%":"CLICK TO CYCLE"):(i==0?(ClientConfig.customParticles?"ON":"OFF"):i==1?(ClientConfig.clickGuiBlur?"ON":"OFF"):ClientConfig.particleDensity+"%");
   c.drawText(textRenderer,NexoraText.of(val),x+w-150,ry+16,ClientConfig.clickGuiAccent,false);c.drawText(textRenderer,NexoraText.of("−      +"),x+w-93,ry+16,0xFFD0BDEB,false);}
  c.drawText(textRenderer,NexoraText.of("CLICK VALUE OR +/- TO CHANGE     ESC TO RETURN"),x+22,y+h-25,0xFF9296A5,false);super.render(c,mx,my,d);}
 @Override public boolean mouseClicked(Click click,boolean doubled){int x=(width-500)/2,y=(height-330)/2;double mx=click.x(),my=click.y();
  if(my>=y+67&&my<=y+98&&mx>=x+22&&mx<=x+456){page=Math.max(0,Math.min(2,(int)((mx-(x+22))/145)));return true;}
  if(my>=y+116&&my<=y+275){int row=(int)((my-(y+116))/54);int side=mx>=x+390?1:mx>=x+300?0:2;if(page==0){if(row==0)ClientConfig.clickGuiScale=ClientConfig.clamp(ClientConfig.clickGuiScale+(side==1?.05f:-.05f),.7f,1.5f);if(row==1)ClientConfig.clickGuiAccent=nextColor(ClientConfig.clickGuiAccent);if(row==2)ClientConfig.appearanceRoundness=Math.max(2,Math.min(22,ClientConfig.appearanceRoundness+(side==1?2:-2)));}
  else if(page==1){if(row==0)ClientConfig.hudScale=ClientConfig.clamp(ClientConfig.hudScale+(side==1?.05f:-.05f),.5f,2f);if(row==1)ClientConfig.hudOpacity=ClientConfig.clamp(ClientConfig.hudOpacity+(side==1?.05f:-.05f),.1f,1f);if(row==2)ClientConfig.hudAccent=nextColor(ClientConfig.hudAccent);}
  else{if(row==0)ClientConfig.customParticles=!ClientConfig.customParticles;if(row==1)ClientConfig.clickGuiBlur=!ClientConfig.clickGuiBlur;if(row==2)ClientConfig.particleDensity=Math.max(20,Math.min(200,ClientConfig.particleDensity+(side==1?20:-20)));}ClientConfig.save();return true;}return super.mouseClicked(click,doubled);}
 private int nextColor(int c){for(int i=0;i<COLORS.length;i++)if(COLORS[i]==c)return COLORS[(i+1)%COLORS.length];return COLORS[0];}
 @Override public boolean keyPressed(net.minecraft.client.input.KeyInput input){if(input.key()==256){close();return true;}return super.keyPressed(input);}
 @Override public void close(){ClientConfig.save();if(client!=null)client.setScreen(parent);}@Override public boolean shouldPause(){return false;}
}