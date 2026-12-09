from pathlib import Path
import sys,subprocess,re
from PIL import Image,ImageDraw
root=Path(sys.argv[1]).resolve();s=root/"src/main/java/com/glar/ironhold";c=s/"client";a=root/"src/main/resources/assets/glar"
# Improve entrance generation: clear walking route, no floating awning.
p=root/"tools/generate_ironhold.py";t=p.read_text()
i=t.index(" # Entry step, small flower planters, and awning.");j=t.index(" b(end-1,3,back-1,'barrel'",i)
t=t[:i]+''' # Recessed-looking timber doorway and stone threshold, all on the same floor.
 for xx in range(mid-1,mid+2):
  b(xx,2,z-1,'stone_bricks')
 b(mid,3,z-1,'air');b(mid,4,z-1,'air')
 for xx in (mid-1,mid+1):
  for yy in (3,4,5):b(xx,yy,z,'stripped_spruce_log',axis='y')
 fill(mid-1,6,z,mid+1,6,z,'stripped_spruce_log',axis='x')
 # Roof overhang rests on brackets beside the door, not on obstructing pillars.
 for xx in range(mid-2,mid+3):
  b(xx,6,z-1,'spruce_stairs',facing='north',half='top',shape='straight',waterlogged='false')
 for xx in (mid-2,mid+2):
  b(xx,5,z-1,'spruce_stairs',facing='south',half='top',shape='straight',waterlogged='false')
 b(mid-2,4,z-1,'lantern',hanging='true',waterlogged='false')
 b(mid+2,4,z-1,'lantern',hanging='true',waterlogged='false')
'''+t[j:]
p.write_text(t);subprocess.run([sys.executable,str(p)],check=True)
# Spear: same trident transforms, single pointed geometry shared by all renderers.
(c/"SpearGeometry.java").write_text("""package com.glar.ironhold.client;
import net.minecraft.client.model.TridentModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
public final class SpearGeometry {
    private SpearGeometry(){}
    public static TridentModel create(){
        MeshDefinition mesh=new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("pole",CubeListBuilder.create()
            .texOffs(0,0).addBox(-.5F,2F,-.5F,1F,25F,1F)
            .texOffs(6,0).addBox(-.65F,12F,-.65F,1.3F,6F,1.3F)
            .texOffs(12,0).addBox(-.7F,25F,-.7F,1.4F,2F,1.4F)
            .texOffs(18,0).addBox(-.75F,0F,-.75F,1.5F,2.5F,1.5F)
            .texOffs(0,32).addBox(-1.35F,-3F,-.5F,2.7F,3F,1F)
            .texOffs(10,32).addBox(-.9F,-4.5F,-.5F,1.8F,1.5F,1F)
            .texOffs(18,32).addBox(-.4F,-5.7F,-.5F,.8F,1.2F,1F),PartPose.ZERO);
        return new TridentModel(LayerDefinition.create(mesh,32,64).bakeRoot());
    }
}
""")
for name in ("GeneralTridentClient.java","SpearRenderer.java","GeneralTridentLayer.java"):
 p=c/name;t=p.read_text();old="new TridentModel(TridentModel.createLayer().bakeRoot())";assert t.count(old)==1,name
 t=t.replace(old,"SpearGeometry.create()").replace("textures/entity/general_trident.png","textures/entity/general_spear_forged.png")
 if name=="GeneralTridentLayer.java":
  t=t.replace("pose.translate(0,-14F/16F,0);","pose.translate(0,-15F/16F,0);")
 p.write_text(t)
im=Image.new("RGBA",(32,64));d=ImageDraw.Draw(im)
for x0,x1,y0,y1,col in [(0,5,0,29,(92,66,45)),(6,11,0,10,(133,38,40)),(12,17,0,6,(104,112,118)),(18,25,0,7,(174,145,82)),(0,9,32,40,(191,198,202)),(10,17,32,38,(215,221,223)),(18,23,32,37,(234,238,238))]:
 d.rectangle((x0,y0,x1,y1),fill=(*col,255))
 for x in range(x0,x1+1):
  shade=18 if x%3==0 else -15 if x%3==2 else 0
  d.line((x,y0,x,y1),fill=tuple(max(0,min(255,k+shade)) for k in col)+(255,))
