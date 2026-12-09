from pathlib import Path
import sys, json, subprocess, re, urllib.request, zipfile, io, math
from PIL import Image,ImageDraw
root=Path(sys.argv[1]).resolve()
src=root/"src/main/java/com/glar/ironhold"
a=root/"src/main/resources/assets/glar"
d=root/"src/main/resources/data/glar"
def edit(p,old,new):
 s=p.read_text()
 assert old in s,(p.name,old[:120])
 p.write_text(s.replace(old,new,1))
def write(p,s):p.write_text(s)
# Atreyos: 500 HP, normal damage during a challenge, no invulnerability during charge.
p=src/"IronGeneral.java"
s=p.read_text().replace("Attributes.MAX_HEALTH,1000","Attributes.MAX_HEALTH,500").replace("Attributes.ARMOR,22","Attributes.ARMOR,14").replace("Attributes.ARMOR_TOUGHNESS,6","Attributes.ARMOR_TOUGHNESS,4").replace("getHealth()<=500","getHealth()<=250").replace("getHealth()<=100","getHealth()<=50")
start=s.index("    @Override public boolean hurt(");end=s.index("    @Override public void tick()",start)
s=s[:start]+'''    public void beginChallenge(ServerPlayer player){
        active=true;challenger=player.getUUID();home=blockPosition();setTarget(player);
        setHealth(getMaxHealth());bar.addPlayer(player);musicTicks=0;state(IDLE);
        say("You stand before the Iron General.");
    }
    @Override public boolean hurt(DamageSource source,float amount){
        if(!active)return source.getEntity() instanceof Player p&&p.isCreative()&&super.hurt(source,amount);
        return super.hurt(source,amount);
    }
'''+s[end:]
s=s.replace("reset(target instanceof ServerPlayer sp?sp:null);return;","reset(target instanceof ServerPlayer sp?sp:null);discard();return;")
s=s.replace("bar.addPlayer(p);bar.setProgress",'''if(home!=null && (Math.abs(getX()-home.getX()-.5)>8 || Math.abs(getZ()-home.getZ()-.5)>8)){
            teleportTo(home.getX()+.5,home.getY(),home.getZ()+.5);getNavigation().stop();
        }
        bar.addPlayer(p);bar.setProgress''')
s=s.replace("if(distanceTo(p)>3.4)getNavigation().moveTo(p,1);","if(distanceTo(p)>3.4){if(home==null||Math.abs(p.getX()-home.getX()-.5)<8&&Math.abs(p.getZ()-home.getZ()-.5)<8)getNavigation().moveTo(p,1);}")
p.write_text(s)

