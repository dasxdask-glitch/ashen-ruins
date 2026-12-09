from pathlib import Path
import sys
root=Path(sys.argv[1])
src=root/"src/main/java/com/glar/ironhold"
p=src/"client/SpartanModel.java"
s=p.read_text()
def swap(a,b):
 global s
 assert s.count(a)==1,(a[:120],s.count(a))
 s=s.replace(a,b,1)

swap('PartDefinition body=part(root,"body",0,32,-4.5F,-10,-2.5F,9,10,5,0,12,0);','''PartDefinition body=root.addOrReplaceChild("body",CubeListBuilder.create().texOffs(192,28).addBox(-1,-10,-1,2,10,2).texOffs(204,28).addBox(-3,-8,-2,6,1,4).texOffs(204,28).addBox(-3,-6,-2,6,1,4).texOffs(204,28).addBox(-3,-4,-2,6,1,4).texOffs(228,28).addBox(-3,-2,-1.5F,6,2,3),PartPose.offset(0,12,0));
        if(!armed)body.addOrReplaceChild("tunic",CubeListBuilder.create().texOffs(40,32).addBox(-3.5F,-9,1,7,8,1).texOffs(68,32).addBox(-3.5F,-9,-2,7,3,1),PartPose.ZERO);''')
swap('PartDefinition head=part(body,"head",0,0,-4,-8,-4,8,8,8,0,-10,0);','''PartDefinition head=part(body,"head",192,0,-4,-8,-4,8,6,8,0,-10,0);
        head.addOrReplaceChild("jaw",CubeListBuilder.create().texOffs(192,17).addBox(-3,0,-3,6,2,6),PartPose.offset(0,-2,0));''')
swap('PartDefinition ra=part(body,"right_arm",0,82,-3.3F,-1,-1.8F,3.8F,5.5F,3.6F,-4.7F,-8.5F,0);','PartDefinition ra=part(body,"right_arm",192,44,-1,-1,-1,2,6,2,-4.7F,-8.5F,0);')
swap('PartDefinition la=part(body,"left_arm",0,82,-.5F,-1,-1.8F,3.8F,5.5F,3.6F,4.7F,-8.5F,0);','PartDefinition la=part(body,"left_arm",192,44,-1,-1,-1,2,6,2,4.7F,-8.5F,0);')
swap('PartDefinition rf=part(ra,"forearm",24,82,-2,-.5F,-1.6F,3.6F,5.5F,3.2F,-1.4F,4,0);','PartDefinition rf=part(ra,"forearm",204,44,-1,-.5F,-1,2,5,2,0,4,0);')
swap('PartDefinition lf=part(la,"forearm",24,82,-1.6F,-.5F,-1.6F,3.6F,5.5F,3.2F,1.4F,4,0);','''PartDefinition lf=part(la,"forearm",204,44,-1,-.5F,-1,2,5,2,0,4,0);
        rf.addOrReplaceChild("hand",CubeListBuilder.create().texOffs(216,44).addBox(-1.5F,3.8F,-1.5F,3,3,3),PartPose.ZERO);
        lf.addOrReplaceChild("hand",CubeListBuilder.create().texOffs(216,44).addBox(-1.5F,3.8F,-1.5F,3,3,3),PartPose.ZERO);''')
