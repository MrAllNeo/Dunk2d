package android.app;
import android.os.Bundle;import android.view.View;import android.view.Window;
public class Activity { public Window window=new Window(); protected void onCreate(Bundle b){} protected void onResume(){} protected void onPause(){} protected void onDestroy(){} public void onBackPressed(){} public void onWindowFocusChanged(boolean f){} public Window getWindow(){return window;} public void setContentView(View v){window.getDecorView();} }
