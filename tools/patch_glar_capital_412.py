from pathlib import Path
import copy, gzip, io, json, struct, sys
root=Path(sys.argv[1])
D=root/"src/main/resources/data/glar"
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
class Template:
 def __init__(self,p):
  self.p=p;f=io.BytesIO(gzip.decompress(p.read_bytes()));assert get(f,"B")==10
  self.name=readstr(f);self.nbt=read(f,10);self.palette=self.nbt["palette"][1][1]
  self.blocks=self.nbt["blocks"][1][1];self.at={tuple(b["pos"][1][1]):b for b in self.blocks}
  self.indexes={json.dumps(v,sort_keys=True):i for i,v in enumerate(self.palette)}
 def name_at(self,x,y,z):
  b=self.at.get((x,y,z))
  return self.palette[b["state"][1]]["Name"][1] if b else "minecraft:air"
 def set(self,x,y,z,name,nbt=None,**props):
  if ":" not in name:name="minecraft:"+name
  item={"Name":(8,name)}
  if props:item["Properties"]=(10,{k:(8,v) for k,v in props.items()})
  key=json.dumps(item,sort_keys=True)
  if key not in self.indexes:
   self.indexes[key]=len(self.palette);self.palette.append(item)
  b={"pos":(9,(3,[x,y,z])),"state":(3,self.indexes[key])}
  if nbt is not None:b["nbt"]=(10,nbt)
  self.at[(x,y,z)]=b
 def fill(self,x1,y1,z1,x2,y2,z2,name,**props):
  for y in range(y1,y2+1):
   for z in range(z1,z2+1):
    for x in range(x1,x2+1):self.set(x,y,z,name,**props)
 def loot(self,x,y,z,table,facing="up"):
  self.set(x,y,z,"barrel",{"id":(8,"minecraft:barrel"),"LootTable":(8,"glar:chests/"+table)},facing=facing,open="false")
 def signs(self):
  return [(p,copy.deepcopy(b.get("nbt",(10,{}))[1])) for p,b in self.at.items() if "sign" in self.name_at(*p)]
 def wall_sign(self,x,y,z,facing,label,second=""):
  txt={"messages":(9,(8,[json.dumps({"text":s}) for s in (label,second,"","")])),"color":(8,"yellow"),"has_glowing_text":(1,1)}
  self.set(x,y,z,"crimson_wall_sign",{"id":(8,"minecraft:sign"),"front_text":(10,txt),"back_text":(10,copy.deepcopy(txt)),"is_waxed":(1,1)},facing=facing,waterlogged="false")
 def save(self):
  self.blocks[:]=sorted(self.at.values(),key=lambda b:(b["pos"][1][1][1],b["pos"][1][1][2],b["pos"][1][1][0]))
  self.p.write_bytes(gzip.compress(b"\x0a"+st(self.name)+pack(10,self.nbt),mtime=0))

t=Template(D/"structure/cinder_colosseum.nbt")
assert t.nbt["size"][1][1]==[105,40,105]
# Archive: centered circulation, matching stacks, research tables, two storage barrels.
# Keep the enclosing walls and ceiling unchanged.
for pos,_ in t.signs():t.set(*pos,"air")
t.fill(86,3,5,99,10,18,"air")
# paired bookshelf stacks with access aisles on both sides
for x in (86,87,98,99):
 for z in (7,8,9,10,13,14,15,16):
  t.fill(x,3,z,x,5,z,"bookshelf")
for x in (89,90,95,96):
 t.fill(x,3,6,x,5,6,"bookshelf")
for x in (88,97):
 for z in (11,12):
  t.set(x,3,z,"crimson_planks")
  t.set(x,4,z,"lantern",hanging="false",waterlogged="false")
for x in (90,95):
 t.set(x,3,9,"lectern",facing="south",has_book="false",powered="false")
 t.set(x,3,15,"crimson_stairs",facing="north",half="bottom",shape="straight",waterlogged="false")
 t.loot(x,3,17,"archive_records")
for x in (92,93):
 t.set(x,3,6,"polished_blackstone")
 t.set(x,4,6,"enchanting_table" if x==92 else "lectern",**({} if x==92 else {"facing":"south","has_book":"false","powered":"false"}))
for x in range(92,94):
 for z in range(8,18):t.set(x,3,z,"red_carpet")
