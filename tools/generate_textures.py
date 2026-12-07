"""Reproducibly create original Ashen Ruins pixel textures with the Python standard library."""
from pathlib import Path
import struct, zlib, random
ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/ashenruins/textures"
BOXES = [["torso",0,-20,0,[[0,0,-13,-12,-7,26,22,14],[81,0,-10,-15,-8,20,5,16],[154,0,-7,-8,-8,14,13,2],[187,0,-12,10,-7,24,5,14],[264,0,-10,15,-5,20,5,10],[325,0,-3,-8,7,6,16,4]]],["head",0,-34,0,[[346,0,-7,-10,-6,14,12,12],[399,0,-8,-11,-7,16,3,14],[460,0,-6,-5,-7,12,3,2],[489,0,-4,0,-7,8,2,2],[0,37,-9,-16,-4,4,9,8],[25,37,5,-16,-4,4,9,8],[50,37,-2,-18,-3,4,9,6]]],["right_arm",-15,-29,0,[[71,37,-7,-4,-7,14,10,14],[128,37,-6,6,-5,12,14,10],[173,37,-7,20,-7,14,12,14],[230,37,-6,22,-8,12,5,2],[259,37,-8,-9,-4,5,6,8]]],["left_arm",15,-29,0,[[286,37,-7,-4,-7,14,10,14],[343,37,-6,6,-5,12,14,10],[388,37,-7,20,-7,14,12,14],[445,37,-6,22,-8,12,5,2],[474,37,3,-9,-4,5,6,8]]],["right_leg",-7,0,0,[[0,64,-6,0,-5,12,13,10],[45,64,-6,11,-6,12,4,12],[94,64,-6,15,-8,12,9,16],[151,64,-5,17,-9,10,3,2]]],["left_leg",7,0,0,[[176,64,-6,0,-5,12,13,10],[221,64,-6,11,-6,12,4,12],[270,64,-6,15,-8,12,9,16],[327,64,-5,17,-9,10,3,2]]]]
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
for phase, hot in enumerate([(255,152,42),(255,67,29),(181,75,255)],1):
    w,h=512,256
    p=canvas(w,h); glow=canvas(w,h)
    rng=random.Random(921)
    for name,_,_,_,boxes in BOXES:
        for idx,(u,v,x,y,z,a,b,d) in enumerate(boxes):
            gem=(name=="head" and idx==2) or (name=="torso" and idx==2)
            gold=(name=="head" and idx>=4) or (name=="torso" and idx in (1,3)) or ("arm" in name and idx==3) or ("leg" in name and idx==3)
            faces=[(u+d,v,a,d),(u+d+a,v,a,d),(u,v+d,d,b),(u+d,v+d,a,b),(u+d+a,v+d,d,b),(u+2*d+a,v+d,a,b)]
            for fx,fy,fw,fh in faces:
                for yy in range(fh):
                    for xx in range(fw):
                        edge=min(xx,yy,fw-1-xx,fh-1-yy)
                        noise=rng.randrange(-7,8)
                        base=(111,76,37) if gold else (42,37,48)
                        c=tuple(max(0,min(255,q+noise+(12 if edge==0 else 0))) for q in base)
                        bright=gem or (not gold and edge>0 and (xx+2*yy+idx*3)%17==0 and rng.random()<.78)
                        if bright:
                            c=hot
                            put(glow,w,h,fx+xx,fy+yy,(*hot,255))
                        put(p,w,h,fx+xx,fy+yy,(*c,255))
    png(ROOT/"entity"/("sovereign_%d.png"%phase),w,h,p)
    if phase==1:
        png(ROOT/"entity"/"sovereign_glow.png",w,h,glow)
for name in ("ashen_seal","sovereign_heart"):
    p=canvas(16,16)
    for y in range(1,15):
        for x in range(1,15):
            d=abs(x-7.5)+abs(y-7.5)
            if d<8:
                c=(46,34,49,255) if d>5 else (180,82,24,255) if d>3 else (255,187,49,255)
                if name=="sovereign_heart" and d<4: c=(255,76,34,255)
                put(p,16,16,x,y,c)
    png(ROOT/"item"/(name+".png"),16,16,p)