swap('PartDefinition rl=part(root,"right_leg",0,103,-2,-.3F,-2,4,6.5F,4,-2.4F,12,0);','PartDefinition rl=part(root,"right_leg",192,57,-1,-.3F,-1,2,7,2,-2.4F,12,0);')
swap('PartDefinition ll=part(root,"left_leg",0,103,-2,-.3F,-2,4,6.5F,4,2.4F,12,0);','PartDefinition ll=part(root,"left_leg",192,57,-1,-.3F,-1,2,7,2,2.4F,12,0);')
old='CubeListBuilder.create().texOffs(24,103).addBox(-2,0,-2,4,5.4F,4).texOffs(48,103).addBox(-2.1F,5,-3.1F,4.2F,1.3F,5.1F)'
assert s.count(old)==2
s=s.replace(old,'armed?CubeListBuilder.create().texOffs(24,103).addBox(-1.8F,0,-1.8F,3.6F,5.4F,3.6F).texOffs(48,103).addBox(-2,5,-3,4,1.3F,5):CubeListBuilder.create().texOffs(204,57).addBox(-1,0,-1,2,5.4F,2).texOffs(216,57).addBox(-1.5F,5,-3,3,1.3F,4)')
swap('PartPose.offset(-1,4,-1));','PartPose.offset(0,5.2F,0));')
swap('PartPose.offset(1.7F,2,-2.3F));','PartPose.offset(0,4.5F,-1.9F));')
swap('PartPose.offset(1,4,-1));','PartPose.offset(0,5.2F,0));')
# Center the segmented bow around the actual grip and curve its limbs.
swap('CubeListBuilder.create().texOffs(170,0).addBox(-.5F,-6,-.6F,1,12,1.2F).texOffs(178,0).addBox(-2,-6.5F,-.6F,2,1.5F,1.2F).texOffs(178,5).addBox(-2,5,-.6F,2,1.5F,1.2F).texOffs(185,0).addBox(-2.2F,-5.5F,0,.25F,11,.25F)','CubeListBuilder.create().texOffs(170,0).addBox(-.5F,-5,-.6F,1,10,1.2F).texOffs(178,0).addBox(-2,-6,-.6F,2,1.5F,1.2F).texOffs(178,5).addBox(-2,4.5F,-.6F,2,1.5F,1.2F).texOffs(178,0).addBox(-3,-7,-.6F,2,1.5F,1.2F).texOffs(178,5).addBox(-3,5.5F,-.6F,2,1.5F,1.2F).texOffs(185,0).addBox(-3.2F,-6,0,.3F,12,.3F)')
swap('if(armed){la.xRot=-.45F;lf.xRot=-.35F;ra.xRot=-.16F;rf.xRot=-.25F;}','''if(armed){la.xRot=-.45F+walk*.35F;lf.xRot=-.35F;ra.xRot=-.16F-walk*.65F;rf.xRot=-.25F;spear.xRot=.4F;shield.xRot=.65F;}
        float idle=Mth.sin(age*.12F);body.zRot=walk*.05F;body.y+=Math.abs(Mth.sin(limb*.6662F))*amount*.45F+idle*.08F;
        ra.zRot=.06F+idle*.035F;la.zRot=-.06F-idle*.035F;head.getChild("jaw").xRot=.035F+Math.max(0,idle)*.05F;''')
swap('if(archer&&e instanceof SpartanGuard g&&g.getTarget()!=null){la.xRot=-1.2F;ra.xRot=-1.2F;ra.yRot=-.45F;rf.xRot=-.9F;}','''if(e instanceof SpartanGuard g){
            if(archer){
                bow.yRot=-Mth.PI/2F;bow.xRot=.15F;
                if(g.aiming()){
                    float draw=Mth.clamp(g.drawTicks()/32F,0F,1F),release=g.attackTicks()/12F;
                    la.xRot=-1.35F+head.xRot*.6F;la.yRot=.12F;lf.xRot=-.12F;
                    ra.xRot=-1.15F+head.xRot*.6F;ra.yRot=-.35F-draw*.6F;
                    rf.xRot=-.3F-draw*1.1F;rf.zRot=-draw*.25F;body.yRot=-draw*.18F;
                    if(release>0){rf.xRot=-.7F-release*.65F;ra.zRot=.15F+release*.35F;}
                }
            }else{
                if(g.aiming()){la.xRot=-.78F+walk*.15F;lf.xRot=-.62F;ra.xRot=-.45F-walk*.32F;}
                if(g.attackTicks()>0){
                    float t=1F-g.attackTicks()/16F,strike=Mth.sin(t*Mth.PI);
                    body.yRot=.48F*strike;body.xRot=.18F*strike;ra.xRot=-.35F-1.42F*strike;rf.xRot=-.5F+.45F*strike;
                    spear.xRot=.4F+.8F*strike;la.xRot=-.82F-.22F*strike;lf.xRot=-.5F;
                }
            }
        }''')