# Brewery (southeast supply hall): two working stations, paired wart beds, ingredient storage, clear center.
t.fill(86,3,86,99,10,99,"air")
for x in (86,99):
 for z in (87,88,89,90,91,92,93,94,95,96,97,98):
  t.set(x,3,z,"polished_blackstone_bricks")
 for z in (89,94):
  t.set(x,4,z,"brewing_stand",has_bottle_0="false",has_bottle_1="false",has_bottle_2="false")
 for z in (87,97):
  t.loot(x,4,z,"brewery_ingredients",facing="east" if x==86 else "west")
 for z in (91,96):
  t.set(x,4,z,"cauldron")
for x1,x2 in ((88,90),(95,97)):
 t.fill(x1,3,95,x2,3,98,"soul_sand")
 for x in range(x1,x2+1):
  for z in range(95,99):t.set(x,4,z,"nether_wart",age=str((x+z)%4))
for x in (90,95):
 for z in (88,92):
  t.set(x,3,z,"polished_blackstone_bricks")
  t.set(x,4,z,"lantern",hanging="false",waterlogged="false")
for x in range(92,94):
 for z in range(86,99):t.set(x,3,z,"red_carpet")
# Close irregular facade gaps and use matching centered arches at the
# archive and brewery. Retain the original material stripes and roof.
for z in (19,85):
 for x in range(85,101):
  for y in range(3,11):
   opening=91<=x<=93 and 3<=y<=5
   if opening:t.set(x,y,z,"air")
   elif t.name_at(x,y,z) in ("minecraft:air","minecraft:cave_air"):
    t.set(x,y,z,"red_nether_bricks" if y in (5,10) else "polished_blackstone_bricks")
# Barracks doorway: preserve the central entry, close unintended openings above it.
for z in range(49,56):
 for y in range(3,11):
  if 51<=z<=53 and y<=5:t.set(17,y,z,"air")
  elif t.name_at(17,y,z)=="minecraft:air":
   t.set(17,y,z,"red_nether_bricks" if y in (5,10) else "polished_blackstone_bricks")
# Consolidate existing supply containers into supported, orderly pairs against
# the walls. Preserve each chest's original loot table; never modify vault chests.
for old,new,facing in [
 ((7,3,32),(5,3,32),"east"),((14,3,72),(16,3,71),"west"),
 ((98,3,32),(99,3,34),"west"),
 ((99,3,39),(99,3,40),"west"),((99,3,45),(99,3,44),"west"),
 ((99,3,63),(99,3,62),"west"),((99,3,70),(99,3,66),"west"),
 ((5,3,36),(5,3,34),"east"),((5,3,57),(5,3,58),"east"),
 ((16,3,67),(16,3,69),"west")
]:
 b=t.at.get(old)
 if b and b.get("nbt",(10,{}))[1].get("LootTable") and t.name_at(*new)=="minecraft:air":
  n=copy.deepcopy(b["nbt"][1]);n["id"]=(8,"minecraft:barrel")
  for axis,v in zip("xyz",new):
   if axis in n:n[axis]=(3,v)
  t.set(*new,"barrel",n,facing=facing,open="false")
  t.set(*old,"air")
# Only essential wall-mounted signs, at an adjacent solid surface.
for x,y,z,facing,support,label,subtitle in [
 (89,4,20,"south",(89,4,19),"Imperial Archive","Research"),
 (89,4,84,"north",(89,4,85),"Imperial Brewery","Potion supplies"),
 (7,4,19,"south",(7,4,18),"Royal Vault","Empress Key")
]:
 if t.name_at(*support) not in ("minecraft:air","minecraft:cave_air"):
  t.wall_sign(x,y,z,facing,label,subtitle)
# Four solid corner wedges inside the district: remove only the extraneous blackstone
# from the walkable level, leaving the full roof and arena's actual masonry intact.
for x1,x2,z1,z2 in ((26,30,26,30),(74,78,26,30),(26,30,74,78),(74,78,74,78)):
 for x in range(x1,x2+1):
  for z in range(z1,z2+1):
   for y in range(3,19):
    if t.name_at(x,y,z)=="minecraft:blackstone":t.set(x,y,z,"air")