# Arena marked using a vanilla invisible marker, rotation independent.
write(src/"ArenaChallenge.java",'''package com.glar.ironhold;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
@EventBusSubscriber(modid="glar")
public final class ArenaChallenge {
    private static boolean arena(Marker m){return m.getTags().contains("glar.ironhold_arena");}
    @SubscribeEvent public static void challenge(PlayerInteractEvent.RightClickBlock e){
        if(e.getHand()!=InteractionHand.MAIN_HAND||!(e.getLevel() instanceof ServerLevel l)||!(e.getEntity() instanceof ServerPlayer p))return;
        if(!l.getBlockState(e.getPos()).is(Blocks.LODESTONE)||Admission.site(l,e.getPos())==null)return;
        var markers=l.getEntitiesOfClass(Marker.class,new AABB(e.getPos()).inflate(13,5,13),ArenaChallenge::arena);
        if(markers.isEmpty())return;
        e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
        if(!Admission.permittedAt(p,l,e.getPos())){p.displayClientMessage(Component.literal("Finish the gatekeeper's quests first."),false);return;}
        Marker m=markers.getFirst();
        if(!l.getEntitiesOfClass(IronGeneral.class,m.getBoundingBox().inflate(20,12,20),IronGeneral::isAlive).isEmpty()){
            p.displayClientMessage(Component.literal("Atreyos is already fighting."),false);return;
        }
        if(!p.isShiftKeyDown()){p.displayClientMessage(Component.literal("Crouch and interact with the challenge pedestal to summon Atreyos."),false);return;}
        IronGeneral g=Ironhold.GENERAL.create(l);
        if(g==null)return;
        g.moveTo(m.getX(),m.getY(),m.getZ(),0,0);
        if(l.addFreshEntity(g)){g.beginChallenge(p);p.displayClientMessage(Component.literal("The Iron General accepts your challenge."),false);}
    }
    @SubscribeEvent public static void keepArenaClear(EntityTickEvent.Post e){
        if(!(e.getEntity() instanceof Mob mob)||!(mob instanceof SpartanGuard||mob instanceof SpartanCitizen)||!(mob.level() instanceof ServerLevel l)||mob.tickCount%20!=0)return;
        for(Marker m:l.getEntitiesOfClass(Marker.class,mob.getBoundingBox().inflate(11,5,11),ArenaChallenge::arena)){
            double dx=mob.getX()-m.getX(),dz=mob.getZ()-m.getZ();
            if(Math.abs(dx)>8.5||Math.abs(dz)>8.5)continue;
            double[][] exits={{m.getX()-10,m.getZ()},{m.getX()+10,m.getZ()},{m.getX(),m.getZ()-11},{m.getX(),m.getZ()+11}};
            java.util.Arrays.sort(exits,java.util.Comparator.comparingDouble(v->Math.pow(v[0]-mob.getX(),2)+Math.pow(v[1]-mob.getZ(),2)));
            for(double[] pos:exits){
                BlockPos bp=BlockPos.containing(pos[0],m.getY(),pos[1]);
                if(l.getBlockState(bp).isAir()&&l.getBlockState(bp.above()).isAir()&&l.getBlockState(bp.below()).isSolid()){
                    mob.getNavigation().stop();mob.teleportTo(pos[0],m.getY(),pos[1]);break;
                }
            }
        }
    }
}
''')
# Gradual Ironhold gate opening/closing, retaining its original permission checks.
p=src/"SpartanCitizen.java";s=p.read_text()
s=s.replace("private int gateTicks;","private int gateTicks; private int gateRows;")
s=s.replace("private void openGate(){setGate(true);gateTicks=200;}","private void openGate(){gateTicks=200;}")
st=s.index("    private void setGate(");en=s.index("    @Override public void addAdditionalSaveData",st)
s=s[:st]+'''    private void updateGate(){
        if(!(level() instanceof ServerLevel l)||!gatekeeper()||tickCount%4!=0)return;
        java.util.ArrayList<BlockPos> gates=new java.util.ArrayList<>();
        int bottom=Integer.MAX_VALUE;
        for(BlockPos q:BlockPos.betweenClosed(blockPosition().offset(-7,-3,-7),blockPosition().offset(7,8,7))){
            if(l.getBlockState(q).is(Ironhold.GATE)){gates.add(q.immutable());bottom=Math.min(bottom,q.getY());}
        }
        if(gates.isEmpty())return;
        int target=gateTicks>0?6:0;
        if(gateRows<target)gateRows++;else if(gateRows>target)gateRows--;
        for(BlockPos q:gates){
            var state=l.getBlockState(q);boolean open=q.getY()-bottom<gateRows;
            if(state.getValue(IronholdGate.OPEN)!=open){
                if(!open&&!l.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,new AABB(q)).isEmpty())continue;
                l.setBlock(q,state.setValue(IronholdGate.OPEN,open),3);
            }
        }
    }
    @Override public void tick(){
        super.tick();
        if(level() instanceof ServerLevel l&&gatekeeper()){
            var site=Admission.site(l,blockPosition());
            boolean allow=site!=null&&l.getEntitiesOfClass(Player.class,getBoundingBox().inflate(8,3,8)).stream().anyMatch(p->!Faction.hostile(this,p)&&Admission.authorized(p,l,site));
            if(allow)gateTicks=100;else if(gateTicks>0)gateTicks--;
            updateGate();
        }
    }
'''+s[en:]
s=s.replace('n.putInt("GateTicks",gateTicks);','n.putInt("GateTicks",gateTicks);n.putInt("GateRows",gateRows);').replace('gateTicks=n.getInt("GateTicks");','gateTicks=n.getInt("GateTicks");gateRows=n.getInt("GateRows");')
p.write_text(s)

