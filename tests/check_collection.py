"""Check shipped image contract and collection completeness (Pillow required)."""
from pathlib import Path
from PIL import Image
import hashlib,json
r=Path(__file__).resolve().parents[1];a=r/'assets/art';themes=json.loads((r/'art-source/themes.json').read_text());assert len(themes)==23
hashes=set()
for i in range(23):
 for name,size in [('ball',(3072,128)),('ball_thumb',(128,128)),('hoop',(512,512)),('rim_front',(512,512)),('court',(640,1280)),('court_thumb',(160,320)),('hoop_thumb',(160,192))]:
  p=a/f'{name}_{i}.webp';im=Image.open(p);assert im.size==size,(p,im.size,size);im.load()
  if name=='ball':
   frames={hashlib.sha256(im.crop((f*128,0,(f+1)*128,128)).tobytes()).hexdigest()for f in range(24)};assert len(frames)==24,(i,len(frames))
  if name=='court':assert hashlib.sha256(p.read_bytes()).hexdigest()not in hashes;hashes.add(hashlib.sha256(p.read_bytes()).hexdigest())
print('PASS: 161 collection images, 23 unique courts, 552 unique rotating ball frames, correct layer dimensions.')
# Runtime residency: one selected set, two shared nets, only three shop cards.
selected=['court_0.webp','ball_0.webp','hoop_0.webp','rim_front_0.webp','net_back.webp','net_front.webp']
resident=sum(Image.open(a/n).width*Image.open(a/n).height*4 for n in selected)
thumb_max=3*160*320*4
print('Resident image budget upper bound:',round((resident+thumb_max)/1048576,2),'MiB; total Android process memory is higher.')
