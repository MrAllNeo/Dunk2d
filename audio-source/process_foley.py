"""Reproducible edits of credited CC0 field recordings; mono 32k SoundPool assets."""
from pathlib import Path
import subprocess,json
import numpy as np
from scipy.signal import butter,sosfilt
from scipy.io import wavfile
root=Path(__file__).resolve().parents[1];sr=32000

def read(name):
 return np.frombuffer(subprocess.check_output(['ffmpeg','-v','error','-i',str(root/'audio-source'/name),'-f','f32le','-ar',str(sr),'-ac','1','-']),dtype='<f4').copy()

def write(name,x,peak=.78,hp=70):
 x=sosfilt(butter(2,hp,fs=sr,btype='highpass',output='sos'),x)
 n=min(160,len(x)//4);x[:n]*=np.linspace(0,1,n);x[-n:]*=np.linspace(1,0,n)
 x*=peak/max(1e-6,np.abs(x).max());out=root/'assets/sounds'/(name+'.wav');wavfile.write(out,sr,np.round(x*32767).astype(np.int16))
 return {'file':out.name,'seconds':len(x)/sr,'peak':float(np.abs(x).max()),'bytes':out.stat().st_size}
# Isolate the first basket / metal strike; exclude later dribbles and road ambience.
swish=read('swish-outdoor-original.mp3')[int(.20*sr):int(.83*sr)]
rim=read('rim-original.mp3')[int(.17*sr):int(.68*sr)]
bounce=read('bounce-original.mp3');board=read('board-original.mp3')[:int(.48*sr)]
meta=[write('swish',swish,.72,180),write('rim',rim,.78,100),write('miss',bounce),write('board',board)]
# Quiet tactile release and purchase taps, both derived from the actual ball recording.
meta.append(write('throw',bounce[:int(.09*sr)]*np.exp(-np.arange(int(.09*sr))/sr*25),.42,650))
meta.append(write('coin',bounce[:int(.075*sr)]*np.exp(-np.arange(int(.075*sr))/sr*40),.32,850))
(root/'audio-source/foley-metadata.json').write_text(json.dumps(meta,indent=2));print(json.dumps(meta,indent=2))
