package com.berkay.sokakbasket;
import android.content.Context;import android.content.res.AssetFileDescriptor;import android.media.*;
public class AudioLifecycleTest{
 static int checks;static void ok(boolean condition,String name){checks++;if(!condition)throw new AssertionError(name);}
 public static void main(String[] ignored){
 Context c=new Context();GameAudio a=new GameAudio(c,true,true);SoundPool p=SoundPool.last;p.ready();
 ok(MediaPlayer.count==0,"lazy music constructor");ok(AssetFileDescriptor.open==0,"effect descriptors closed");a.play(0);ok(p.plays==0,"inactive effects silent");
 a.resume();MediaPlayer m=MediaPlayer.last;ok(m!=null&&!m.playing,"async preparation");ok(AssetFileDescriptor.open==0,"music descriptor closed");a.pause();m.finishPreparing();ok(!m.playing,"prepared while background cannot start");
 a.resume();ok(m.playing&&MediaPlayer.count==1,"reuse stream on resume");a.play(1);ok(p.plays==1,"ready effects play");a.setEffectsEnabled(false);ok(m.playing&&p.stops==1,"effects mute stops tails only");a.play(1);ok(p.plays==1,"effects muted");
 a.setMusicEnabled(false);ok(!m.playing&&c.manager.abandons>=2,"all muted releases focus");a.setEffectsEnabled(true);a.play(2);ok(p.plays==2&&!m.playing,"music mute leaves effects");a.setMusicEnabled(true);ok(m.playing,"music independent toggle");
 c.manager.focus(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK);ok(m.volume<.05,"duck music");c.manager.focus(AudioManager.AUDIOFOCUS_GAIN);ok(m.volume>.1&&m.playing,"unduck");
 c.manager.focus(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT);int plays=p.plays;ok(!m.playing,"focus interruption pauses");a.play(1);ok(p.plays==plays,"focus interruption mutes effects");c.manager.focus(AudioManager.AUDIOFOCUS_GAIN);ok(m.playing,"focus recovery");
 a.pause();int starts=m.starts;c.manager.focus(AudioManager.AUDIOFOCUS_GAIN);ok(m.starts==starts&&!m.playing,"late focus after background ignored");a.resume();a.release();a.release();a.resume();a.play(1);ok(m.released&&p.released&&m.preparedListener==null&&m.errorListener==null&&p.listener==null,"idempotent cleanup");
 c=new Context();c.manager.result=AudioManager.AUDIOFOCUS_REQUEST_FAILED;int count=MediaPlayer.count;a=new GameAudio(c,true,true);p=SoundPool.last;p.ready();a.resume();ok(MediaPlayer.count==count,"denied focus no music");a.play(0);ok(p.plays==0,"denied focus no effects");c.manager.result=AudioManager.AUDIOFOCUS_REQUEST_GRANTED;a.refreshFocus();m=MediaPlayer.last;ok(MediaPlayer.count==count+1,"retry focus after window gains focus");a.release();m.finishPreparing();ok(!m.playing&&m.released,"release while preparing safe");
 c=new Context();c.manager.result=AudioManager.AUDIOFOCUS_REQUEST_DELAYED;count=MediaPlayer.count;a=new GameAudio(c,true,true);a.resume();ok(MediaPlayer.count==count,"delayed focus waits");c.manager.focus(AudioManager.AUDIOFOCUS_GAIN);m=MediaPlayer.last;m.finishPreparing();ok(m.playing,"delayed gain starts");c.manager.focus(AudioManager.AUDIOFOCUS_LOSS);ok(!m.playing,"permanent loss pauses");a.release();
 c=new Context();a=new GameAudio(c,true,true);a.resume();m=MediaPlayer.last;MediaPlayer.OnErrorListener error=m.errorListener;ok(error.onError(m,1,0)&&m.released,"decoder failure releases player");count=MediaPlayer.count;a.refreshFocus();ok(MediaPlayer.count==count,"no decoder retry loop");a.release();ok(AssetFileDescriptor.open==0,"no leaked descriptors");
 System.out.println("PASS: "+checks+" audio lifecycle contract checks; separate switches, focus, async prepare, cleanup.");
 }
}
