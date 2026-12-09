from pathlib import Path
from PIL import Image,ImageDraw
import json,sys,random
root=Path(sys.argv[1])
a=root/"src/main/resources/assets/glar"
# Match exact UV regions of the articulated 4.1.1 skeletal civilian rig.
# The skull, hands and limb bones stay exposed; each profession wears distinct cloth.
styles={
 "spartan_citizen":((181,164,119),(90,72,48),(102,128,112)),
 "spartan_farmer":((87,113,68),(123,89,44),(199,160,91)),
 "spartan_blacksmith":((56,62,68),(108,59,39),(177,115,63)),
 "spartan_merchant":((60,83,124),(44,48,70),(207,168,77)),
}
def color(c,n):return tuple(max(0,min(255,k+n)) for k in c)+(255,)
def box(d,u,v,w,h,z,c,seed):
 rng=random.Random(seed)
 for x0,y0,ww,hh,shade in [(u+z,v,w,z,18),(u+z+w,v,w,z,-8),(u,v+z,z,h,-18),(u+z,v+z,w,h,4),(u+z+w,v+z,z,h,-10),(u+2*z+w,v+z,w,h,-15)]:
  for y in range(y0,y0+hh):
   for x in range(x0,x0+ww):
    d.point((x,y),fill=color(c,shade+rng.choice([-5,0,0,4])+(10 if y==y0 else 0)))
for j,(role,(cloth,leather,trim)) in enumerate(styles.items()):
 p=a/f"textures/entity/{role}.png";im=Image.open(p).convert("RGBA");assert im.size==(256,128)
 d=ImageDraw.Draw(im)
 # 7x8 back panel and 7x3 chest panel, belt, skirt panels.
 box(d,40,32,7,8,1,cloth,j+13)
 box(d,68,32,7,3,1,cloth,j+23)
 box(d,0,51,10,3,6,leather,j+33)
 box(d,0,54,2,4,1,cloth,j+43)
 # Back tunic: stitched seams and contrasting hem.
 d.line((41,33,41,40),fill=color(trim,-14))
 d.line((47,33,47,40),fill=color(trim,-14))
 d.line((41,40,47,40),fill=color(trim,8))
 d.line((44,34,44,39),fill=color(cloth,-17))
 # Front yoke, belt buckle and skirt trim.
 d.line((69,33,75,33),fill=color(trim,11))
 d.line((69,35,75,35),fill=color(trim,-10))
 d.point((72,34),fill=color(trim,25))
 d.rectangle((10,58,13,59),fill=color(trim,3))
 d.line((1,58,2,58),fill=color(trim,0))
 if role=="spartan_blacksmith":
  d.rectangle((43,34,46,39),fill=color(leather,-8))
  d.line((43,34,43,39),fill=color(trim,3))
 elif role=="spartan_merchant":
  d.line((42,33,46,37),fill=color(trim,17))
  d.point((44,36),fill=color(trim,30))
 elif role=="spartan_farmer":
  d.line((42,38,46,38),fill=color(trim,0))
  d.point((45,36),fill=color(trim,9))
 # Bone UV front: eye sockets and a small nasal cavity. Actual front face
 # is x=200..207,y=8..13, with mandible separately mapped at y=23..24.
 bone=(202,195,170)
 box(d,192,0,8,6,8,bone,70+j)
 d.rectangle((201,10,202,11),fill=(34,33,29,255))
 d.rectangle((205,10,206,11),fill=(34,33,29,255))
 d.point((203,12),fill=(80,70,53,255));d.point((204,12),fill=(80,70,53,255))
 d.point((202,9),fill=color(bone,-24));d.point((205,9),fill=color(bone,-24))
 d.line((200,13,207,13),fill=color(bone,-18))
 box(d,192,17,6,2,6,bone,80+j)
 for x in (199,201,203):d.point((x,24),fill=(87,77,59,255))
 im.save(p)
 print("New profession-specific skeletal texture:",p.name)
# Localize Nether merchant separately.
p=a/"lang/en_us.json";j=json.loads(p.read_text());j["entity.glar.imperial_merchant"]="Imperial Merchant";p.write_text(json.dumps(j,ensure_ascii=False,indent=2)+"\n")