# Village template generator: solid contained fountain, unobstructed door steps,
# functional stalls, grass, separate arena and no pre-spawned general.
p=root/"tools/generate_ironhold.py";s=p.read_text()
s=s.replace("fill(4,2,4,60,2,60,'coarse_dirt')","fill(4,2,4,60,2,60,'grass_block')")
s=s.replace("size=(65,19,65)","size=(65,32,65)").replace("0<=y<19","0<=y<32").replace("fill(0,0,0,64,18,64,'air')","fill(0,0,0,64,31,64,'air')").replace("65*19*65","65*32*65")
s=s.replace("b(mid,3,z-1,'stone_brick_slab',type='bottom',waterlogged='false')","b(mid,3,z-1,'air')")
s=s.replace("b(x+1,3,z+2,'spruce_stairs',facing='east',half='bottom',shape='straight',waterlogged='false')","b(x+1,3,z+2,'spruce_stairs',facing='west',half='bottom',shape='straight',waterlogged='false')")
s=s.replace("b(x+2,3,z+2,'spruce_fence',north='false',south='false',east='false',west='false',waterlogged='false');b(x+2,4,z+2,'spruce_pressure_plate',powered='false')","b(x+2,3,z+2,'spruce_stairs',facing='east',half='top',shape='straight',waterlogged='false')")
# Markets relocated so their supports and roofs do not intersect houses/farms.
i=s.index("# Marketplace stalls");j=s.index("# Small plaza fountain",i)
s=s[:i]+'''# Two compact market stalls, with work counters under striped canopies.
for x in (24,37):
 for xx in (x,x+3):
  for zz in (16,20):fill(xx,3,zz,xx,5,zz,'spruce_fence',north='false',south='false',east='false',west='false',waterlogged='false')
 for xx in range(x,x+4):
  for zz in range(16,21):b(xx,6,zz,'red_wool' if xx%2 else 'white_wool')
 for xx in range(x+1,x+3):
  b(xx,3,20,'barrel',facing='up',open='false')
  b(xx,4,20,'spruce_slab',type='bottom',waterlogged='false')
 npc('spartan_merchant',x+1,3,19)
for x in range(24,28):
 for z in range(22,27):
  b(x,2,z,'farmland',moisture='7');b(x,3,z,'wheat',age=str(rng.randint(4,7)))
for z in range(22,27):b(25,2,z,'water',level='0');b(25,3,z,'air')
npc('spartan_farmer',28,3,24);npc('spartan_blacksmith',19,3,25)
'''+s[j:]
i=s.index("# Small plaza fountain");j=s.index("# Open arena",i)
s=s[:i]+'''# Raised basin: full solid walls at and above pool level, no waterlogged slabs.
fill(29,2,28,35,2,34,'polished_andesite')
fill(29,3,28,35,3,34,'stone_bricks')
fill(30,3,29,34,3,33,'water',level='0')
for x in range(29,36):
 for z in range(28,35):
  if x in (29,35) or z in (28,34):b(x,4,z,'stone_brick_slab',type='bottom',waterlogged='false')
b(32,3,31,'chiseled_stone_bricks');b(32,4,31,'polished_andesite')
b(32,5,31,'chiseled_stone_bricks');b(32,6,31,'water',level='0')
# Keep the upper source in a full solid 3x3 decorative bowl, with one controlled
# opening into the lower pool (maximum water travel stays within the 7x7 basin).
for x,z in [(31,31),(33,31),(32,30),(32,32)]:b(x,6,z,'stone_bricks')
'''+s[j:]
i=s.index("# Open arena");j=s.index("# Different residents",i)
s=s[:i]+'''# Dedicated 18x19 arena, one entrance, no garrison or civilian spawns.
fill(24,2,40,41,2,58,'smooth_stone')
for x in range(24,42):
 for z in (40,58):
  if z==40 and 30<=x<=34:continue
  fill(x,3,z,x,6,z,'stone_bricks')
  b(x,7,z,'stone_brick_slab',type='bottom',waterlogged='false')
for z in range(41,58):
 for x in (24,41):
  fill(x,3,z,x,6,z,'stone_bricks');b(x,7,z,'stone_brick_slab',type='bottom',waterlogged='false')
for x in (24,28,37,41):
 fill(x,7,58,x,10,58,'quartz_pillar',axis='y')
fill(24,11,58,41,11,58,'smooth_quartz')
b(32,3,38,'lodestone')
E.append({'pos':t(9,(6,[32.5,3.,49.5])),'blockPos':t(9,(3,[32,3,49])),'nbt':t(10,{'id':t(8,'minecraft:marker'),'Tags':t(9,(8,['glar.ironhold_arena']))})})
'''+s[j:]
s=s.replace("(28,54),(37,54),","")
# Generate after vegetation so the fully specified air volume clears trees inside.
s=s.replace("'step':'surface_structures'","'step':'top_layer_modification'")
p.write_text(s);subprocess.run([sys.executable,str(p)],check=True)

