"""Original Blender meshes and baked sprites for Sokak Basket 0.2.0.
Run: blender -b --python build_models.py -- --output /absolute/path --preview
No external models/textures. Dimensions in metres; regulation-sized 0.45m rim and 0.24m ball.
"""
import bpy, math, os, sys, json
from mathutils import Vector
from bpy_extras.object_utils import world_to_camera_view
args=sys.argv[sys.argv.index('--')+1:] if '--' in sys.argv else []
OUT=args[args.index('--output')+1] if '--output' in args else '/tmp/sokak-models'
PREVIEW='--preview' in args
os.makedirs(OUT,exist_ok=True)
bpy.ops.object.select_all(action='SELECT');bpy.ops.object.delete(use_global=False)
sc=bpy.context.scene;sc.render.engine='CYCLES';sc.cycles.samples=32;sc.cycles.use_denoising=False
sc.cycles.max_bounces=4;sc.cycles.diffuse_bounces=2;sc.cycles.glossy_bounces=2
sc.render.film_transparent=True;sc.render.image_settings.file_format='PNG';sc.render.image_settings.color_mode='RGBA';sc.render.resolution_percentage=100
sc.render.threads_mode='FIXED';sc.render.threads=4;sc.view_settings.view_transform='AgX'
world=bpy.data.worlds.new('Studio');world.use_nodes=True;world.node_tree.nodes['Background'].inputs[0].default_value=(.5,.64,.78,1);world.node_tree.nodes['Background'].inputs[1].default_value=.4;sc.world=world

def mat(name,color,metal=0,rough=.4):
 m=bpy.data.materials.new(name);m.use_nodes=True;bs=m.node_tree.nodes.get('Principled BSDF');bs.inputs['Base Color'].default_value=(*color,1);bs.inputs['Metallic'].default_value=metal;bs.inputs['Roughness'].default_value=rough;return m
rubber=mat('Pebbled vulcanized rubber',(.65,.20,.045),0,.46)
n=rubber.node_tree.nodes;l=rubber.node_tree.links
tex=n.new('ShaderNodeTexVoronoi');tex.inputs['Scale'].default_value=145;tex.feature='DISTANCE_TO_EDGE'
bump=n.new('ShaderNodeBump');bump.inputs['Strength'].default_value=.25;bump.inputs['Distance'].default_value=.035
l.new(tex.outputs['Distance'],bump.inputs['Height']);l.new(bump.outputs['Normal'],n.get('Principled BSDF').inputs['Normal'])
black=mat('Recessed charcoal seams',(.012,.017,.019),0,.6)
metal=mat('Powder-coated graphite',(.045,.070,.085),.65,.28)
white=mat('White target ink',(.87,.93,.94),.15,.29)
rope=mat('Braided cotton net',(.94,.91,.82),0,.72)
rimMat=mat('Orange enamel rim',(.95,.18,.025),.6,.24)
glass=mat('Smoked polycarbonate',(.12,.25,.29),.45,.19)
glass.node_tree.nodes['Principled BSDF'].inputs['Coat Weight'].default_value=.65
bolt=mat('Stainless steel bolts',(.55,.62,.68),.9,.15)

def meshmat(obj,m):obj.data.materials.append(m);return obj

def cube(name,loc,scale,m,bevel=.02):
 bpy.ops.mesh.primitive_cube_add(size=1,location=loc);o=bpy.context.object;o.name=name;o.scale=scale
 bpy.ops.object.transform_apply(location=False,rotation=False,scale=True);meshmat(o,m)
 if bevel:
  mod=o.modifiers.new('Soft manufactured edges','BEVEL');mod.width=bevel;mod.segments=3
  o.modifiers.new('Weighted normals','WEIGHTED_NORMAL')
 return o

def curve(name,pts,r,m,cyclic=False):
 cu=bpy.data.curves.new(name,'CURVE');cu.dimensions='3D';cu.resolution_u=1;cu.bevel_depth=r;cu.bevel_resolution=2
 sp=cu.splines.new('POLY');sp.points.add(len(pts)-1)
 for p,co in zip(sp.points,pts):p.co=(*co,1)
 sp.use_cyclic_u=cyclic;o=bpy.data.objects.new(name,cu);sc.collection.objects.link(o);meshmat(o,m);return o

def camera(name,loc,target,ortho):
 bpy.ops.object.camera_add(location=loc);o=bpy.context.object;o.name=name;o.rotation_euler=(Vector(target)-o.location).to_track_quat('-Z','Y').to_euler();o.data.type='ORTHO';o.data.ortho_scale=ortho;return o

def light(name,loc,power,size,color):
 bpy.ops.object.light_add(type='AREA',location=loc);o=bpy.context.object;o.name=name;o.data.energy=power;o.data.shape='DISK';o.data.size=size;o.data.color=color;o.rotation_euler=(-o.location).to_track_quat('-Z','Y').to_euler()
