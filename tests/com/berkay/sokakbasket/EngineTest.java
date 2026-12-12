package com.berkay.sokakbasket;
public final class EngineTest {
    private static int checks,flightSteps;
    private static void ok(boolean value,String name){checks++;if(!value)throw new AssertionError(name);}
    private static int finish(Engine e){flightSteps=0;int event=0;for(int i=0;i<1000&&e.state==Engine.FLYING;i++){e.step(Engine.STEP);flightSteps++;if(e.event==1||e.event==2||e.event==3)event=e.event;}return event;}
    private static float[] pull(Engine e){float vy=-1404,t=(-vy+(float)Math.sqrt(vy*vy-2*Engine.GRAVITY*(e.originY-e.hoopY)))/Engine.GRAVITY;return new float[]{-(e.hoopX-e.originX)/t/Engine.POWER,-vy/Engine.POWER};}
    private static void aim(Engine e){float[] p=pull(e);ok(e.shoot(p[0],p[1]),"valid drag launches");}
    public static void main(String[] args){
        Engine e=new Engine();float[] points=new float[Engine.PREVIEW_POINTS*2];
        ok(e.originX>e.hoopX&&e.originX>280&&e.hoopX<200,"right-handed layout");
        ok(!e.shoot(0,0)&&!e.shoot(Float.NaN,20),"tiny/invalid drags cancel");
        aim(e);ok(finish(e)==2&&e.score==1&&e.cleanCount==1,"first shot clean basket");ok(flightSteps*Engine.STEP<1.25f,"faster first shot");ok(e.angularVelocity>360,"real rotational phase advances");
        for(int i=0;i<200;i++)e.step(Engine.STEP);ok(e.score==1&&e.cleanCount==1,"one score per ball");
        e.reset();e.shoot(-80,15);ok(finish(e)==3&&e.score==0,"miss ends run");
        e.reset();e.state=Engine.FLYING;e.x=e.hoopX;e.y=e.hoopY+20;e.vy=-400;for(int i=0;i<10;i++)e.step(Engine.STEP);ok(e.score==0,"upward crossing never scores");
        e.reset();e.state=Engine.FLYING;e.x=e.hoopX+Engine.HALF_RIM+6;e.y=e.hoopY-18;e.vx=-60;e.vy=300;for(int i=0;i<12;i++)e.step(Engine.STEP);ok(e.touched&&e.collisionCount>0,"small rim collision");
        e.reset();e.state=Engine.FLYING;e.x=e.hoopX-Engine.BOARD_OFFSET+18;e.y=e.hoopY-55;e.vx=-500;for(int i=0;i<8;i++)e.step(Engine.STEP);ok(e.touched&&e.vx>0,"left backboard reflects right");
        e.reset();aim(e);e.touched=true;ok(finish(e)==1&&e.cleanCount==0,"bank basket gives no gold");
        float minX=500,maxX=0,minY=1000,maxY=0;e.reset();
        for(int i=0;i<10000;i++){
            float[] p=pull(e);int n=e.preview(p[0],p[1],points);ok(n>=5&&n<=40,"progressive guide point count");
            for(int j=0;j<n;j++){ok(Float.isFinite(points[j*2])&&Float.isFinite(points[j*2+1]),"finite guide");if(e.score>=400)ok(Math.hypot(points[j*2]-e.originX,points[j*2+1]-e.originY)<=88.05,"floor guide distance");}
            minX=Math.min(minX,e.hoopX);maxX=Math.max(maxX,e.hoopX);minY=Math.min(minY,e.hoopY);maxY=Math.max(maxY,e.hoopY);
            aim(e);ok(finish(e)==2,"reachable reduced hoop #"+i);ok(flightSteps*Engine.STEP<1.30f,"faster shots across layouts");ok(Float.isFinite(e.x)&&Float.isFinite(e.y),"finite physics");e.prepare();
        }
        ok(maxX-minX>105&&maxY-minY>185,"expanded target area");ok(e.score==10000&&e.cleanCount==10000,"long-run accounting");
        e.reset();e.shoot(1000,1000);ok(Math.hypot(e.vx,e.vy)<=Engine.POWER*Engine.MAX_PULL+1,"bounded launch");
        for(int dx=-180;dx<=180;dx+=20)for(int dy=-180;dy<=180;dy+=20){int n=e.preview(dx,dy,points);for(int j=0;j<n;j++)ok(points[j*2]>=7.99&&points[j*2]<=392.01&&points[j*2+1]<=735.01&&Float.isFinite(points[j*2+1]),"all guide directions bounded");}
        e.reset();float[] good=pull(e);int full=e.preview(good[0],good[1],points);
        ok(full>25&&Math.hypot(points[(full-1)*2]-e.hoopX,points[(full-1)*2+1]-e.hoopY)<.1,"long guide reaches basket");
        float previous=Float.MAX_VALUE;
        for(int score=0;score<=1000;score++){
            e.score=score;float multiplier=(float)Math.pow(.85,score/20),length=e.guideLength(800);
            ok(Math.abs(e.guideMultiplier()-multiplier)<.000001,"20-score boundaries #"+score);
            ok(Math.abs(length-Math.max(88,800*multiplier))<.001,"15 percent remaining length #"+score);
            ok(length<=previous,"never lengthens within run");previous=length;
            int count=e.preview(good[0],good[1],points);ok(count>=5&&count<=40,"bounded point storage");
            if(score==19)ok(count==full,"first twenty attempts long");
            if(score==20)ok(count<full,"shortens after score twenty");
            if(score>=400)ok(count==5,"floor five dots");
        }
        e.reset();ok(e.guideMultiplier()==1&&e.preview(good[0],good[1],points)==full,"new run restores guide");
        ok(e.preview(Float.NaN,20,points)==0&&e.preview(20,20,new float[0])==0,"invalid preview safe");
        Wallet w=new Wallet();ok(!w.buyOrEquip(1,1),"insufficient funds");w.coins=20;ok(w.buyOrEquip(1,1)&&w.coins==15,"purchase/equip");ok(w.buyOrEquip(1,0)&&w.buyOrEquip(1,1)&&w.coins==15,"owned skins never charged twice");ok(w.buyOrEquip(0,1)&&w.coins==0,"categories independent");ok(!w.buyOrEquip(-1,0)&&!w.buyOrEquip(0,3),"invalid products");w.basket(false,3);ok(w.coins==0&&w.best==3,"regular score");w.basket(true,4);ok(w.coins==1&&w.best==4,"one gold per clean basket");
        System.out.println("PASS: "+checks+" checks; 10,000 faster reachable shots, left target, small rim, backspin, 20-score progressive guide and wallet.");
    }
}
