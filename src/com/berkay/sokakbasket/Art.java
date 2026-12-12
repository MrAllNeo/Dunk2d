package com.berkay.sokakbasket;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import org.json.JSONObject;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;

/** Keeps selected full-size skins only and small independent shop thumbnails. */
final class Art {
    Bitmap background,ball,board,rimFront,netBack,netFront;
    final Bitmap[] courtThumbs=new Bitmap[Catalog.COUNT],ballThumbs=new Bitmap[Catalog.COUNT],hoopThumbs=new Bitmap[Catalog.COUNT];
    final float anchorX,anchorY,rimHalf,netAnchorX,netAnchorY;
    static final int BALL_SIZE=128,NET_SIZE=192,NET_FRAMES=16;
    private final AssetManager assets;
    private int bg=-1,ballSkin=-1,hoopSkin=-1,pageCategory=-1,pageIndex=-1;
    Art(AssetManager manager){
        assets=manager;
        try(InputStream in=assets.open("art/anchors.json");ByteArrayOutputStream bytes=new ByteArrayOutputStream()){
            byte[] buffer=new byte[1024];int n;while((n=in.read(buffer))>0)bytes.write(buffer,0,n);
            JSONObject m=new JSONObject(bytes.toString("UTF-8"));anchorX=(float)m.getDouble("anchor_x");anchorY=(float)m.getDouble("anchor_y");rimHalf=(float)m.getDouble("rim_half_width");netAnchorX=(float)m.getDouble("net_anchor_x");netAnchorY=(float)m.getDouble("net_anchor_y");
        }catch(Exception ex){throw new IllegalStateException("Art metadata missing",ex);}
        netBack=decode("net_back.webp");netFront=decode("net_front.webp");

    }
    private Bitmap decode(String name){
        try(InputStream input=assets.open("art/"+name)){
            BitmapFactory.Options opts=new BitmapFactory.Options();opts.inScaled=false;opts.inPreferredConfig=Bitmap.Config.ARGB_8888;
            Bitmap b=BitmapFactory.decodeStream(input,null,opts);if(b==null)throw new IllegalStateException(name);return b;
        }catch(Exception ex){throw new IllegalStateException("Cannot load "+name,ex);}
    }
    void loadPage(int category,int page){
        if(pageCategory==category&&pageIndex==page)return;
        for(int i=0;i<Catalog.COUNT;i++)courtThumbs[i]=ballThumbs[i]=hoopThumbs[i]=null;
        for(int i=page*3;i<Math.min(Catalog.COUNT,page*3+3);i++){
            if(category==0)courtThumbs[i]=decode("court_thumb_"+i+".webp");
            else if(category==1)ballThumbs[i]=decode("ball_thumb_"+i+".webp");
            else hoopThumbs[i]=decode("hoop_thumb_"+i+".webp");
        }pageCategory=category;pageIndex=page;
    }
    void select(Wallet w){
        if(bg!=w.selected[0]){background=decode("court_"+w.selected[0]+".webp");bg=w.selected[0];}
        if(ballSkin!=w.selected[1]){ball=decode("ball_"+w.selected[1]+".webp");ballSkin=w.selected[1];}
        if(hoopSkin!=w.selected[2]){board=decode("hoop_"+w.selected[2]+".webp");rimFront=decode("rim_front_"+w.selected[2]+".webp");hoopSkin=w.selected[2];}
    }
    void release(){background=ball=board=rimFront=netBack=netFront=null;for(int i=0;i<Catalog.COUNT;i++)courtThumbs[i]=ballThumbs[i]=hoopThumbs[i]=null;}
}
