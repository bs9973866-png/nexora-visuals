package dev.nexora.client.gui;

import dev.nexora.client.config.ClientConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Lightweight in-game HUD layout editor. Drag the preview to move the whole HUD layer. */
public final class HudEditorScreen extends Screen {
    private boolean dragging;
    private double lastX,lastY;
    public HudEditorScreen(){ super(Text.literal("NEXORA HUD EDITOR")); }

    @Override public void render(DrawContext ctx,int mouseX,int mouseY,float delta) {
        ctx.fill(0,0,width,height,0xB9000000);
        for(int x=0;x<width;x+=24) ctx.fill(x,0,x+1,height,0x120FFFFFF);
        for(int y=0;y<height;y+=24) ctx.fill(0,y,width,y+1,0x120FFFFFF);
        int x=width/2-110+ClientConfig.hudX, y=height/2-70+ClientConfig.hudY;
        ctx.fill(x,y,x+220,y+38,0xE60B0B10);
        ctx.fill(x,y,x+3,y+38,ClientConfig.hudAccent);
        ctx.drawText(textRenderer,"NEXORA",x+13,y+8,0xFFFFFFFF,false);
        ctx.drawText(textRenderer,"HUD PREVIEW  ·  DRAG TO MOVE",x+13,y+22,0xFFAAAAAF,false);
        ctx.fill(x,y+48,x+145,y+76,0xD90B0B10);
        ctx.drawText(textRenderer,"FPS  120   XYZ  0  64  0",x+9,y+58,0xFFEDEDF0,false);
        ctx.fill(12,height-35,Math.min(width-12,330),height-12,0xE6111117);
        ctx.drawText(textRenderer,"DRAG: MOVE  |  WHEEL: SCALE  |  SHIFT+WHEEL: OPACITY  |  ENTER: SAVE",20,height-27,0xFFFFFFFF,false);
        super.render(ctx,mouseX,mouseY,delta);
    }

    @Override public boolean mouseClicked(Click click,boolean doubled) {
        if(click.button()==0){ dragging=true; lastX=click.x(); lastY=click.y(); return true; }
        return super.mouseClicked(click,doubled);
    }
    @Override public boolean mouseDragged(double mouseX,double mouseY,int button,double deltaX,double deltaY) {
        if(dragging && button==0) {
            ClientConfig.hudX+=(int)Math.round(mouseX-lastX);
            ClientConfig.hudY+=(int)Math.round(mouseY-lastY);
            lastX=mouseX; lastY=mouseY; return true;
        }
        return super.mouseDragged(mouseX,mouseY,button,deltaX,deltaY);
    }
    @Override public boolean mouseScrolled(double mouseX,double mouseY,double horizontalAmount,double verticalAmount) {\n        if(net.minecraft.client.gui.screen.Screen.hasShiftDown()) ClientConfig.hudOpacity=Math.max(0.15f,Math.min(1.0f,ClientConfig.hudOpacity+(float)verticalAmount*0.05f));\n        else ClientConfig.hudScale=Math.max(0.65f,Math.min(1.6f,ClientConfig.hudScale+(float)verticalAmount*0.05f));\n        ClientConfig.save(); return true;\n    }\n    @Override public boolean mouseReleased(Click click) {
        if(click.button()==0){ dragging=false; ClientConfig.save(); return true; }
        return super.mouseReleased(click);
    }
    @Override public boolean keyPressed(net.minecraft.client.input.KeyInput input) {
        if(input.key()==256 || input.key()==257){ ClientConfig.save(); close(); return true; }
        return super.keyPressed(input);
    }
    @Override public boolean shouldPause(){ return false; }
    @Override public void close(){ ClientConfig.save(); super.close(); }
}