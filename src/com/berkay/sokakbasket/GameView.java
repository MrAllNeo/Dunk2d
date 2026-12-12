package com.berkay.sokakbasket;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.view.*;

/** One GPU Canvas, one bounded background cache, one lifecycle-aware display callback. */
public final class GameView extends View implements Choreographer.FrameCallback {
    private static final int HOME=0, PLAY=1, SHOP=2, END=3, PAUSE=4, PREVIEW=5;
    private static final int INK=0xff192b32, CREAM=0xfffff1d8, ORANGE=0xffff9254, GOLD=0xffffce76, MUTED=0xff9eb1b1;
    private static final String[] TABS={"SAHALAR", "TOPLAR", "POTALAR"};
    private final Engine e=new Engine(),demo=new Engine();
    private final Wallet previewWallet=new Wallet();
    private final ThemeFx fx=new ThemeFx();
    private int page,previewItem;
    private float demoAccum;
    private final Wallet wallet=new Wallet();
    private final SharedPreferences prefs;
    private final Paint p=new Paint(3);
    private final RectF rect=new RectF();
    private final Path path=new Path();
    private final Typeface display, body, scoreFont;
    private final Choreographer clock=Choreographer.getInstance();
    private final GameAudio audio;
    private final float[] px=new float[64], py=new float[64], pvx=new float[64], pvy=new float[64], life=new float[64];
    private final float[] trailX=new float[18], trailY=new float[18];
    private int trailSize, trailCursor, particles, screen=HOME, shopReturn=HOME, tab=0, pointer=-1, earned;
    private float s=1, offsetX, offsetY, downX, downY, pullX, pullY, accum, uiAge=1, toastTime, netTime, trailTime;
    private long lastNanos;
    private boolean running, scheduled, dragging, soundOn=true, musicOn=true, released;
    private Bitmap backdrop;
    private final Art art;
    private final Rect spriteSrc=new Rect();
    private final float[] aimPoints=new float[Engine.PREVIEW_POINTS*2];
    private float spawnAge=1,prevHoopX=e.hoopX,prevHoopY=e.hoopY,impactTime;
    private String scoreText="0", bestText="0", coinsText="0", earnedText="0", cleanText="0", toast="";
    private final String[] purchaseText={"", "", ""};
    private int particlesSeed=123;

