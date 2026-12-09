from pathlib import Path
import sys, json, gzip, struct, io, subprocess, copy
root=Path(sys.argv[1])
D=root/"src/main/resources/data/glar"

# House layout: varied roofs, solid lantern supports, framed windows and functional rooms.
p=root/"tools/generate_ironhold.py"
s=p.read_text()
a=s.index("def house(");b=s.index("for spec in",a)
s=s[:a]+'''def house(x,z,w,d,roof='red_terracotta',role='home'):
 mid=x+w//2; end=x+w-1; back=z+d-1
 floor='spruce_planks' if role=='home' else 'polished_andesite'
 stairs='brick_stairs' if roof=='red_terracotta' else 'dark_oak_stairs' if roof=='brown_terracotta' else 'mud_brick_stairs'
 ridge='bricks' if roof=='red_terracotta' else 'dark_oak_planks' if roof=='brown_terracotta' else 'mud_bricks'
 fill(x,2,z,end,2,back,floor)
 for xx in range(x,end+1):
  for zz in range(z,back+1):
   if xx in (x,end) or zz in (z,back):
    for yy in range(3,8):
     material='stone_bricks' if yy==3 else 'calcite' if yy<7 else 'stripped_spruce_log'
     if yy==3 and (xx+zz)%5==0:material='cracked_stone_bricks'
     if material=='stripped_spruce_log':b(xx,yy,zz,material,axis='z' if xx in (x,end) else 'x')
     else:b(xx,yy,zz,material)
 for xx in (x,end):
  for zz in (z,back):fill(xx,3,zz,xx,7,zz,'stripped_spruce_log',axis='y')
 for xx in (x+2,end-2):
  for zz in (z,back):
   b(xx,4,zz,'polished_andesite')
   for yy in (5,6):b(xx,yy,zz,'glass_pane',north='false',south='false',east='true',west='true',waterlogged='false')
 for zz in (z+2,back-2):
  for xx in (x,end):
   b(xx,4,zz,'polished_andesite')
   for yy in (5,6):b(xx,yy,zz,'glass_pane',north='true',south='true',east='false',west='false',waterlogged='false')
 for yy,half in [(3,'lower'),(4,'upper')]:b(mid,yy,z,'spruce_door',facing='north',half=half,hinge='left',open='false',powered='false')
 b(mid,5,z,'stripped_spruce_log',axis='x')
 # Peaked roof with finished gables and an overhanging eave.
 for xx in range(x,end+1):
  for yy in range(8,8+min(xx-x,end-xx)+1):
   for zz in (z,back):b(xx,yy,zz,'calcite')
 for k in range((w+1)//2+1):
  left=x-1+k;right=end+1-k;y=8+k
  if left>right:break
  for zz in range(z-1,back+2):
   if left==right:b(left,y,zz,ridge)
   else:
    b(left,y,zz,stairs,facing='east',half='bottom',shape='straight',waterlogged='false')
    b(right,y,zz,stairs,facing='west',half='bottom',shape='straight',waterlogged='false')
 for zz in (z+1,back-1):fill(x+1,7,zz,end-1,7,zz,'stripped_spruce_log',axis='x')
 b(x+1,6,z+1,'lantern',hanging='true',waterlogged='false');b(end-1,6,back-1,'lantern',hanging='true',waterlogged='false')
 # Entry step, small flower planters, and awning.
 b(mid,2,z-1,'stone_bricks');b(mid,3,z-1,'stone_brick_slab',type='bottom',waterlogged='false')
 for xx in (x+1,end-1):
  b(xx,3,z-1,'bricks');b(xx,4,z-1,'potted_red_tulip' if roof=='red_terracotta' else 'potted_fern')
 for xx in range(mid-1,mid+2):b(xx,6,z-1,'spruce_slab',type='bottom',waterlogged='false')
 b(end-1,3,back-1,'barrel',facing='up',open='false')
 if role=='forge':
  b(x+1,3,back-1,'blast_furnace',facing='north',lit='false');b(x+2,3,back-1,'smithing_table');b(x+3,3,back-1,'anvil',facing='north')
  b(end-1,3,z+2,'crafting_table');b(end-1,3,z+3,'grindstone',face='floor',facing='north')
  b(x+1,3,z+3,'cauldron');b(x+1,3,z+4,'stonecutter',facing='south')
 elif role=='barracks':
  for xx in range(x+1,end,2):
   b(xx,3,back-2,'red_bed',part='foot',facing='south',occupied='false');b(xx,3,back-1,'red_bed',part='head',facing='south',occupied='false')
  b(end-1,3,z+2,'chest',facing='west',type='single',waterlogged='false')
  b(x+1,3,z+1,'crafting_table');b(x+2,3,z+1,'barrel',facing='up',open='false')
  for xx in range(mid-1,mid+2):b(xx,3,z+3,'red_carpet')
 else:
  b(x+1,3,back-2,'red_bed',part='foot',facing='south',occupied='false');b(x+1,3,back-1,'red_bed',part='head',facing='south',occupied='false')
  b(x+3,3,back-1,'bookshelf');b(x+3,4,back-1,'bookshelf')
  b(end-1,3,z+2,'crafting_table');b(end-1,3,z+3,'furnace',facing='west',lit='false')
  b(x+1,3,z+2,'spruce_stairs',facing='east',half='bottom',shape='straight',waterlogged='false')
  b(x+2,3,z+2,'spruce_fence',north='false',south='false',east='false',west='false',waterlogged='false');b(x+2,4,z+2,'spruce_pressure_plate',powered='false')
  for xx in range(mid-1,mid+2):b(xx,3,z+4,'red_carpet' if roof=='red_terracotta' else 'brown_carpet')
''' +s[b:]
p.write_text(s)
subprocess.run([sys.executable,str(p)],check=True)