# Standard vanilla skeleton geometry for ordinary NPCs. Real equipment uses hand layers.
p=src/"client/IronholdClient.java";s=p.read_text()
s=s.replace("import net.minecraft.client.model.geom.ModelLayerLocation;","import net.minecraft.client.model.geom.ModelLayerLocation;\nimport net.minecraft.client.model.geom.ModelLayers;\nimport net.minecraft.client.model.HumanoidModel;\nimport net.minecraft.client.model.SkeletonModel;\nimport net.minecraft.client.renderer.entity.layers.ItemInHandLayer;\nimport net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;\nimport net.minecraft.client.model.geom.ModelPart;\nimport net.minecraft.world.item.Items;\nimport net.minecraft.util.Mth;")
# Replace all non-general and non-imperial-merchant registration lines.
for field,typ,skin in [("GUARD","SpartanGuard","guard"),("ARCHER","SpartanGuard","archer"),("CITIZEN","SpartanCitizen","citizen"),("MERCHANT","SpartanCitizen","merchant"),("SMITH","SpartanCitizen","blacksmith"),("FARMER","SpartanCitizen","farmer"),("GATEKEEPER","SpartanCitizen","gatekeeper")]:
 pattern=r'        e\.registerEntityRenderer\(Ironhold\.'+field+r',[^\n]+\);'
 s,n=re.subn(pattern,f'        e.registerEntityRenderer(Ironhold.{field},c->new VanillaSkeletonRenderer<{typ}>(c,"{skin}"));',s);assert n==1,field
s=s.replace("e.registerEntityRenderer(Ironhold.SPEAR_PROJECTILE,ThrownItemRenderer::new);","e.registerEntityRenderer(Ironhold.SPEAR_PROJECTILE,SpearRenderer::new);")
s=s.replace("    private static final class Renderer",'''    private static final class VanillaSkeletonRenderer<T extends Mob> extends MobRenderer<T,HumanoidModel<T>>{
        private final ResourceLocation texture;
        VanillaSkeletonRenderer(EntityRendererProvider.Context c,String skin){
            super(c,new VanillaSkeletonPose<T>(SkeletonModel.createBodyLayer().bakeRoot()),.4F);
            texture=id("textures/entity/vanilla_"+skin+".png");
            addLayer(new ItemInHandLayer<>(this,c.getItemInHandRenderer()));
            addLayer(new HumanoidArmorLayer<>(this,new HumanoidModel<T>(c.bakeLayer(ModelLayers.SKELETON_INNER_ARMOR)),new HumanoidModel<T>(c.bakeLayer(ModelLayers.SKELETON_OUTER_ARMOR)),c.getModelManager()));
        }
        @Override public ResourceLocation getTextureLocation(T e){return texture;}
    }
    private static final class VanillaSkeletonPose<T extends Mob> extends HumanoidModel<T>{
        VanillaSkeletonPose(ModelPart root){super(root);}
        @Override public void setupAnim(T e,float limb,float amount,float age,float yaw,float pitch){
            super.setupAnim(e,limb,amount,age,yaw,pitch);
            if(e instanceof SpartanGuard g){
                if(g.archer()&&g.aiming()){
                    rightArm.xRot=-1.57F+head.xRot;leftArm.xRot=-1.57F+head.xRot;
                    rightArm.yRot=head.yRot-.10F;leftArm.yRot=head.yRot+.4F;
                }else if(!g.archer()){
                    rightArm.zRot=.13F;rightArm.xRot=-.15F+rightArm.xRot*.35F;
                    if(g.attackTicks()>0)rightArm.xRot=-.15F-1.6F*Mth.sin((1F-g.attackTicks()/16F)*Mth.PI);
                    leftArm.xRot=-.45F+leftArm.xRot*.3F;
                }
            }
        }
        @Override public void translateToHand(net.minecraft.world.entity.HumanoidArm arm,PoseStack stack){
            ModelPart part=arm==net.minecraft.world.entity.HumanoidArm.RIGHT?rightArm:leftArm;
            float old=part.x;part.x+=arm==net.minecraft.world.entity.HumanoidArm.RIGHT?1F:-1F;part.translateAndRotate(stack);part.x=old;
        }
    }
    private static final class Renderer''')
p.write_text(s)
# Equip guards with actual items for standard held-item rendering.
p=src/"SpartanGuard.java";s=p.read_text()
s=s.replace("if(!level().isClientSide){\n            if(getTarget()",'''if(!level().isClientSide){
            if(getMainHandItem().isEmpty()){
                setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(archer()?Items.BOW:Ironhold.SPEAR));
                setDropChance(EquipmentSlot.MAINHAND,0F);
                if(!archer()){setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));setDropChance(EquipmentSlot.OFFHAND,0F);}
                if(Ironhold.GLADIATOR.size()==4){
                    EquipmentSlot[] slots={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
                    for(int i=0;i<4;i++){setItemSlot(slots[i],new ItemStack(Ironhold.GLADIATOR.get(i)));setDropChance(slots[i],0F);}
                }
            }
            if(getTarget()''')
