"""Original 8-bar, 86 BPM instrumental. Pure synthesis; no third-party music samples.
FM electric piano, syncopated rounded bass, swung hats, kick and snare. Circular tails make a seamless loop.
"""
from pathlib import Path
import numpy as np
from scipy import signal
from scipy.io import wavfile
import subprocess,json
root=Path(__file__).resolve().parent;out=root.parent/'assets/sounds';out.mkdir(parents=True,exist_ok=True)
SR=44100;BPM=86;N=round(32*60/BPM*SR);BEAT=N/32/SR;rng=np.random.default_rng(301286)
buses={k:np.zeros((N,2),np.float64) for k in ['drums','keys','bass','lead']}
def hz(n):return 440*2**((n-69)/12)
def time(d):return np.arange(round(d*SR))/SR
def bp(x,lo,hi):return signal.sosfilt(signal.butter(2,[lo,hi],btype='band',fs=SR,output='sos'),x)
def lp(x,hi):return signal.sosfilt(signal.butter(2,hi,fs=SR,output='sos'),x)
def add(bus,x,beat,volume=1,pan=0):
 start=round(beat*BEAT*SR)%N;idx=(start+np.arange(len(x)))%N
 gains=np.array([np.cos((pan+1)*np.pi/4),np.sin((pan+1)*np.pi/4)])
 buses[bus][idx]+=x[:,None]*gains[None,:]*volume

def kick():
 t=time(.34);f=51+96*np.exp(-t/ .018);phase=2*np.pi*np.cumsum(f)/SR
 x=np.sin(phase)*np.exp(-t/ .095)*(1-np.exp(-t/ .0015))
 x+=bp(rng.standard_normal(len(t)),800,6000)*np.exp(-t/.004)*.075
 return np.tanh(x*1.5)*.75

def snare(ghost=False):
 t=time(.23);noise=bp(rng.standard_normal(len(t)),1150,8200);env=(1-np.exp(-t/.001))*np.exp(-t/.052)
 x=noise*env*.65+(.25*np.sin(2*np.pi*184*t)+.10*np.sin(2*np.pi*329*t))*np.exp(-t/.032)
 for d,g in [(.009,.14),(.017,.11)]:
  offset=round(d*SR);x[offset:]+=noise[:-offset]*env[:-offset]*g
 return np.tanh(x*1.1)

def hat(opened=False):
 t=time(.23 if opened else .075);x=bp(rng.standard_normal(len(t)),6200,15500)
 return x*(1-np.exp(-t/.0006))*np.exp(-t/(.065 if opened else .015))

def ep(note,duration):
 t=time(duration+1.25);f=hz(note);env=(1-np.exp(-t/.008))*np.exp(-t/2.4)
 release=np.clip(1-(t-duration)/1.20,0,1)**2;mod=.65*np.exp(-t/1.1)
 x=(np.sin(2*np.pi*f*t+mod*np.sin(2*np.pi*2*f*t))+.12*np.sin(2*np.pi*3*f*t)*np.exp(-t/.45))*env*release
 return lp(x,4200)

def bass(note,duration):
 t=time(duration+.10);f=hz(note);env=(1-np.exp(-t/.008))*np.exp(-t/.65)*np.clip((duration+.10-t)/.10,0,1)
 x=np.sin(2*np.pi*f*t)+.18*np.sin(2*np.pi*2*f*t)+.06*np.sin(2*np.pi*3*f*t)
 return lp(np.tanh(x*.9)*env,800)

def bell(note):
 t=time(.9);f=hz(note);return lp((np.sin(2*np.pi*f*t+.22*np.exp(-t/.13)*np.sin(2*np.pi*3*f*t)))*np.exp(-t/.24)*(1-np.exp(-t/.004)),4800)

# An original E-minor groove. No borrowed melodic material.
chords=[[52,55,59,62,66],[48,52,55,59,62],[45,48,52,55,59],[47,50,54,57,61]]
roots=[40,36,33,35]
for bar in range(8):
 base=bar*4;group=bar//2
 for step,vel in [(0,.85),(1.5,.60),(2.5,.76),(3.5,.40 if bar%2 else .59)]:add('drums',kick(),base+step,vel)
 for step in [1,3]:add('drums',snare(),base+step+.015,.42,.04)
 if bar in [1,3,7]:add('drums',snare(),base+3.75,.10,-.18)
 for i in range(8):
  swing=.065 if i%2 else 0
  add('drums',hat(opened=(i==7 and bar%2==1)),base+i*.5+swing,.075*(.8+rng.random()*.3),-.22+.08*(i%2))
 for offset,level in [(0,.22),(1.75,.105),(2.5,.14)]:
  notes=chords[group][1:] if offset else chords[group]
  for j,note in enumerate(notes):add('keys',ep(note,BEAT*(1.15 if offset else 2.2)),base+offset+j*.006,level*.43,-.20+j*.09)
 rootnote=roots[group]
 for offset,duration,note,vel in [(0,.60,rootnote,.35),(1.5,.31,rootnote,.23),(2.25,.52,rootnote+7,.28),(3.25,.40,rootnote,.26)]:add('bass',bass(note,BEAT*duration),base+offset,vel)
 if bar in [1,3,5,7]:
  notes=[[71,69,67],[67,66,64],[64,62,59],[66,62,63]][bar//2]
  for j,note in enumerate(notes):add('lead',bell(note),base+2.5+j*.5,.055,.30-j*.10)
# Short, quiet stereo reflections; every tail wraps into the beginning of the loop.
for bus in ['keys','lead']:
 dry=buses[bus].copy()
 for delay,gain in [(.079,.10),(.157,.07),(.313,.045)]:buses[bus]+=np.roll(dry,round(delay*SR),axis=0)[:,::-1]*gain
mix=sum(buses.values());mix-=mix.mean(axis=0)
# Smooth peak compression, not a hard clip; leave room for game effects.
mix=np.tanh(mix*1.25);mix*=.80/(np.max(np.abs(mix))+1e-12)
assert np.isfinite(mix).all();assert np.max(np.abs(mix))<.81
wav=root/'street_loop.wav';wavfile.write(wav,SR,np.round(mix*32767).astype(np.int16))
subprocess.run(['ffmpeg','-hide_banner','-loglevel','error','-y','-i',str(wav),'-c:a','libvorbis','-q:a','4','-metadata','title=Mahalle - Original 86 BPM loop','-metadata','artist=Sokak Basket',str(out/'street_loop.ogg')],check=True)
meta={'bpm':BPM,'bars':8,'beats':32,'sample_rate':SR,'samples':N,'duration':N/SR,'peak':float(np.max(np.abs(mix))),'rms':float(np.sqrt(np.mean(mix**2))),'seam_delta':float(np.max(np.abs(mix[0]-mix[-1]))),'method':'Original synthesis; no music samples'}
(root/'music-metadata.json').write_text(json.dumps(meta,indent=2));print(json.dumps(meta,indent=2))
