from pathlib import Path
import sys, json, zipfile, struct, gzip, io, subprocess, re
root=Path(sys.argv[1])
a=root/"src/main/resources/assets/glar"
d=root/"src/main/resources/data/glar"

# Boss speech audio only: the music, ceremonial choir and combat effects stay.
speech={"entrance","wave1","wave2","wave3","wave4","wave5","leap","phase2","phase3","laststand","defeat"}
p=a/"sounds.json";j=json.loads(p.read_text())
for name in speech:
 j.pop("voice_"+name,None)
 (a/"sounds/voice"/(name+".ogg")).unlink(missing_ok=True)
p.write_text(json.dumps(j,indent=2)+"\n")

# Give the existing nonverbal imperial unit effects more weight without altering boss music.
for p in (a/"sounds/unit").glob("*.ogg"):
 if p.stem.startswith("iron_"):continue
 tmp=p.with_name(p.stem+".tmp.ogg")
 subprocess.run(["ffmpeg","-v","error","-y","-i",str(p),"-af","aresample=44100,asetrate=36000,aresample=44100,equalizer=f=180:t=q:w=1.1:g=3,acompressor=threshold=0.15:ratio=2.2:attack=10:release=100,volume=1.15,alimiter=limit=0.94","-c:a","libvorbis","-q:a","5",str(tmp)],check=True)
 tmp.replace(p)

# All ordinary chests and vaults receive a conservative reduction to rare materials.
# Never give the Molten Ingot through a vault chest.
rare={"minecraft:ancient_debris","minecraft:netherite_scrap","minecraft:netherite_ingot"}
for p in (d/"loot_table/chests").glob("*.json"):
 j=json.loads(p.read_text())
 for pool in j.get("pools",[]):
  if p.stem=="royal_vault":
   pool["rolls"]=3
   pool["entries"]=[e for e in pool.get("entries",[]) if e.get("name") not in {"glar:soulforged_ingot","glar:molten_ingot"}]
  for e in pool.get("entries",[]):
   if e.get("name") not in rare:continue
   e["weight"]=min(e.get("weight",1),2 if e["name"]!="minecraft:netherite_ingot" else 1)
   fs=e.setdefault("functions",[])
   for f in fs:
    if f.get("function")=="minecraft:set_count":f["count"]=1
   if not any(f.get("function")=="minecraft:set_count" for f in fs):
    fs.append({"function":"minecraft:set_count","count":1})
 p.write_text(json.dumps(j,indent=2)+"\n")

# Patch the existing compiled Empire core using the runner's Java 21 ASM.
# Keep the original mod entry point and the original Empress victory chest.
patch=r"""
import java.nio.file.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import java.util.*;

public class EmpirePatch {
 static final int API=Opcodes.ASM8;
 public static void main(String[] args)throws Exception{
  Path src=Path.of(args[0]);
  for(String name:List.of("Sovereign","VictoryReward")){
   Path path=src.resolve("com/ashenruins/"+name+".class");
   ClassNode c=new ClassNode(API);new ClassReader(Files.readAllBytes(path)).accept(c,0);
   int muted=0,ingot=0,counts=0;
   for(MethodNode m:c.methods){
    if(name.equals("Sovereign")&&(m.name.equals("spatialVoice")||m.name.equals("notifyDefeat"))){
     m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
     boolean returns=m.name.equals("spatialVoice");
     if(returns)m.instructions.add(new InsnNode(Opcodes.ACONST_NULL));
     m.instructions.add(new InsnNode(returns?Opcodes.ARETURN:Opcodes.RETURN));
     m.maxStack=returns?1:0;muted++;continue;
    }
    if(!name.equals("VictoryReward")||!m.name.equals("create"))continue;
    for(AbstractInsnNode ins:m.instructions.toArray()){
     if(ins instanceof LdcInsnNode k&&k.cst instanceof Float f&&Math.abs(f-.35F)<.00001F){k.cst=.25F;ingot++;}
     if(!(ins instanceof FieldInsnNode field)||field.getOpcode()!=Opcodes.GETSTATIC)continue;
     String n=field.name;
     if(!Set.of("INGOT","NETHERITE_SCRAP","NETHERITE_INGOT","ANCIENT_DEBRIS").contains(n))continue;
     AbstractInsnNode cur=ins.getNext();
     while(cur!=null&&cur.getOpcode()!=Opcodes.INVOKESPECIAL){
      int op=cur.getOpcode();
      if(op>=Opcodes.ICONST_2&&op<=Opcodes.ICONST_5){
       int val=(n.equals("INGOT")||n.equals("NETHERITE_INGOT"))?Opcodes.ICONST_1:op==Opcodes.ICONST_3?Opcodes.ICONST_2:Opcodes.ICONST_1;
       m.instructions.set(cur,new InsnNode(val));counts++;
       break; // handle the base amount first, then the random bound separately below
      }
      cur=cur.getNext();
     }
     cur=ins.getNext();
     while(cur!=null&&cur.getOpcode()!=Opcodes.INVOKESPECIAL){
      if(cur instanceof MethodInsnNode call&&call.name.equals("nextInt")&&call.desc.equals("(I)I")){
       AbstractInsnNode bound=cur.getPrevious();
       if(bound.getOpcode()>=Opcodes.ICONST_1&&bound.getOpcode()<=Opcodes.ICONST_5){
        m.instructions.set(bound,new InsnNode(n.equals("INGOT")||n.equals("NETHERITE_INGOT")?Opcodes.ICONST_1:Opcodes.ICONST_2));counts++;
       }
       break;
      }
      cur=cur.getNext();
     }
    }
   }
   if(name.equals("Sovereign")&&muted!=2)throw new IllegalStateException("Expected 2 voice methods, got "+muted);
   if(name.equals("VictoryReward")&&(ingot!=1||counts<4))throw new IllegalStateException("Missing expected reward instructions");
   ClassWriter w=new ClassWriter(0);c.accept(w);Files.write(path,w.toByteArray());
   System.out.println(name+": muted="+muted+", ingot chance="+ingot+", reward count edits="+counts);
  }
 }
}
"""
core=root/"base/empire-core.jar"
import tempfile
with tempfile.TemporaryDirectory() as td:
 tmp=Path(td)
 with zipfile.ZipFile(core) as z:z.extractall(tmp)
 java=tmp/"EmpirePatch.java";java.write_text(patch)
 flags=["--add-exports","java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED","--add-exports","java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED"]
 subprocess.run(["javac",*flags,str(java)],check=True)
 subprocess.run(["java",*flags,"-cp",str(tmp),"EmpirePatch",str(tmp)],check=True)
 java.unlink();(tmp/"EmpirePatch.class").unlink()
 with zipfile.ZipFile(core,"w",zipfile.ZIP_DEFLATED) as z:
  for f in sorted(tmp.rglob("*")):
   if f.is_file():z.write(f,f.relative_to(tmp).as_posix())

