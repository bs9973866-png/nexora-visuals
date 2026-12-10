package dev.nexora.client.render;
import dev.nexora.client.config.ClientConfig;
import net.minecraft.client.gui.DrawContext;
public final class UiDraw {
 private UiDraw(){}
 public static void rounded(DrawContext ctx,int x,int y,int width,int height,int radius,int color){
  if(width<=0||height<=0)return;
  int r=Math.max(0,Math.min(Math.min(radius,ClientConfig.appearanceRoundness),Math.min(width/2,height/2)));
  if(r==0){ctx.fill(x,y,x+width,y+height,color);return;}
  for(int row=0;row<height;row++){
   int inset=0;
   if(row<r){double dy=r-row-0.5;inset=(int)Math.ceil(r-Math.sqrt(Math.max(0,r*r-dy*dy)));}
   else if(row>=height-r){double dy=row-(height-r)+0.5;inset=(int)Math.ceil(r-Math.sqrt(Math.max(0,r*r-dy*dy)));}
   ctx.fill(x+inset,y+row,x+width-inset,y+row+1,color);
  }
 }
 public static void outline(DrawContext ctx,int x,int y,int w,int h,int color){
  ctx.fill(x+5,y,x+w-5,y+1,color);ctx.fill(x+5,y+h-1,x+w-5,y+h,color);
  ctx.fill(x,y+5,x+1,y+h-5,color);ctx.fill(x+w-1,y+5,x+w,y+h-5,color);
 }
}
