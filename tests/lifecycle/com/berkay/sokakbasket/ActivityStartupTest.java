package com.berkay.sokakbasket;
import android.os.*;import android.view.*;
public final class ActivityStartupTest {
private static int checks;
private static void ok(boolean x,String message){checks++;if(!x)throw new AssertionError(message);}
public static void main(String[] args){
 if(args.length>0&&args[0].equals("--expect-bug")){
  Build.VERSION.SDK_INT=36;MainActivity a=new MainActivity();
  try{a.onCreate(new Bundle());throw new AssertionError("Old crash was not reproduced");}
  catch(NullPointerException e){ok(e.getMessage().contains("decor absent"),"same missing-decor failure");System.out.println("REPRODUCED: 0.2.0 crashes in onCreate on SDK36 before decor creation.");return;}
 }
 for(int sdk:new int[]{26,29,30,31,32,33,34,35,36}){
  Build.VERSION.SDK_INT=sdk;GameView.reset();MainActivity a=new MainActivity();
  a.onWindowFocusChanged(true);ok(a.getWindow().decor==null,"early focus must not create/query decor");
  a.onResume();ok(a.getWindow().unsafeReads==0,"early resume must not call unsafe Window getter");
  a.onCreate(new Bundle());View d=a.getWindow().decor;
  ok(GameView.created==1&&d!=null,"content initialized once");ok(d.controllerReads==0,"create does not query insets");
  a.onResume();ok(d.controllerReads==0&&d.legacyWrites==0,"unattached window deferred");
  a.onWindowFocusChanged(true);ok(d.controllerReads==0,"unattached focus deferred");
  d.attached=true;a.onWindowFocusChanged(true);ok(a.getWindow().unsafeReads==0,"no unsafe Window getter");
  if(sdk>=30){
   ok(d.controllerReads==1,"attached view getter used");d.controller=new WindowInsetsController();a.onWindowFocusChanged(false);ok(d.controller.hides==0,"focus loss does not hide");
   a.onWindowFocusChanged(true);ok(d.controller.hides==1&&d.controller.mask==3&&d.controller.behavior==2,"modern bars hidden after attachment");
   a.onResume();a.onBackPressed();ok(d.controller.hides==3,"resume/back safe after attachment");
  }else{
   ok(d.controllerReads==0,"legacy avoids modern API");ok((d.flags&6)==6,"legacy full screen");a.onBackPressed();
  }
  d.attached=false;int reads=d.controllerReads;a.onResume();a.onWindowFocusChanged(true);ok(d.controllerReads==reads,"detached callbacks deferred");
  a.onPause();a.onDestroy();ok(GameView.paused==1&&GameView.released==1,"lifecycle cleanup preserved");ok(a.getWindow().unsafeReads==0,"unsafe getter never reached");
 }
 MainActivity missingWindow=new MainActivity();missingWindow.window=null;missingWindow.onResume();missingWindow.onWindowFocusChanged(true);ok(true,"null window deferred");
 System.out.println("PASS: "+checks+" lifecycle regression checks across SDK26/29/30-36 using Android contract doubles.");
}
}
