"""Reproducibly create original Ashen Ruins pixel textures with the Python standard library."""
from pathlib import Path
import struct, zlib, random
ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/ashenruins/textures"
BOXES = [["torso",0,-11,0,[[0,0,"void",-7,-13,-5,14,24,10],[50,0,"metal",-9,-12,-6,18,5,12],[112,0,"metal",-9,-7,-7,18,7,13],[176,0,"metal",-8,0,-6,16,6,12],[234,0,"metal",-7,6,-5,14,7,10],[380,0,"trim",-8,-13,-7,16,2,14],[442,0,"gold",-9,-11,-7,2,4,2],[452,0,"gold",7,-11,-7,2,4,2],[8,36,"gold",-1,0,-7,2,11,2],[18,36,"gold",-8,11,-6,16,2,12],[76,36,"trim",-2,10,-7,4,4,2],[90,36,"ember",-1,11,-8,2,2,1],[98,36,"metal",-10,13,-5,20,7,10],[160,36,"metal",-11,15,-5,5,10,10],[192,36,"metal",6,15,-5,5,10,10],[224,36,"gold",-12,15,-6,2,9,12],[254,36,"gold",10,15,-6,2,9,12],[284,36,"cloth",-4,15,-6,8,16,2],[306,36,"gold",-4,29,-7,8,2,2]]],["right_arm",-13,-20,0,[[448,59,"void",-3,-2,-3,6,17,6],[474,59,"metal",-4,-4,-4,8,7,8],[0,84,"metal",-5,-6,-4,9,4,8],[36,84,"gold",-5,-3,-5,9,2,10],[76,84,"trim",-6,-8,-3,3,3,6],[96,84,"gold",-7,-10,-2,2,4,4],[110,84,"metal",-3,4,-3,6,12,6]]],["left_arm",13,-20,0,[[136,84,"void",-3,-2,-3,6,17,6],[162,84,"metal",-4,-4,-4,8,7,8],[196,84,"metal",-4,-6,-4,9,4,8],[232,84,"gold",-4,-3,-5,9,2,10],[272,84,"trim",3,-8,-3,3,3,6],[292,84,"gold",5,-10,-2,2,4,4],[306,84,"metal",-3,4,-3,6,12,6]]],["right_leg",-6,0,0,[[332,84,"void",-4,0,-4,8,11,8],[366,84,"metal",-5,0,-5,10,10,10],[408,84,"gold",-5,1,-6,10,2,2]]],["left_leg",6,0,0,[[434,84,"void",-4,0,-4,8,11,8],[468,84,"metal",-5,0,-5,10,10,10],[0,109,"gold",-5,1,-6,10,2,2]]],["cape",0,-22,7,[[26,109,"cloth",-11,0,0,22,12,2],[76,109,"cloth",-13,12,1,26,15,2],[134,109,"cloth",-15,27,2,30,14,2],[200,109,"cloth",-15,41,3,9,10,2],[224,109,"cloth",-5,41,3,10,13,2],[250,109,"cloth",6,41,3,9,8,2],[274,109,"gold",-12,0,-1,24,2,3],[330,109,"gold",-12,2,-1,2,10,3],[342,109,"gold",10,2,-1,2,10,3],[354,109,"gold",-14,12,0,2,15,3],[366,109,"gold",12,12,0,2,15,3],[378,109,"gold",-16,27,1,2,14,3],[390,109,"gold",14,27,1,2,14,3],[402,109,"ember",-1,8,2,2,21,1],[410,109,"gold",-6,15,3,12,2,1],[438,109,"gold",-3,25,4,6,2,1]]],["upper_body",0,-9,0,[]],["right_elbow",0,15,0,[[454,109,"void",-3,0,-3,6,13,6],[480,109,"trim",-3,0,-4,6,3,8],[0,133,"metal",-3,3,-4,6,9,8],[30,133,"gold",-3,3,-5,6,2,2],[48,133,"gold",-3,11,-5,6,2,2],[66,133,"ember",-1,5,-5,2,5,1]]],["right_wrist",0,13,0,[[74,133,"void",-3,0,-3,6,4,6]]],["greatsword",0,0,0,[[374,350,"void",-1,0,-5,3,4,12],[406,350,"gold",-2,-1,6,5,6,3],[424,350,"metal",-5,-1,-9,11,5,4],[456,350,"gold",-8,-1,-11,3,5,5],[474,350,"gold",6,-1,-11,3,5,5],[492,350,"gold",-10,0,-9,2,3,3],[0,374,"gold",9,0,-9,2,3,3],[12,374,"blade",-4,0,-34,9,3,25],[82,374,"blade",-3,0,-43,7,3,9],[116,374,"blade",-2,0,-49,5,3,6],[140,374,"blade",-1,0,-53,3,3,4],[156,374,"blade",0,0,-55,1,3,2],[164,374,"gold",-2,-1,-12,5,1,3],[182,374,"gold",-2,3,-12,5,1,3]]],["right_knee",0,11,0,[[74,167,"void",-4,0,-4,8,11,8],[108,167,"metal",-4,-1,-5,8,5,9],[144,167,"trim",-4,-1,-6,8,4,2],[166,167,"ember",-1,0,-7,2,3,1],[174,167,"metal",-4,4,-4,8,7,8],[208,167,"gold",-4,4,-5,8,2,2],[230,167,"gold",-1,6,-5,2,5,1]]],["right_ankle",0,11,0,[[238,167,"metal",-5,0,-7,10,3,12],[284,167,"trim",-5,2,-8,10,1,13]]],["left_elbow",0,15,0,[[332,167,"void",-3,0,-3,6,13,6],[358,167,"trim",-3,0,-4,6,3,8],[388,167,"metal",-3,3,-4,6,9,8],[418,167,"gold",-3,3,-5,6,2,2],[436,167,"gold",-3,11,-5,6,2,2],[454,167,"ember",-1,5,-5,2,5,1]]],["left_wrist",0,13,0,[[462,167,"void",-3,0,-3,6,4,6]]],["shield",0,6,0,[[0,188,"metal",-9,-10,-9,18,18,2],[46,188,"metal",-7,8,-9,14,4,2],[84,188,"metal",-5,12,-9,10,3,2],[114,188,"metal",-3,15,-9,6,3,2],[136,188,"metal",-1,18,-9,2,2,2],[150,188,"metal",-6,-14,-9,12,4,2],[184,188,"metal",-3,-16,-9,6,2,2],[206,188,"gold",-7,-12,-10,14,2,2],[246,188,"gold",-10,-10,-10,2,18,2],[262,188,"gold",8,-10,-10,2,18,2],[278,188,"gold",-8,8,-10,3,4,2],[296,188,"gold",5,8,-10,3,4,2],[314,188,"gold",-6,12,-10,3,3,2],[332,188,"gold",3,12,-10,3,3,2],[350,188,"gold",-4,15,-10,3,3,2],[368,188,"gold",1,15,-10,3,3,2],[386,188,"gold",-2,18,-10,4,2,2],[406,188,"trim",-6,-8,-11,12,14,1],[436,188,"void",-5,-7,-12,10,12,1],[460,188,"ember",-1,-10,-13,2,4,1],[468,188,"ember",-3,-6,-13,2,2,1],[476,188,"ember",1,-6,-13,2,2,1],[484,188,"ember",-5,-4,-13,2,3,1],[492,188,"ember",3,-4,-13,2,3,1],[500,188,"ember",-3,-1,-13,2,3,1],[0,213,"ember",1,-1,-13,2,3,1],[8,213,"ember",-1,2,-13,2,4,1],[16,213,"gold",-1,-4,-14,2,5,1],[24,213,"trim",-4,9,-11,8,2,1]]],["left_knee",0,11,0,[[44,213,"void",-4,0,-4,8,11,8],[78,213,"metal",-4,-1,-5,8,5,9],[114,213,"trim",-4,-1,-6,8,4,2],[136,213,"ember",-1,0,-7,2,3,1],[144,213,"metal",-4,4,-4,8,7,8],[178,213,"gold",-4,4,-5,8,2,2],[200,213,"gold",-1,6,-5,2,5,1]]],["left_ankle",0,11,0,[[208,213,"metal",-5,0,-7,10,3,12],[254,213,"trim",-5,2,-8,10,1,13]]],["head",0,-25,0,[[0,420,"void",-5,-2,-4,10,5,8],[38,420,"metal",-6,-12,-5,12,11,11],[86,420,"metal",-5,-15,-4,10,3,9],[126,420,"trim",-4,-16,-3,8,2,7],[158,420,"gold",-6,-12,-6,12,2,2],[188,420,"gold",-7,-10,-3,2,6,6],[206,420,"gold",5,-10,-3,2,6,6],[224,420,"gold",-2,-15,-6,4,4,2],[238,420,"ember",-1,-14,-7,2,2,1],[246,420,"gold",-3,-17,0,6,3,5]]],["visor",0,-5,-5,[[270,420,"metal",-4,-3,-4,8,7,8],[304,420,"gold",-4,-4,-4,8,1,8],[338,420,"gold",-4,4,-4,8,1,8],[372,420,"void",-3,-2,-5,6,2,1],[388,420,"void",-5,-2,-3,1,2,6],[404,420,"ember",-2,-2,-6,4,1,1],[416,420,"ember",-6,-2,-2,1,1,4],[428,420,"void",-2,1,-5,1,2,1],[434,420,"void",1,1,-5,1,2,1],[440,420,"void",-5,1,-2,1,2,1],[446,420,"void",-5,1,1,1,2,1]]],["plume",0,-16,1,[[452,420,"cloth",-2,-8,0,4,8,3],[468,420,"cloth",-3,-11,2,6,4,7],[0,444,"cloth",-3,-10,8,6,5,5],[24,444,"gold",-3,-2,-1,6,2,5]]],["plume_tail",0,-8,12,[[48,444,"cloth",-3,-1,0,6,6,6],[74,444,"cloth",-2,4,3,4,7,5],[94,444,"cloth",-1,10,5,2,5,3],[106,444,"gold",-1,14,6,2,2,2]]],["shield_mount",0,6,0,[[116,444,"void",-4,1,-5,8,3,10],[154,444,"void",-4,9,-5,8,3,10],[192,444,"metal",-3,-1,-8,6,4,5],[216,444,"metal",-3,6,-8,6,4,5]]],["cuirass",0,-5,-7,[[0,470,"metal",-8,-5,-3,16,9,4],[42,470,"trim",-7,-4,-4,14,2,1],[74,470,"gold",-8,-5,-4,16,1,1],[110,470,"gold",-7,3,-4,14,1,1],[142,470,"gold",-1,-3,-5,2,6,1],[150,470,"ember",-1,-1,-6,2,2,1],[158,470,"trim",-8,-3,-4,1,6,1],[164,470,"trim",7,-3,-4,1,6,1]]]]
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
    palette=[
        {"metal":(53,42,49),"gold":(205,144,61),"trim":(104,82,94),"void":(19,13,19),"cloth":(109,24,34)},
        {"metal":(91,31,24),"gold":(231,102,38),"trim":(151,57,38),"void":(33,12,16),"cloth":(173,41,20)},
        {"metal":(29,65,84),"gold":(149,211,224),"trim":(83,137,160),"void":(12,26,42),"cloth":(31,83,133)}
    ][phase-1]
    palette.update(ember=hot,skin=(160,137,139),hair=(34,20,29),blade=palette["void"])
    edge_color=[(234,235,244),(255,185,118),(175,239,255)][phase-1]
    rune_color=[(223,159,70),(255,102,35),(80,228,255)][phase-1]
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
                        face_eye=False
                        if mat=="skin":
                            c=blend((160,137,139),shade+noise//2)
                            if name=="head" and idx==0 and face==3:
                                # Painted features on the north (front) face.
                                if yy==4 and xx in (1,2,3,6,7,8): c=(67,37,44)
                                if yy in (5,6) and xx in (1,2,3,6,7,8):
                                    c=(44,27,37)
                                    if xx in (2,7): c=hot;face_eye=True
                                    if yy==5 and xx in (3,6): c=(242,216,185)
                                if yy==7 and xx in (4,5): c=(125,99,104)
                                if yy==9 and xx in (3,4,5,6): c=(91,52,61)
                        if mat=="hair":
                            c=blend((35,19,29),shade+noise//2+(19 if xx%3==0 else 0))
                            if xx%5==1: c=blend((80,27,41),shade)
                        if name=="greatsword":
                            if mat=="metal":
                                c=blend(palette["metal"],noise+shade+bevel-10)
                                if fw>=5 and edge==0: c=blend(palette["trim"],shade+18)
                                if fh>=10 and xx==fw//2 and yy%7 in (2,3,4): c=palette["gold"]
                            elif mat=="trim": c=blend(palette["trim"],shade+bevel)
                        if mat=="gold" and yy%5==1: c=blend(c,23)
                        if mat=="metal" and yy%6==5: c=blend(c,-8)
                        if mat=="cloth": c=blend(c,14 if xx%5==0 else -10 if xx%5==4 else 0)
                        rune=mat=="cloth" and name!="cape" and fw>=8 and abs(xx-fw//2)<=2 and (yy%7 in (2,3) or xx==fw//2)
                        if name=="cape" and mat=="cloth" and face in (3,5) and idx in (0,1,2):
                            # One continuous three-panel crown-and-diamond sigil.
                            Y=yy+([0,12,27][idx])
                            X=xx-fw//2
                            mark=(10<=Y<=14 and abs(X) in (0,4)) or (15<=Y<=17 and abs(X)<=4) or (18<=Y<=30 and abs(X)==max(0,5-abs(Y-24))) or (22<=Y<=26 and X==0)
                            if mark: c=palette["gold"]
                            if Y>=31 and abs(X)<=1 and Y<=36: c=palette["gold"]
                        fissure=mat=="metal" and name in ("torso","cuirass","right_leg","left_leg","right_arm","left_arm","shield") and fw>=8 and fh>=8 and edge>1 and (xx-(yy//4+idx)%3-fw//2)==0 and (yy+idx)%10<3
                        blade_light=False
                        if mat=="blade":
                            # Obsidian steel with ivory cutting edges and a gold rune channel.
                            # The top and bottom faces have identical motifs; narrow edges are polished too.
                            c=blend(palette["void"],noise+shade//3)
                            if face in (0,1):
                                if xx==0 or xx==fw-1:
                                    c=edge_color;blade_light=True
                                elif xx in (1,fw-2):
                                    c=palette["trim"]
                                elif xx==fw//2 and (yy%7 in (1,2,3,4) or fh<=5):
                                    c=rune_color;blade_light=True
                                elif yy%7==3 and abs(xx-fw//2)==1:
                                    c=palette["gold"]
                            else:
                                c=edge_color if face in (2,4) else palette["trim"]
                                blade_light=face in (2,4)
                        bright=mat=="ember" or rune or fissure or blade_light or face_eye
                        if bright:
                            if not (blade_light or face_eye): c=blend(hot,35 if (xx+yy)%5==0 else -20 if fissure else 0)
                            if name=="greatsword" and mat=="ember":
                                c=blend(edge_color,-25 if yy%7==0 else 0)
                            glow_color=c if mat=="ember" or blade_light or face_eye else blend(c,-20)
                            put(glow,w,h,fx+xx,fy+yy,(*glow_color,255))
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

# Open-faced Soulforged wearable armor; keep original item artwork.
# Generate the standard 64x32 humanoid UVs with transparent face and sleeves.
p=canvas(64,32)
for u,v,a,b,d,kind in [(0,0,8,8,8,"head"),(16,16,8,12,4,"body"),(40,16,4,12,4,"arm"),(0,16,4,12,4,"boot")]:
    faces=[(u+d,v,a,d),(u+d+a,v,a,d),(u,v+d,d,b),(u+d,v+d,a,b),(u+d+a,v+d,d,b),(u+2*d+a,v+d,a,b)]
    for face,(fx,fy,fw,fh) in enumerate(faces):
        for yy in range(fh):
            for xx in range(fw):
                # Netherite-style open face with a short central nose guard.
                if kind=="head" and face==3 and yy>=2 and 1<=xx<=6:
                    if not (xx in (3,4) and yy<=5): continue
                # Bare hands: remove the entire lower cuff and bottom cap on both mirrored arms.
                if kind=="arm" and (face==1 or face>=2 and yy>=8): continue
                if kind=="boot" and (face==0 or face>=2 and yy<7): continue
                c=(22,22,25,255) if (xx+yy)%4 else (35,35,39,255)
                if yy==0 or xx==0 or xx==fw-1: c=(58,58,63,255)
                if kind=="body" and face==3 and ((yy in (2,3) and xx in (2,5)) or (yy==4 and xx in (3,4))): c=(218,218,224,255)
                if kind=="head" and yy==1 and face>=2: c=(142,142,149,255)
                if kind=="arm" and face>=2 and yy in (3,7): c=(160,160,169,255)
                if kind=="head" and face==3 and xx in (3,4) and 2<=yy<=5: c=(92,92,99,255) if xx==3 else (48,48,54,255)
                if kind=="boot" and face>=2 and yy==8: c=(145,145,151,255)
                put(p,64,32,fx+xx,fy+yy,c)
png(ROOT/"models"/"armor"/"soulforged_layer_1.png",64,32,p)

# The reward blade matches the Empress's own greatsword, including the gilded
# flared guard, pale cutting edge, dark central steel and golden rune channel.
# This intentionally replaces the previous Sovereign Blade sprite only.
p=canvas(32,32)
for y in range(32):
    for x in range(32):
        along=x-y
        cross=x+y-31
        color=None
        if -24<=along<=-10 and abs(cross)<=2:
            color=(31,27,34,255) if abs(cross)==2 else ((119,88,48,255) if along%4==0 else (65,49,42,255))
        if -27<=along<=-23 and abs(cross)<=3:
            color=(216,158,73,255) if abs(cross)<=2 else (91,65,41,255)
        if -10<=along<=-6 and abs(cross)<=7:
            color=(223,162,74,255) if abs(cross)<6 else (129,91,47,255)
        if -6<=along<=24:
            width=4 if along<12 else 3 if along<18 else 2 if along<22 else 1
            if abs(cross)<=width:
                if abs(cross)>=width-1: color=(231,235,244,255)
                elif cross==0 and along%6 in (0,1,2): color=(223,159,70,255)
                elif abs(cross)==1: color=(53,50,62,255)
                else: color=(29,27,36,255)
        if color is not None: put(p,32,32,x,y,color)
png(ROOT/"item"/"sovereign_blade.png",32,32,p)

# Molten equipment: volcanic metal, layered rims and lava fissures.
MD=(30,21,24,255); MS=(72,38,35,255); MR=(132,66,41,255)
MO=(239,89,18,255); MH=(255,194,71,255)
def molten_pixel(x,y,edge,seed=0):
    if edge==0: return MD
    if edge==1: return MR
    if (x+y+seed)%11==0 or (x*2-y+seed)%17==0:
        return MH if (x+y)%3==0 else MO
    return (*blend(MS[:3],((x*13+y*7+seed*3)%17)-8),255)
def rect_points(x0,y0,x1,y1):
    return {(x,y) for x in range(x0,x1) for y in range(y0,y1)}
def molten_shape(p,w,h,points,seed=0):
    for x,y in points:
        edge=0 if any((x+dx,y+dy) not in points for dx,dy in [(1,0),(-1,0),(0,1),(0,-1)]) else 2
        if edge==2 and any((x+dx,y+dy) not in points for dx,dy in [(2,0),(-2,0),(0,2),(0,-2)]): edge=1
        put(p,w,h,x,y,molten_pixel(x,y,edge,seed))
shapes={"helmet":[(5,5,27,19),(5,17,11,26),(21,17,27,26),(14,17,18,22)],"chestplate":[(8,5,24,28),(2,6,9,16),(23,6,30,16)],"leggings":[(6,5,26,14),(6,13,14,29),(18,13,26,29)],"boots":[(5,10,13,25),(19,10,27,25),(2,23,13,29),(19,23,30,29)]}
for kind in ("ingot","helmet","chestplate","leggings","boots","sword","pickaxe","axe","shovel","hoe"):
    p=canvas(32,32)
    if kind=="ingot":
        points={(x,y) for y in range(9,24) for x in range(4,28) if abs(x-15.5)<=11.5-max(0,12-y,y-20)}
        molten_shape(p,32,32,points,1)
        line(p,32,32,9,13,22,13,MH,2)
        line(p,32,32,8,18,18,18,MO,2)
    elif kind in shapes:
        points=set().union(*(rect_points(*r) for r in shapes[kind]))
        molten_shape(p,32,32,points,3)
        if kind=="helmet": line(p,32,32,8,12,23,12,MO,2)
        elif kind=="chestplate":
            line(p,32,32,10,9,16,15,MO,2);line(p,32,32,16,15,22,9,MO,2)
            line(p,32,32,16,15,16,24,MH,2)
        elif kind=="leggings":
            line(p,32,32,9,14,9,24,MO,2);line(p,32,32,22,14,22,24,MO,2)
        else:
            line(p,32,32,7,17,11,17,MH,2);line(p,32,32,21,17,25,17,MH,2)
    else:
        line(p,32,32,4,27,23,8,MD,5)
        line(p,32,32,5,26,22,9,MR,2)
        if kind=="sword":
            points={(x,y) for y in range(2,27) for x in range(5,30) if -4<=x-y<=25 and abs(x+y-31)<=3}
            molten_shape(p,32,32,points,4);line(p,32,32,15,16,27,4,MH,1);line(p,32,32,8,14,17,23,MO,3)
        elif kind=="pickaxe":
            points=rect_points(8,4,26,10)|rect_points(24,7,29,16)|rect_points(5,6,11,12)
            molten_shape(p,32,32,points,5);line(p,32,32,11,6,24,6,MH,1)
        elif kind=="axe":
            points=rect_points(17,3,28,16)|rect_points(14,6,20,13)
            molten_shape(p,32,32,points,6);line(p,32,32,25,5,25,14,MH,2)
        elif kind=="shovel":
            points={(x,y) for x in range(14,30) for y in range(2,18) if 9<=x-y<=25 and abs(x+y-31)<=4}
            molten_shape(p,32,32,points,7);line(p,32,32,21,10,26,5,MO,1)
        else:
            points=rect_points(15,5,29,10)|rect_points(25,9,29,14)
            molten_shape(p,32,32,points,8);line(p,32,32,17,7,26,7,MH,1)
    png(ROOT/"item"/("soulforged_"+kind+".png"),32,32,p)
# Preserve open helmet face, nose guard, and exposed hands.
for layer in (1,2):
    p=canvas(64,32)
    for u,v,a,b,d,kind in [(0,0,8,8,8,"head"),(16,16,8,12,4,"body"),(40,16,4,12,4,"arm"),(0,16,4,12,4,"leg")]:
        faces=[(u+d,v,a,d),(u+d+a,v,a,d),(u,v+d,d,b),(u+d,v+d,a,b),(u+d+a,v+d,d,b),(u+2*d+a,v+d,a,b)]
        for face,(fx,fy,fw,fh) in enumerate(faces):
            for yy in range(fh):
                for xx in range(fw):
                    if layer==1:
                        if kind=="head" and face==3 and yy>=2 and 1<=xx<=6 and not (xx in (3,4) and yy<=5): continue
                        if kind=="arm" and (face==1 or face>=2 and yy>=8): continue
                        if kind=="leg" and (face==0 or face>=2 and yy<7): continue
                    edge=min(xx,yy,fw-1-xx,fh-1-yy)
                    c=molten_pixel(xx,yy,edge,face+layer*7)
                    if face>=2 and yy==1: c=MR
                    if face>=2 and kind=="arm" and yy==7: c=MO
                    if face==3 and kind=="body" and xx in (3,4) and 2<=yy<=9: c=MH if yy%3==0 else MO
                    if face==3 and kind=="head" and xx in (3,4) and 2<=yy<=5: c=MR
                    put(p,64,32,fx+xx,fy+yy,c)
    png(ROOT/"models"/"armor"/("soulforged_layer_%d.png"%layer),64,32,p)
p=canvas(32,32)
molten_shape(p,32,32,rect_points(5,3,27,29),10)
line(p,32,32,9,10,16,5,MH,2);line(p,32,32,16,5,22,10,MH,2)
line(p,32,32,16,9,16,24,MO,2);line(p,32,32,10,17,16,24,MH,2);line(p,32,32,16,24,22,17,MH,2)
png(ROOT/"item"/"soulforged_upgrade_smithing_template.png",32,32,p)
for face in ("top","side"):
    p=canvas(16,16)
    for y in range(16):
        for x in range(16):
            c=molten_pixel(x,y,min(x,y,15-x,15-y),11)
            if face=="side" and 4<=x<=11 and 5<=y<=12:
                c=MR if x in (4,11) or y in (5,12) else MH if (x+y)%3==0 else MO
            if face=="top" and (x in (7,8) or abs(x-7.5)+abs(y-7.5) in (5,6)): c=MH
            put(p,16,16,x,y,c)
    png(ROOT/"block"/("soulforge_"+face+".png"),16,16,p)

# Final user-edited Sovereign Blade sprite takes precedence over generated art.
from shutil import copyfile
_final_blade = Path(__file__).resolve().parents[1] / 'custom_textures/sovereign_blade_final.png'
if _final_blade.is_file():
    copyfile(_final_blade, ROOT / 'item' / 'sovereign_blade.png')

# Final Molten Forge palette, matching the user's burgundy and gold armor.
forge_palette = {'0':(26,0,0,255),'1':(41,0,6,255),'2':(61,0,9,255),'3':(84,0,12,255),'4':(105,99,0,255),'5':(156,148,0,255),'6':(255,242,0,255),'7':(255,201,14,255),'8':(61,25,5,255),'9':(120,12,5,255),'A':(209,54,4,255)}
for face in ("top","side","front","bottom"):
    pixels=canvas(16,16)
    for y in range(16):
        for x in range(16):
            edge=min(x,y,15-x,15-y)
            k="0" if edge==0 else "2" if (x+y)%4==0 else "1"
            if face=="top":
                if edge in (1,2): k="5" if edge==1 else "4"
                elif edge>=5: k="6" if edge>=7 else "7" if edge>=6 else "9"
                elif x in (7,8) or y in (7,8): k="3"
            elif face in ("side","front"):
                if y in (1,14): k="5"
                elif x in (1,14): k="4"
                elif y in (3,12): k="3"
                elif face=="front" and 4<=x<=11 and 5<=y<=10:
                    k="0" if x in (4,11) or y==5 else "6" if y==10 else "7" if y>=8 else "A" if (x+y)%3==0 else "9"
                elif x in (3,12) and y in (4,11): k="5"
            elif edge==1: k="3"
            put(pixels,16,16,x,y,forge_palette[k])
    png(ROOT/"block"/("soulforge_"+face+".png"),16,16,pixels)

# Final selected reward textures, after all procedural generation.
for name in ("ashen_seal","ascendant_totem"):
    source=Path(__file__).resolve().parents[1]/"custom_textures"/(name+"_final.png")
    if source.is_file(): copyfile(source,ROOT/"item"/(name+".png"))

# Molten Scrap — irregular burgundy alloy fragment with hot golden edges.
p=canvas(16,16)
rows=["................","................","..........dd....",".........dhgd...","......dddhgdd...",".....dhgggdmd...","....dhgmdmmmd...","...dhgmmmmmd....","..dggmdgmdmd....","..dmmmmgmdmd....","...dmgmmddd.....","....dddd........","................","................","................","................"]
colors={"d":(41,0,6,255),"m":(100,10,19,255),"g":(207,146,8,255),"h":(255,235,36,255)}
for y,row in enumerate(rows):
    for x,k in enumerate(row):
        if k in colors: put(p,16,16,x,y,colors[k])
png(ROOT/"item"/"molten_scrap.png",16,16,p)

# Hooded crimson/gold spectators; ordinary humanoid UVs, no weapons.
p=canvas(64,64)
for kind,u,v,a,b,d in [("head",0,0,8,8,8),("body",16,16,8,12,4),("arm",40,16,4,12,4),("arm",32,48,4,12,4),("leg",0,16,4,12,4),("leg",16,48,4,12,4)]:
    faces=[(u+d,v,a,d),(u+d+a,v,a,d),(u,v+d,d,b),(u+d,v+d,a,b),(u+d+a,v+d,d,b),(u+2*d+a,v+d,a,b)]
    for face,(fx,fy,fw,fh) in enumerate(faces):
        for yy in range(fh):
            for xx in range(fw):
                c=blend((77,10,22),[13,-12,-6,8,-9,-5][face]+((xx+yy)%3)*4)
                if kind=="head" and face==3 and 1<=xx<=6 and 2<=yy<=6:
                    c=(31,12,20)
                    if yy==3 and xx in (2,5): c=(243,187,45)
                if kind=="head" and face==3 and yy==1 or kind=="body" and yy in (1,8) or kind=="arm" and yy in (1,10) or kind=="leg" and yy>=10:
                    c=(170,118,29) if (xx+yy)%2 else (219,164,50)
                if kind=="body" and face==3 and abs(xx-3.5)+abs(yy-4)<=2.5: c=(237,185,55)
                put(p,64,64,fx+xx,fy+yy,c+(255,))
png(ROOT/"entity"/"empress_attendant.png",64,64,p)

# Imperial troop skins, distinct humanoid silhouettes and role palettes.
for role,base,trim in [("guard",(52,38,47),(202,145,54)),("pyromancer",(112,24,16),(255,122,41)),("cleric",(35,65,66),(125,228,188)),("sentinel",(51,55,72),(223,188,109)),("ember_knight",(101,32,28),(255,171,50))]:
    p=canvas(64,64)
    for kind,u,v,a,b,d in [("head",0,0,8,8,8),("body",16,16,8,12,4),("arm",40,16,4,12,4),("arm",32,48,4,12,4),("leg",0,16,4,12,4),("leg",16,48,4,12,4)]:
        for face,(fx,fy,fw,fh) in enumerate([(u+d,v,a,d),(u+d+a,v,a,d),(u,v+d,d,b),(u+d,v+d,a,b),(u+d+a,v+d,d,b),(u+2*d+a,v+d,a,b)]):
            for yy in range(fh):
                for xx in range(fw):
                    c=blend(base,[12,-10,-4,8,-8,-6][face]+((xx+yy)%3)*4)
                    if kind=="head" and face==3 and 1<=xx<=6 and 2<=yy<=5:
                        c=(19,13,22)
                        if yy==3 and xx in (2,5): c=trim
                    if yy in (0,fh-1) or kind=="body" and face==3 and abs(xx-3.5)+abs(yy-5)<=2.5: c=trim
                    put(p,64,64,fx+xx,fy+yy,c+(255,))
    png(ROOT/"entity"/("imperial_"+role+".png"),64,64,p)
