"""Pack generated courts and original Blender variants; resize/crop only, no image edits."""
from pathlib import Path
from PIL import Image,ImageOps
import json,re,shutil,sys
r=Path(__file__).resolve().parents[1];out=r/'assets/art';raw=Path(sys.argv[1])if len(sys.argv)>1 else r.parent/'dunk-renders'
meta=json.loads((out/'anchors.json').read_text())
def save(im,name,lossless=True,quality=89):im.save(out/name,'WEBP',quality=quality,lossless=lossless,method=6,alpha_quality=100)
hints_path=r/'art-source/generated-courts.json'
hints=json.loads(hints_path.read_text())if hints_path.exists()else {}
for skin in range(3,23):
 id=str(skin);dst=r/'art-source'/('court-'+id+'-original.png')
 if not dst.exists()and id in hints:
  src=Path(re.search(r'as (/[^\s]+\.png)',hints[id]).group(1))
  if src.exists():shutil.copy2(src,dst)
 if dst.exists():
  im=Image.open(dst).convert('RGB');im=ImageOps.fit(im,(640,1280),method=Image.Resampling.LANCZOS);save(im,'court_'+id+'.webp',False);save(im.resize((160,320),Image.Resampling.LANCZOS),'court_thumb_'+id+'.webp',False)
 else:assert(out/('court_'+id+'.webp')).exists(),'Generate original court '+id+' or retain bundled WebP'
for skin in range(3,23):
 if not (raw/('rim_front_%d.png'%skin)).exists():continue
 atlas=Image.new('RGBA',(3072,128))
 for frame in range(24):atlas.paste(Image.open(raw/('ball_%d_%02d.png'%(skin,frame))).convert('RGBA'),(frame*128,0))
 save(atlas,'ball_%d.webp'%skin,False,95);save(Image.open(raw/('ball_%d_04.png'%skin)),'ball_thumb_%d.webp'%skin)
 for tag in ['hoop','rim_front']:save(Image.open(raw/(tag+'_%d.png'%skin)),tag+'_%d.webp'%skin)
 thumb=Image.open(raw/('hoop_%d.png'%skin)).convert('RGBA')
 if skin!=4:
  left=round(meta['anchor_x']-meta['net_anchor_x']);top=round(meta['anchor_y']-meta['net_anchor_y'])
  for side in ['back','front']:
   net=Image.open(out/('net_'+side+'.webp')).crop((0,0,192,192));thumb.alpha_composite(net,(left,top))
 thumb.alpha_composite(Image.open(raw/('rim_front_%d.png'%skin)))
 thumb=thumb.crop(thumb.getchannel('A').getbbox());small=ImageOps.contain(thumb,(150,180),Image.Resampling.LANCZOS);tile=Image.new('RGBA',(160,192));tile.paste(small,((160-small.width)//2,(192-small.height)//2));save(tile,'hoop_thumb_%d.webp'%skin)
 print('PACKED_THEME',skin,flush=True)
print('Asset bytes',sum(p.stat().st_size for p in out.iterdir()))
