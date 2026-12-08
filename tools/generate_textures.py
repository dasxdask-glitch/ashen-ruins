"""Reproducibly create original Ashen Ruins pixel textures with the Python standard library."""
from pathlib import Path
import struct, zlib, random
ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/ashenruins/textures"
BOXES = [["torso",0,-20,0,[[0,0,"metal",-13,-12,-7,26,22,14],[82,0,"gold",-10,-15,-8,20,5,16],[156,0,"ember",-7,-8,-8,14,13,2],[190,0,"gold",-12,10,-7,24,5,14],[268,0,"metal",-10,15,-5,20,5,10],[330,0,"metal",-3,-8,7,6,16,4],[352,0,"metal",-11,-10,-9,22,8,2],[402,0,"gold",-11,-11,-10,22,2,2],[452,0,"ember",-3,-8,-11,6,6,2],[0,38,"gold",-12,11,-8,24,3,16],[82,38,"cloth",-5,14,-7,10,17,2],[108,38,"gold",-5,29,-8,10,2,2],[134,38,"cloth",-12,14,2,5,15,4],[154,38,"cloth",7,14,2,5,15,4]]],["head",0,-34,0,[[174,38,"metal",-7,-10,-6,14,12,12],[228,38,"metal",-8,-11,-7,16,3,14],[290,38,"ember",-6,-5,-7,12,3,2],[320,38,"metal",-4,0,-7,8,2,2],[342,38,"gold",-9,-16,-4,4,9,8],[368,38,"gold",5,-16,-4,4,9,8],[394,38,"gold",-2,-18,-3,4,9,6],[416,38,"void",-6,-6,-8,12,5,2],[446,38,"ember",-5,-5,-10,4,2,2],[460,38,"ember",1,-5,-10,4,2,2],[474,38,"gold",-1,-7,-10,2,9,2],[484,38,"gold",-2,-22,-3,4,9,6],[0,64,"trim",-12,-14,-2,3,7,5],[18,64,"trim",9,-14,-2,3,7,5]]],["right_arm",-15,-29,0,[[36,64,"metal",-7,-4,-7,14,10,14],[94,64,"metal",-6,6,-5,12,14,10],[140,64,"metal",-7,20,-7,14,12,14],[198,64,"gold",-6,22,-8,12,5,2],[228,64,"metal",-8,-9,-4,5,6,8],[256,64,"gold",-8,-5,-8,16,3,16],[322,64,"metal",-8,-9,-6,16,4,12],[380,64,"ember",-5,-2,-9,10,3,2],[406,64,"gold",-7,19,-8,14,3,16],[0,92,"trim",-8,27,-8,16,3,16],[66,92,"metal",-2,29,-39,4,4,70],[216,92,"gold",-3,28,-35,6,6,5],[240,92,"gold",-3,28,-15,6,6,4],[262,92,"gold",-3,28,12,6,6,4],[284,92,"trim",-4,27,-43,8,8,8],[318,92,"ember",-2,29,-57,4,4,18],[364,92,"metal",-3,28,-54,6,6,12],[402,92,"trim",-2,29,-63,4,4,9],[430,92,"metal",-9,29,-51,5,4,12],[466,92,"trim",-11,29,-56,4,4,8],[0,168,"metal",4,29,-51,5,4,12],[36,168,"trim",7,29,-56,4,4,8],[62,168,"ember",-1,27,-61,2,2,20],[108,168,"gold",-4,27,30,8,8,5],[136,168,"cloth",4,33,-39,2,12,8]]],["left_arm",15,-29,0,[[158,168,"metal",-7,-4,-7,14,10,14],[216,168,"metal",-6,6,-5,12,14,10],[262,168,"metal",-7,20,-7,14,12,14],[320,168,"gold",-6,22,-8,12,5,2],[350,168,"metal",3,-9,-4,5,6,8],[378,168,"gold",-8,-5,-8,16,3,16],[444,168,"metal",-8,-9,-6,16,4,12],[0,196,"ember",-5,-2,-9,10,3,2],[26,196,"gold",-7,19,-8,14,3,16],[88,196,"trim",-8,27,-8,16,3,16],[154,196,"metal",-10,4,-11,20,26,5],[206,196,"gold",-11,3,-12,22,3,6],[264,196,"gold",-11,27,-12,22,3,6],[322,196,"gold",-11,6,-12,3,21,6],[342,196,"gold",8,6,-12,3,21,6],[362,196,"trim",-7,8,-13,14,17,3],[398,196,"void",-5,10,-14,10,13,2],[424,196,"ember",-2,12,-15,4,9,2],[438,196,"gold",-5,15,-15,10,3,2]]],["right_leg",-7,0,0,[[464,196,"metal",-6,0,-5,12,13,10],[0,229,"metal",-6,11,-6,12,4,12],[50,229,"metal",-6,15,-8,12,9,16],[108,229,"gold",-5,17,-9,10,3,2],[134,229,"gold",-7,0,-6,14,3,12],[188,229,"ember",-3,11,-8,6,3,2],[206,229,"trim",-7,17,-9,14,3,18]]],["left_leg",7,0,0,[[272,229,"metal",-6,0,-5,12,13,10],[318,229,"metal",-6,11,-6,12,4,12],[368,229,"metal",-6,15,-8,12,9,16],[426,229,"gold",-5,17,-9,10,3,2],[452,229,"gold",-7,0,-6,14,3,12],[0,256,"ember",-3,11,-8,6,3,2],[18,256,"trim",-7,17,-9,14,3,18]]],["cape",0,-31,7,[[84,256,"cloth",-13,0,0,26,15,2],[142,256,"cloth",-15,15,0,30,17,2],[208,256,"cloth",-15,32,0,8,13,2],[230,256,"cloth",-5,32,0,10,16,2],[256,256,"cloth",7,32,0,8,11,2],[278,256,"gold",-14,0,-1,28,2,3],[342,256,"gold",-14,2,-1,2,30,3],[354,256,"gold",12,2,-1,2,30,3],[366,256,"ember",-1,8,2,2,19,1],[374,256,"gold",-6,14,2,12,2,1]]]]
def png(path, w, h, pixels):
    def chunk(tag, data):
        return struct.pack(">I",len(data))+tag+data+struct.pack(">I",zlib.crc32(tag+data)&0xffffffff)
    raw=b"".join(b"\0"+bytes(pixels[y*w*4:(y+1)*w*4]) for y in range(h))
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_bytes(b"\x89PNG\r\n\x1a\n"+chunk(b"IHDR",struct.pack(">2I5B",w,h,8,6,0,0,0))+chunk(b"IDAT",zlib.compress(raw,9))+chunk(b"IEND",b""))
def canvas(w,h):
    return bytearray(w*h*4)
