"""Extend editable original Blender source with 20 designed ball/backboard sets.
blender -b --python art-source/build_collection.py -- --output /absolute/raw-folder
"""
from pathlib import Path
BASE=Path(__file__).resolve().parent
source=(BASE/'build_models.py').read_text();prefix=source[:source.index('net_shape(0);show(hoop+[front]')]
exec(compile(prefix,str(BASE/'build_models.py'),'exec'),globals())
import random
THEMES=json.loads((BASE/'themes.json').read_text())
sc.cycles.use_denoising=False;sc.cycles.samples=16;sc.render.threads=4
sc.cycles.max_bounces=2;sc.cycles.diffuse_bounces=1;sc.cycles.glossy_bounces=1

def rgb(h):return tuple((int(h[i:i+2],16)/255)**1.5 for i in (0,2,4))
def fast_render(name,cam,size,objs):
 show(objs);sc.camera=cam;sc.render.resolution_x=sc.render.resolution_y=size
 sc.render.filepath=os.path.join(OUT,name);bpy.ops.render.render(write_still=True);print('DONE_ASSET',name,flush=True)

def glyph(kind):
 if kind=='star':return [(math.sin(i*math.pi/5)*(1 if i%2==0 else .42),math.cos(i*math.pi/5)*(1 if i%2==0 else .42))for i in range(10)]
 if kind in ['bolt','slash']:return [(.2,1),(-.65,-.1),(-.05,-.1),(-.3,-1),(.65,.2),(.05,.2)]
 if kind=='flame':return [(0,1),(.2,.35),(.4,.65),(.8,-.2),(.5,-.8),(0,-1),(-.6,-.7),(-.75,-.1),(-.4,.4),(-.35,-.15)]
 if kind=='crown':return [(-1,.8),(-.5,.2),(0,1),(.5,.2),(1,.8),(.7,-.7),(-.7,-.7)]
 if kind=='leaf':return [(0,1),(.7,.5),(.8,-.1),(.4,-.7),(0,-1),(-.5,-.5),(-.6,.2)]
 if kind=='wave':return [(math.cos(a),math.sin(a)*.65+.25*math.sin(3*a))for a in [i*math.pi/12 for i in range(24)]]
 if kind=='petal':return [(math.cos(a)*(.65+.3*math.cos(5*a)),math.sin(a)*(.65+.3*math.cos(5*a)))for a in [i*math.pi/30 for i in range(60)]]
 if kind=='circuit':return [(-.8,1),(-.8,0),(.3,0),(.3,-.8),(.8,-.8)]
 if kind=='ankh':return [(math.sin(a)*.42,.5+math.cos(a)*.5)for a in [i*math.pi/12 for i in range(24)]]+[(-.05,0),(-.05,-1),(.05,-1),(.05,0),(.8,0),(-.8,0)]
 if kind=='pirate':return [(-.7,1),(.7,-1),(0,0),(-.7,-1),(.7,1)]
 if kind=='gear':return [(math.cos(i*math.pi/12)*(1 if i%4<2 else .72),math.sin(i*math.pi/12)*(1 if i%4<2 else .72))for i in range(48)]
 if kind=='ice':return [(math.cos(i*math.pi/3),math.sin(i*math.pi/3))for i in range(6)]
 if kind=='toxic':return [(math.cos(i*math.pi/18)*(.65+.3*math.cos(i*math.pi/6)),math.sin(i*math.pi/18)*(.65+.3*math.cos(i*math.pi/6)))for i in range(36)]
 if kind=='candy':return [(math.cos(a),math.sin(a))for a in [i*math.pi/16 for i in range(32)]]
 return [(math.cos(i*math.pi/6),math.sin(i*math.pi/6))for i in range(12)]

def text_obj(body,loc,size,m,normal):
 cu=bpy.data.curves.new(body,'FONT');cu.body=body;cu.align_x='CENTER';cu.align_y='CENTER';cu.size=size;cu.extrude=.002
 o=bpy.data.objects.new(body,cu);sc.collection.objects.link(o);o.location=loc;o.rotation_euler=Vector(normal).to_track_quat('Z','Y').to_euler();meshmat(o,m);return o

