"""Reproducibly create original Ashen Ruins pixel textures with the Python standard library."""
from pathlib import Path
import struct, zlib, random
ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/ashenruins/textures"
BOXES = [["torso",0,-20,0,[[0,0,"void",-7,-13,-5,14,24,10],[50,0,"metal",-9,-12,-6,18,5,12],[112,0,"metal",-9,-7,-7,18,7,13],[176,0,"metal",-8,0,-6,16,6,12],[234,0,"metal",-7,6,-5,14,7,10],[284,0,"metal",-7,-8,-8,14,6,2],[318,0,"trim",-6,-7,-9,12,4,1],[346,0,"metal",-7,-2,-7,14,3,2],[380,0,"trim",-8,-13,-7,16,2,14],[442,0,"gold",-9,-11,-7,2,4,2],[452,0,"gold",7,-11,-7,2,4,2],[462,0,"gold",-7,-7,-9,2,3,1],[470,0,"gold",5,-7,-9,2,3,1],[478,0,"gold",-5,-4,-9,2,2,1],[486,0,"gold",3,-4,-9,2,2,1],[494,0,"gold",-3,-2,-8,2,2,1],[502,0,"gold",1,-2,-8,2,2,1],[0,36,"ember",-1,-4,-10,2,4,1],[8,36,"gold",-1,0,-7,2,11,2],[18,36,"gold",-8,11,-6,16,2,12],[76,36,"trim",-2,10,-7,4,4,2],[90,36,"ember",-1,11,-8,2,2,1],[98,36,"metal",-10,13,-5,20,7,10],[160,36,"metal",-11,15,-5,5,10,10],[192,36,"metal",6,15,-5,5,10,10],[224,36,"gold",-12,15,-6,2,9,12],[254,36,"gold",10,15,-6,2,9,12],[284,36,"cloth",-4,15,-6,8,16,2],[306,36,"gold",-4,29,-7,8,2,2],[328,36,"metal",-7,-8,-10,14,5,2],[362,36,"trim",-6,-7,-11,12,3,1],[390,36,"gold",-1,-8,-12,2,6,1]]],["head",0,-34,0,[[398,36,"void",-5,-2,-5,10,5,10],[440,36,"metal",-6,-10,-5,12,10,10],[0,59,"metal",-5,-13,-5,10,4,10],[42,59,"trim",-4,-15,-4,8,3,8],[76,59,"void",-5,-7,-6,10,6,2],[102,59,"gold",-6,-8,-7,12,2,2],[132,59,"gold",-6,-6,-7,1,6,2],[140,59,"gold",5,-6,-7,1,6,2],[148,59,"metal",-4,-2,-6,8,3,2],[170,59,"ember",-4,-6,-8,3,1,1],[180,59,"ember",1,-6,-8,3,1,1],[190,59,"gold",-1,-15,-7,2,13,3],[202,59,"trim",-1,-18,-4,2,5,6],[220,59,"gold",-1,-20,-3,2,3,4],[234,59,"metal",-8,-8,-3,3,7,6],[254,59,"metal",5,-8,-3,3,7,6],[274,59,"gold",-9,-10,-3,3,4,5],[292,59,"gold",6,-10,-3,3,4,5],[310,59,"trim",-11,-13,-2,3,4,4],[326,59,"trim",8,-13,-2,3,4,4],[342,59,"gold",-12,-16,-1,2,4,3],[354,59,"gold",10,-16,-1,2,4,3],[366,59,"ember",-12,-17,0,1,2,1],[372,59,"ember",11,-17,0,1,2,1],[378,59,"cloth",-6,-1,-1,2,11,3],[390,59,"cloth",4,-1,-1,2,11,3],[402,59,"gold",-6,8,-2,2,2,4],[416,59,"gold",4,8,-2,2,2,4]]],["right_arm",-13,-29,0,[[430,59,"void",-3,-2,-3,6,29,6],[456,59,"metal",-4,-4,-4,8,7,8],[0,96,"metal",-5,-6,-4,9,4,8],[36,96,"gold",-5,-3,-5,9,2,10],[76,96,"trim",-6,-8,-3,3,3,6],[96,96,"gold",-7,-10,-2,2,4,4],[110,96,"metal",-3,4,-3,6,12,6],[136,96,"trim",-3,15,-4,6,3,8],[166,96,"metal",-3,18,-4,6,9,8],[196,96,"gold",-3,18,-5,6,2,2],[214,96,"gold",-3,26,-5,6,2,2],[232,96,"ember",-1,20,-5,2,5,1],[240,96,"void",-3,28,-3,6,4,6],[266,96,"void",-1,28,-5,3,4,12],[298,96,"gold",-2,27,5,5,6,3],[316,96,"trim",-6,27,-8,13,6,3],[350,96,"metal",-8,28,-10,17,4,2],[390,96,"gold",-9,27,-11,3,6,4],[406,96,"gold",7,27,-11,3,6,4],[0,116,"metal",-4,27,-48,9,6,39],[98,116,"trim",-3,27,-51,7,6,3],[120,116,"metal",-2,28,-54,5,4,3],[138,116,"ember",-1,27,-56,3,6,2],[150,116,"ember",-3,26,-47,1,1,36],[226,116,"ember",3,26,-47,1,1,36],[302,116,"ember",0,26,-49,1,1,30],[366,116,"void",-2,26,-16,5,1,6],[390,116,"gold",-1,26,-14,3,1,3],[404,116,"trim",-4,33,-12,9,1,3]]],["left_arm",13,-29,0,[[430,116,"void",-3,-2,-3,6,29,6],[456,116,"metal",-4,-4,-4,8,7,8],[0,163,"metal",-4,-6,-4,9,4,8],[36,163,"gold",-4,-3,-5,9,2,10],[76,163,"trim",3,-8,-3,3,3,6],[96,163,"gold",5,-10,-2,2,4,4],[110,163,"metal",-3,4,-3,6,12,6],[136,163,"trim",-3,15,-4,6,3,8],[166,163,"metal",-3,18,-4,6,9,8],[196,163,"gold",-3,18,-5,6,2,2],[214,163,"gold",-3,26,-5,6,2,2],[232,163,"ember",-1,20,-5,2,5,1],[240,163,"void",-3,28,-3,6,4,6],[266,163,"metal",-9,5,-11,18,18,4],[312,163,"metal",-7,23,-11,14,4,4],[350,163,"metal",-5,27,-11,10,3,4],[380,163,"metal",-3,30,-11,6,3,4],[402,163,"metal",-1,33,-11,2,2,4],[416,163,"metal",-6,1,-11,12,4,4],[450,163,"metal",-3,-1,-11,6,2,4],[472,163,"gold",-7,3,-12,14,2,5],[0,187,"gold",-10,5,-12,2,18,5],[16,187,"gold",8,5,-12,2,18,5],[32,187,"gold",-8,23,-12,3,4,5],[50,187,"gold",5,23,-12,3,4,5],[68,187,"gold",-6,27,-12,3,3,5],[86,187,"gold",3,27,-12,3,3,5],[104,187,"gold",-4,30,-12,3,3,5],[122,187,"gold",1,30,-12,3,3,5],[140,187,"gold",-2,33,-12,4,2,5],[160,187,"trim",-6,7,-13,12,14,2],[190,187,"void",-5,8,-14,10,12,1],[214,187,"ember",-1,5,-15,2,4,1],[222,187,"ember",-3,9,-15,2,2,1],[230,187,"ember",1,9,-15,2,2,1],[238,187,"ember",-5,11,-15,2,3,1],[246,187,"ember",3,11,-15,2,3,1],[254,187,"ember",-3,14,-15,2,3,1],[262,187,"ember",1,14,-15,2,3,1],[270,187,"ember",-1,17,-15,2,4,1],[278,187,"gold",-1,11,-16,2,5,1],[286,187,"trim",-4,24,-13,8,2,1]]],["right_leg",-6,0,0,[[306,187,"void",-4,0,-4,8,24,8],[340,187,"metal",-5,0,-5,10,10,10],[382,187,"gold",-5,1,-6,10,2,2],[408,187,"metal",-4,10,-5,8,5,9],[444,187,"trim",-4,10,-6,8,4,2],[466,187,"ember",-1,11,-7,2,3,1],[474,187,"metal",-4,15,-4,8,7,8],[0,221,"gold",-4,15,-5,8,2,2],[22,221,"gold",-1,17,-5,2,5,1],[30,221,"metal",-5,22,-7,10,3,12],[76,221,"trim",-5,24,-8,10,1,13]]],["left_leg",6,0,0,[[124,221,"void",-4,0,-4,8,24,8],[158,221,"metal",-5,0,-5,10,10,10],[200,221,"gold",-5,1,-6,10,2,2],[226,221,"metal",-4,10,-5,8,5,9],[262,221,"trim",-4,10,-6,8,4,2],[284,221,"ember",-1,11,-7,2,3,1],[292,221,"metal",-4,15,-4,8,7,8],[326,221,"gold",-4,15,-5,8,2,2],[348,221,"gold",-1,17,-5,2,5,1],[356,221,"metal",-5,22,-7,10,3,12],[402,221,"trim",-5,24,-8,10,1,13]]],["cape",0,-31,7,[[450,221,"cloth",-11,0,0,22,12,2],[0,255,"cloth",-13,12,1,26,15,2],[58,255,"cloth",-15,27,2,30,14,2],[124,255,"cloth",-15,41,3,9,10,2],[148,255,"cloth",-5,41,3,10,13,2],[174,255,"cloth",6,41,3,9,8,2],[198,255,"gold",-12,0,-1,24,2,3],[254,255,"gold",-12,2,-1,2,10,3],[266,255,"gold",10,2,-1,2,10,3],[278,255,"gold",-14,12,0,2,15,3],[290,255,"gold",12,12,0,2,15,3],[302,255,"gold",-16,27,1,2,14,3],[314,255,"gold",14,27,1,2,14,3],[326,255,"ember",-1,8,2,2,21,1],[334,255,"gold",-6,15,3,12,2,1],[362,255,"gold",-3,25,4,6,2,1]]]]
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
    palette={"metal":(53,42,49),"gold":(205,144,61),"trim":(97,76,83),"void":(19,13,19),"cloth":((109,24,34) if phase<3 else (30,51,76)),"ember":hot}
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
                        if mat=="metal" and yy%6==5: c=blend(c,-8)
                        if mat=="cloth": c=blend(c,14 if xx%5==0 else -10 if xx%5==4 else 0)
                        rune=mat=="cloth" and fw>=8 and abs(xx-fw//2)<=2 and (yy%7 in (2,3) or xx==fw//2)
                        fissure=mat=="metal" and name in ("torso","right_leg","left_leg") and fw>=8 and fh>=8 and edge>1 and (xx-(yy//4+idx)%3-fw//2)==0 and (yy+idx)%10<3
                        bright=mat=="ember" or rune or fissure
                        if bright:
                            c=blend(hot,35 if (xx+yy)%5==0 else -20 if fissure else 0)
                            put(glow,w,h,fx+xx,fy+yy,(*(blend((255,204,153),-20 if fissure else 0)),255))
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
