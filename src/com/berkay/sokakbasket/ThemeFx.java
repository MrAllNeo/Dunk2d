package com.berkay.sokakbasket;
import android.graphics.*;

/** Fixed geometry and cached gradients; no object creation while drawing. */
final class ThemeFx {
 private final Paint p=new Paint(3);private final Path path=new Path();private final RectF oval=new RectF();private final Matrix matrix=new Matrix();
 private final RadialGradient[] glows=new RadialGradient[Catalog.COUNT];
 ThemeFx(){for(int i=0;i<Catalog.COUNT;i++)glows[i]=new RadialGradient(0,0,1,new int[]{(Catalog.PRIMARY[i]&0xffffff)|0x99000000,0x00000000},null,Shader.TileMode.CLAMP);}
 private int tint(int color,int alpha){return (color&0xffffff)|(Math.max(0,Math.min(255,alpha))<<24);}
 private void color(int color){p.setShader(null);p.setColor(color);p.setStyle(Paint.Style.FILL);}
 private void glow(Canvas c,float x,float y,float r,int skin,float intensity){matrix.setScale(r,r);matrix.postTranslate(x,y);glows[skin].setLocalMatrix(matrix);p.setShader(glows[skin]);p.setAlpha((int)(255*intensity));p.setStyle(Paint.Style.FILL);c.drawCircle(x,y,r,p);p.setShader(null);p.setAlpha(255);}
 void star(Canvas c,float x,float y,float size,float angle,int color){
  path.rewind();for(int i=0;i<10;i++){double a=angle+i*Math.PI/5;float r=size*(i%2==0?1:.38f),xx=x+(float)Math.sin(a)*r,yy=y+(float)Math.cos(a)*r;if(i==0)path.moveTo(xx,yy);else path.lineTo(xx,yy);}path.close();color(color);c.drawPath(path,p);
 }
 private void flames(Canvas c,float x,float y,float radius,float time,int skin,int count,float angle){
  c.save();c.translate(x,y);c.rotate(angle);glow(c,0,-radius*.6f,radius*3,skin,.75f);
  for(int i=0;i<count;i++){
   float phase=time*8+i*2.399f,bx=(float)Math.sin(i*2.399)*radius*.82f,base=-(float)Math.sqrt(Math.max(0,radius*radius-bx*bx))*.7f;
   float height=radius*(1.1f+1.3f*(.5f+.5f*(float)Math.sin(phase))),sway=(float)Math.sin(phase*1.7f)*radius*.45f,w=radius*.36f;
   path.rewind();path.moveTo(bx-w,base+radius*.6f);path.quadTo(bx-w*1.8f,base-height*.4f,bx+sway,base-height);path.quadTo(bx+w,base-height*.25f,bx+w,base+radius*.5f);path.close();color(tint(i%3==0?Catalog.SECONDARY[skin]:Catalog.PRIMARY[skin],190));c.drawPath(path,p);
   path.rewind();path.moveTo(bx-w*.4f,base+radius*.3f);path.quadTo(bx-w*.5f,base-height*.2f,bx+sway*.4f,base-height*.55f);path.lineTo(bx+w*.4f,base+radius*.3f);path.close();color(0xdffff2ae);c.drawPath(path,p);
  }c.restore();
 }
 void ball(Canvas c,float x,float y,float r,int skin,float time,float vx,float vy){
  if(skin==0||skin==5)return;int a=Catalog.PRIMARY[skin],b=Catalog.SECONDARY[skin];String kind=Catalog.EFFECT[skin];
  if(kind.equals("flame")){float angle=Math.abs(vx)+Math.abs(vy)>100?(float)Math.toDegrees(Math.atan2(-vy,-vx))+90:0;flames(c,x,y,r,time,skin,9,angle);return;}
  glow(c,x,y,r*2.8f,skin,.70f);
  if(kind.equals("star")){for(int j=0;j<7;j++){double angle=time*(j%2==0?1:-1)+j*2.4;float dist=r*(1.3f+.7f*(j%3));star(c,x+(float)Math.cos(angle)*dist,y+(float)Math.sin(angle)*dist*.65f,2.5f+j%3,time+j,tint(j%2==0?a:b,210));}}
  else if(kind.equals("bolt")||kind.equals("circuit")){
   path.rewind();for(int j=0;j<=16;j++){double angle=j*Math.PI/8;float dist=r*(1.5f+.25f*(float)Math.sin(time*20+j*4)),xx=x+(float)Math.cos(angle)*dist,yy=y+(float)Math.sin(angle)*dist;if(j==0)path.moveTo(xx,yy);else path.lineTo(xx,yy);}color(tint(a,190));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.4f);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);
  }else{
   int n=kind.equals("petal")?6:4;
   for(int j=0;j<n;j++){double ang=time*1.4+j*2*Math.PI/n;float xx=x+(float)Math.cos(ang)*r*1.8f,yy=y+(float)Math.sin(ang)*r*1.3f;
    if(kind.equals("ice")||kind.equals("crown")||kind.equals("ankh"))star(c,xx,yy,2.8f,time,tint(b,200));
    else{color(tint(j%2==0?a:b,170));c.drawCircle(xx,yy,kind.equals("toxic")?3.5f:2.2f,p);}}
  }
 }
 void hoopBack(Canvas c,float x,float y,int skin,float time){
  if(skin==4){portal(c,x,y+15,time,false);return;}
  if(skin==3||skin==13){flames(c,x,y-2,13,time,skin,8,0);flames(c,x-19,y-1,7,time+.8f,skin,4,0);flames(c,x+19,y-1,7,time+.3f,skin,4,0);}
  else if(skin>=3){glow(c,x,y,42,skin,.42f);for(int i=0;i<4;i++){double a=time+i*Math.PI/2;star(c,x+(float)Math.cos(a)*29,y+(float)Math.sin(a)*8,2.3f,time,Catalog.SECONDARY[skin]);}}
 }
 void portal(Canvas c,float x,float y,float time,boolean front){
  c.save();c.translate(x,y);if(!front){glow(c,0,0,43,4,.95f);color(0xff080410);oval.set(-22,-11,22,11);c.drawOval(oval,p);}
  color(front?0xffebadff:0xff9e51ff);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(front?2:3);oval.set(-24,-12,24,12);c.drawArc(oval,front?0:180,180,false,p);
  if(!front){for(int j=0;j<4;j++){float r=6+j*4;color(tint(j%2==0?Catalog.PRIMARY[4]:Catalog.SECONDARY[4],190-j*25));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.1f);oval.set(-r,-r*.46f,r,r*.46f);c.save();c.rotate(time*65+j*27);c.drawArc(oval,0,240,false,p);c.restore();}}
  p.setStyle(Paint.Style.FILL);c.restore();
 }
 void trail(Canvas c,float ax,float ay,float bx,float by,float strength,int skin,int index,float time){
  int color=Catalog.PRIMARY[skin];p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
  p.setStrokeWidth(3+strength*14);p.setColor(tint(color,(int)(strength*42)));c.drawLine(ax,ay,bx,by,p);
  p.setStrokeWidth(1.2f+strength*5);p.setColor(tint(color,(int)(strength*180)));c.drawLine(ax,ay,bx,by,p);
  p.setStrokeWidth(.6f+strength*1.6f);p.setColor(tint(Catalog.SECONDARY[skin],(int)(strength*220)));c.drawLine(ax,ay,bx,by,p);p.setStyle(Paint.Style.FILL);
  if(Catalog.EFFECT[skin].equals("star")&&index%2==0)star(c,bx,by,2+strength*3,time+index,tint(Catalog.SECONDARY[skin],(int)(strength*200)));
  else if(skin==3||skin==13){glow(c,bx,by,5+strength*10,skin,strength*.5f);}
 }
 void basket(Canvas c,float x,float y,float progress,int skin,boolean clean){
  float fade=Math.max(0,1-progress),r=25+progress*66;glow(c,x,y,60+progress*20,skin,fade*.8f);
  color(tint(Catalog.PRIMARY[skin],(int)(fade*230)));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.5f*fade+.3f);oval.set(x-r,y-r*.35f,x+r,y+r*.35f);c.drawOval(oval,p);
  p.setColor(tint(Catalog.SECONDARY[skin],(int)(fade*170)));oval.set(x-r*.75f,y-r*.75f,x+r*.75f,y+r*.75f);c.drawOval(oval,p);p.setStyle(Paint.Style.FILL);
  for(int j=0;j<(clean?12:7);j++){double a=j*2*Math.PI/(clean?12:7);star(c,x+(float)Math.cos(a)*r,y+(float)Math.sin(a)*r*.65f,(clean?5:3)*fade,progress*3+j,tint(j%2==0?Catalog.PRIMARY[skin]:Catalog.SECONDARY[skin],(int)(fade*230)));}
 }
}