original_nodes=set(rubber.node_tree.nodes)
for theme in THEMES[3:]:
 skin=theme['id'];
 if '--skin' in args and skin!=int(args[args.index('--skin')+1]):continue
 color=rgb(theme['base']);accent=rgb(theme['primary']);second=rgb(theme['secondary']);kind=theme['effect'];rng=random.Random(1700+skin)
 for o in list(root.children):
  if o!=ball and not o.name.startswith('Embedded ball seam'):bpy.data.objects.remove(o,do_unlink=True)
 for node in list(rubber.node_tree.nodes):
  if node not in original_nodes:rubber.node_tree.nodes.remove(node)
 bs=rubber.node_tree.nodes.get('Principled BSDF');bs.inputs['Base Color'].default_value=(*color,1);bs.inputs['Metallic'].default_value=.62 if kind in ['gear','crown','ankh']else .08;bs.inputs['Roughness'].default_value=.32 if kind!='pro'else .5
 bs.inputs['Emission Color'].default_value=(*accent,1);bs.inputs['Emission Strength'].default_value=.12 if kind in ['star','flame','bolt','circuit','toxic']else 0
 # Genuine 3D surface pattern, fixed to the spinning sphere rather than painted over its sprite.
 if kind!='pro':
  nodes=rubber.node_tree.nodes;links=rubber.node_tree.links
  noise=nodes.new('ShaderNodeTexNoise');noise.inputs['Scale'].default_value=4 if kind in ['wave','flame','candy']else 14;noise.inputs['Detail'].default_value=3
  ramp=nodes.new('ShaderNodeValToRGB');ramp.color_ramp.elements[0].position=.25;ramp.color_ramp.elements[0].color=(*color,1);ramp.color_ramp.elements[1].position=.75;ramp.color_ramp.elements[1].color=(*accent,1)
  links.new(noise.outputs['Fac'],ramp.inputs[0]);links.new(ramp.outputs[0],bs.inputs['Base Color'])
  if skin==13:
   vor=nodes.new('ShaderNodeTexVoronoi');vor.feature='DISTANCE_TO_EDGE';vor.inputs['Scale'].default_value=7;ramp.color_ramp.elements[0].color=(*accent,1);ramp.color_ramp.elements[0].position=.01;ramp.color_ramp.elements[1].color=(*color,1);ramp.color_ramp.elements[1].position=.055;links.new(vor.outputs['Distance'],ramp.inputs[0]);links.new(ramp.outputs[0],bs.inputs['Emission Color']);bs.inputs['Emission Strength'].default_value=.45
 badge=mat('Emblem '+str(skin),second,.55,.27);badge.node_tree.nodes['Principled BSDF'].inputs['Emission Color'].default_value=(*second,1);badge.node_tree.nodes['Principled BSDF'].inputs['Emission Strength'].default_value=.35 if kind in ['star','bolt','circuit']else .02
 # Six emblems around the sphere preserve visual identity during backspin.
 if kind=='pro':
  for angle in [-math.pi/2,math.pi/2]:
   normal=Vector((math.cos(angle),math.sin(angle),.15)).normalized();o=text_obj('NBA',normal*1.01,.33,black,normal);o.parent=root
 else:
  for j in range(18 if kind=='star'else 6):
   theta=-math.pi/2+j*2.39996;z=(j%3-1)*.5;normal=Vector((math.cos(theta)*math.sqrt(1-z*z),math.sin(theta)*math.sqrt(1-z*z),z))
   u=normal.cross(Vector((0,0,1))).normalized();v=normal.cross(u).normalized();size=.12 if kind=='star'else .25
   pts=[tuple((normal+u*a*size+v*b*size).normalized()*1.009)for a,b in glyph(kind)]
   o=curve('Spherical '+kind,pts,.012,badge,True);o.parent=root
 for frame in range(24):
  root.rotation_euler=(.25,frame*2*math.pi/24,.15);fast_render('ball_%d_%02d.png'%(skin,frame),ballCam,128,list(root.children))
 # Material, trim, emblem and dimensional accents make each backboard distinct.
 rimMat.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value=(*accent,1);rimMat.node_tree.nodes['Principled BSDF'].inputs['Metallic'].default_value=.6
 rimMat.node_tree.nodes['Principled BSDF'].inputs['Emission Color'].default_value=(*accent,1);rimMat.node_tree.nodes['Principled BSDF'].inputs['Emission Strength'].default_value=.5 if kind in ['star','flame','circuit','bolt']else .05
 glass.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value=(*rgb(theme['board']),1)
 metal.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value=(*((.68,.74,.78)if skin==5 else tuple(c*.35 for c in accent)),1)
 decor=[]
 if kind=='pro':decor.append(text_obj('NBA',(-.386,-.13,.44),.115,black,(1,0,0)))
 else:
  decor.append(curve('Board '+kind,[(-.387,a*.12,b*.10+.46)for a,b in glyph(kind)],.008,badge,True))
  for side in [-1,1]:
   pts=[(-.386,side*.47+a*.05,.21+b*.08)for a,b in glyph(kind)];decor.append(curve('Side ornament',pts,.006,badge,True))
 if kind in ['ice','gear','crown','candy','ankh']:
  for j in range(7):
   y=-.45+j*.15;decor.append(cube('Dimensional trim',(-.37,y,-.17-(.035 if j%2 else 0)),(.045,.055,.09 if kind=='ice'else .035),badge,.006))
 fast_render('hoop_%d.png'%skin,hoopCam,512,hoop+decor)
 fast_render('rim_front_%d.png'%skin,hoopCam,512,[front])
 for o in decor:bpy.data.objects.remove(o,do_unlink=True)
 print('FINISHED_THEME',skin,theme['ball'],flush=True)
print('COMPLETE_COLLECTION',flush=True)
