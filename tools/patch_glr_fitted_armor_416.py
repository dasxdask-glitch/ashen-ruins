from pathlib import Path
import sys, random, re
from PIL import Image,ImageDraw
root=Path(sys.argv[1]).resolve()
src=root/"src/main/java/com/glar/ironhold"
a=root/"src/main/resources/assets/glar"
# Use the actual Atreyos generator palette. New material path avoids any stale
# texture from the older Gladiator asset or an old resource pack.
gen=(root/"tools/generate_spartan_assets.py").read_text()
def palette(name):
 m=re.search(r"\b"+name+r"=\((\d+),\s*(\d+),\s*(\d+)\)",gen)
 assert m,name
 return tuple(map(int,m.groups()))
steel,light,dark,red,crimson,hide=[palette(n) for n in ("steel","light","dark","red","crimson","hide")]
gold=(171,151,108)
def rgba(c,shade=0):return tuple(max(0,min(255,k+shade)) for k in c)+(255,)
# Native armor-sized cuboid UVs, no reuse of the giant boss's incompatible atlas.
def cube(d,u,v,w,h,z,c,seed):
 rng=random.Random(seed)
 for x0,y0,ww,hh,shade in [(u+z,v,w,z,19),(u+z+w,v,w,z,-8),(u,v+z,z,h,-18),(u+z,v+z,w,h,4),(u+z+w,v+z,z,h,-10),(u+2*z+w,v+z,w,h,-15)]:
  for y in range(y0,y0+hh):
   for x in range(x0,x0+ww):
    d.point((x,y),fill=rgba(c,shade+rng.choice([-4,0,0,3])+(12 if y==y0 else 0)))
out=a/"textures/models/armor"
out.mkdir(parents=True,exist_ok=True)
# Layer 1: fitted open-face helmet, sculpted-looking steel cuirass, vambraces
# and greaves, all at the normal 8/4-pixel humanoid proportions.
im=Image.new("RGBA",(64,64));d=ImageDraw.Draw(im)
cube(d,0,0,8,8,8,steel,4)
# Front is x=8..15, y=8..15. Open face is clear, cheeks are integrated into
# the shell, and the brow has a thin highlight. No beak or protruding visor.
d.rectangle((8,11,15,15),fill=(0,0,0,0))
for xy in [(8,11,9,13),(14,11,15,13),(8,14,8,14),(15,14,15,14)]:
 d.rectangle(xy,fill=rgba(steel))
d.line((8,9,15,9),fill=rgba(light,-12));d.line((9,10,14,10),fill=rgba(dark,12))
d.point((9,11),fill=rgba(light,-18));d.point((14,11),fill=rgba(light,-18))
# Short open side cutouts make a Corinthian outline without a pointed nose.
for x0 in (0,16):
 d.rectangle((x0+2,14,x0+5,15),fill=(0,0,0,0))
 d.line((x0,10,x0+7,10),fill=rgba(dark,12))
d.rectangle((11,0,12,7),fill=rgba(red))
# Exactly one pixel tall crest, confined to helmet top, red matching Atreyos.
cube(d,0,36,1,1,7,crimson,22)
cube(d,16,16,8,12,4,steel,5)
# Front 20..27,20..31: curved breastplate shading and restrained medallion.
for x in range(20,28):
 d.point((x,21),fill=rgba(light,-19))
d.line((20,22,22,23,25,23,27,22),fill=rgba(dark,8))
d.rectangle((23,24,24,25),fill=rgba(gold));d.point((23,24),fill=rgba(light))
d.line((20,27,27,27),fill=rgba(dark,3))
d.rectangle((20,29,27,31),fill=rgba(red,-5));d.line((20,29,27,29),fill=rgba(hide,8))
# Back: small dark crimson mantle panel painted flat, not a cape that clips.
d.rectangle((33,21,38,28),fill=rgba(red))
d.line((33,21,33,28),fill=rgba(gold,-25));d.line((38,21,38,28),fill=rgba(gold,-25))
# Right and mirrored left arms: steel shoulder and bracer separated by cloth.
cube(d,40,16,4,12,4,steel,6)
for x in range(40,56):
 d.rectangle((x,24,x,26),fill=rgba(red,-9))
 d.point((x,23),fill=rgba(dark));d.point((x,27),fill=rgba(light,-24))
