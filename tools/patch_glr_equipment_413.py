from pathlib import Path
import sys,json,zipfile,tempfile,subprocess
from PIL import Image,ImageDraw
root=Path(sys.argv[1]).resolve();s=root/"src/main/java/com/glar/ironhold";a=root/"src/main/resources/assets/glar"
(s/"GeneralSpearItem.java").write_text("""package com.glar.ironhold;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.SoundEvents;
public final class GeneralSpearItem extends TridentItem {
    public GeneralSpearItem(Properties p){super(p);}
    @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand hand){
        ItemStack stack=p.getItemInHand(hand);
        if(stack.getDamageValue()>=stack.getMaxDamage()-1)return InteractionResultHolder.fail(stack);
        p.startUsingItem(hand);return InteractionResultHolder.consume(stack);
    }
    @Override public void releaseUsing(ItemStack stack,Level l,LivingEntity entity,int remaining){
        if(!(entity instanceof Player p)||getUseDuration(stack,entity)-remaining<10||l.isClientSide)return;
        GeneralSpearProjectile shot=new GeneralSpearProjectile(Ironhold.SPEAR_PROJECTILE,l);
        shot.setOwner(p);shot.setPos(p.getX(),p.getEyeY()-.15,p.getZ());
        ItemStack thrown=stack.copyWithCount(1);thrown.setDamageValue(thrown.getDamageValue()+1);
        shot.setItem(thrown);shot.setRecoverable(!p.isCreative());
        shot.shootFromRotation(p,p.getXRot(),p.getYRot(),0,1.7F,1F);
        if(l.addFreshEntity(shot)){if(!p.isCreative())stack.shrink(1);p.playSound(SoundEvents.TRIDENT_THROW.value(),1F,1F);}
    }
}
""".replace("SoundEvents.TRIDENT_THROW.value()","SoundEvents.TRIDENT_THROW"))
p=s/"GeneralSpearProjectile.java";t=p.read_text()
t=t.replace("private boolean charged;","private boolean charged,recoverable;")
t=t.replace("    public void setCharged","    public void setRecoverable(boolean value){recoverable=value;}\n    private void finish(){if(recoverable&&!charged)spawnAtLocation(getItem().copy());discard();}\n    public void setCharged")
t=t.replace("10);discard();","10);finish();").replace("if(!level().isClientSide)discard();","if(!level().isClientSide)finish();").replace("tickCount>100)discard();","tickCount>100)finish();")
t=t.replace('n.putBoolean("Charged",charged);','n.putBoolean("Charged",charged);n.putBoolean("Recoverable",recoverable);').replace('setCharged(n.getBoolean("Charged"));','setCharged(n.getBoolean("Charged"));recoverable=n.getBoolean("Recoverable");')
p.write_text(t)
(s/"client/SpearRenderer.java").write_text("""package com.glar.ironhold.client;
import com.glar.ironhold.GeneralSpearProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
public final class SpearRenderer extends EntityRenderer<GeneralSpearProjectile>{
    private final ItemRenderer items;
    public SpearRenderer(EntityRendererProvider.Context c){super(c);items=c.getItemRenderer();}
    @Override public ResourceLocation getTextureLocation(GeneralSpearProjectile p){return TextureAtlas.LOCATION_BLOCKS;}
    @Override public void render(GeneralSpearProjectile p,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        pose.pushPose();
        Vec3 v=p.getDeltaMovement();
        if(v.lengthSqr()>1E-7)pose.mulPose(new Quaternionf().rotationTo(new Vector3f(0,1,0),new Vector3f((float)v.x,(float)v.y,(float)v.z).normalize()));
        items.renderStatic(p.getItem(),ItemDisplayContext.FIXED,light,OverlayTexture.NO_OVERLAY,pose,buffers,p.level(),p.getId());
        pose.popPose();super.render(p,yaw,partial,pose,buffers,light);
    }
}
""")
# Fully cuboid 3D item, with the grip centered at the origin and separate blade,
# collar, shaft, wrap and cap. The same baked model is drawn by the projectile renderer.
im=Image.new("RGBA",(16,16));dr=ImageDraw.Draw(im)
for i,col in enumerate([(83,66,50),(125,112,92),(198,204,208),(238,241,242),(114,123,128),(136,35,37),(196,151,66),(78,84,89)]):
 x=(i%4)*4;y=(i//4)*8;dr.rectangle((x,y,x+3,y+7),fill=(*col,255))
 dr.line((x,y,x,y+7),fill=tuple(max(0,k-20) for k in col)+(255,))
 dr.line((x+3,y,x+3,y+7),fill=tuple(min(255,k+18) for k in col)+(255,))
im.save(a/"textures/item/general_spear_3d.png")
def cube(lo,hi,swatch):
 x=swatch%4*4;y=swatch//4*8;uv=[x,y,x+4,y+8]
 return {"from":lo,"to":hi,"faces":{f:{"uv":uv,"texture":"#all"} for f in ("north","south","west","east","up","down")}}
model={"ambientocclusion":False,"textures":{"all":"glar:item/general_spear_3d","particle":"glar:item/general_spear_3d"},"elements":[
 cube([7.4,-7,7.4],[8.6,22,8.6],0),
 cube([7.1,4,7.1],[8.9,11,8.9],5),
 cube([7.2,-8,7.2],[8.8,-6,8.8],7),
 cube([6.7,21,6.7],[9.3,23,9.3],6),
 cube([6.1,23,7.3],[9.9,26,8.7],2),
 cube([6.7,26,7.45],[9.3,28.5,8.55],2),
 cube([7.35,28.5,7.6],[8.65,30,8.4],3),
 cube([7.8,23,7.05],[8.2,28.5,7.3],4)],
 "display":{"gui":{"rotation":[0,0,-40],"translation":[0,-1,0],"scale":[.43,.43,.43]},
 "ground":{"rotation":[0,0,45],"translation":[0,2,0],"scale":[.4,.4,.4]},
 "fixed":{"rotation":[0,0,0],"translation":[0,0,0],"scale":[1,1,1]},
 "thirdperson_righthand":{"rotation":[90,0,180],"translation":[0,0,0],"scale":[.7,.7,.7]},
 "thirdperson_lefthand":{"rotation":[90,0,180],"translation":[0,0,0],"scale":[.7,.7,.7]},
 "firstperson_righthand":{"rotation":[0,-20,-12],"translation":[1,1,0],"scale":[.62,.62,.62]},
 "firstperson_lefthand":{"rotation":[0,20,12],"translation":[-1,1,0],"scale":[.62,.62,.62]}}}
(a/"models/item/general_spear.json").write_text(json.dumps(model,indent=2))
# Nether: animate removal from the bottom upward. Existing legacy closing
# animation still uses gateRows; the bridge does not change its timings.
(s/"ArenaGateAnimation.java").write_text("""package com.glar.ironhold;
import com.ashenruins.ArenaTrial;
import com.ashenruins.AshenRuins;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import java.util.*;
@EventBusSubscriber(modid="glar")
public final class ArenaGateAnimation {
    private static final Map<ServerLevel,Map<BlockPos,Integer>> jobs=new WeakHashMap<>();
    public static void set(ServerLevel level,BlockPos pos,boolean closed){
        var m=jobs.computeIfAbsent(level,k->new HashMap<>());
        if(closed){m.remove(pos);ArenaTrial.gateRows(level,pos,5);}
        else m.putIfAbsent(pos.immutable(),0);
    }
    @SubscribeEvent public static void tick(LevelTickEvent.Post e){
        if(!(e.getLevel() instanceof ServerLevel l)||l.getGameTime()%5!=0)return;
        var m=jobs.get(l);if(m==null)return;
        var it=m.entrySet().iterator();
        while(it.hasNext()){
            var job=it.next();BlockPos p=job.getKey();int row=job.getValue()+1;
            for(int axis=0;axis<2;axis++)for(int sign:new int[]{-1,1})for(int n=-2;n<=2;n++){
                BlockPos q=axis==0?p.offset(sign*23,row,n):p.offset(n,row,sign*23);
                if(l.hasChunkAt(q)&&l.getBlockState(q).is(AshenRuins.ARENA_GATE.get()))l.setBlock(q,Blocks.AIR.defaultBlockState(),3);
            }
            if(row>=5)it.remove();else job.setValue(row);
        }
    }
}
""")
java="""import java.nio.file.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
public class GateBridge {
 public static void main(String[] args)throws Exception{
  Path p=Path.of(args[0]);ClassNode c=new ClassNode(Opcodes.ASM8);
  new ClassReader(Files.readAllBytes(p)).accept(c,0);
  int n=0;
  for(MethodNode m:c.methods)if(m.name.equals("gates")&&m.desc.equals("(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Z)V")){
   m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
   m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));
   m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/glar/ironhold/ArenaGateAnimation","set",m.desc,false));
   m.instructions.add(new InsnNode(Opcodes.RETURN));m.maxStack=3;n++;
  }
  if(n!=1)throw new IllegalStateException("Gate bridge: "+n);
  ClassWriter w=new ClassWriter(0);c.accept(w);Files.write(p,w.toByteArray());
 }
}
"""
core=root/"base/empire-core.jar"
with tempfile.TemporaryDirectory() as td:
 tmp=Path(td);p=tmp/"GateBridge.java";p.write_text(java)
 with zipfile.ZipFile(core) as z:files={n:z.read(n) for n in z.namelist() if not n.endswith("/")}
 name="com/ashenruins/ArenaTrial.class";target=tmp/"ArenaTrial.class";target.write_bytes(files[name])
 flags=["--add-exports","java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED","--add-exports","java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED"]
 subprocess.run(["javac",*flags,str(p)],check=True);subprocess.run(["java",*flags,"-cp",str(tmp),"GateBridge",str(target)],check=True)
 files[name]=target.read_bytes()
 with zipfile.ZipFile(core,"w",zipfile.ZIP_DEFLATED) as z:
  for n,b in files.items():z.writestr(n,b)
print("Charge and recoverable spear, 3D item/projectile rendering, animated Nether opening.")