def put(p,w,h,x,y,c):
    if 0<=x<w and 0<=y<h:
        i=(y*w+x)*4
        p[i:i+4]=bytes(c)
def rect(p,w,h,x,y,a,b,c):
    for yy in range(y,y+b):
        for xx in range(x,x+a):
            put(p,w,h,xx,yy,c)
def blend(c,n):
    return tuple(max(0,min(255,a+n)) for a in c)
def line(p,w,h,x0,y0,x1,y1,c,width=1):
    steps=max(abs(x1-x0),abs(y1-y0),1)
    for i in range(steps+1):
        x=round(x0+(x1-x0)*i/steps); y=round(y0+(y1-y0)*i/steps)
        rect(p,w,h,x,y,width,width,c)
for phase,hot in enumerate([(255,149,35),(255,70,23),(59,209,255)],1):
    w=h=512
    p=canvas(w,h); glow=canvas(w,h)
    rng=random.Random(921)
    palette={"metal":(58,54,67),"gold":(174,112,44),"trim":(92,88,107),"void":(19,15,25),"cloth":(93,20,35),"ember":hot}
    for name,_,_,_,boxes in BOXES:
        for idx,(u,v,mat,x,y,z,a,b,d) in enumerate(boxes):
            faces=[(u+d,v,a,d),(u+d+a,v,a,d),(u,v+d,d,b),(u+d,v+d,a,b),(u+d+a,v+d,d,b),(u+2*d+a,v+d,a,b)]
            for face,(fx,fy,fw,fh) in enumerate(faces):
                for yy in range(fh):
                    for xx in range(fw):
                        edge=min(xx,yy,fw-1-xx,fh-1-yy)
                        noise=rng.randrange(-5,6)
                        shade=[15,-15,-9,7,-14,-4][face]
                        bevel=18 if xx==0 or yy==0 else -20 if xx==fw-1 or yy==fh-1 else 0
                        tile=((xx//4+yy//5)%3-1)*7
                        c=blend(palette[mat],noise+shade+bevel+tile)
                        if mat=="gold" and yy%5==1: c=blend(c,23)
                        if mat=="metal" and yy%6==5: c=blend(c,-15)
                        if mat=="cloth": c=blend(c,14 if xx%5==0 else -10 if xx%5==4 else 0)
                        rune=mat=="cloth" and fw>=8 and abs(xx-fw//2)<=2 and (yy%7 in (2,3) or xx==fw//2)
                        fissure=mat=="metal" and fw>=7 and fh>=7 and edge>1 and (xx-(yy//3+idx)%4-fw//2)==0 and (yy+idx)%8<5
                        bright=mat=="ember" or rune or fissure
                        if bright:
                            c=blend(hot,35 if (xx+yy)%5==0 else -20 if fissure else 0)
                            put(glow,w,h,fx+xx,fy+yy,(*c,255))
                        put(p,w,h,fx+xx,fy+yy,(*c,255))
    png(ROOT/"entity"/("sovereign_%d.png"%phase),w,h,p)
    png(ROOT/"entity"/("sovereign_glow_%d.png"%phase),w,h,glow)
# Distinct 32px seal and molten heart icons.
for name in ("ashen_seal","sovereign_heart"):
    p=canvas(32,32)
    for y in range(32):
        for x in range(32):
            dx=x-15.5; dy=y-15.5
            if name=="ashen_seal":
                d=max(abs(dx),abs(dy), (abs(dx)+abs(dy))*.70)
                if d>13: continue
                c=(36,25,42,255) if d>11 else (211,143,54,255) if d>9 else (64,48,69,255)
                if d<7 and (abs(dx)<1.5 or abs(dy+abs(dx)-3)<1.2 or abs(dy-abs(dx)+3)<1.2): c=(255,146,40,255)
                if 8<d<11 and (x+y)%5==0: c=(255,215,112,255)
            else:
                q=(dx/12)**2+((dy+3)/10)**2
                top=((dx-5)/7)**2+((dy+5)/7)**2<1 or ((dx+5)/7)**2+((dy+5)/7)**2<1
                lower=dy>=-4 and abs(dx)<(13-dy*.7) and dy<12
                if not(top or lower): continue
                edge=abs(dx)>10-dy*.4 or dy>9
                c=(52,31,44,255) if edge else (142,38,47,255)
                if abs(dx)<5 and -5<dy<7: c=(245,91,29,255)
                if abs(dx-(int(dy)//3)%3)<1.4 and -8<dy<8: c=(255,214,105,255)
            put(p,32,32,x,y,c)
    png(ROOT/"item"/(name+".png"),32,32,p)

p=canvas(64,64)
# diagonal ornate spear item: dark shaft, gilded collars, glowing three-prong head
line(p,64,64,5,56,47,14,(31,27,39,255),5)
line(p,64,64,6,57,48,15,(90,83,104,255),2)
line(p,64,64,8,55,45,18,(225,82,21,255),1)
for x,y in [(10,50),(20,40),(30,30),(40,20)]:
    line(p,64,64,x-1,y-3,x+4,y+2,(193,123,40,255),3)
    line(p,64,64,x-1,y-3,x+3,y+1,(255,205,105,255),1)
line(p,64,64,43,20,60,3,(53,48,67,255),6)
line(p,64,64,45,20,61,4,(135,126,150,255),3)
line(p,64,64,46,19,60,5,(255,100,24,255),2)
line(p,64,64,47,18,59,6,(255,217,97,255),1)
line(p,64,64,42,19,37,11,(62,56,75,255),4)
line(p,64,64,37,11,48,1,(115,108,136,255),3)
line(p,64,64,48,23,56,27,(62,56,75,255),4)
line(p,64,64,56,27,62,15,(115,108,136,255),2)
line(p,64,64,40,18,49,26,(218,146,52,255),3)
line(p,64,64,39,22,35,34,(125,25,48,255),3)
line(p,64,64,43,25,40,37,(94,18,41,255),3)
# A user-supplied PNG takes priority over the procedural default.
override = Path(__file__).resolve().parents[1] / "custom_textures/sovereign_spear.png"
target = ROOT/"item"/"sovereign_spear.png"
if override.is_file():
    import shutil
    target.parent.mkdir(parents=True,exist_ok=True)
    shutil.copyfile(override,target)
else:
    png(target,64,64,p)

# Soulforged item sprites and worn armor atlas.
metal=(72,61,88,255); dark=(30,24,42,255); gold=(210,153,65,255); soul=(75,221,250,255)
def bounds_rect(p,w,h,x0,y0,x1,y1,c):
    for y in range(y0,y1):
        for x in range(x0,x1): put(p,w,h,x,y,c)
for kind in ("ingot","helmet","chestplate","leggings","boots","sword","pickaxe","axe","shovel","hoe","blade","totem"):
    p=canvas(32,32)
    if kind=="ingot":
        bounds_rect(p,32,32,4,12,28,23,dark);bounds_rect(p,32,32,6,9,26,20,metal);bounds_rect(p,32,32,8,11,24,14,gold);line(p,32,32,8,17,23,17,soul,2)
    elif kind in ("helmet","chestplate","leggings","boots"):
        shapes={"helmet":[(5,5,27,19),(5,17,11,26),(21,17,27,26)],"chestplate":[(8,5,24,28),(2,6,8,18),(24,6,30,18)],"leggings":[(6,5,26,14),(6,13,14,29),(18,13,26,29)],"boots":[(5,10,13,25),(19,10,27,25),(2,23,13,29),(19,23,30,29)]}
        for x,y,X,Y in shapes[kind]:
            bounds_rect(p,32,32,x,y,X,Y,dark);bounds_rect(p,32,32,x+1,y+1,X-1,Y-1,metal);bounds_rect(p,32,32,x+1,y+1,X-1,y+3,gold);line(p,32,32,x+2,y+5,X-3,y+5,soul,1)
    elif kind=="totem":
        bounds_rect(p,32,32,11,4,21,14,gold);bounds_rect(p,32,32,13,6,19,12,soul);bounds_rect(p,32,32,8,14,24,25,metal);bounds_rect(p,32,32,3,14,8,22,gold);bounds_rect(p,32,32,24,14,29,22,gold);bounds_rect(p,32,32,11,25,15,30,gold);bounds_rect(p,32,32,17,25,21,30,gold);bounds_rect(p,32,32,14,16,18,22,soul)
    else:
        line(p,32,32,4,28,21,11,dark,5);line(p,32,32,5,27,20,12,gold,2)
        if kind in ("sword","blade"):
            line(p,32,32,12,20,28,4,metal,7 if kind=="blade" else 5);line(p,32,32,13,19,28,4,soul,2);line(p,32,32,8,15,17,24,gold,3)
        elif kind=="pickaxe":
            line(p,32,32,10,6,26,6,metal,5);line(p,32,32,25,7,29,14,soul,3)
        elif kind=="axe":
            bounds_rect(p,32,32,18,3,29,15,metal);bounds_rect(p,32,32,26,4,29,14,soul)
        elif kind=="shovel":
            line(p,32,32,20,12,28,4,metal,8);line(p,32,32,23,9,28,4,soul,2)
        else:
            line(p,32,32,18,9,29,9,metal,4);line(p,32,32,24,10,29,15,soul,2)
    name="sovereign_blade" if kind=="blade" else "ascendant_totem" if kind=="totem" else "soulforged_"+kind
    png(ROOT/"item"/(name+".png"),32,32,p)
for layer in (1,2):
    p=canvas(64,32)
    for y in range(32):
        for x in range(64):
            c=gold if y%8==0 else soul if (x+y)%17==0 else metal if (x//4+y//4)%2 else dark
            put(p,64,32,x,y,c)
    png(ROOT/"models"/"armor"/("soulforged_layer_%d.png"%layer),64,32,p)

# Keep the hand-picked monochrome overrides byte-for-byte in every build.
import shutil
SOULFORGED_OVERRIDES=Path(__file__).resolve().parents[1]/'custom_textures'/'soulforged'
for source in SOULFORGED_OVERRIDES.rglob('*.png'):
    dest=ROOT/source.relative_to(SOULFORGED_OVERRIDES)
    dest.parent.mkdir(parents=True,exist_ok=True)
    shutil.copyfile(source,dest)

# Monochrome Soulforge and its matching upgrade template.
black=(19,19,21,255); gray=(54,54,58,255); mid=(91,91,97,255); white=(235,235,240,255)
p=canvas(32,32)
for y in range(3,29):
    for x in range(5,27):
        edge=min(x-5,26-x,y-3,28-y)
        c=black if edge<2 else gray if edge<4 else (32,32,35,255)
        put(p,32,32,x,y,c)
line(p,32,32,9,10,16,5,white,2)
line(p,32,32,16,5,22,10,white,2)
line(p,32,32,16,9,16,23,white,2)
line(p,32,32,10,17,16,23,mid,2)
line(p,32,32,16,23,22,17,mid,2)
png(ROOT/"item"/"soulforged_upgrade_smithing_template.png",32,32,p)
for face in ("top","side"):
    p=canvas(16,16)
    for y in range(16):
        for x in range(16):
            edge=min(x,y,15-x,15-y)
            c=black if edge==0 else mid if edge==1 else gray if (x+y)%5==0 else (35,35,39,255)
            if face=="side" and 4<=x<=11 and 5<=y<=12:
                c=black if x in (4,11) or y in (5,12) else white if (x+y)%4==0 else gray
            if face=="top" and (x==7 or x==8 or abs(x-7.5)+abs(y-7.5) in (5,6)):
                c=white
            put(p,16,16,x,y,c)
    png(ROOT/"block"/("soulforge_"+face+".png"),16,16,p)