swap('case IronGeneral.STRIKE -> {float s=Mth.sin(Mth.clamp(f/24,0,1)*Mth.PI);body.yRot=.8F*s;ra.xRot=-1.5F*s;rf.xRot=-.8F*s;la.xRot=-.8F*s;rl.xRot=-.35F*s;ll.xRot=.45F*s;}','''case IronGeneral.STRIKE -> {float s=Mth.sin(Mth.clamp(f/24,0,1)*Mth.PI);
                body.yRot=.8F*s;body.xRot=.18F*s;rl.xRot=-.35F*s;ll.xRot=.45F*s;
                if(g.hasSpear()){ra.xRot=-.2F-1.5F*s;rf.xRot=-.8F*s;spear.xRot=.4F+.7F*s;la.xRot=-.8F*s;}
                else{la.xRot=-.65F-1.3F*s;lf.xRot=-.5F;shield.xRot=.35F;ra.xRot=-.4F*s;}
                cape.xRot=.2F+.55F*s;
            }''')
swap('case IronGeneral.CHARGE -> {body.yRot=-.8F;body.xRot=-.15F;ra.xRot=-2.6F;ra.zRot=.3F;rf.xRot=-.75F;la.xRot=-.6F;rl.xRot=-.6F;rk.xRot=.9F;ll.xRot=.4F;lk.xRot=.7F;cape.xRot=.75F;}','''case IronGeneral.CHARGE -> {
                float rise=Mth.clamp(f/15F,0F,1F),power=Mth.clamp((f-15)/80F,0F,1F),pulse=Mth.sin(age*.28F)*.04F;
                body.yRot=-.8F*rise;body.xRot=-.15F*rise;
                ra.xRot=-.3F-2.25F*rise;ra.zRot=.3F*rise;rf.xRot=-.35F-.4F*power;
                spear.xRot=.4F+power*.8F;la.xRot=-.6F;rl.xRot=-.6F*rise;rk.xRot=.9F*rise;ll.xRot=.4F*rise;lk.xRot=.7F*rise;cape.xRot=.75F*rise+pulse;
                head.getChild("jaw").xRot=.1F+.22F*power;
            }''')
# Hide the spear for the final shield-only animation, but retain the release pose.
swap('case IronGeneral.LAND -> {body.xRot=.35F;rl.xRot=-.5F;ll.xRot=-.5F;rk.xRot=.9F;lk.xRot=.9F;la.xRot=-.9F;}','''case IronGeneral.LAND -> {float k=1-Mth.clamp(f/24F,0F,1F);body.xRot=.35F*k;rl.xRot=-.5F*k;ll.xRot=-.5F*k;rk.xRot=.9F*k;lk.xRot=.9F*k;la.xRot=-.9F*k;cape.xRot=.2F+.6F*k;}''')
p.write_text(s)

