package com.berkay.sokakbasket;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.SystemClock;
import java.io.IOException;

/** UI-thread owner. Bounded effects, streaming music, explicit focus/lifecycle ownership. */
public final class GameAudio {
    private final AssetManager assets;
    private final AudioManager manager;
    private final AudioAttributes attributes;
    private final AudioFocusRequest focusRequest;
    private final SoundPool pool;
    private final int[] samples=new int[6],streams=new int[8];
    private final boolean[] loaded=new boolean[32];
    private final long[] lastPlay=new long[6];
    private MediaPlayer music;
    private boolean active,effectsOn,musicOn,prepared,released,focusHeld,focusRequested,ducked,musicFailed;
    private int cursor;
    public GameAudio(Context context,boolean effects,boolean backgroundMusic){
        Context app=context.getApplicationContext();assets=app.getAssets();
        manager=(AudioManager)app.getSystemService(Context.AUDIO_SERVICE);
        effectsOn=effects;musicOn=backgroundMusic;
        attributes=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
        focusRequest=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(attributes).setAcceptsDelayedFocusGain(true).setOnAudioFocusChangeListener(this::focusChanged).build();
        pool=new SoundPool.Builder().setMaxStreams(4).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
        pool.setOnLoadCompleteListener((p,id,status)->{if(!released&&status==0&&id>0&&id<loaded.length)loaded[id]=true;});
        String[] names={"throw","rim","swish","miss","coin","board"};
        for(int i=0;i<names.length;i++)try(AssetFileDescriptor fd=assets.openFd("sounds/"+names[i]+".wav")){samples[i]=pool.load(fd,1);}catch(IOException ignored){}
    }
    public void resume(){if(released)return;active=true;refreshFocus();}
    public void pause(){if(released)return;active=false;stopEffects();pauseMusic();abandonFocus();}
    public void setEffectsEnabled(boolean enabled){if(released)return;effectsOn=enabled;if(!enabled)stopEffects();refreshFocus();}
    public void setMusicEnabled(boolean enabled){if(released)return;musicOn=enabled;if(!enabled)pauseMusic();refreshFocus();}
    public void refreshFocus(){
        if(released)return;
        if(!active||(!effectsOn&&!musicOn)){pauseMusic();abandonFocus();return;}
        if(!focusRequested){
            int result=manager==null?AudioManager.AUDIOFOCUS_REQUEST_FAILED:manager.requestAudioFocus(focusRequest);
            focusHeld=result==AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
            focusRequested=focusHeld||result==AudioManager.AUDIOFOCUS_REQUEST_DELAYED;
        }
        if(focusHeld&&musicOn){ensureMusic();startMusic();}
    }
    private void focusChanged(int change){
        if(released||!active)return;
        if(change==AudioManager.AUDIOFOCUS_GAIN){focusHeld=true;ducked=false;if(musicOn){ensureMusic();startMusic();}}
        else if(change==AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK){ducked=true;setVolume();stopEffects();}
        else{focusHeld=false;ducked=false;pauseMusic();stopEffects();}
    }
    private void abandonFocus(){
        if(focusRequested&&manager!=null)manager.abandonAudioFocusRequest(focusRequest);
        focusRequested=focusHeld=ducked=false;
    }
    private void ensureMusic(){
        if(music!=null||musicFailed||released)return;
        MediaPlayer player=new MediaPlayer();music=player;
        player.setAudioAttributes(attributes);player.setLooping(true);
        player.setOnPreparedListener(p->{if(released||p!=music)return;prepared=true;startMusic();});
        player.setOnErrorListener((p,what,extra)->{if(p==music){musicFailed=true;disposeMusic();}return true;});
        try(AssetFileDescriptor fd=assets.openFd("sounds/street_loop.ogg")){
            player.setDataSource(fd.getFileDescriptor(),fd.getStartOffset(),fd.getLength());player.prepareAsync();
        }catch(IOException|RuntimeException ignored){musicFailed=true;disposeMusic();}
    }
    private void setVolume(){if(music!=null&&prepared){float level=ducked?.045f:.18f;music.setVolume(level,level);}}
    private void startMusic(){
        if(released||!active||!musicOn||!focusHeld||music==null||!prepared)return;
        setVolume();if(!music.isPlaying())music.start();
    }
    private void pauseMusic(){if(music!=null&&prepared&&music.isPlaying())music.pause();}
    private void stopEffects(){for(int i=0;i<streams.length;i++)if(streams[i]!=0){pool.stop(streams[i]);streams[i]=0;}}
    public void play(int which){
        if(released||!active||!effectsOn||!focusHeld||which<0||which>=samples.length)return;
        int id=samples[which];long now=SystemClock.uptimeMillis();
        if(id<=0||id>=loaded.length||!loaded[id]||now-lastPlay[which]<55)return;
        lastPlay[which]=now;float level=(which==0||which==4)?.35f:.72f;
        float pitch=(which==1||which==3||which==5)?.97f+(now%7)*.01f:1f;
        streams[cursor]=pool.play(id,level,level,1,0,pitch);cursor=(cursor+1)%streams.length;
    }
    private void disposeMusic(){
        MediaPlayer player=music;music=null;prepared=false;
        if(player!=null){player.setOnPreparedListener(null);player.setOnErrorListener(null);player.release();}
    }
    public void release(){if(released)return;pause();released=true;disposeMusic();pool.setOnLoadCompleteListener(null);pool.release();}
}
