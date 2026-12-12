package com.berkay.sokakbasket;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

public final class MainActivity extends Activity {
    private GameView game;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        game = new GameView(this); setContentView(game);
    }
    private void hideSystemBars() {
        // Focus/resume callbacks may arrive before decor creation or attachment.
        // PhoneWindow.getInsetsController() dereferences decor internally on some Android releases.
        Window window=getWindow();
        if(window==null)return;
        View decor=window.peekDecorView();
        if(decor==null||!decor.isAttachedToWindow())return;
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController controller=decor.getWindowInsetsController();
            if(controller!=null){controller.hide(WindowInsets.Type.systemBars());controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);}
        } else {
            decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
    }
    @Override public void onWindowFocusChanged(boolean focused){super.onWindowFocusChanged(focused);if(focused)hideSystemBars();}
    @Override protected void onResume() { super.onResume(); hideSystemBars(); if (game != null) game.resumeLoop(); }
    @Override protected void onPause() { if (game != null) game.suspendLoop(); super.onPause(); }
    @Override protected void onDestroy() { if (game != null) game.release(); super.onDestroy(); }
    @Override public void onBackPressed() { game.back(); hideSystemBars(); }
}