p.write_text(s)
# Fix general's spear alignment relative to hand; do not let the idle animation
# rotate the tall shaft into his head.
p=src/"client/SpartanModel.java";s=p.read_text()
s=s.replace('PartPose.offset(0,5.2F,0));','PartPose.offset(-1.7F,5.2F,0));',1)
s=s.replace("spear.xRot=.4F;shield.xRot=.65F;","spear.xRot=-ra.xRot-rf.xRot;ra.zRot=.20F;shield.xRot=.65F;")
s=s.replace("ra.zRot=.06F+idle*.035F","ra.zRot=.20F+idle*.035F")
p.write_text(s)
# Disable the custom wearable geometry; recolor the existing user-provided
# Netherite-style Molten texture assets into a simple iron palette.
(src/"client/GladiatorArmorClient.java").unlink(missing_ok=True)
for layer in (1,2):
 im=Image.open(a/f"textures/models/armor/molten_recolor_layer_{layer}.png").convert("RGBA")
 # silver highlights and iron shadows preserve the original vanilla UV layout.
 pix=im.load()
 for y in range(im.height):
  for x in range(im.width):
   r,g,b,al=pix[x,y]
   if al:
    v=round(96+max(r,g,b)*.56)
    pix[x,y]=(min(255,v+3),min(255,v+5),min(255,v+6),al)
 # tiny helmet brow and belt accent only where existing opaque pixels occur.
 for x in range(11,15):
  y=10 if layer==1 else 21
  if x<im.width and y<im.height and pix[x,y][3]:pix[x,y]=(137,38,38,255)
 im.save(a/f"textures/models/armor/gladiator_layer_{layer}.png")
for name in ("helmet","chestplate","leggings","boots"):
 im=Image.open(a/f"textures/item/molten_{name}.png").convert("RGBA");pix=im.load()
 for y in range(im.height):
  for x in range(im.width):
   r,g,b,al=pix[x,y]
   if al:
    v=round(96+max(r,g,b)*.56);pix[x,y]=(min(255,v+3),min(255,v+5),min(255,v+6),al)
 if name in ("helmet","leggings"):
  for x in (7,8):
   y=3 if name=="helmet" else 4
   if pix[x,y][3]:pix[x,y]=(150,42,38,255)
 im.save(a/f"textures/item/gladiator_{name}.png")
# Vanilla skeleton UV: obtain the official asset from the exact game version
# then make subtle profession color accents on separate mod textures.
def fetch(url):
 with urllib.request.urlopen(url,timeout=60) as f:return f.read()
manifest=json.loads(fetch("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))
v=json.loads(fetch(next(x["url"] for x in manifest["versions"] if x["id"]=="1.21.1")))
with zipfile.ZipFile(io.BytesIO(fetch(v["downloads"]["client"]["url"]))) as z:
 sk=Image.open(io.BytesIO(z.read("assets/minecraft/textures/entity/skeleton/skeleton.png"))).convert("RGBA")
 # Use exact vanilla Netherite armor UV maps; the custom iron palette remains.
 for layer in (1,2):
  im=Image.open(io.BytesIO(z.read(f"assets/minecraft/textures/models/armor/netherite_layer_{layer}.png"))).convert("RGBA");pix=im.load()
  for y in range(im.height):
   for x in range(im.width):
    r,g,b,al=pix[x,y]
    if al:
     value=min(244,max(73,round(75+(r+g+b)/3*1.72)))
     pix[x,y]=(value,min(255,value+2),min(255,value+4),al)
  for x in (11,12,13):
   y=10 if layer==1 else 21
   if pix[x,y][3]:pix[x,y]=(143,40,38,255)
  im.save(a/f"textures/models/armor/gladiator_layer_{layer}.png")
for name,c in {"guard":None,"archer":None,"citizen":(178,165,127),"merchant":(65,90,127),"blacksmith":(82,74,63),"farmer":(92,118,76),"gatekeeper":(124,48,42)}.items():
 im=sk.copy()
 if c:
  dd=ImageDraw.Draw(im)
  # Torso-only narrow sash; leave skull and limbs vanilla.
  for i in range(7):
   x=20+i;y=20+i//2
   if x<im.width and y<im.height:dd.point((x,y),fill=(*c,255))
 im.save(a/f"textures/entity/vanilla_{name}.png")
print("4.1.3: boss challenge, 500 HP, village and gate corrections, skeleton geometry, simpler armor.")