light('Large softbox upper left',(-3,-5,6),550,5,(1,.91,.79));light('Cool edge light',(5,3,3),700,3,(.65,.83,1));light('Front fill',(2,-5,1),110,4,(1,1,1))
# A real sphere with recessed seam tubing. Lighting stays fixed while the ball rotates in 3D.
root=bpy.data.objects.new('Ball rotation axis',None);sc.collection.objects.link(root);root.scale=(.12,.12,.12)
bpy.ops.mesh.primitive_uv_sphere_add(segments=64,ring_count=32,radius=1);ball=bpy.context.object;ball.name='Basketball / eight leather panels';meshmat(ball,rubber);ball.parent=root
for f in ball.data.polygons:f.use_smooth=True
for k in range(4):
 pts=[]
 for i in range(129):
  a=i/128*2*math.pi
  if k==0:pt=(math.cos(a),math.sin(a),0)
  elif k==1:pt=(0,math.cos(a),math.sin(a))
  else:
   theta=(1 if k==2 else -1)*math.pi/3
   pt=(math.cos(a)*math.cos(theta),math.cos(a)*math.sin(theta),math.sin(a))
  pts.append(tuple(v*1.001 for v in pt))
 o=curve('Embedded ball seam %d'%k,pts,.014,black,True);o.parent=root
ballParts=[root,ball]+list(root.children)
ballCam=camera('Ball sprite camera',(.36,-.84,.312),(0,0,0),.276)
# Actual hoop geometry. Rim inside diameter 0.45m, ball diameter 0.24m; compact street board 1.10 x 0.70m.
hoop=[]
hoop.append(cube('Glass backboard',(-.43,0,.23),(.035,1.10,.70),glass,.014))
for z in [-.12,.58]:hoop.append(cube('Frame horizontal',(-.43,0,z),(.065,1.16,.035),metal,.012))
for y in [-.565,.565]:hoop.append(cube('Frame vertical',(-.43,y,.23),(.065,.035,.73),metal,.012))
for z in [-.10,.35]:hoop.append(cube('Target box horizontal',(-.405,0,z),(.006,.60,.014),white,.003))
for y in [-.293,.293]:hoop.append(cube('Target box vertical',(-.405,y,.125),(.006,.014,.45),white,.003))
hoop.append(cube('Lower safety padding',(-.43,0,-.145),(.09,1.15,.065),metal,.02))
hoop.append(cube('Rim mounting plate',(-.394,0,-.015),(.06,.24,.18),metal,.01))
hoop.append(cube('Solid rim bracket',(-.255,0,-.02),(.30,.065,.055),rimMat,.01))
# The tube is thick enough to reflect light, thin enough to preserve the regulation opening.
pts=[(.235*math.cos(i*2*math.pi/160),.235*math.sin(i*2*math.pi/160),0) for i in range(160)]
hoop.append(curve('Welded 18 inch rim',pts,.010,rimMat,True))
for y in [-.47,.47]:
 for z in [-.02,.49]:
  bpy.ops.mesh.primitive_uv_sphere_add(segments=12,ring_count=8,radius=.025,location=(-.388,y,z));o=bpy.context.object;o.scale.x=.35;meshmat(o,bolt);hoop.append(o)
hoop.append(cube('Backboard support arm',(-.68,0,.07),(.47,.10,.10),metal,.02))
# A front half-ring is rendered separately to occlude the ball on descent.
camPosition=Vector((5,-12,4.0));frontpts=[]
for i in range(161):
 a=i/160*2*math.pi;v=Vector((.235*math.cos(a),.235*math.sin(a),0))
 if v.dot(camPosition)>0:frontpts.append(tuple(v))
