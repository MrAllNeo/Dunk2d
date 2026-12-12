package com.berkay.sokakbasket; public class GameView extends android.view.View {
public static int created,resumed,paused,released,backed;
public GameView(android.app.Activity a){created++;} public void resumeLoop(){resumed++;}public void suspendLoop(){paused++;}public void release(){released++;}public void back(){backed++;}
public static void reset(){created=resumed=paused=released=backed=0;}}
