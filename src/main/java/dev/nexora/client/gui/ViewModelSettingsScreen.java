package dev.nexora.client.gui;

import dev.nexora.client.config.ClientConfig;
import dev.nexora.client.feature.impl.ViewModelFeature;
import dev.nexora.client.render.NexoraText;
import dev.nexora.client.render.UiDraw;
import dev.nexora.client.theme.NexraBrand;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Mouse-driven numeric sliders for every View Model axis. */
public final class ViewModelSettingsScreen extends Screen {
    private static final String[] LABELS={"POSITION X","POSITION Y","POSITION Z","SCALE","ROTATION X","ROTATION Y","ROTATION Z"};
    private static final float[] MIN={-1.5f,-1.5f,-1.5f,.35f,-180,-180,-180};
    private static final float[] MAX={1.5f,1.5f,1.5f,1.75f,180,180,180};
    private int left,top,active=-1;
    public ViewModelSettingsScreen(){super(Text.literal("NEXRA / VIEW MODEL"));}
    private float get(int i){return switch(i){case 0->ViewModelFeature.offsetX;case 1->ViewModelFeature.offsetY;case 2->ViewModelFeature.offsetZ;case 3->ViewModelFeature.scale;case 4->ViewModelFeature.rotationX;case 5->ViewModelFeature.rotationY;default->ViewModelFeature.rotationZ;};}
    private void set(int i,float v){ViewModelFeature.setCustom(i==0?v:ViewModelFeature.offsetX,i==1?v:ViewModelFeature.offsetY,i==2?v:ViewModelFeature.offsetZ,i==3?v:ViewModelFeature.scale,i==4?v:ViewModelFeature.rotationX,i==5?v:ViewModelFeature.rotationY,i==6?v:ViewModelFeature.rotationZ);ClientConfig.save();}
    private void update(int i,double mx){float p=(float)Math.max(0,Math.min(1,(mx-(left+205))/(double)230));set(i,MIN[i]+p*(MAX[i]-MIN[i]));}
    @Override public void render(DrawContext c,int mx,int my,float d){
        c.fill(0,0,width,height,0xD61B1030);left=(width-500)/2;top=(height-330)/2;
        UiDraw.rounded(c,left,top,500,330,14,0xF2211438);UiDraw.outline(c,left,top,500,330,0x557E58B8);
        NexraBrand.drawMark(c,left+20,top+16,14,ClientConfig.clickGuiAccent);c.drawText(textRenderer,NexoraText.of("VIEW MODEL / PRECISION CONTROLS"),left+41,top+18,0xFFFFFFFF,false);
        c.drawText(textRenderer,NexoraText.of("DRAG A TRACK TO ADJUST  ·  VALUES SAVE AUTOMATICALLY"),left+20,top+36,0xFFBCA8D8,false);
        for(int i=0;i<7;i++){
            int y=top+78+i*32;float p=(get(i)-MIN[i])/(MAX[i]-MIN[i]);
            c.drawText(textRenderer,NexoraText.of(LABELS[i]),left+20,y,0xFFF1E8FF,false);
            UiDraw.rounded(c,left+205,y+2,230,7,4,0xFF422A63);
            UiDraw.rounded(c,left+205,y+2,Math.max(3,(int)(230*p)),7,4,0xFFA77CFF);
            c.fill(left+205+(int)(230*p)-2,y,left+205+(int)(230*p)+3,y+11,0xFFFFFFFF);
            c.drawText(textRenderer,NexoraText.of(String.format(java.util.Locale.ROOT,"%.2f",get(i))),left+447,y,0xFFFFFFFF,false);
        }
        c.drawText(textRenderer,NexoraText.of("R RESET     ·     ESC CLOSE"),left+20,top+306,0xFFBCA8D8,false);
        super.render(c,mx,my,d);
    }
    @Override public boolean mouseClicked(Click click,boolean doubled){if(click.button()==0){for(int i=0;i<7;i++){int y=top+78+i*32;if(click.y()>=y-5&&click.y()<=y+17&&click.x()>=left+195&&click.x()<=left+440){active=i;update(i,click.x());return true;}}}return super.mouseClicked(click,doubled);}
    @Override public boolean mouseDragged(Click click,double dx,double dy){if(active>=0&&click.button()==0){update(active,click.x());return true;}return super.mouseDragged(click,dx,dy);}
    @Override public boolean mouseReleased(Click click){if(click.button()==0){active=-1;return true;}return super.mouseReleased(click);}
    @Override public boolean keyPressed(net.minecraft.client.input.KeyInput input){if(input.key()==82){ViewModelFeature.reset();ClientConfig.save();return true;}return super.keyPressed(input);}
    @Override public boolean shouldPause(){return false;}
}