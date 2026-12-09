from pathlib import Path
import io,json,sys,urllib.request,zipfile
from PIL import Image,ImageDraw

root=Path(sys.argv[1]).resolve()
src=root/"src/main/java/com/glar/ironhold"
client=src/"client"
a=root/"src/main/resources/assets/glar"
def replace(path,old,new):
 s=path.read_text()
 assert s.count(old)==1,(str(path),old[:100],s.count(old))
 path.write_text(s.replace(old,new,1))
def fetch(url):
 with urllib.request.urlopen(url,timeout=90) as f:return f.read()

# Recolor the game-version-specific textures. Never replace Minecraft's own
# assets: the Gladiator and General's Spear each use their own mod namespace.
manifest=json.loads(fetch("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))
v=json.loads(fetch(next(x["url"] for x in manifest["versions"] if x["id"]=="1.21.1")))
with zipfile.ZipFile(io.BytesIO(fetch(v["downloads"]["client"]["url"]))) as z:
 def asset(name):
  return Image.open(io.BytesIO(z.read("assets/minecraft/textures/"+name+".png"))).convert("RGBA")
 def silver(im):
  im=im.copy();p=im.load()
  for y in range(im.height):
   for x in range(im.width):
    r,g,b,al=p[x,y]
    if al:
     l=.299*r+.587*g+.114*b
     gray=max(77,min(247,round(77+l*1.78)))
     p[x,y]=(gray,min(255,gray+2),min(255,gray+4),al)
  return im
 def cloth(d,box):
  x1,y1,x2,y2=box
  for y in range(y1,y2+1):
   for x in range(x1,x2+1):
    tone=10 if x%3==0 else -8 if x%3==2 else 0
    d.point((x,y),fill=(max(0,141+tone-y%3*3),max(0,38+tone//3),max(0,40+tone//3),255))
 for layer in (1,2):
  base=silver(asset(f"models/armor/netherite_layer_{layer}"))
  assert base.size==(64,32),base.size
  atlas=Image.new("RGBA",(64,64));atlas.paste(base,(0,0))
  d=ImageDraw.Draw(atlas);cloth(d,(0,34,21,45));cloth(d,(24,34,45,46))
  # Narrow silver fasteners along the skirt's upper edge, not extra helmet bulk.
  for x in range(24,46):d.point((x,35),fill=(169,170,170,255))
  atlas.save(a/f"textures/models/armor/gladiator_layer_{layer}.png")
 for part in ("helmet","chestplate","leggings","boots"):
  im=silver(asset("item/netherite_"+part))
  p=im.load()
  if part=="helmet":
   # A tiny, low crimson crest, consistent with the wearable model.
   opaque=[(x,y) for x in range(5,11) for y in range(im.height) if p[x,y][3]]
   if opaque:
    top=min(y for _,y in opaque)
    for x in range(7,9):
     if top>=1:p[x,top-1]=(146,42,42,255)
  if part=="leggings":
   for x in (4,6,9,11):
    for y in range(6,9):
     if p[x,y][3]:p[x,y]=(151-(y-6)*9,43,43,255)
  im.save(a/f"textures/item/gladiator_{part}.png")
 def trident(im,entity=False):
  out=im.copy();p=out.load()
  for y in range(out.height):
   for x in range(out.width):
    r,g,b,al=p[x,y]
    if not al:continue
    light=.299*r+.587*g+.114*b
    c=max(56,min(245,round(light*.86+44)))
    # Restrained crimson grip; no color change to the original geometry.
    red=(entity and x<4 and 17<=y<=20) or (not entity and 6<=x<=8 and 7<=y<=10 and r+g+b>110)
    p[x,y]=(max(95,min(190,c)),34,39,al) if red else (c,min(255,c+2),min(255,c+4),al)
  return out
 trident(asset("item/trident")).save(a/"textures/item/general_spear.png")
 trident(asset("entity/trident"),True).save(a/"textures/entity/general_trident.png")

# Standard vanilla armor mesh and UV layout, with ONLY two small additions:
# a low longitudinal crest and short segmented skirt over the upper legs.
(client/"GladiatorArmorClient.java").write_text("""package com.glar.ironhold.client;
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
        MeshDefinition mesh=HumanoidModel.createMesh(new CubeDeformation(slot==EquipmentSlot.LEGS?.5F:1F),0F);
        PartDefinition root=mesh.getRoot();
        if(slot==EquipmentSlot.HEAD){
            root.getChild("head").addOrReplaceChild("spartan_crest",CubeListBuilder.create()
                .texOffs(0,34).addBox(-1F,-10.25F,-3.5F,2F,1.3F,7F)
                .texOffs(0,34).addBox(-1F,-10F,-4.25F,2F,.95F,.75F),PartPose.ZERO);
        }else if(slot==EquipmentSlot.LEGS){
            for(String limb:new String[]{"right_leg","left_leg"}){
                PartDefinition leg=root.getChild(limb);
                CubeListBuilder panels=CubeListBuilder.create();
                for(int i=0;i<2;i++){
                    float x=-2.15F+i*2.15F;
                    panels.texOffs(24,34).addBox(x,-.1F,-3.05F,1.9F,4.6F,.5F)
                          .texOffs(24,34).addBox(x,-.1F,2.55F,1.9F,4.6F,.5F);
                }
                float side=limb.equals("right_leg")?-3F:2.5F;
                panels.texOffs(24,34).addBox(side,-.1F,-2.35F,.5F,4.4F,4.7F);
                leg.addOrReplaceChild("spartan_skirt",panels,PartPose.ZERO);
            }
        }
        return new HumanoidArmorModel<>(LayerDefinition.create(mesh,64,64).bakeRoot());
    }
}
""")

# A genuine vanilla TridentModel, not custom box geometry or guessed hand angles.
(client/"GeneralTridentClient.java").write_text("""package com.glar.ironhold.client;
import com.glar.ironhold.Ironhold;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.TridentModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid="glar",bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class GeneralTridentClient {
    static final ResourceLocation SKIN=ResourceLocation.fromNamespaceAndPath("glar","textures/entity/general_trident.png");
    @SubscribeEvent public static void setup(FMLClientSetupEvent e){
        e.enqueueWork(()->ItemProperties.register(Ironhold.SPEAR,ResourceLocation.withDefaultNamespace("throwing"),
            (stack,level,user,seed)->user!=null&&user.isUsingItem()&&user.getUseItem()==stack?1F:0F));
    }
    @SubscribeEvent public static void extensions(RegisterClientExtensionsEvent e){
        e.registerItem(new IClientItemExtensions(){
            private BlockEntityWithoutLevelRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer(){
                if(renderer==null)renderer=new Held();
                return renderer;
            }
        },Ironhold.SPEAR);
    }
    private static final class Held extends BlockEntityWithoutLevelRenderer {
        private final TridentModel model=new TridentModel(TridentModel.createLayer().bakeRoot());
        Held(){super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),Minecraft.getInstance().getEntityModels());}
        @Override public void renderByItem(ItemStack stack,ItemDisplayContext context,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
            pose.pushPose();
            pose.scale(1F,-1F,-1F);
            model.renderToBuffer(pose,ItemRenderer.getFoilBufferDirect(buffers,model.renderType(SKIN),false,stack.hasFoil()),light,overlay);
            pose.popPose();
        }
    }
}
""")
# Reuse the stock trident's display transforms in every held perspective, with
# a flat original item icon for GUI/dropped contexts. Use stock throwing transforms
# while the item is charged. The custom renderer retains the alternate texture.
models=a/"models/item"
flat={"parent":"minecraft:item/generated","textures":{"layer0":"glar:item/general_spear"}}
hands=("firstperson_righthand","firstperson_lefthand","thirdperson_righthand","thirdperson_lefthand")
def separate(parent):
 return {"loader":"neoforge:separate_transforms","base":flat,
         "perspectives":{name:{"parent":"minecraft:item/"+parent} for name in hands}}
normal=separate("trident_in_hand")
normal["overrides"]=[{"predicate":{"throwing":1},"model":"glar:item/general_spear_throwing"}]
(models/"general_spear.json").write_text(json.dumps(normal,indent=2))
(models/"general_spear_throwing.json").write_text(json.dumps(separate("trident_throwing"),indent=2))
(a/"textures/item/general_spear_3d.png").unlink(missing_ok=True)

# The flying item renders the same exact vanilla trident mesh and alternate skin.
(client/"SpearRenderer.java").write_text("""package com.glar.ironhold.client;
import com.glar.ironhold.GeneralSpearProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.TridentModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
public final class SpearRenderer extends EntityRenderer<GeneralSpearProjectile>{
    private final TridentModel model=new TridentModel(TridentModel.createLayer().bakeRoot());
    public SpearRenderer(EntityRendererProvider.Context c){super(c);}
    @Override public ResourceLocation getTextureLocation(GeneralSpearProjectile p){return GeneralTridentClient.SKIN;}
    @Override public void render(GeneralSpearProjectile p,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partial,p.yRotO,p.getYRot())-90F));
        pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partial,p.xRotO,p.getXRot())+90F));
        model.renderToBuffer(pose,ItemRenderer.getFoilBufferDirect(buffers,model.renderType(getTextureLocation(p)),false,p.getItem().hasFoil()),light,OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(p,yaw,partial,pose,buffers,light);
    }
}
""")
# Render Atreyos's trident at the animated right-hand joint; do not draw the
# former long single-tip mesh. Preserve all his existing combat poses.
p=client/"SpartanModel.java";t=p.read_text()
assert 'spear.visible=g.hasSpear();' in t
t=t.replace('spear.visible=g.hasSpear();','spear.visible=false;')
t=t.replace('    @Override public ModelPart root(){return root;}','''    public void translateToSpearHand(com.mojang.blaze3d.vertex.PoseStack pose){
        root.translateAndRotate(pose);body.translateAndRotate(pose);
        ra.translateAndRotate(pose);rf.translateAndRotate(pose);spear.translateAndRotate(pose);
    }
    @Override public ModelPart root(){return root;}''')
p.write_text(t)
(client/"GeneralTridentLayer.java").write_text("""package com.glar.ironhold.client;
import com.glar.ironhold.IronGeneral;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.TridentModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Mob;
public final class GeneralTridentLayer<T extends Mob> extends RenderLayer<T,SpartanModel<T>>{
    private final TridentModel trident=new TridentModel(TridentModel.createLayer().bakeRoot());
    public GeneralTridentLayer(RenderLayerParent<T,SpartanModel<T>> parent){super(parent);}
    @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,T e,float limb,float amount,float partial,float age,float yaw,float pitch){
        if(!(e instanceof IronGeneral g)||!g.hasSpear()||e.isInvisible())return;
        pose.pushPose();
        getParentModel().translateToSpearHand(pose);
        pose.translate(0,-14F/16F,0);
        trident.renderToBuffer(pose,buffers.getBuffer(trident.renderType(GeneralTridentClient.SKIN)),light,OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
""")
replace(client/"IronholdClient.java","this.size=size;}","this.size=size;if(general)addLayer(new GeneralTridentLayer<T>(this));}")
print("GLR visuals: silver vanilla-based armor, low crest and short skirt, stock trident model and transforms, custom held/thrown texture.")
