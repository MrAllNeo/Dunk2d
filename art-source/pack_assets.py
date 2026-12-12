"""Compile original Blender renders into bounded Android sprite atlases; no semantic edits.
Usage: python3 pack_assets.py /path/to/render-folder /path/to/project
"""
from pathlib import Path
from PIL import Image,ImageOps
import sys,json,hashlib
raw=Path(sys.argv[1]);project=Path(sys.argv[2]);out=project/'assets/art';out.mkdir(parents=True,exist_ok=True)
meta=json.loads((raw/'anchors.json').read_text());cell=192
left=round(meta['anchor_x'])-96;top=round(meta['anchor_y'])-24
meta.update(net_anchor_x=meta['anchor_x']-left,net_anchor_y=meta['anchor_y']-top,net_frame_size=192,rim_world_diameter=.45,ball_world_diameter=.24,net_world_length=.40)
(out/'anchors.json').write_text(json.dumps(meta,indent=2))
def save(image,path,lossless=True):image.save(path,'WEBP',lossless=lossless,quality=92,method=6)
for skin in range(3):
 atlas=Image.new('RGBA',(128*24,128))
 for frame in range(24):
  image=Image.open(raw/('ball_%d_%02d.png'%(skin,frame))).convert('RGBA');assert image.size==(128,128);atlas.paste(image,(frame*128,0))
 save(atlas,out/('ball_%d.webp'%skin));save(Image.open(raw/('ball_%d_04.png'%skin)),out/('ball_thumb_%d.webp'%skin))
 for tag in ['hoop','rim_front']:save(Image.open(raw/(tag+'_%d.png'%skin)),out/(tag+'_%d.webp'%skin))
 thumb=Image.open(raw/('hoop_%d.png'%skin)).convert('RGBA')
 for name in ['net_back_00.png','net_front_00.png','rim_front_%d.png'%skin]:thumb.alpha_composite(Image.open(raw/name).convert('RGBA'))
 box=thumb.getchannel('A').getbbox();thumb=thumb.crop(box);small=ImageOps.contain(thumb,(150,180),Image.Resampling.LANCZOS);tile=Image.new('RGBA',(160,192));tile.paste(small,((160-small.width)//2,(192-small.height)//2));save(tile,out/('hoop_thumb_%d.webp'%skin))
for side in ['back','front']:
 atlas=Image.new('RGBA',(cell*16,cell));unique=set()
 for frame in range(16):
  image=Image.open(raw/('net_%s_%02d.png'%(side,frame))).convert('RGBA');bbox=image.getchannel('A').getbbox()
  assert bbox[0]>=left and bbox[1]>=top and bbox[2]<=left+cell and bbox[3]<=top+cell,(side,frame,bbox)
  image=image.crop((left,top,left+cell,top+cell));unique.add(hashlib.sha256(image.tobytes()).hexdigest());atlas.paste(image,(frame*cell,0))
 assert len(unique)>=12,(side,len(unique));save(atlas,out/('net_%s.webp'%side))
for i,name in enumerate(['day','night','dawn']):
 image=Image.open(project/('art-source/court-'+name+'-original.png')).convert('RGB');assert image.width/image.height==.5
 save(image.resize((640,1280),Image.Resampling.LANCZOS),out/('court_%d.webp'%i),False)
 save(image.resize((160,320),Image.Resampling.LANCZOS),out/('court_thumb_%d.webp'%i),False)
print('PACKED',len(list(out.iterdir())),'assets,',sum(p.stat().st_size for p in out.iterdir()),'bytes')
# Count only resident full-size skins, shared animation and thumbnails.
names=['court_0.webp','ball_0.webp','hoop_0.webp','rim_front_0.webp','net_front.webp','net_back.webp']
names += [str(p.name) for p in out.glob('*thumb*')]
resident=sum(Image.open(out/name).width*Image.open(out/name).height*4 for name in names)
print('Decoded resident pixel budget:',resident,'bytes =',round(resident/1048576,2),'MiB')
