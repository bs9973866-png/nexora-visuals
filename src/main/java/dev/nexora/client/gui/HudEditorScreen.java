package dev.nexora.client.gui;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.config.ClientConfig.Element;
import dev.nexora.client.render.NexoraText;
import dev.nexora.client.render.UiDraw;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Per-widget HUD editor: select, drag, scale, fade, recolor and toggle widgets. */
public final class HudEditorScreen extends Screen {
    private static final String[] NAMES={"WATERMARK","DYNAMIC ISLAND","TARGET INFO","COORDINATES"};
    private static final Element[] ELEMENTS={ClientConfig.watermark,ClientConfig.island,ClientConfig.targetInfo,ClientConfig.coordinates};
    private int selected=0;private boolean dragging;private double lastX,lastY;
    private int previewX,previewY;
    public HudEditorScreen(){super(Text.literal("NEXORA HUD EDITOR"));}
    private Element current(){return ELEMENTS[selected];}
    private void base(int i){return;}
    private int bx(int i){return switch(i){case 0->12;case 1->width/2-55;case 2->12;default->width-150;};}
    private int by(int i){return switch(i){case 0,1,3->12;default->height-58;};}
    @Override public void render(DrawContext c,int mx,int my,float d){
        c.fill(0,0,width,height,0xC9000000);
        for(int x=0;x<width;x+=24)c.fill(x,0,x+1,height,0x16FFFFFF);
        for(int y=0;y<height;y+=24)c.fill(0,y,width,y+1,0x16FFFFFF);
        int left=18,top=18;UiDraw.rounded(c,left,top,190,178,10,0xF20D0D12);
        c.drawText(textRenderer,NexoraText.of("HUD ELEMENTS"),left+12,top+12,0xFFFFFFFF,false);
        for(int i=0;i<NAMES.length;i++){int y=top+38+i*31;boolean on=i==selected;UiDraw.rounded(c,left+8,y,174,25,6,on?0xFF33303F:0xFF19191F);c.drawText(textRenderer,NexoraText.of(NAMES[i]),left+17,y+8,on?0xFFFFFFFF:0xFFAAAAAF,false);c.fill(left+160,y+9,left+168,y+17,ELEMENTS[i].visible?0xFF9CE6C0:0xFF55555B);}
        Element e=current();int x=bx(selected)+e.x,y=by(selected)+e.y;
        int w=selected==2?140:selected==3?138:selected==1?110:112,h=selected==2?46:27;
        c.getMatrices().pushMatrix();c.getMatrices().translate(x,y);c.getMatrices().scale(e.scale,e.scale);
        UiDraw.rounded(c,0,0,w,h,7,((int)(217*e.opacity)<<24)|0x000B0B10);
        c.fill(0,0,3,h,e.color);c.drawText(textRenderer,NexoraText.of(NAMES[selected]+"  /  PREVIEW"),10,9,e.color,false);c.getMatrices().popMatrix();
        int py=height-68;UiDraw.rounded(c,18,py,width-36,50,8,0xE6101016);
        c.drawText(textRenderer,NexoraText.of("DRAG: MOVE     WHEEL: SIZE     SHIFT+WHEEL: OPACITY     RIGHT CLICK: SHOW/HIDE     C: COLOR"),30,py+10,0xFFFFFFFF,false);
        c.drawText(textRenderer,NexoraText.of("SELECTED: "+NAMES[selected]+"    SCALE "+String.format(java.util.Locale.ROOT,"%.2f",e.scale)+"    OPACITY "+String.format(java.util.Locale.ROOT,"%.0f%%",e.opacity*100)),30,py+27,0xFFAAAAB2,false);
        super.render(c,mx,my,d);
    }
    @Override public boolean mouseClicked(Click click,boolean doubled){
        double mx=click.x(),my=click.y();
        if(mx>=26&&mx<=200&&my>=56&&my<=180){int i=(int)((my-56)/31);if(i>=0&&i<4){selected=i;return true;}}
        if(click.button()==1){
            current().visible=!current().visible;
            if(selected==0)ClientConfig.watermarkEnabled=current().visible;
            if(selected==1)ClientConfig.islandEnabled=current().visible;
            if(selected==2)ClientConfig.targetInfoEnabled=current().visible;
            if(selected==3)ClientConfig.showCoordinates=current().visible;
            ClientConfig.save();return true;
        }
        if(click.button()==0){dragging=true;lastX=mx;lastY=my;return true;}
        return super.mouseClicked(click,doubled);
    }
    @Override public boolean mouseDragged(Click click,double dx,double dy){
        double x=click.x(),y=click.y();
        if(dragging&&click.button()==0){current().x+=(int)Math.round(x-lastX);current().y+=(int)Math.round(y-lastY);lastX=x;lastY=y;return true;}return super.mouseDragged(click,dx,dy);
    }
    @Override public boolean mouseReleased(Click click){if(click.button()==0){dragging=false;ClientConfig.save();return true;}return super.mouseReleased(click);}
    @Override public boolean mouseScrolled(double x,double y,double h,double v){
        Element e=current();if(net.minecraft.client.MinecraftClient.getInstance().options.sneakKey.isPressed())e.opacity=ClientConfig.clamp(e.opacity+(float)v*.05f,.1f,1f);else e.scale=ClientConfig.clamp(e.scale+(float)v*.05f,.5f,2f);ClientConfig.save();return true;
    }
    @Override public boolean keyPressed(net.minecraft.client.input.KeyInput input){
        if(input.key()==67){int[] colors={0xFFFFFFFF,0xFFB7A5FF,0xFF7DE2D1,0xFFFFB36B,0xFFFF6F91,0xFF8BB8FF};int n=0;for(int i=0;i<colors.length;i++)if(colors[i]==current().color)n=(i+1)%colors.length;current().color=colors[n];ClientConfig.save();return true;}
        if(input.key()==256||input.key()==257){ClientConfig.save();close();return true;}return super.keyPressed(input);
    }
    @Override public boolean shouldPause(){return false;}
    @Override public void close(){ClientConfig.save();super.close();}
}