# Greaves and boot plates, standard armor leg UV.
cube(d,0,16,4,12,4,steel,7)
for x in range(16):
 d.line((x,20,x,24),fill=(0,0,0,0))
 d.point((x,25),fill=rgba(dark,10));d.point((x,30),fill=rgba(hide,1))
d.line((5,26,5,29),fill=rgba(light,-15))
im.save(out/"gladiator_fitted_layer_1.png")
# Layer 2: leather belt and 4-pixel-long pteruges. Short red plates move with
# each leg, rather than a rigid skirt intersecting the player's knees.
im=Image.new("RGBA",(64,64));d=ImageDraw.Draw(im)
cube(d,16,16,8,12,4,hide,8)
for x in range(16,40):
 d.rectangle((x,20,x,28),fill=(0,0,0,0))
 d.point((x,29),fill=rgba(gold,-22))
 d.point((x,31),fill=rgba(dark))
d.rectangle((23,29,24,30),fill=rgba(gold))
cube(d,0,16,4,12,4,red,9)
for x in range(16):
 d.rectangle((x,24,x,31),fill=(0,0,0,0))
 d.point((x,20),fill=rgba(hide,8))
 if x%2==0:d.line((x,21,x,23),fill=rgba(crimson,-8))
# Dedicated UV for 2x4x1 skirt panel, all 6 faces populated.
cube(d,24,36,2,4,1,red,10)
d.rectangle((25,37,26,37),fill=rgba(gold,-12))
d.rectangle((25,40,26,40),fill=rgba(dark,8))
im.save(out/"gladiator_fitted_layer_2.png")
# Keep old texture names synchronized too, for ordinary armor previews.
for n in (1,2):
 (out/f"gladiator_layer_{n}.png").write_bytes((out/f"gladiator_fitted_layer_{n}.png").read_bytes())

# Draw matching inventory icons from scratch, in a 16px vanilla-style scale.
for name in ("helmet","chestplate","leggings","boots"):
 im=Image.new("RGBA",(16,16));d=ImageDraw.Draw(im)
 if name=="helmet":
  d.polygon([(3,3),(5,2),(10,2),(12,3),(13,6),(13,11),(11,13),(10,9),(5,9),(4,13),(2,11),(2,6)],fill=rgba(steel),outline=rgba(dark))
  d.rectangle((5,7,10,9),fill=(0,0,0,0));d.line((4,5,11,5),fill=rgba(light))
  d.line((6,1,9,1),fill=rgba(crimson));d.line((3,7,3,11),fill=rgba(light,-20));d.line((12,7,12,11),fill=rgba(dark,15))
 elif name=="chestplate":
  d.polygon([(3,2),(6,2),(7,4),(8,4),(9,2),(12,2),(15,6),(12,8),(11,7),(11,14),(4,14),(4,7),(3,8),(0,6)],fill=rgba(steel),outline=rgba(dark))
  d.line((4,5,6,6,9,6,11,5),fill=rgba(light));d.rectangle((7,7,8,8),fill=rgba(gold));d.rectangle((5,12,10,13),fill=rgba(red))
 elif name=="leggings":
  d.rectangle((2,2,13,4),fill=rgba(hide),outline=rgba(dark))
  d.rectangle((7,2,8,3),fill=rgba(gold))
  for x in (2,5,9,12):
   d.rectangle((x,5,x+1,10),fill=rgba(red));d.point((x,5),fill=rgba(light,-24));d.line((x,6,x,9),fill=rgba(crimson))
  for x in (3,10):
   d.rectangle((x,11,x+2,14),fill=rgba(steel),outline=rgba(dark))
 else:
  for x in (2,9):
   d.polygon([(x,2),(x+3,2),(x+3,10),(x+5,12),(x+5,14),(x,14)],fill=rgba(steel),outline=rgba(dark))
   d.line((x+1,3,x+1,9),fill=rgba(light));d.line((x+1,11,x+3,11),fill=rgba(hide))
 im.save(a/f"textures/item/gladiator_{name}.png")