# Use contiguous semicircle to avoid a join across a wrapped angle.
phi=math.atan2(camPosition.y,camPosition.x)
frontpts=[(.235*math.cos(phi-math.pi/2+i*math.pi/80),.235*math.sin(phi-math.pi/2+i*math.pi/80),0) for i in range(81)]
front=curve('Rim front occlusion',frontpts,.010,rimMat)
hoopCam=camera('Hoop sprite camera',camPosition,(0,0,.20),2.25)
# Every net segment is a tube mesh, split into front/back layers for ball occlusion.
netObjects=[]
def net_shape(phase):
 for o in list(netObjects):bpy.data.objects.remove(o,do_unlink=True)
 netObjects.clear()
 # Brief downward stretch, upward flip and damped lateral rebound after the ball exits.
 impulse=math.sin(math.pi*min(1,phase/.25))*.08 if phase<.25 else 0
 lift=(math.sin(math.pi*(phase-.18)/.58)*.31*(1-phase*.4)) if .18<phase<.76 else 0
 sway=math.sin(phase*math.pi*4)*math.exp(-phase*4)*.075
 nodes=[]
 for row in range(7):
  f=row/6;ring=[]
  for i in range(12):
   a=(i+(row%2)*.5)*2*math.pi/12;r=.224-.075*f+impulse*math.sin(f*math.pi)
   ring.append(Vector((r*math.cos(a)+sway*f*f,r*math.sin(a),-.40*f-impulse*f+lift*f*f)))
  nodes.append(ring)
 for row in range(6):
  for i in range(12):
   for other in ([i,(i-1)%12] if row%2==0 else [i,(i+1)%12]):
    a,b=nodes[row][i],nodes[row+1][other];mid=(a+b)/2
    pts=[tuple(a),tuple(mid+Vector((0,0,-.003))),tuple(b)]
    o=curve('Net %s / row%d'%('front' if mid.x*5-mid.y*12>0 else 'back',row),pts,.0040,rope)
    o['is_front']=bool(mid.x*5-mid.y*12>0);netObjects.append(o)
 # bottom hem preserves a believable woven opening.
 for i in range(12):
  a,b=nodes[6][i],nodes[6][(i+1)%12];mid=(a+b)/2;o=curve('Net hem',[tuple(a),tuple(b)],.004,rope);o['is_front']=bool(mid.x*5-mid.y*12>0);netObjects.append(o)

def show(objs):
 targets=set(objs)
 for o in sc.objects:
  if o.type in ['MESH','CURVE']:o.hide_render=o not in targets

def render(filename,cam,size,objs):
 sc.cycles.samples=64 if filename.startswith('hoop_') else 32
 show(objs);sc.camera=cam;sc.render.resolution_x=sc.render.resolution_y=size;sc.render.filepath=os.path.join(OUT,filename);bpy.ops.render.render(write_still=True)
 print('RENDERED',filename,flush=True)

# The same camera and canvas are used for body, rim and net, giving pixel-exact layer alignment.
sc.camera=hoopCam;sc.render.resolution_x=sc.render.resolution_y=512
bpy.context.view_layer.update()
anchor=world_to_camera_view(sc,hoopCam,Vector((0,0,0)))
right=world_to_camera_view(sc,hoopCam,Vector((.235*math.cos(phi+math.pi/2),.235*math.sin(phi+math.pi/2),0)))
metadata={'hoop_size':512,'anchor_x':anchor.x*512,'anchor_y':(1-anchor.y)*512,'rim_half_width':abs(right.x-anchor.x)*512,'ball_frame_size':128,'ball_frames':24,'net_frames':16}
with open(os.path.join(OUT,'anchors.json'),'w') as f:json.dump(metadata,f,indent=2)
net_shape(0);show(hoop+[front]+netObjects);sc.camera=hoopCam
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(OUT,'Sokak-Basket-models.blend'))
ballColors=[(.72,.21,.040),(.12,.59,.75),(.38,.15,.75)]
rimColors=[(.95,.17,.025),(.07,.90,.83),(.92,.59,.10)]
boardColors=[(.14,.25,.29),(.07,.24,.32),(.17,.11,.24)]
if '--hoops-only' in args:
 for skin,color in enumerate(rimColors):
  rimMat.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value=(*color,1)
  rimMat.node_tree.nodes['Principled BSDF'].inputs['Metallic'].default_value=.8 if skin==2 else .55
  glass.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value=(*boardColors[skin],1)
  render('hoop_%d.png'%skin,hoopCam,512,hoop)
  render('rim_front_%d.png'%skin,hoopCam,512,[front])
 print('DONE compact hoop variants',flush=True)
 sys.exit(0)
for skin,color in enumerate(ballColors):
 rubber.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value=(*color,1)
 rubber.node_tree.nodes['Principled BSDF'].inputs['Metallic'].default_value=.12 if skin else 0
 for frame in range(1 if PREVIEW else 24):
  root.rotation_euler=(.25,frame*2*math.pi/24,.15)
  render('ball_%d_%02d.png'%(skin,frame),ballCam,128,list(root.children))
 if PREVIEW:break
for skin,color in enumerate(rimColors):
 rimMat.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value=(*color,1)
 rimMat.node_tree.nodes['Principled BSDF'].inputs['Metallic'].default_value=.8 if skin==2 else .55
 glass.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value=(*boardColors[skin],1)
 render('hoop_%d.png'%skin,hoopCam,512,hoop)
 render('rim_front_%d.png'%skin,hoopCam,512,[front])
 if PREVIEW:break
for frame in range(1 if PREVIEW else 16):
 phase=0 if frame==0 else (frame-1)/14
 net_shape(phase)
 for frontFlag in [False,True]:render('net_%s_%02d.png'%('front' if frontFlag else 'back',frame),hoopCam,512,[o for o in netObjects if o['is_front']==frontFlag])
print('DONE',OUT,flush=True)
