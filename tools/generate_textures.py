"""Reproducibly create original Ashen Ruins pixel textures with the Python standard library."""
from pathlib import Path
import struct, zlib, random
ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/ashenruins/textures"
BOXES = [["torso",0,-20,0,[[0,0,"void",-7,-13,-5,14,24,10],[50,0,"metal",-9,-12,-6,18,5,12],[112,0,"metal",-9,-7,-7,18,7,13],[176,0,"metal",-8,0,-6,16,6,12],[234,0,"metal",-7,6,-5,14,7,10],[284,0,"metal",-7,-8,-8,14,6,2],[318,0,"trim",-6,-7,-9,12,4,1],[346,0,"metal",-7,-2,-7,14,3,2],[380,0,"trim",-8,-13,-7,16,2,14],[442,0,"gold",-9,-11,-7,2,4,2],[452,0,"gold",7,-11,-7,2,4,2],[462,0,"gold",-7,-7,-9,2,3,1],[470,0,"gold",5,-7,-9,2,3,1],[478,0,"gold",-5,-4,-9,2,2,1],[486,0,"gold",3,-4,-9,2,2,1],[494,0,"gold",-3,-2,-8,2,2,1],[502,0,"gold",1,-2,-8,2,2,1],[0,36,"ember",-1,-4,-10,2,4,1],[8,36,"gold",-1,0,-7,2,11,2],[18,36,"gold",-8,11,-6,16,2,12],[76,36,"trim",-2,10,-7,4,4,2],[90,36,"ember",-1,11,-8,2,2,1],[98,36,"metal",-10,13,-5,20,7,10],[160,36,"metal",-11,15,-5,5,10,10],[192,36,"metal",6,15,-5,5,10,10],[224,36,"gold",-12,15,-6,2,9,12],[254,36,"gold",10,15,-6,2,9,12],[284,36,"cloth",-4,15,-6,8,16,2],[306,36,"gold",-4,29,-7,8,2,2]]],["head",0,-34,0,[[328,36,"void",-5,-2,-5,10,5,10],[370,36,"metal",-6,-10,-5,12,10,10],[416,36,"metal",-5,-13,-5,10,4,10],[458,36,"trim",-4,-15,-4,8,3,8],[0,59,"void",-5,-7,-6,10,6,2],[26,59,"gold",-6,-8,-7,12,2,2],[56,59,"gold",-6,-6,-7,1,6,2],[64,59,"gold",5,-6,-7,1,6,2],[72,59,"metal",-4,-2,-6,8,3,2],[94,59,"ember",-4,-6,-8,3,1,1],[104,59,"ember",1,-6,-8,3,1,1],[114,59,"gold",-1,-15,-7,2,13,3],[126,59,"trim",-1,-18,-4,2,5,6],[144,59,"gold",-1,-20,-3,2,3,4],[158,59,"metal",-8,-8,-3,3,7,6],[178,59,"metal",5,-8,-3,3,7,6],[198,59,"gold",-9,-10,-3,3,4,5],[216,59,"gold",6,-10,-3,3,4,5],[234,59,"trim",-11,-13,-2,3,4,4],[250,59,"trim",8,-13,-2,3,4,4],[266,59,"gold",-12,-16,-1,2,4,3],[278,59,"gold",10,-16,-1,2,4,3],[290,59,"ember",-12,-17,0,1,2,1],[296,59,"ember",11,-17,0,1,2,1],[302,59,"cloth",-6,-1,-1,2,11,3],[314,59,"cloth",4,-1,-1,2,11,3],[326,59,"gold",-6,8,-2,2,2,4],[340,59,"gold",4,8,-2,2,2,4]]],["right_arm",-10,-29,0,[[354,59,"void",-3,-2,-3,6,29,6],[380,59,"metal",-4,-4,-4,8,7,8],[414,59,"metal",-5,-6,-4,9,4,8],[450,59,"gold",-5,-3,-5,9,2,10],[490,59,"trim",-6,-8,-3,3,3,6],[0,96,"gold",-7,-10,-2,2,4,4],[14,96,"metal",-3,4,-3,6,12,6],[40,96,"trim",-3,15,-4,6,3,8],[70,96,"metal",-3,18,-4,6,9,8],[100,96,"gold",-3,18,-5,6,2,2],[118,96,"gold",-3,26,-5,6,2,2],[136,96,"ember",-1,20,-5,2,5,1],[144,96,"void",-3,28,-3,6,4,6],[170,96,"metal",-1,29,-39,3,3,70],[318,96,"gold",-2,28,-35,5,5,5],[340,96,"gold",-2,28,-15,5,5,4],[360,96,"gold",-2,28,12,5,5,4],[380,96,"trim",-3,27,-43,7,7,8],[412,96,"ember",-1,29,-57,3,3,18],[456,96,"metal",-2,28,-54,5,5,12],[0,171,"trim",-1,29,-63,3,3,9],[26,171,"metal",-8,29,-51,4,3,12],[60,171,"trim",-10,29,-56,3,3,8],[84,171,"metal",5,29,-51,4,3,12],[118,171,"trim",8,29,-56,3,3,8],[142,171,"ember",0,27,-61,1,1,20],[186,171,"gold",-3,27,30,7,7,5],[212,171,"cloth",3,32,-39,2,12,7]]],["left_arm",10,-29,0,[[232,171,"void",-3,-2,-3,6,29,6],[258,171,"metal",-4,-4,-4,8,7,8],[292,171,"metal",-4,-6,-4,9,4,8],[328,171,"gold",-4,-3,-5,9,2,10],[368,171,"trim",3,-8,-3,3,3,6],[388,171,"gold",5,-10,-2,2,4,4],[402,171,"metal",-3,4,-3,6,12,6],[428,171,"trim",-3,15,-4,6,3,8],[458,171,"metal",-3,18,-4,6,9,8],[488,171,"gold",-3,18,-5,6,2,2],[0,208,"gold",-3,26,-5,6,2,2],[18,208,"ember",-1,20,-5,2,5,1],[26,208,"void",-3,28,-3,6,4,6],[52,208,"metal",-8,5,-9,16,20,3],[92,208,"metal",-6,25,-9,12,3,3],[124,208,"metal",-3,28,-9,6,3,3],[144,208,"gold",-8,4,-10,16,2,4],[186,208,"gold",-9,6,-10,2,19,4],[200,208,"gold",7,6,-10,2,19,4],[214,208,"gold",-6,27,-10,12,2,4],[248,208,"gold",-3,30,-10,6,2,4],[270,208,"trim",-5,10,-11,10,10,2],[296,208,"void",-3,12,-12,6,6,1],[312,208,"ember",-1,10,-13,2,10,1],[320,208,"ember",-4,14,-13,8,2,1]]],["right_leg",-6,0,0,[[340,208,"void",-4,0,-4,8,24,8],[374,208,"metal",-5,0,-5,10,10,10],[416,208,"gold",-5,1,-6,10,2,2],[442,208,"metal",-4,10,-5,8,5,9],[478,208,"trim",-4,10,-6,8,4,2],[500,208,"ember",-1,11,-7,2,3,1],[0,242,"metal",-4,15,-4,8,7,8],[34,242,"gold",-4,15,-5,8,2,2],[56,242,"gold",-1,17,-5,2,5,1],[64,242,"metal",-5,22,-7,10,3,12],[110,242,"trim",-5,24,-8,10,1,13]]],["left_leg",6,0,0,[[158,242,"void",-4,0,-4,8,24,8],[192,242,"metal",-5,0,-5,10,10,10],[234,242,"gold",-5,1,-6,10,2,2],[260,242,"metal",-4,10,-5,8,5,9],[296,242,"trim",-4,10,-6,8,4,2],[318,242,"ember",-1,11,-7,2,3,1],[326,242,"metal",-4,15,-4,8,7,8],[360,242,"gold",-4,15,-5,8,2,2],[382,242,"gold",-1,17,-5,2,5,1],[390,242,"metal",-5,22,-7,10,3,12],[436,242,"trim",-5,24,-8,10,1,13]]],["cape",0,-31,7,[[0,276,"cloth",-11,0,0,22,12,2],[50,276,"cloth",-13,12,1,26,15,2],[108,276,"cloth",-15,27,2,30,14,2],[174,276,"cloth",-15,41,3,9,10,2],[198,276,"cloth",-5,41,3,10,13,2],[224,276,"cloth",6,41,3,9,8,2],[248,276,"gold",-12,0,-1,24,2,3],[304,276,"gold",-12,2,-1,2,10,3],[316,276,"gold",10,2,-1,2,10,3],[328,276,"gold",-14,12,0,2,15,3],[340,276,"gold",12,12,0,2,15,3],[352,276,"gold",-16,27,1,2,14,3],[364,276,"gold",14,27,1,2,14,3],[376,276,"ember",-1,8,2,2,21,1],[384,276,"gold",-6,15,3,12,2,1],[412,276,"gold",-3,25,4,6,2,1]]]]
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