# Change the entire namespace only AFTER all the prior patch scripts run.
# Classfile constants use length-prefixed UTF-8. Re-encode changed constants
# while preserving the original constant-pool indices and JVM instructions.
def class_namespace(b):
 assert b[:4]==b"\xca\xfe\xba\xbe"
 count=int.from_bytes(b[8:10],"big");out=bytearray(b[:10]);p=10;i=1
 widths={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}
 while i<count:
  t=b[p];p+=1;out.append(t)
  if t==1:
   n=int.from_bytes(b[p:p+2],"big");p+=2
   s=b[p:p+n].replace(b"glar",b"glr").replace(b"GLAR",b"GLR");p+=n
   out+=len(s).to_bytes(2,"big")+s
  else:
   n=widths[t];out+=b[p:p+n];p+=n
   if t in (5,6):i+=1
  i+=1
 out+=b[p:];return bytes(out)
with zipfile.ZipFile(core) as z:
 files={n:z.read(n) for n in z.namelist() if not n.endswith("/")}
with zipfile.ZipFile(core,"w",zipfile.ZIP_DEFLATED) as z:
 for n,b in files.items():
  if n.endswith(".class"):b=class_namespace(b)
  elif n.endswith((".json",".toml",".mcmeta",".cfg")):b=b.replace(b"glar",b"glr")
  z.writestr(n,b)
# NBT text fields and compound keys are length-prefixed too. Decode them with the
# already-authored template codec, rather than doing unsafe raw byte replacement.
capital=Path(__file__).with_name("patch_glar_capital_412.py").read_text()
codec={"struct":struct}
exec(capital[capital.index("fmt="):capital.index("class Template:")],codec)
def rename_tag(t,v):
 if t==8:return v.replace("glar","glr").replace("GLAR","GLR")
 if t==9:return (v[0],[rename_tag(v[0],x) for x in v[1]])
 if t==10:return {k.replace("glar","glr"):(typ,rename_tag(typ,x)) for k,(typ,x) in v.items()}
 return v
for p in (root/"src/main/resources").rglob("*.nbt"):
 f=io.BytesIO(gzip.decompress(p.read_bytes()));assert codec["get"](f,"B")==10
 name=codec["readstr"](f);nbt=codec["read"](f,10)
 p.write_bytes(gzip.compress(b"\x0a"+codec["st"](name.replace("glar","glr"))+codec["pack"](10,rename_tag(10,nbt)),mtime=0))
for p in (root/"src").rglob("*"):
 if p.is_file() and p.suffix in {".java",".json",".toml",".mcmeta",".txt",".mcfunction",".cfg"}:
  s=p.read_text();p.write_text(s.replace("glar","glr").replace("GLAR","GLR"))
for parent in ("assets","data"):
 p=root/"src/main/resources"/parent/"glar";p.rename(p.with_name("glr"))
p=root/"src/main/java/com/glar";p.rename(p.with_name("glr"))
for name in ("build.gradle","settings.gradle","gradle.properties"):
 p=root/name;s=p.read_text();s=s.replace("glar","glr").replace("GLAR","GLR").replace("4.1.1-rebuild-dev","4.1.2").replace("4.1.0-rebuild-dev","4.1.2").replace("archiveBaseName = 'Guccys-Legends-and-Ruins'","archiveBaseName = 'GLR'")
 p.write_text(s)
p=root/"src/main/resources/META-INF/neoforge.mods.toml";s=p.read_text().replace("4.1.1-rebuild-dev","4.1.2").replace("4.1.0-rebuild-dev","4.1.2");p.write_text(s)
print("Removed recorded boss speech; reduced rare loot; migrated mod ID, Java packages, binary class constants and NBT to glr.")
