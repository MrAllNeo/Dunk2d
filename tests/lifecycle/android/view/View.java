package android.view; public class View {
public static final int SYSTEM_UI_FLAG_FULLSCREEN=4,SYSTEM_UI_FLAG_HIDE_NAVIGATION=2,SYSTEM_UI_FLAG_IMMERSIVE_STICKY=4096,SYSTEM_UI_FLAG_LAYOUT_STABLE=256,SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION=512,SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN=1024;
public boolean attached; public WindowInsetsController controller; public int controllerReads,legacyWrites,flags;
public boolean isAttachedToWindow(){return attached;}
public WindowInsetsController getWindowInsetsController(){if(!attached)throw new AssertionError("Unattached decor queried");controllerReads++;return controller;}
public void setSystemUiVisibility(int v){legacyWrites++;flags=v;}
}