# Replace the two ladder shafts and the 23-block roof passage with one compact
# access shaft. Keep a ladder from the roof to the district because it spawns at Y=5.
t.fill(75,3,49,80,18,55,"air")
t.fill(74,19,49,80,39,55,"blackstone")
t.fill(86,34,49,104,39,55,"blackstone")
# Remove old horizontal tunnel terminus and upper landing, then cap the surviving shaft.
t.fill(81,34,49,85,39,55,"blackstone")
for y in range(3,35):
 for x in range(81,86):
  for z in range(50,55):
   if x in (81,85) or z in (50,54):
    t.set(x,y,z,"polished_blackstone_bricks")
   else:t.set(x,y,z,"air")
 # Open a two-block-wide entry at district level, into the east street.
 if y in (3,4,5):
  for z in (51,52,53):t.set(81,y,z,"air")
 t.set(84,y,52,"ladder",facing="west",waterlogged="false")
# Surface landing is short and open: only one shaft, no roof tunnel.
for x in range(81,86):
 for z in range(50,55):
  if x in (81,85) or z in (50,54):t.set(x,35,z,"polished_blackstone_bricks")
t.set(81,35,52,"air")
for y in range(36,40):
 for x in range(82,85):
  for z in range(51,54):t.set(x,y,z,"air")
 t.set(85,y,52,"polished_blackstone_bricks")
 t.set(84,y,52,"ladder",facing="west",waterlogged="false")
# Ensure the ladder at the top has a solid backing block and a safe exit.
t.set(85,35,52,"polished_blackstone_bricks")
t.set(84,35,52,"ladder",facing="west",waterlogged="false")
# Existing residents within the refurnished rooms are moved to clear walkways.
for e in t.nbt["entities"][1][1]:
 p=e["pos"][1][1];n=e["nbt"][1];x,y,z=p
 if 85<x<100 and 4<z<20:p[:]=[92.5,3.0,12.5]
 elif 85<x<100 and 85<z<100:p[:]=[92.5,3.0,90.5] if z<94 else [93.5,3.0,93.5]
 else:continue
 if "blockPos" in e:e["blockPos"]=(9,(3,[int(v) for v in p]))
 if "Pos" in n:n["Pos"]=(9,(6,p.copy()))
# Add the new registered merchant on the brewery's clear central path.
merchant_pos=[92.5,3.0,87.5]
t.nbt["entities"][1][1].append({"pos":(9,(6,merchant_pos)),"blockPos":(9,(3,[92,3,87])),"nbt":(10,{"id":(8,"glar:imperial_merchant"),"PersistenceRequired":(1,1),"Invulnerable":(1,0),"Rotation":(9,(5,[0.0,0.0]))})})
# Remove all but one wall-mounted sign from the outpost, already patched by 4.1.1.
out=Template(D/"structure/imperial_outpost.nbt")
for pos,_ in out.signs():out.set(*pos,"air")
if out.name_at(11,4,10)!="minecraft:air":out.wall_sign(11,4,9,"north","Quartermaster","Imperial Outpost")
# A proper loot table: guaranteed wart, plus weighted potion ingredients.
def item(name,w,lo,hi):
 return {"type":"minecraft:item","name":"minecraft:"+name,"weight":w,"functions":[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":lo,"max":hi}}]}
loot={"type":"minecraft:chest","pools":[{"rolls":1,"entries":[item("nether_wart",1,2,5)]},{"rolls":{"type":"minecraft:uniform","min":2,"max":3},"entries":[item("glass_bottle",8,1,3),item("blaze_powder",6,1,2),item("magma_cream",5,1,2),item("glowstone_dust",5,1,3),item("redstone",5,1,3),item("fermented_spider_eye",3,1,1),item("sugar",3,1,2),item("ghast_tear",1,1,1)]}]}
(D/"loot_table/chests/brewery_ingredients.json").write_text(json.dumps(loot,indent=2)+"\n")
# Confirm vault blocks and loot remain present, then save.
assert sum(t.name_at(*p)=="glar:royal_vault_door" for p in t.at)==9
assert sum(t.name_at(*p)=="minecraft:brewing_stand" for p in t.at)==4
assert len(t.signs())<=3 and len(out.signs())<=1
t.save();out.save()
print("Rebuilt archive and potion brewery, removed excess signs, cleared corner wedges, and shortened the single access shaft.")