im.save(a/"textures/entity/general_spear_forged.png")
im=Image.new("RGBA",(16,16));d=ImageDraw.Draw(im)
d.line((2,14,12,4),fill=(59,46,35,255),width=2);d.line((2,13,11,4),fill=(132,103,71,255))
d.line((6,10,8,8),fill=(149,43,43,255),width=2)
d.polygon([(9,5),(12,1),(15,0),(14,3),(10,7)],fill=(190,198,203,255),outline=(101,115,123,255))
d.line((10,5,14,1),fill=(239,242,242,255));im.save(a/"textures/item/general_spear.png")
p=s/"GeneralSpearItem.java";t=p.read_text()
for old,new in [("ItemStack thrown=stack.copyWithCount(1);thrown.setDamageValue(thrown.getDamageValue()+1);","ItemStack thrown=stack.copyWithCount(1);"),("shot.setRecoverable(!p.isCreative());","shot.setRecoverable(false);"),("if(!p.isCreative())stack.shrink(1);","p.getCooldowns().addCooldown(this,40);"),("if(stack.getDamageValue()>=stack.getMaxDamage()-1)return InteractionResultHolder.fail(stack);","if(p.getCooldowns().isOnCooldown(this))return InteractionResultHolder.fail(stack);")]:
 assert old in t,old;t=t.replace(old,new)
p.write_text(t)
p=s/"GeneralSpearProjectile.java";t=p.read_text()
old="private void finish(){if(recoverable&&!charged)spawnAtLocation(getItem().copy());discard();}"
assert old in t;t=t.replace(old,"private void finish(){discard();}")
p.write_text(t)
# NPC outfits: use a humanoid-sized overlay mesh with complete clothing UV maps;
# guards retain their own armor. No change to underlying skeleton geometry.
p=c/"IronholdClient.java";t=p.read_text()
old='            addLayer(new ItemInHandLayer<>(this,c.getItemInHandRenderer()));'
assert old in t
t=t.replace(old,old+'''
            if(!skin.equals("guard")&&!skin.equals("archer"))
                addLayer(new CivilianClothingLayer<T>(this,skin));''')
p.write_text(t)
(c/"CivilianClothingLayer.java").write_text("""package com.glar.ironhold.client;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
public final class CivilianClothingLayer<T extends Mob> extends RenderLayer<T,HumanoidModel<T>> {
    private final HumanoidModel<T> clothes;
    private final ResourceLocation texture;
    public CivilianClothingLayer(RenderLayerParent<T,HumanoidModel<T>> p,String role){
        super(p);texture=ResourceLocation.fromNamespaceAndPath("glar","textures/entity/clothes_"+role+".png");
        clothes=new HumanoidModel<>(LayerDefinition.create(HumanoidModel.createMesh(new CubeDeformation(-.15F),0F),64,32).bakeRoot());
    }
    @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,T e,float limb,float amount,float partial,float age,float yaw,float pitch){
        if(e.isInvisible())return;
        getParentModel().copyPropertiesTo(clothes);clothes.setAllVisible(true);clothes.head.visible=false;clothes.hat.visible=false;
        clothes.renderToBuffer(pose,buffers.getBuffer(clothes.renderType(texture)),light,OverlayTexture.NO_OVERLAY);
    }
}
""")
def box(d,u,v,w,h,z,col):
 for x,y,ww,hh,shade in [(u+z,v,w,z,12),(u+z+w,v,w,z,-8),(u,v+z,z,h,-18),(u+z,v+z,w,h,4),(u+z+w,v+z,z,h,-10),(u+2*z+w,v+z,w,h,-15)]:
  for yy in range(y,y+hh):
   for xx in range(x,x+ww):
    d.point((xx,yy),fill=tuple(max(0,min(255,k+shade+(3 if (xx+yy)%2==0 else -3))) for k in col)+(255,))
for role,col,trim in [("citizen",(168,143,109),(90,72,48)),("farmer",(92,121,73),(173,138,76)),("blacksmith",(66,69,72),(120,77,50)),("merchant",(62,75,126),(197,163,76)),("gatekeeper",(137,40,44),(184,176,145))]:
 im=Image.new("RGBA",(64,32));d=ImageDraw.Draw(im)
 box(d,16,16,8,12,4,col);box(d,40,16,4,12,4,col);box(d,0,16,4,12,4,(75,61,49))
 for x in range(16,40):
  d.line((x,29,x,30),fill=(*trim,255))
 for x in range(40,56):
  d.rectangle((x,27,x,31),fill=(0,0,0,0))
 if role=="blacksmith":d.rectangle((21,22,26,29),fill=(97,60,37,255))
 elif role=="merchant":
  d.line((20,20,27,27),fill=(*trim,255),width=2)
 elif role=="farmer":d.rectangle((22,25,25,27),fill=(*trim,255))
 im.save(a/f"textures/entity/clothes_{role}.png")
print("New entrances, actual single-point spear, non-consuming throws, full profession clothing overlays.")
