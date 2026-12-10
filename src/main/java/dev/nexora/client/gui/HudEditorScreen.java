package dev.nexora.client.gui;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.config.ClientConfig.Element;
import dev.nexora.client.render.NexoraText;
import dev.nexora.client.render.UiDraw;
import dev.nexora.client.theme.NexraBrand;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Visual HUD layout studio with drag, independent dimensions, opacity and color. */
public final class HudEditorScreen extends Screen {
 private static final String[] NAMES={"WATERMARK","DYNAMIC ISLAND","TARGET INFO","COORDINATES"};
 private static final Element[] ELEMENTS={ClientConfig.watermark,ClientConfig.island,ClientConfig.targetInfo,ClientConfig.coordinates};
 private static final int[] COLORS={0xFFFFFFFF,0xFFB7A5FF,0xFF7DE2D1,0xFFFFB36B,0xFFFF6F91,0xFF8BB8FF};
 private int selected;private boolean dragging;private double lastX,lastY;
 public HudEditorScreen(){super(Text.literal("NEXRA HUD STUDIO"));}
 private Element current(){return ELEMENTS[selected];}
 private int bx(int i){return switch(i){case 0->225;case 1->width/2-55;case 2->225;default->width-390;};}
 private int by(int i){return switch(i){case 0,1,3->72;default->height-115;};}
 private int previewW(){return selected==2?145:selected==3?138:selected==1?110:112;}
 private int previewH(){return selected==2?46:27;}
 @Override public void render(DrawContext c,int mx,int my,float d){
  c.fill(0,0,width,height,0xD61B1030);
  for(int x=0;x<width;x+=28)c.fill(x,0,x+1,height,0x187A58B5);
  for(int y=0;y<height;y+=28)c.fill(0,y,width,y+1,0x187A58B5);
  int left=18,top=18;UiDraw.rounded(c,left,top,190,205,12,0xF2241640);
  NexraBrand.drawMark(c,left+13,top+12,14,ClientConfig.clickGuiAccent);c.drawText(textRenderer,NexoraText.of("NEXRA HUD ELEMENTS"),left+33,top+13,0xFFFFF8FF,false);
  for(int i=0;i<NAMES.length;i++){int yy=top+39+i*34;boolean on=i==selected;UiDraw.rounded(c,left+8,yy,174,28,7,on?0xFF58347F:0xFF392451);c.drawText(textRenderer,NexoraText.of(NAMES[i]),left+17,yy+9,on?0xFFFFFFFF:0xFFD0BDEB,false);c.fill(left+159,yy+10,left+167,yy+18,ELEMENTS[i].visible?0xFF8BE0B7:0xFF555A66);}
  Element e=current();int x=bx(selected)+e.x,y=by(selected)+e.y;
  c.getMatrices().pushMatrix();c.getMatrices().translate(x,y);c.getMatrices().scale(e.scale*e.widthScale,e.scale*e.heightScale);
  UiDraw.rounded(c,0,0,previewW(),previewH(),8,((int)(217*e.opacity)<<24)|0x000B0D14);
  c.fill(0,0,3,previewH(),e.color);c.drawText(textRenderer,NexoraText.of(NAMES[selected]+"  /  PREVIEW"),10,9,e.color,false);c.getMatrices().popMatrix();
  int rx=width-212,ry=18;UiDraw.rounded(c,rx,ry,194,292,12,0xF2241640);
  c.drawText(textRenderer,NexoraText.of("ELEMENT STYLE"),rx+13,ry+13,0xFFFFF8FF,false);
  String[] labels={"VISIBILITY","OVERALL SIZE","WIDTH","HEIGHT","OPACITY","COLOR"};
  String[] values={e.visible?"VISIBLE":"HIDDEN",String.format(java.util.Locale.ROOT,"%.2fx",e.scale),String.format(java.util.Locale.ROOT,"%.2fx",e.widthScale),String.format(java.util.Locale.ROOT,"%.2fx",e.heightScale),Math.round(e.opacity*100)+"%","CHANGE"};
  for(int i=0;i<labels.length;i++){int yy=ry+40+i*37;c.drawText(textRenderer,NexoraText.of(labels[i]),rx+12,yy+7,0xFFD0BDEB,false);UiDraw.rounded(c,rx+106,yy,75,26,7,0xFF422A63);c.drawText(textRenderer,NexoraText.of(values[i]),rx+113,yy+8,ClientConfig.clickGuiAccent,false);}
  c.drawText(textRenderer,NexoraText.of("DRAG PREVIEW TO MOVE"),rx+13,ry+273,0xFFB69BCF,false);
  c.drawText(textRenderer,NexoraText.of("ARROWS: NUDGE  ·  +/-: SCALE"),rx+13,ry+286,0xFFB69BCF,false);
  int py=height-52;UiDraw.rounded(c,18,py,width-36,34,8,0xE62A1946);
  c.drawText(textRenderer,NexoraText.of("SELECT  ·  DRAG: MOVE  ·  WHEEL: SCALE  ·  SHIFT+WHEEL: OPACITY  ·  V: VISIBILITY  ·  C: COLOR  ·  R: RESET"),30,py+12,0xFFF1E6FF,false);
  super.render(c,mx,my,d);
 }
 @Override public boolean mouseClicked(Click click,boolean doubled){
  double mx=click.x(),my=click.y();int button=click.button();
  if(mx>=26&&mx<=200&&my>=57&&my<=190){int i=(int)((my-57)/34);if(i>=0&&i<4){selected=i;return true;}}
  int rx=width-212,ry=18;
  if(mx>=rx+100&&mx<=rx+190&&my>=ry+40&&my<=ry+40+6*37){int row=(int)((my-(ry+40))/37);Element e=current();float dir=button==1?-1f:1f;
   switch(row){case 0->toggleVisible();case 1->e.scale=ClientConfig.clamp(e.scale+dir*.1f,.5f,2f);case 2->e.widthScale=ClientConfig.clamp(e.widthScale+dir*.1f,.65f,1.8f);case 3->e.heightScale=ClientConfig.clamp(e.heightScale+dir*.1f,.65f,1.8f);case 4->e.opacity=ClientConfig.clamp(e.opacity+dir*.05f,.1f,1f);case 5->e.color=nextColor(e.color);}ClientConfig.save();return true;}
  Element preview=current();
  double previewX=bx(selected)+preview.x, previewY=by(selected)+preview.y;
  double previewW=previewW()*preview.scale*preview.widthScale;
  double previewH=previewH()*preview.scale*preview.heightScale;
  boolean overPreview=mx>=previewX&&mx<=previewX+previewW
          &&my>=previewY&&my<=previewY+previewH;
  if(button==1&&overPreview){toggleVisible();ClientConfig.save();return true;}
  if(button==0&&overPreview){dragging=true;lastX=mx;lastY=my;return true;}
  return super.mouseClicked(click,doubled);
 }
 private void toggleVisible(){Element e=current();e.visible=!e.visible;if(selected==0)ClientConfig.watermarkEnabled=e.visible;if(selected==1)ClientConfig.islandEnabled=e.visible;if(selected==2)ClientConfig.targetInfoEnabled=e.visible;if(selected==3)ClientConfig.showCoordinates=e.visible;}
 private int nextColor(int color){for(int i=0;i<COLORS.length;i++)if(COLORS[i]==color)return COLORS[(i+1)%COLORS.length];return COLORS[0];}
 @Override public boolean mouseDragged(Click click,double dx,double dy){double x=click.x(),y=click.y();if(dragging&&click.button()==0){current().x+=(int)Math.round(x-lastX);current().y+=(int)Math.round(y-lastY);lastX=x;lastY=y;return true;}return super.mouseDragged(click,dx,dy);}
 @Override public boolean mouseReleased(Click click){if(click.button()==0){dragging=false;ClientConfig.save();return true;}return super.mouseReleased(click);}
 @Override public boolean mouseScrolled(double x,double y,double h,double v){Element e=current();if(net.minecraft.client.MinecraftClient.getInstance().options.sneakKey.isPressed())e.opacity=ClientConfig.clamp(e.opacity+(float)v*.05f,.1f,1f);else e.scale=ClientConfig.clamp(e.scale+(float)v*.05f,.5f,2f);ClientConfig.save();return true;}
 @Override public boolean keyPressed(net.minecraft.client.input.KeyInput input){
  int key=input.key();Element e=current();int nudge=(input.modifiers() & GLFW.GLFW_MOD_SHIFT)!=0?10:2;
  if(key==GLFW.GLFW_KEY_LEFT){e.x-=nudge;}
  else if(key==GLFW.GLFW_KEY_RIGHT){e.x+=nudge;}
  else if(key==GLFW.GLFW_KEY_UP){e.y-=nudge;}
  else if(key==GLFW.GLFW_KEY_DOWN){e.y+=nudge;}
  else if(key==GLFW.GLFW_KEY_EQUAL||key==GLFW.GLFW_KEY_KP_ADD){e.scale=ClientConfig.clamp(e.scale+0.05f,.5f,2f);}
  else if(key==GLFW.GLFW_KEY_MINUS||key==GLFW.GLFW_KEY_KP_SUBTRACT){e.scale=ClientConfig.clamp(e.scale-0.05f,.5f,2f);}
  else if(key==GLFW.GLFW_KEY_C){e.color=nextColor(e.color);}
  else if(key==GLFW.GLFW_KEY_V){toggleVisible();}
  else if(key==GLFW.GLFW_KEY_R){e.x=0;e.y=0;e.scale=1f;e.widthScale=1f;e.heightScale=1f;e.opacity=.88f;e.color=0xFFFFFFFF;e.visible=true;}
  else if(key==GLFW.GLFW_KEY_ESCAPE||key==GLFW.GLFW_KEY_ENTER){ClientConfig.save();close();return true;}
  else return super.keyPressed(input);
  ClientConfig.save();return true;
 }
 @Override public boolean shouldPause(){return false;}@Override public void close(){ClientConfig.save();super.close();}
}