# The outpost shares the Colosseum's fixed underground generation level.
p=D/"worldgen/structure/imperial_outpost.json";j=json.loads(p.read_text())
col=json.loads((D/"worldgen/structure/cinder_colosseum.json").read_text())
j["start_height"]=col["start_height"];j.pop("project_start_to_heightmap",None)
p.write_text(json.dumps(j,indent=2)+"\n")

def loot(path,lo,hi,entries):
 out=[]
 for name,w,mn,mx in entries:
  e={"type":"minecraft:item","name":name if ":" in name else "minecraft:"+name,"weight":w}
  if mx>1 or mn!=1:e["functions"]=[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":mn,"max":mx}}]
  out.append(e)
 p=D/"loot_table/chests"/(path+".json")
 p.write_text(json.dumps({"type":"minecraft:chest","pools":[{"rolls":{"type":"minecraft:uniform","min":lo,"max":hi},"entries":out}]},indent=2)+"\n")
loot("imperial_outpost",2,3,[("gold_ingot",9,1,4),("iron_ingot",8,1,3),("arrow",8,3,8),("bread",7,1,3),("obsidian",5,1,2),("diamond",2,1,1),("ancient_debris",1,1,1),("golden_apple",1,1,1)])
loot("outpost_guard_stores",1,2,[("arrow",8,2,6),("iron_ingot",5,1,2),("bread",5,1,2),("gold_nugget",3,2,5)])
loot("outpost_barracks_rations",1,2,[("bread",8,1,2),("cooked_porkchop",5,1,2),("baked_potato",4,1,3),("gold_nugget",2,1,3)])

# Read and write the NBT template without third-party dependencies.
fmt={1:"b",2:"h",3:"i",4:"q",5:"f",6:"d"}
def get(f,fmt):return struct.unpack(">"+fmt,f.read(struct.calcsize(">"+fmt)))[0]
def readstr(f):return f.read(get(f,"H")).decode("utf-8")
def read(f,t):
 if t in fmt:return get(f,fmt[t])
 if t==8:return readstr(f)
 if t in (7,11,12):return f.read(get(f,"i")*{7:1,11:4,12:8}[t])
 if t==9:
  et=get(f,"B");return (et,[read(f,et) for _ in range(get(f,"i"))])
 if t==10:
  d={}
  while (et:=get(f,"B")):
   k=readstr(f);d[k]=(et,read(f,et))
  return d
 raise ValueError(t)
def st(s):
 a=s.encode("utf-8");return struct.pack(">H",len(a))+a
def pack(t,v):
 if t in fmt:return struct.pack(">"+fmt[t],v)
 if t==8:return st(v)
 if t in (7,11,12):return struct.pack(">i",len(v)//{7:1,11:4,12:8}[t])+v
 if t==9:
  et,vs=v;return struct.pack(">Bi",et,len(vs))+b"".join(pack(et,i) for i in vs)
 if t==10:return b"".join(bytes([et])+st(k)+pack(et,vv) for k,(et,vv) in v.items())+b"\0"
 raise ValueError(t)
p=D/"structure/imperial_outpost.nbt";f=io.BytesIO(gzip.decompress(p.read_bytes()))
assert get(f,"B")==10
name=readstr(f);nbt=read(f,10)
palette=nbt["palette"][1][1];blocks=nbt["blocks"][1][1]
at={tuple(block["pos"][1][1]):block for block in blocks}
def state(block):return palette[block["state"][1]]["Name"][1]
def index(name,props=None):
 entry={"Name":(8,name)}
 if props:entry["Properties"]=(10,{k:(8,v) for k,v in props.items()})
 if entry not in palette:palette.append(entry)
 return palette.index(entry)
air=index("minecraft:air")
# Attach the three signs to adjacent walls at eye level.
moves=[((12,3,9),(11,4,9),"north",(11,4,10)),((11,3,24),(9,4,24),"north",(9,4,25)),((13,3,26),(18,4,26),"south",(18,4,25))]
for old,new,facing,support in moves:
 src=at[old];dst=at[new]
 assert "sign" in state(src) and state(dst)=="minecraft:air" and state(at[support])!="minecraft:air",(old,new,state(dst),state(at[support]))
 dst["state"]=(3,index("minecraft:crimson_wall_sign",{"facing":facing,"waterlogged":"false"}))
 dst["nbt"]=copy.deepcopy(src["nbt"])
 src["state"]=(3,air);src.pop("nbt",None)
 for axis,n in zip("xyz",new):
  if axis in dst["nbt"][1]:dst["nbt"][1][axis]=(3,n)
# Scope the barrel nerf to the outpost; shared Colosseum tables are not modified.
for block in blocks:
 n=block.get("nbt",(10,{}))[1];tag=n.get("LootTable")
 if tag and tag[1] in ("glar:chests/guard_stores","glar:chests/barracks_rations"):
  n["LootTable"]=(8,tag[1].replace("glar:chests/","glar:chests/outpost_"))
p.write_bytes(gzip.compress(b"\x0a"+st(name)+pack(10,nbt),mtime=0))
print("Ironhold houses regenerated, outpost fixed to Colosseum height, three wall signs and outpost-only loot reductions applied.")