# Custom wearable mesh, using the exact same iron, red crest, skirt and greave atlas as the general.
p=src/"client/GladiatorArmorClient.java"
p.write_text("""package com.glar.ironhold.client;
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
        CubeListBuilder head=CubeListBuilder.create(),body=CubeListBuilder.create(),rightArm=CubeListBuilder.create(),leftArm=CubeListBuilder.create(),rightLeg=CubeListBuilder.create(),leftLeg=CubeListBuilder.create();
        if(slot==EquipmentSlot.HEAD){
            head.texOffs(40,0).addBox(-4.6F,-8.6F,-4.6F,9.2F,4.6F,9.2F)
                .texOffs(40,14).addBox(-4.6F,-4.2F,-4.6F,2,4.8F,9.2F)
                .texOffs(64,14).addBox(2.6F,-4.2F,-4.6F,2,4.8F,9.2F)
                .texOffs(90,0).addBox(-.65F,-4.4F,-5.1F,1.3F,4.5F,.9F)
                .texOffs(0,68).addBox(-1.3F,-11.2F,-4.7F,2.6F,3,9.4F)
                .texOffs(20,68).addBox(-1.3F,-10.3F,4.7F,2.6F,4,1.8F);
        }else if(slot==EquipmentSlot.CHEST){
            body.texOffs(40,32).addBox(-4.3F,.5F,-3,8.6F,8,1.2F)
                .texOffs(68,32).addBox(-4.3F,.5F,1.8F,8.6F,8,1.4F)
                .texOffs(100,0).addBox(-4.3F,1.5F,3.1F,8.6F,10,.7F);
            for(CubeListBuilder a:new CubeListBuilder[]{rightArm,leftArm}){
                a.texOffs(48,82).addBox(-2.4F,6,-2.3F,4.8F,3.8F,4.6F)
                    .texOffs(40,47).addBox(-2.6F,-2,-2.6F,5.2F,2.5F,5.2F);
            }
        }else if(slot==EquipmentSlot.LEGS){
            body.texOffs(0,51).addBox(-4.4F,9,-2.5F,8.8F,2.6F,5);
            for(CubeListBuilder leg:new CubeListBuilder[]{rightLeg,leftLeg}){
                for(int i=0;i<2;i++){
                    float x=-1.9F+i*1.9F;
                    leg.texOffs(0,54).addBox(x,0,-2.5F,1.7F,5,.9F)
                       .texOffs(0,54).addBox(x,0,1.6F,1.7F,5,.9F);
                }
                leg.texOffs(0,54).addBox(-2.4F,0,-1.7F,.8F,5,3.4F);
            }
        }else if(slot==EquipmentSlot.FEET){
            for(CubeListBuilder leg:new CubeListBuilder[]{rightLeg,leftLeg}){
                leg.texOffs(24,103).addBox(-2.25F,5,-2.25F,4.5F,5.5F,4.5F)
                   .texOffs(48,103).addBox(-2.25F,10,-3.2F,4.5F,2.2F,5.5F);
            }
        }
        root.addOrReplaceChild("head",head,PartPose.ZERO);root.addOrReplaceChild("hat",CubeListBuilder.create(),PartPose.ZERO);
        root.addOrReplaceChild("body",body,PartPose.ZERO);root.addOrReplaceChild("right_arm",rightArm,PartPose.offset(-5,2,0));
        root.addOrReplaceChild("left_arm",leftArm,PartPose.offset(5,2,0));root.addOrReplaceChild("right_leg",rightLeg,PartPose.offset(-1.9F,12,0));root.addOrReplaceChild("left_leg",leftLeg,PartPose.offset(1.9F,12,0));
        return new HumanoidArmorModel<>(LayerDefinition.create(mesh,256,128).bakeRoot());
    }
}
""")

p=src/"Ironhold.java";s=p.read_text()
assert s.count('id(key+"_speed"),.05,')==1
p.write_text(s.replace('id(key+"_speed"),.05,','id(key+"_speed"),.02,'))
for p in (root/"build.gradle",root/"src/main/resources/META-INF/neoforge.mods.toml"):
 s=p.read_text();p.write_text(s.replace("4.1.0-rebuild-dev","4.1.1-rebuild-dev"))

# Generate new skull textures on unused sections of the existing atlas, and use that same atlas on wearable armor.
assets=root/"tools/generate_spartan_assets.py"
s=assets.read_text()
s=s.replace('skin=(173,128,92)','skin=(194,190,166)')
mark=' im.save(R/f\\'textures/entity/{name}.png\\')'
# The original generator's local variable 'armed' identifies profession/armor.
addition=""" # All eight roles now have an articulated bone skeleton. Atlas zones are independent of armor.
 for u,v,w,h,z in [(192,0,8,6,8),(192,17,6,2,6),(192,28,2,10,2),(204,28,6,1,4),(228,28,6,2,3),(192,44,2,6,2),(204,44,2,5,2),(216,44,3,3,3),(192,57,2,7,2),(204,57,2,6,2),(216,57,3,2,4)]:
  cube(d,u,v,w,h,z,skin,j*91+u+v)
 d.rectangle((201,10,202,12),fill=(27,25,24,255));d.rectangle((205,10,206,12),fill=(27,25,24,255))
 d.rectangle((203,12,204,13),fill=(70,64,54,255))
 for x in range(198,204,2):d.line((x,23,x,24),fill=(83,75,60,255))
 if not armed:
  cube(d,40,32,7,8,1,cloth,j+73);cube(d,68,32,7,3,1,cloth,j+74)
"""
assert s.count(mark)==1
s=s.replace(mark,addition+mark)
assets.write_text(s)
import subprocess
subprocess.run([sys.executable,str(assets)],check=True)
from shutil import copyfile
a=root/"src/main/resources/assets/glar"
for layer in (1,2):
 copyfile(a/"textures/entity/iron_general.png",a/f"textures/models/armor/gladiator_layer_{layer}.png")
print("4.1.1 skeletal models, synchronized poses, wearable geometry and +2% attack speed per piece applied.")
