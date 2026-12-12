package com.berkay.sokakbasket;

/** Android-free 120Hz simulation; left target, progressive preview and physical backspin. */
public final class Engine {
    public static final float STEP=1f/120f, GRAVITY=2000f, RADIUS=12.8f, HALF_RIM=25.1f, RIM_TUBE=1.07f;
    public static final float POWER=10.8f, MAX_PULL=140f, BOARD_OFFSET=44f, PREVIEW_DISTANCE=88f;
    public static final int PREVIEW_POINTS=40, MIN_PREVIEW_POINTS=5, READY=0, FLYING=1, SCORED=2, OVER=3;
    public float x,y,vx,vy,originX,originY,hoopX,hoopY,age,rotation,angularVelocity;
    public int state,score,cleanCount,collisionCount,event;
    public boolean touched,clean;
    private int seed=1943;
    private boolean above;
    private final float[] arc=new float[161];
    /** Current run only: attempts 1–20 are fully assisted. */
    public float guideMultiplier(){return (float)Math.pow(.85,Math.max(0,score)/20);}
    public float guideLength(float full){return Math.min(full,Math.max(PREVIEW_DISTANCE,full*guideMultiplier()));}
    public Engine(){reset();}
    public void reset(){score=cleanCount=collisionCount=event=0;seed=1943;prepare();}
    private float random(){seed=seed*1664525+1013904223;return (seed>>>8)/16777216f;}
    public void prepare(){
        hoopX=score==0?108:88+random()*108;hoopY=score==0?348:285+random()*190;
        originX=score==0?306:302+random()*36;originY=650;
        x=originX;y=originY;vx=vy=age=rotation=angularVelocity=0;
        state=READY;touched=clean=above=false;event=0;
    }
    public boolean shoot(float dx,float dy){
        if(state!=READY||!Float.isFinite(dx)||!Float.isFinite(dy))return false;
        float len=(float)Math.hypot(dx,dy);if(len<12)return false;
        float f=len>MAX_PULL?MAX_PULL/len:1;vx=-dx*f*POWER;vy=-dy*f*POWER;
        float spin=Math.max(360,Math.min(1000,Math.abs(vx)/RADIUS*57.29578f*.72f));
        angularVelocity=vx<=0?spin:-spin;state=FLYING;age=0;return true;
    }
    /** Equal arc-length dots, bounded storage; no allocations during dragging. */
    public int preview(float dx,float dy,float[] out){
        float len=(float)Math.hypot(dx,dy);if(!Float.isFinite(len)||len<1||out.length<2)return 0;
        float f=len>MAX_PULL?MAX_PULL/len:1,sx=-dx*f*POWER,sy=-dy*f*POWER;
        float end=Math.min(2f,(-sy+(float)Math.sqrt(sy*sy+2*GRAVITY*(735-originY)))/GRAVITY);
        float disc=sy*sy-2*GRAVITY*(originY-hoopY);
        if(sy<0&&disc>=0)end=Math.min(end,(-sy+(float)Math.sqrt(disc))/GRAVITY);
        if(sx<0)end=Math.min(end,(8-originX)/sx);else if(sx>0)end=Math.min(end,(392-originX)/sx);
        end=Math.max(.001f,end);arc[0]=0;float lastX=originX,lastY=originY;
        for(int i=1;i<arc.length;i++){
            float t=end*i/160,xx=originX+sx*t,yy=originY+sy*t+.5f*GRAVITY*t*t;
            arc[i]=arc[i-1]+(float)Math.hypot(xx-lastX,yy-lastY);lastX=xx;lastY=yy;
        }
        float length=guideLength(arc[160]);
        int count=Math.min(out.length/2,Math.max(MIN_PREVIEW_POINTS,Math.min(PREVIEW_POINTS,Math.round(length/18))));
        int segment=1;
        for(int i=0;i<count;i++){
            float at=length*(i+1)/count;
            while(segment<160&&arc[segment]<at)segment++;
            float span=arc[segment]-arc[segment-1],part=span>0?(at-arc[segment-1])/span:0;
            float t=end*(segment-1+part)/160;
            out[i*2]=originX+sx*t;out[i*2+1]=originY+sy*t+.5f*GRAVITY*t*t;
        }
        return count;
    }
    public void step(float dt){
        event=0;if(state==READY||state==OVER)return;
        float prevX=x,prevY=y;age+=dt;x+=vx*dt;y+=vy*dt+.5f*GRAVITY*dt*dt;vy+=GRAVITY*dt;rotation=(rotation+angularVelocity*dt)%360;
        if(state==FLYING){
            if(y<hoopY-RADIUS)above=true;
            collidePoint(hoopX-HALF_RIM,hoopY,RIM_TUBE,4);collidePoint(hoopX+HALF_RIM,hoopY,RIM_TUBE,4);
            float by=Math.max(hoopY-75,Math.min(hoopY+9,y));collidePoint(hoopX-BOARD_OFFSET,by,2.7f,5);
            if(above&&vy>0&&prevY<hoopY&&y>=hoopY){
                float t=(hoopY-prevY)/(y-prevY),crossingX=prevX+(x-prevX)*t,clearance=HALF_RIM-RADIUS-RIM_TUBE;
                if(crossingX>hoopX-clearance&&crossingX<hoopX+clearance){state=SCORED;score++;clean=!touched;if(clean)cleanCount++;age=0;event=clean?2:1;}
            }
            if(state==FLYING&&((y>738&&vy>0)||x< -75||x>475||age>5)){state=OVER;event=3;}
        }
    }
    private void collidePoint(float cx,float cy,float radius,int soundEvent){
        float dx=x-cx,dy=y-cy,rr=RADIUS+radius,d2=dx*dx+dy*dy;if(d2>=rr*rr)return;
        float d=(float)Math.sqrt(d2),nx=d>.0001f?dx/d:0,ny=d>.0001f?dy/d:-1;x=cx+nx*(rr+.03f);y=cy+ny*(rr+.03f);
        float dot=vx*nx+vy*ny;if(dot<0){vx-=1.68f*dot*nx;vy-=1.68f*dot*ny;vx*=.975f;vy*=.975f;angularVelocity*=.86f;touched=true;collisionCount++;if(event==0)event=soundEvent;}
    }
}