# The wearable mesh uses the normal humanoid joints, independent of Atreyos's
# large articulated skeleton. Slot-specific cubes prevent duplicate surfaces.
(src/"client/GladiatorArmorClient.java").write_text("""package com.glar.ironhold.client;
import com.glar.ironhold.Ironhold;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid="glar",bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class GladiatorArmorClient {
    @SubscribeEvent public static void register(RegisterClientExtensionsEvent e){
        e.registerItem(new IClientItemExtensions(){
            private final java.util.EnumMap<EquipmentSlot,HumanoidModel<LivingEntity>> models=new java.util.EnumMap<>(EquipmentSlot.class);
            @Override public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity,ItemStack stack,EquipmentSlot slot,HumanoidModel<?> original){
                return models.computeIfAbsent(slot,GladiatorArmorClient::build);
            }
        },Ironhold.GLADIATOR.toArray(Item[]::new));
    }
    private static HumanoidModel<LivingEntity> build(EquipmentSlot slot){
        MeshDefinition mesh=new MeshDefinition();PartDefinition root=mesh.getRoot();
        CubeListBuilder head=CubeListBuilder.create(),body=CubeListBuilder.create();
        CubeListBuilder ra=CubeListBuilder.create(),la=CubeListBuilder.create(),rl=CubeListBuilder.create(),ll=CubeListBuilder.create();
        if(slot==EquipmentSlot.HEAD){
            head.texOffs(0,0).addBox(-4,-8,-4,8,8,8,new CubeDeformation(.5F))
                .texOffs(0,36).addBox(-.5F,-9.5F,-3.5F,1F,1F,7F);
        }else if(slot==EquipmentSlot.CHEST){
            body.texOffs(16,16).addBox(-4,0,-2,8,12,4,new CubeDeformation(.65F));
            ra.texOffs(40,16).addBox(-3,-2,-2,4,12,4,new CubeDeformation(.45F));
            la.mirror().texOffs(40,16).addBox(-1,-2,-2,4,12,4,new CubeDeformation(.45F));
        }else if(slot==EquipmentSlot.LEGS){
            body.texOffs(16,16).addBox(-4,0,-2,8,12,4,new CubeDeformation(.35F));
            for(CubeListBuilder leg:new CubeListBuilder[]{rl,ll}){
                leg.texOffs(0,16).addBox(-2,0,-2,4,12,4,new CubeDeformation(.25F));
                // Two slim tabs front/back, within standard armor width.
                for(int i=0;i<2;i++){
                    float x=-2.2F+i*2.15F;
                    leg.texOffs(24,36).addBox(x,0,-2.8F,2F,4F,.55F)
                       .texOffs(24,36).addBox(x,0,2.25F,2F,4F,.55F);
                }
            }
        }else if(slot==EquipmentSlot.FEET){
            rl.texOffs(0,16).addBox(-2,0,-2,4,12,4,new CubeDeformation(.6F));
            ll.mirror().texOffs(0,16).addBox(-2,0,-2,4,12,4,new CubeDeformation(.6F));
        }
        root.addOrReplaceChild("head",head,PartPose.ZERO);
        root.addOrReplaceChild("hat",CubeListBuilder.create(),PartPose.ZERO);
        root.addOrReplaceChild("body",body,PartPose.ZERO);
        root.addOrReplaceChild("right_arm",ra,PartPose.offset(-5,2,0));
        root.addOrReplaceChild("left_arm",la,PartPose.offset(5,2,0));
        root.addOrReplaceChild("right_leg",rl,PartPose.offset(-1.9F,12,0));
        root.addOrReplaceChild("left_leg",ll,PartPose.offset(1.9F,12,0));
        return new HumanoidArmorModel<>(LayerDefinition.create(mesh,64,64).bakeRoot());
    }
}
""")
p=src/"Ironhold.java";s=p.read_text()
old='new ArmorMaterial.Layer(id("gladiator"))'
assert s.count(old)==1
p.write_text(s.replace(old,'new ArmorMaterial.Layer(id("gladiator_fitted"))'))
for n in (1,2):
 im=Image.open(out/f"gladiator_fitted_layer_{n}.png")
 assert im.size==(64,64) and im.mode=="RGBA"
print("Fitted Atreyos-inspired armor: open face, one-pixel crest, thin chest and limb plates, short split skirt. New armor material texture path.")