    public GameView(Context context) {
        super(context); setFocusable(true); setContentDescription("dunk2d. Sağdaki topu aşağı-sağa çekip soldaki potaya bırak.");
        display=Typeface.createFromAsset(context.getAssets(),"fonts/display.ttf");
        body=Typeface.createFromAsset(context.getAssets(),"fonts/body.ttf");
        scoreFont=Typeface.createFromAsset(context.getAssets(),"fonts/score.ttf");
        prefs=context.getSharedPreferences("basket-v1",Context.MODE_PRIVATE);
        wallet.coins=Math.max(0,prefs.getInt("coins",0)); wallet.best=Math.max(0,prefs.getInt("best",0));
        for(int i=0;i<3;i++) {
            wallet.owned[i]=(prefs.getInt("owned"+i,1)&Catalog.OWNED_MASK)|1;
            int selected=prefs.getInt("selected"+i,0);
            wallet.selected[i]=selected>=0&&selected<Catalog.COUNT&&wallet.has(i,selected)?selected:0;
        }
        soundOn=prefs.getBoolean("sound",true);musicOn=prefs.getBoolean("music",soundOn); updateLabels();
        art=new Art(context.getAssets());art.select(wallet);backdrop=art.background;
        audio=new GameAudio(context,soundOn,musicOn);
    }
    private void save() {
        SharedPreferences.Editor edit=prefs.edit().putInt("coins",wallet.coins).putInt("best",wallet.best).putBoolean("sound",soundOn).putBoolean("music",musicOn);
        for(int i=0;i<3;i++)edit.putInt("owned"+i,wallet.owned[i]).putInt("selected"+i,wallet.selected[i]);
        edit.apply(); updateLabels();
    }
    private void updateLabels() {
        scoreText=Integer.toString(e.score); bestText=Integer.toString(wallet.best); coinsText=Integer.toString(wallet.coins);
        earnedText="+"+earned; cleanText=Integer.toString(e.cleanCount);
        for(int row=0;row<3;row++){int i=page*3+row;if(i>=Catalog.COUNT){purchaseText[row]="";continue;}purchaseText[row]=wallet.selected[tab]==i?"SEÇİLİ":wallet.has(tab,i)?"KULLAN":Wallet.PRICES[tab][i]+" ALTIN";}
    }
    public void resumeLoop(){if(released)return;running=true;lastNanos=0;audio.resume();requestFrame();}
    public void suspendLoop(){running=false;clock.removeFrameCallback(this);scheduled=false;lastNanos=0;accum=0;cancelDrag();if(screen==PLAY)screen=PAUSE;audio.pause();save();}
    public void release(){if(released)return;suspendLoop();released=true;backdrop=null;art.release();audio.release();}
    @Override public void onWindowFocusChanged(boolean focused){super.onWindowFocusChanged(focused);if(focused&&running&&!released)audio.refreshFocus();}
    @Override protected void onDetachedFromWindow(){clock.removeFrameCallback(this);scheduled=false;super.onDetachedFromWindow();}
    private void requestFrame(){if(running&&!scheduled&&!released){scheduled=true;clock.postFrameCallback(this);}}
    private int skin(int category){return screen==PREVIEW?previewWallet.selected[category]:wallet.selected[category];}
    private boolean ambient(){return (screen==HOME||screen==PLAY)&&(skin(1)>0||skin(2)>0);}
    private boolean animating(){return screen==PREVIEW||ambient()||(screen==PLAY&&(e.state==Engine.FLYING||e.state==Engine.SCORED))||particles>0||toastTime>0||uiAge<.20f||netTime>0||spawnAge<.18f||impactTime>0;}
    @Override public void doFrame(long nanos){
        scheduled=false;if(!running||released)return;
        float dt=lastNanos==0?0:Math.min((nanos-lastNanos)/1e9f,.10f);lastNanos=nanos;
        uiAge+=dt;spawnAge+=dt;impactTime=Math.max(0,impactTime-dt); toastTime=Math.max(0,toastTime-dt);netTime=Math.max(0,netTime-dt);
        if(screen==PREVIEW){
            demoAccum+=dt;
            while(demoAccum>=Engine.STEP){demoAccum-=Engine.STEP;demo.step(Engine.STEP);
                if(demo.event==1||demo.event==2){netTime=.42f;burst(demo.hoopX,demo.hoopY,48);playSound(2);}
                if((demo.state==Engine.SCORED&&demo.age>.6f)||demo.state==Engine.OVER){demo.reset();demo.shoot(16.0986f,130);trailSize=0;break;}
            }
            trailX[trailCursor]=demo.x;trailY[trailCursor]=demo.y;trailCursor=(trailCursor+1)%18;trailSize=Math.min(16,trailSize+1);
        }
        if(screen==PLAY&&(e.state==Engine.FLYING||e.state==Engine.SCORED)) {
            accum+=dt;
            while(accum>=Engine.STEP) {
                accum-=Engine.STEP;e.step(Engine.STEP);
                int event=e.event;
                if(event==1||event==2){
                    wallet.basket(event==2,e.score);if(event==2)earned++;
                    save();netTime=.42f;toastTime=.65f;toast=event==2?"DELİKSİZ!  +1 ALTIN":"BASKET!";
                    burst(e.hoopX,e.hoopY, event==2?48:32);playSound(2);
                    performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                }else if(event==3){screen=END;uiAge=0;playSound(3);save();cancelDrag();break;}
                else if(event==4||event==5){playSound(event==4?1:5);impactTime=.12f;}
                if(e.state==Engine.SCORED&&e.age>.44f){prevHoopX=e.hoopX;prevHoopY=e.hoopY;e.prepare();spawnAge=0;netTime=0;trailSize=0;accum=0;break;}
            }
            if(e.state==Engine.FLYING||e.state==Engine.SCORED){
                trailTime+=dt;if(trailTime>.012f){trailTime=0;trailX[trailCursor]=e.x;trailY[trailCursor]=e.y;trailCursor=(trailCursor+1)%18;trailSize=Math.min(16,trailSize+1);}
            }
        }
        particles=0;for(int i=0;i<64;i++)if(life[i]>0){life[i]-=dt;px[i]+=pvx[i]*dt;py[i]+=pvy[i]*dt;pvy[i]+=480*dt;if(life[i]>0)particles++;}
        invalidate();if(animating())requestFrame();else lastNanos=0;
    }
    private float rand(){particlesSeed=particlesSeed*1664525+1013904223;return (particlesSeed>>>8)/16777216f;}
    private void burst(float x,float y,int count){for(int i=0;i<count;i++){px[i]=x;py[i]=y;pvx[i]=(rand()-.5f)*330;pvy[i]=-90-rand()*220;life[i]=.25f+rand()*.40f;}particles=count;}
    private void playSound(int which){audio.play(which);}
    private void start(){e.reset();spawnAge=0;prevHoopX=e.hoopX;prevHoopY=e.hoopY;impactTime=netTime=0;earned=0;screen=PLAY;uiAge=0;trailSize=0;toastTime=0;particles=0;for(int i=0;i<64;i++)life[i]=0;updateLabels();cancelDrag();invalidate();requestFrame();}
    private void cancelDrag(){dragging=false;pointer=-1;pullX=pullY=0;}
    public void back(){
        cancelDrag();
        if(screen==PREVIEW){closePreview();return;}
        if(screen==SHOP)screen=shopReturn;
        else if(screen==PLAY)screen=PAUSE;
        else if(screen==PAUSE){screen=PLAY;lastNanos=0;requestFrame();}
        else if(screen==END){screen=HOME;e.reset();prevHoopX=e.hoopX;prevHoopY=e.hoopY;spawnAge=1;}
        else { ((android.app.Activity)getContext()).finish();return; }
        uiAge=0;invalidate();requestFrame();
    }
    private void openShop(){shopReturn=screen;screen=SHOP;tab=0;page=0;cancelDrag();art.loadPage(tab,page);updateLabels();invalidate();}
    @Override protected void onSizeChanged(int w,int h,int ow,int oh){s=Math.min(w/400f,h/840f);offsetX=(w-400*s)/2;offsetY=(h-840*s)/2;makeBackdrop();}
    private void makeBackdrop(){art.select(screen==PREVIEW?previewWallet:wallet);backdrop=art.background;}
    private void changePage(int delta){int next=Math.max(0,Math.min((Catalog.COUNT-1)/3,page+delta));if(next!=page){page=next;art.loadPage(tab,page);updateLabels();invalidate();}}
    private void startPreview(int item){
        previewItem=item;for(int c=0;c<3;c++)previewWallet.selected[c]=item>=3?item:wallet.selected[c];previewWallet.selected[tab]=item;
        screen=PREVIEW;demo.reset();demo.shoot(16.0986f,130);demoAccum=0;trailSize=0;particles=0;for(int i=0;i<64;i++)life[i]=0;
        netTime=0;makeBackdrop();cancelDrag();lastNanos=0;invalidate();requestFrame();
    }
    private void closePreview(){screen=SHOP;trailSize=0;particles=0;netTime=0;for(int i=0;i<64;i++)life[i]=0;makeBackdrop();art.loadPage(tab,page);lastNanos=0;invalidate();requestFrame();}
    private float ease(float v){v=Math.max(0,Math.min(1,v));return 1-(1-v)*(1-v)*(1-v);}
    @Override protected void onDraw(Canvas canvas){
        canvas.drawColor(INK);canvas.save();canvas.translate(offsetX,offsetY);canvas.scale(s,s);canvas.clipRect(0,0,400,840);
        if(backdrop!=null){
            int w=backdrop.getWidth(),h=backdrop.getHeight(),crop=(int)((w-h*400f/840f)/2);
            spriteSrc.set(Math.max(0,crop),0,w-Math.max(0,crop),h);rect.set(0,0,400,840);
            p.setShader(null);p.setAlpha(255);p.setColor(0xffffffff);canvas.drawBitmap(backdrop,spriteSrc,rect,p);
        }
        Engine scene=screen==PREVIEW?demo:e;
        float t=ease(spawnAge/.18f),hx=prevHoopX+(e.hoopX-prevHoopX)*t,hy=prevHoopY+(e.hoopY-prevHoopY)*t;
        if(screen==HOME){hx=108;hy=438;}else if(screen==PREVIEW){hx=demo.hoopX;hy=demo.hoopY;}
        if(impactTime>0)hy+=(float)Math.sin(impactTime*100)*impactTime*5;
        boolean inGame=screen==PLAY||screen==PAUSE||screen==END||screen==PREVIEW;
        float bx=inGame?scene.x:e.originX,by=inGame?scene.y:e.originY;
        boolean inNet=Math.abs(bx-hx)<42&&by>hy-Engine.RADIUS&&by<hy+65;
        fx.hoopBack(canvas,hx,hy,skin(2),uiAge);
        drawHoop(canvas,hx,hy,skin(2),netTime);
        if(!inNet)drawHoopFront(canvas,hx,hy);
        if(screen==PLAY||screen==PREVIEW){drawTrail(canvas);if(dragging)drawAim(canvas);}
        if(by<820){float pop=scene.state==Engine.READY?.70f+.30f*ease(spawnAge/.16f):1;fx.ball(canvas,bx,by,Engine.RADIUS,skin(1),uiAge,scene.vx,scene.vy);drawBall(canvas,bx,by,Engine.RADIUS*pop,scene.rotation,skin(1));}
        if(inNet)drawHoopFront(canvas,hx,hy);
        if(netTime>0)fx.basket(canvas,hx,hy,1-netTime/.42f,skin(1),scene.clean);
        int spark=Catalog.PRIMARY[skin(1)];
        for(int i=0;i<64;i++)if(life[i]>0){int color=((int)(255*Math.min(1,life[i]*4))<<24)|((i%3==0?Catalog.SECONDARY[skin(1)]:spark)&0xffffff);
            if(i%3==0)fx.star(canvas,px[i],py[i],3.3f,uiAge+i,color);else{p.setShader(null);p.setColor(color);canvas.drawCircle(px[i],py[i],i%2==0?2.2f:1.3f,p);}}
        p.setAlpha(255);
        if(screen==PREVIEW)drawPreviewUi(canvas);else if(screen==HOME)drawHome(canvas);else if(screen==SHOP)drawShop(canvas);else {drawHud(canvas);if(screen==END)drawEnd(canvas);if(screen==PAUSE)drawPause(canvas);}
        canvas.restore();
    }
    private void fill(Canvas c,float x,float y,float w,float h,int color){p.setShader(null);p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawRect(x,y,x+w,y+h,p);}
    private void round(Canvas c,float x,float y,float w,float h,float radius,int color){p.setShader(null);p.setColor(color);p.setStyle(Paint.Style.FILL);rect.set(x,y,x+w,y+h);c.drawRoundRect(rect,radius,radius,p);}
    private void line(Canvas c,float x,float y,float x2,float y2,float width,int color){p.setShader(null);p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x,y,x2,y2,p);p.setStyle(Paint.Style.FILL);}
    private void circle(Canvas c,float x,float y,float r,int color){p.setShader(null);p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawCircle(x,y,r,p);}
    private void text(Canvas c,String t,float x,float y,float size,int color,Typeface font,Paint.Align align){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setTypeface(font);p.setTextSize(size);p.setTextAlign(align);p.setColor(color);c.drawText(t,x,y,p);}
    private void center(Canvas c,String t,float y,float size,int color,Typeface font){text(c,t,200,y,size,color,font,Paint.Align.CENTER);}
    private void oval(Canvas c,float x,float y,float w,float h,int color,boolean stroke){rect.set(x,y,x+w,y+h);p.setShader(null);p.setColor(color);p.setStyle(stroke?Paint.Style.STROKE:Paint.Style.FILL);p.setStrokeWidth(2);c.drawOval(rect,p);p.setStyle(Paint.Style.FILL);}
    private void sprite(Canvas c,Bitmap b,Rect source,float x,float y,float width,float height){
        p.setShader(null);p.setAlpha(255);p.setColor(0xffffffff);p.setStyle(Paint.Style.FILL);rect.set(x,y,x+width,y+height);c.drawBitmap(b,source,rect,p);
    }
    private void model(Canvas c,Bitmap b,float hx,float hy){
        float scale=Engine.HALF_RIM/art.rimHalf;
        sprite(c,b,null,hx-art.anchorX*scale,hy-art.anchorY*scale,b.getWidth()*scale,b.getHeight()*scale);
    }
    private void net(Canvas c,Bitmap b,float hx,float hy){
        int f=netTime<=0?0:1+Math.min(14,(int)((1-netTime/.42f)*15));
        spriteSrc.set(f*Art.NET_SIZE,0,(f+1)*Art.NET_SIZE,Art.NET_SIZE);
        float scale=Engine.HALF_RIM/art.rimHalf;
        sprite(c,b,spriteSrc,hx-art.netAnchorX*scale,hy-art.netAnchorY*scale,Art.NET_SIZE*scale,Art.NET_SIZE*scale);
    }
    private void drawHoop(Canvas c,float hx,float hy,int skin,float ignored){
        model(c,art.board,hx,hy);if(skin!=4)net(c,art.netBack,hx,hy);
    }
    private void drawHoopFront(Canvas c,float hx,float hy){if(skin(2)==4)fx.portal(c,hx,hy+15,uiAge,true);else net(c,art.netFront,hx,hy);model(c,art.rimFront,hx,hy);}
    private void drawBall(Canvas c,float x,float y,float r,float rotation,int skin){
        if(r<=Engine.RADIUS+.1f){float h=Math.max(0,Math.min(1,(y-190)/520));oval(c,x-9-6*h,715,18+12*h,4+h*2,((int)(h*60)<<24)|0x000e1725,false);}
        Bitmap b;Rect source=null;
        if(r>Engine.RADIUS+1){b=art.ballThumbs[skin];}
        else {b=art.ball;int f=((int)(rotation/15)%24+24)%24;spriteSrc.set(f*Art.BALL_SIZE,0,(f+1)*Art.BALL_SIZE,Art.BALL_SIZE);source=spriteSrc;}
        float size=r*2.30f;sprite(c,b,source,x-size/2,y-size/2,size,size);
    }
    private void drawTrail(Canvas c){
        for(int i=1;i<trailSize;i++){int a=(trailCursor-trailSize+i-1+18)%18,b=(a+1)%18;float f=i/(float)trailSize;fx.trail(c,trailX[a],trailY[a],trailX[b],trailY[b],f,skin(1),i,uiAge);}
    }
    private void drawAim(Canvas c){
        float len=(float)Math.hypot(pullX,pullY),factor=len>Engine.MAX_PULL?Engine.MAX_PULL/len:1;
        line(c,e.originX,e.originY,e.originX+pullX*factor,e.originY+pullY*factor,1.3f,0x88fff2d6);
        circle(c,e.originX+pullX*factor,e.originY+pullY*factor,6,0x44fff1d8);
        int count=e.preview(pullX,pullY,aimPoints);
        for(int i=0;i<count;i++){float fade=i/(float)Math.max(1,count-1);circle(c,aimPoints[i*2],aimPoints[i*2+1],2.6f-.9f*fade,((int)(225-150*fade)<<24)|0x00fff5df);}
        float power=Math.min(1,len/Engine.MAX_PULL);
        round(c,148,734,104,4,2,0x66314749);round(c,148,734,104*power,4,2,power<.25f?CREAM:ORANGE);
    }
    private void coin(Canvas c,float x,float y,float radius){circle(c,x,y,radius,GOLD);circle(c,x,y,radius*.72f,0xffe6a94e);line(c,x,y-radius*.38f,x,y+radius*.38f,Math.max(1,radius*.18f),0xffffe5a0);}
    private void walletPill(Canvas c){round(c,278,36,96,38,19,INK);coin(c,298,55,9);text(c,coinsText,359,61,17,CREAM,display,Paint.Align.RIGHT);}
    private void drawHome(Canvas c){
        int fg=skin(0)==0||skin(0)==2||skin(0)==9||skin(0)==10||skin(0)==17?INK:CREAM;
        text(c,"MAHALLE SAHASI / 01",26,61,10,fg,display,Paint.Align.LEFT);walletPill(c);
        text(c,"dunk2d",24,181,72,fg,display,Paint.Align.LEFT);
        text(c,"HER BASKET YENİ BİR ŞANS.",28,207,11,fg,display,Paint.Align.LEFT);
        text(c,"Bir top. Bir pota. Seriyi bozma.",28,232,12,fg,body,Paint.Align.LEFT);
        round(c,27,255,118,28,14,0x22fff1d8);text(c,"REKOR",40,274,10,fg,display,Paint.Align.LEFT);text(c,bestText,132,275,16,fg,display,Paint.Align.RIGHT);
        round(c,22,705,356,109,25,INK);
        text(c,"SAHA SENİN.",42,735,15,CREAM,display,Paint.Align.LEFT);
        text(c,"Çek, bırak. Basket oldukça devam et.",42,754,11,MUTED,body,Paint.Align.LEFT);
        button(c,"OYNA",40,765,235,40,ORANGE,INK);
        round(c,287,765,73,40,11,0xff31474c);text(c,"DÜKKÂN",323,790,10,CREAM,display,Paint.Align.CENTER);
        round(c,25,652,68,36,13,0xdd192b32);text(c,soundOn?"SES AÇIK":"SES KAPALI",59,675,9,CREAM,display,Paint.Align.CENTER);
        round(c,103,652,85,36,13,0xdd192b32);text(c,musicOn?"MÜZİK AÇIK":"MÜZİK KAPALI",145.5f,675,9,CREAM,display,Paint.Align.CENTER);
    }
    private void drawHud(Canvas c){
        int fg=skin(0)==0||skin(0)==2||skin(0)==9||skin(0)==10||skin(0)==17?INK:CREAM;
        round(c,18,36,111,38,13,INK);text(c,"dunk2d",28,62,25,CREAM,display,Paint.Align.LEFT);
        round(c,238,36,89,38,19,INK);coin(c,256,55,8);text(c,coinsText,312,61,16,CREAM,display,Paint.Align.RIGHT);
        round(c,337,36,38,38,14,INK);line(c,351,49,351,61,3,CREAM);line(c,361,49,361,61,3,CREAM);
        round(c,150,84,100,68,19,0xc0192b32);center(c,"S E R İ",103,8,CREAM,display);center(c,scoreText,143,scoreText.length()>3?34:48,ORANGE,scoreFont);
        if(screen==PLAY&&e.state==Engine.READY&&!dragging&&spawnAge>.13f){
            round(c,64,755,272,43,18,0xdf192b32);center(c,e.score==0?"Topu aşağı-sağa çek, bırak.":"Bir basket daha. Devam!",782,12,CREAM,body);
            circle(c,e.x+2,e.y+27,1.5f,CREAM);line(c,e.x+4,e.y+33,e.x+12,e.y+46,1.1f,0xbbfff1d8);line(c,e.x+12,e.y+46,e.x+7,e.y+43,1.1f,0xbbfff1d8);line(c,e.x+12,e.y+46,e.x+12,e.y+40,1.1f,0xbbfff1d8);
        }
        if(toastTime>0&&screen==PLAY){float yy=195-(1-toastTime/.65f)*12;round(c,93,yy-22,214,32,16,INK);center(c,toast,yy,12,GOLD,display);}
    }
    private void button(Canvas c,String t,float x,float y,float w,float h,int bg,int fg){round(c,x,y,w,h,Math.min(15,h/3),bg);text(c,t,x+w/2,y+h/2+5,13,fg,display,Paint.Align.CENTER);}
    private void veil(Canvas c){fill(c,0,0,400,840,0xb8192b32);}
    private void drawEnd(Canvas c){
        veil(c);float shift=16*(1-Math.min(1,uiAge/.16f));c.save();c.translate(0,shift);
        round(c,28,233,344,384,28,INK);center(c,"GÜZEL SERİYDİ.",277,23,CREAM,display);center(c,"Bir atış daha iyi olabilirdi.",301,12,MUTED,body);
        center(c,scoreText,399,100,ORANGE,scoreFont);center(c,"BASKET",423,11,CREAM,display);
        line(c,52,445,348,445,1,0xff385057);
        text(c,"REKOR",58,470,10,MUTED,display,Paint.Align.LEFT);text(c,bestText,124,492,22,CREAM,display,Paint.Align.CENTER);
        text(c,"DELİKSİZ",167,470,10,MUTED,display,Paint.Align.LEFT);text(c,cleanText,200,492,22,CREAM,display,Paint.Align.CENTER);
        text(c,"ALTIN",285,470,10,MUTED,display,Paint.Align.LEFT);text(c,earnedText,301,492,22,GOLD,display,Paint.Align.CENTER);
        button(c,"TEKRAR OYNA",50,516,300,48,ORANGE,INK);
        button(c,"ANA MENÜ",50,574,143,28,0xff30484e,CREAM);button(c,"DÜKKÂN",203,574,147,28,0xff30484e,CREAM);c.restore();
    }
    private void drawPause(Canvas c){veil(c);round(c,35,281,330,277,28,INK);center(c,"BİR NEFES AL.",331,25,CREAM,display);center(c,"Sahan burada. Serin bekliyor.",357,12,MUTED,body);button(c,"DEVAM ET",57,389,286,47,ORANGE,INK);round(c,57,449,88,40,11,0xff31474c);text(c,soundOn?"SES AÇIK":"SES KAPALI",101,474,10,CREAM,display,Paint.Align.CENTER);round(c,152,449,88,40,11,0xff31474c);text(c,musicOn?"MÜZİK AÇIK":"MÜZİK KAPALI",196,474,10,CREAM,display,Paint.Align.CENTER);round(c,247,449,96,40,11,0xff31474c);text(c,"DÜKKÂN",295,474,11,CREAM,display,Paint.Align.CENTER);center(c,"ANA MENÜYE DÖN",528,11,MUTED,display);}
    private void drawShop(Canvas c){
        fill(c,0,0,400,840,0xf2192b32);
        round(c,24,36,39,38,14,0xff31474c);line(c,48,48,40,55,2,CREAM);line(c,40,55,48,62,2,CREAM);walletPill(c);
        text(c,"SENİN SAHAN.",25,127,34,CREAM,scoreFont,Paint.Align.LEFT);text(c,"Deliksiz at, altın kazan, tarzını seç.",25,151,12,MUTED,body,Paint.Align.LEFT);
        for(int i=0;i<3;i++){round(c,24+i*120,179,112,39,13,tab==i?ORANGE:0xff30474d);text(c,TABS[i],80+i*120,204,11,tab==i?INK:CREAM,display,Paint.Align.CENTER);}
        for(int row=0;row<3;row++){
            int i=page*3+row;if(i>=Catalog.COUNT)break;
            float y=237+row*158;boolean selected=wallet.selected[tab]==i;
            round(c,24,y,352,143,20,selected?0xff3d575b:0xff273e45);round(c,36,y+13,105,117,14,0xff20333b);
            if(tab==0){Bitmap b=art.courtThumbs[i];spriteSrc.set(0,(int)(b.getHeight()*.33f),b.getWidth(),(int)(b.getHeight()*.92f));sprite(c,b,spriteSrc,40,y+17,97,109);}
            else if(tab==1)drawBall(c,88,y+66,32,0,i);
            else sprite(c,art.hoopThumbs[i],null,38,y+16,101,111);
            round(c,43,y+108,91,19,7,0xdb192b32);text(c,"ÖNİZLE",88,y+122,9,CREAM,display,Paint.Align.CENTER);
            String name=Wallet.NAMES[tab][i];text(c,name,156,y+39,name.length()>17?13:16,CREAM,display,Paint.Align.LEFT);
            text(c,i<3?"Başlangıç koleksiyonu":"Uyumlu set · Canlı efektler",156,y+60,10,MUTED,body,Paint.Align.LEFT);
            button(c,purchaseText[row],154,y+82,205,36,selected?0xff4c6b68:wallet.has(tab,i)||wallet.coins>=Wallet.PRICES[tab][i]?ORANGE:0xff354a50,selected?CREAM:wallet.has(tab,i)||wallet.coins>=Wallet.PRICES[tab][i]?INK:MUTED);
        }
        button(c,"ÖNCEKİ",25,718,97,30,page>0?0xff48615f:0xff273e45,CREAM);
        text(c,(page+1)+" / "+((Catalog.COUNT+2)/3)+"  ·  "+Catalog.COUNT+" SEÇENEK",200,738,11,MUTED,display,Paint.Align.CENTER);
        button(c,"SONRAKİ",278,718,97,30,page<(Catalog.COUNT-1)/3?0xff48615f:0xff273e45,CREAM);
        center(c,"Yalnızca görünüm değişir. Yetenek sende.",758,11,MUTED,body);
        if(toastTime>0){round(c,35,781,330,35,14,0xff48615f);center(c,toast,804,11,CREAM,display);}
    }
    private void drawPreviewUi(Canvas c){
        round(c,24,36,43,39,13,INK);text(c,"‹",45,65,28,CREAM,body,Paint.Align.CENTER);
        round(c,83,36,293,39,13,0xed192b32);text(c,"ÜCRETSİZ TEMA ÖNİZLEMESİ",229,61,12,CREAM,display,Paint.Align.CENTER);
        round(c,25,714,350,102,22,0xf2192b32);center(c,Wallet.NAMES[tab][previewItem],745,23,CREAM,display);
        center(c,previewItem>=3?"Uyumlu top, pota ve saha seti":"Görünüm önizlemesi · Altın harcanmaz",765,11,MUTED,body);
        button(c,"DÜKKÂNA DÖN",45,780,310,27,ORANGE,INK);
    }
    private boolean hit(float x,float y,float bx,float by,float w,float h){return x>=bx&&x<=bx+w&&y>=by&&y<=by+h;}
    @Override public boolean onTouchEvent(android.view.MotionEvent ev){
        float x=(ev.getX()-offsetX)/s,y=(ev.getY()-offsetY)/s;int action=ev.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN){
            if(screen==SHOP){downX=x;downY=y;}
            if(screen==PLAY&&e.state==Engine.READY&&spawnAge>.12f&&Math.hypot(x-e.x,y-e.y)<52){pointer=ev.getPointerId(0);downX=x;downY=y;dragging=true;pullX=pullY=0;invalidate();return true;}
            return true;
        }
        if(action==MotionEvent.ACTION_MOVE&&dragging){int index=ev.findPointerIndex(pointer);if(index<0){cancelDrag();invalidate();return true;}pullX=(ev.getX(index)-offsetX)/s-downX;pullY=(ev.getY(index)-offsetY)/s-downY;invalidate();return true;}
        if(action==MotionEvent.ACTION_CANCEL){cancelDrag();invalidate();return true;}
        if(action==MotionEvent.ACTION_POINTER_UP&&ev.getPointerId(ev.getActionIndex())==pointer){cancelDrag();invalidate();return true;}
        if(action==MotionEvent.ACTION_UP){
            if(dragging){
                // MOVE events can be coalesced. Always launch from the actual release coordinates.
                int index=ev.findPointerIndex(pointer);
                if(index>=0){pullX=(ev.getX(index)-offsetX)/s-downX;pullY=(ev.getY(index)-offsetY)/s-downY;}
                boolean launched=e.shoot(pullX,pullY);cancelDrag();if(launched){trailSize=0;lastNanos=0;accum=0;playSound(0);performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);requestFrame();}invalidate();return true;
            }
            if(screen==SHOP&&Math.abs(x-downX)>65&&Math.abs(y-downY)<100){changePage(x<downX?1:-1);return true;}
            performClick();tap(x,y);return true;
        }
        return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
    private void toggleMusic(){musicOn=!musicOn;audio.setMusicEnabled(musicOn);save();invalidate();}
    private void toggleSound(){soundOn=!soundOn;audio.setEffectsEnabled(soundOn);save();invalidate();}
    private void tap(float x,float y){
        if(screen==PREVIEW){if(hit(x,y,20,30,55,55)||hit(x,y,25,775,350,45))closePreview();}
        else if(screen==HOME){if(hit(x,y,40,763,235,44))start();else if(hit(x,y,282,763,83,44))openShop();else if(hit(x,y,20,645,78,50))toggleSound();else if(hit(x,y,98,645,97,50))toggleMusic();}
        else if(screen==PLAY){if(hit(x,y,332,30,48,50)){cancelDrag();screen=PAUSE;invalidate();}}
        else if(screen==END){if(hit(x,y,50,516,300,48))start();else if(hit(x,y,50,568,143,39)){screen=HOME;e.reset();prevHoopX=e.hoopX;prevHoopY=e.hoopY;spawnAge=1;invalidate();}else if(hit(x,y,203,568,147,39))openShop();}
        else if(screen==PAUSE){if(hit(x,y,57,389,286,47)){screen=PLAY;lastNanos=0;invalidate();requestFrame();}else if(hit(x,y,57,449,88,40))toggleSound();else if(hit(x,y,152,449,88,40))toggleMusic();else if(hit(x,y,247,449,96,40))openShop();else if(hit(x,y,75,503,250,43)){screen=HOME;e.reset();prevHoopX=e.hoopX;prevHoopY=e.hoopY;spawnAge=1;invalidate();}}
        else if(screen==SHOP){
            if(hit(x,y,20,30,50,50)){screen=shopReturn;invalidate();return;}
            for(int i=0;i<3;i++)if(hit(x,y,24+i*120,175,112,47)){tab=i;page=0;art.loadPage(tab,page);updateLabels();invalidate();return;}
            if(hit(x,y,25,713,100,40)){changePage(-1);return;}
            if(hit(x,y,275,713,100,40)){changePage(1);return;}
            for(int row=0;row<3;row++){
                int item=page*3+row;if(item>=Catalog.COUNT)break;
                if(hit(x,y,35,247+row*158,108,123)){startPreview(item);return;}
                if(hit(x,y,154,319+row*158,205,42)){
                    if(wallet.buyOrEquip(tab,item)){save();makeBackdrop();toast="Görünümün hazır. Saha seni bekliyor.";playSound(4);}
                    else toast="Altın için çembere değmeden basket at.";
                    toastTime=1.8f;invalidate();requestFrame();return;
                }
            }

        }
    }
}
