"""Generate the original 47x47 Nether colosseum as a Java 1.21.1 structure template."""
from pathlib import Path
import struct, gzip, random
N=47
H=18
C=N//2
rng=random.Random(573)
blocks={}
def setb(x,y,z,block):
    if 0<=x<N and 0<=z<N and 0<=y<H:
        blocks[(x,y,z)]=block if ":" in block else "minecraft:"+block
def radius(x,z):
    a,b=abs(x-C),abs(z-C)
    return max(a,b,(a+b+1)//2+3)
def gate(x,z):
    return abs(x-C)<=2 or abs(z-C)<=2
# Octagonal floor and clear interior. Solid foundations above the Nether lava sea.
for x in range(N):
    for z in range(N):
        a,b=abs(x-C),abs(z-C)
        if a+b>38: continue
        rad=radius(x,z)
        if rad>23: continue
        for y in range(H):
            setb(x,y,z,"air")
        for y in range(2):
            setb(x,y,z,"blackstone" if y==0 else "polished_blackstone_bricks")
        setb(x,2,z,rng.choice(["polished_blackstone","polished_blackstone_bricks","cracked_polished_blackstone_bricks","polished_basalt"]))
        if rad in (8,13,16):
            setb(x,2,z,"gilded_blackstone" if (a+b)%5==0 else "polished_blackstone")
        # Six seating terraces with alternating red and basalt stone.
        if 16<=rad<=21:
            top=min(10,rad-11)
            if gate(x,z):
                top=max(2,top-1)
            for y in range(3,top+1):
                setb(x,y,z,"polished_blackstone_bricks" if y<top else ("red_nether_bricks" if rad%2==0 else "polished_blackstone"))
            if not gate(x,z) and (a+b)%7==0:
                setb(x,top,z,"gilded_blackstone")
        if rad>=22:
            for y in range(3,12):
                if gate(x,z) and y<=7:
                    setb(x,y,z,"air")
                else:
                    setb(x,y,z,"polished_blackstone_bricks" if y%4!=0 else "red_nether_bricks")
            setb(x,12,z,"gilded_blackstone" if (a+b)%3==0 else "polished_blackstone")
            if (a+b)%3==0:
                setb(x,13,z,"polished_blackstone_bricks")
        # Light pillars above the seating rim.
        if rad==21 and not gate(x,z) and (a%7==0 or b%7==0):
            for y in range(9,14): setb(x,y,z,"polished_blackstone_bricks")
            setb(x,14,z,"shroomlight")
            setb(x,15,z,"gilded_blackstone")
# Raise the outer arena wall to the ceiling. The four lower entrances stay open.
for x in range(N):
    for z in range(N):
        a,b=abs(x-C),abs(z-C)
        if a+b>38 or radius(x,z)<22: continue
        for y in range(13,18):
            setb(x,y,z,"gilded_blackstone" if y==17 else "red_nether_bricks" if y==15 else "polished_blackstone_bricks")
# Centrepiece: patterned altar dais, kept flush with combat floor.
for x in range(C-3,C+4):
    for z in range(C-3,C+4):
        setb(x,2,z,"gilded_blackstone" if max(abs(x-C),abs(z-C))==3 else "polished_blackstone")
setb(C,2,C,"ashenruins:sovereign_altar")
# Four arched entrances, open corridors and gilded trim.
for axis in (0,1):
    for sign in (-1,1):
        for d in range(16,24):
            for side in range(-2,3):
                x,z=(C+sign*d,C+side) if axis==0 else (C+side,C+sign*d)
                for y in range(3,8): setb(x,y,z,"air")
                setb(x,2,z,"polished_blackstone")
        for side in (-3,3):
            x,z=(C+sign*21,C+side) if axis==0 else (C+side,C+sign*21)
            for y in range(3,11): setb(x,y,z,"gilded_blackstone" if y in (3,10) else "polished_blackstone_bricks")
        for side in range(-3,4):
            x,z=(C+sign*21,C+side) if axis==0 else (C+side,C+sign*21)
            setb(x,8,z,"red_nether_bricks")
            setb(x,9,z,"gilded_blackstone")
# Add a five-block dry perimeter and a sealed roof to keep the lava sea out.
# Preserve the original altar and combat floor relative to its center.
old=blocks
N=57
H=40
C=N//2
blocks={}
for x in range(N):
    for z in range(N):
        a,b=abs(x-C),abs(z-C)
        for y in range(22):
            if y<=2 or y>=20 or max(a,b)>=27 or a+b>=48:
                setb(x,y,z,"blackstone" if y!=2 else "polished_blackstone_bricks")
            else:
                setb(x,y,z,"air")
for (x,y,z),block in old.items():
    setb(x+5,y,z+5,block)
# Join the raised octagonal wall to the underside of the sealed roof.
for x in range(C-23,C+24):
    for z in range(C-23,C+24):
        a,b=abs(x-C),abs(z-C)
        if a+b<=38 and radius(x,z)>=22:
            for y in (18,19):
                setb(x,y,z,"polished_blackstone_bricks")
# Ladder access shaft opens above the usual Nether lava sea (Y=31).
# The shaft is outside the combat boundary and leads to the east arena entrance.
for y in range(3,40):
    for x in range(C+23,C+27):
        for z in range(C-2,C+3):
            wall=x in (C+23,C+26) or abs(z-C)==2
            setb(x,y,z,"blackstone" if wall else "air")
    if y<=37:
        setb(C+25,y,C,"minecraft:ladder[facing=west]")
    if y in (3,4,5):
        for z in range(C-1,C+2):
            setb(C+23,y,z,"air")
    if y in (35,36,37):
        for z in range(C-1,C+2):
            setb(C+23,y,z,"air")
            setb(C+22,y,z,"air")
    if y==34:
        for x in (C+22,C+23,C+24):
            for z in range(C-1,C+2):
                setb(x,y,z,"polished_blackstone_bricks")
for x in range(C+23,C+27):
    for z in range(C-2,C+3):
        setb(x,39,z,"blackstone")
# Above-lava entry corridor leads directly into the ladder shaft.
# The contrasting chiseled brick plug is deliberately mineable.
for x in range(C+24,C+29):
    for z in range(C-2,C+3):
        for y in range(34,39):
            wall=y in (34,38) or abs(z-C)==2
            setb(x,y,z,"polished_blackstone_bricks" if wall else ("chiseled_nether_bricks" if x==C+28 else "air"))
# Keep the shaft ladder at and below the platform.
setb(C+25,34,C,"minecraft:ladder[facing=west]")
# The ladder needs a backing wall: use a narrow platform beside it.
for y in range(35,38):
    setb(C+25,y,C,"air")
# Encode uncompressed named NBT tags then gzip. Template has no entities:
# the boss is only created by a player's validated Ashen Seal interaction.
def st(s):
    b=s.encode("utf-8")
    return struct.pack(">H",len(b))+b
def i(n): return struct.pack(">i",n)
def tag(t,n,p): return bytes([t])+st(n)+p
def compound(*tags): return b"".join(tags)+b"\x00"
def lst(t,values): return bytes([t])+i(len(values))+b"".join(values)
palette=sorted(set(blocks.values()))
indices={b:k for k,b in enumerate(palette)}
def palette_entry(b):
    if "[" not in b:
        return compound(tag(8,"Name",st(b)))
    name,props=b.split("[",1)
    pairs=[p.split("=",1) for p in props.rstrip("]").split(",")]
    return compound(tag(8,"Name",st(name)),tag(10,"Properties",compound(*(tag(8,k,st(v)) for k,v in pairs))))
pal=[palette_entry(b) for b in palette]
entries=[]
for (x,y,z),b in sorted(blocks.items(),key=lambda e:(e[0][1],e[0][2],e[0][0])):
    entries.append(compound(tag(9,"pos",lst(3,[i(x),i(y),i(z)])),tag(3,"state",i(indices[b]))))
root=compound(tag(3,"DataVersion",i(3955)),tag(9,"size",lst(3,[i(N),i(H),i(N)])),tag(9,"palette",lst(10,pal)),tag(9,"blocks",lst(10,entries)),tag(9,"entities",lst(10,[])))
out=Path(__file__).resolve().parents[1]/"src/main/resources/data/ashenruins/structure/cinder_colosseum.nbt"
out.parent.mkdir(parents=True,exist_ok=True)
out.write_bytes(gzip.compress(tag(10,"",root),mtime=0))
print(f"Cinder Colosseum: {N}x{H}x{N}, {len(entries)} placed blocks, {len(palette)} palette states")
