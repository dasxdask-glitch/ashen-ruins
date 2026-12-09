from pathlib import Path
import sys,re,json,io,zipfile,urllib.request,subprocess
from PIL import Image,ImageDraw
root=Path(sys.argv[1]).resolve();s=root/"src/main/java/com/glar/ironhold";c=s/"client";a=root/"src/main/resources/assets/glar"
(s/"SpearStreak.java").write_text("""package com.glar.ironhold;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
public final class SpearStreak {
    private static final String KEY="glar.SpearStreak";
    private static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}
    private static CompoundTag data(ServerPlayer p){CompoundTag t=p.getPersistentData();if(!t.contains(KEY))t.put(KEY,new CompoundTag());return t.getCompound(KEY);}
    private static void say(ServerPlayer p,String msg,ChatFormatting color){p.displayClientMessage(Component.literal(msg).withStyle(color),true);}
    private static void miss(ServerPlayer p,CompoundTag d){d.remove("Pending");d.putInt("Hits",0);d.putLong("LockedUntil",now(p)+600);p.getCooldowns().addCooldown(Ironhold.SPEAR,40);say(p,"Relentless Precision: streak broken — 30s lockout",ChatFormatting.RED);}
    public static boolean canThrow(ServerPlayer p){CompoundTag d=data(p);if(d.contains("Pending")&&now(p)>=d.getLong("Expires"))miss(p,d);return !d.contains("Pending")&&!p.getCooldowns().isOnCooldown(Ironhold.SPEAR);}
    public static void launched(ServerPlayer p,GeneralSpearProjectile shot){CompoundTag d=data(p);if(now(p)<d.getLong("LockedUntil")){p.getCooldowns().addCooldown(Ironhold.SPEAR,40);return;}d.putString("Pending",shot.getUUID().toString());d.putLong("Expires",now(p)+120);p.getCooldowns().addCooldown(Ironhold.SPEAR,120);}
    public static boolean enemy(ServerPlayer p,Entity e){return e instanceof Enemy||e instanceof IronGeneral||e instanceof Mob m&&m.getTarget()==p;}
    public static void resolved(ServerPlayer p,GeneralSpearProjectile shot,boolean hit){CompoundTag d=data(p);if(!d.getString("Pending").equals(shot.getUUID().toString()))return;if(!hit||now(p)>=d.getLong("Expires")){miss(p,d);return;}d.remove("Pending");int n=Math.min(5,d.getInt("Hits")+1);d.putInt("Hits",n);int cd=40-6*n;p.getCooldowns().addCooldown(Ironhold.SPEAR,cd);say(p,"Relentless Precision "+n+"/5 — "+cd/20.0+"s",ChatFormatting.AQUA);}
}
""")
(s/"GeneralSpearItem.java").write_text("""package com.glar.ironhold;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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
        if(p instanceof ServerPlayer sp&&!SpearStreak.canThrow(sp)||p.getCooldowns().isOnCooldown(this))return InteractionResultHolder.fail(stack);
        p.startUsingItem(hand);return InteractionResultHolder.consume(stack);
    }
    @Override public void releaseUsing(ItemStack stack,Level l,LivingEntity entity,int remaining){
        if(!(entity instanceof ServerPlayer p)||getUseDuration(stack,entity)-remaining<10||l.isClientSide||!SpearStreak.canThrow(p))return;
        GeneralSpearProjectile shot=new GeneralSpearProjectile(Ironhold.SPEAR_PROJECTILE,l);
        shot.setOwner(p);shot.setPos(p.getX(),p.getEyeY()-.15,p.getZ());shot.setItem(stack.copyWithCount(1));shot.setRecoverable(false);
        shot.shootFromRotation(p,p.getXRot(),p.getYRot(),0,1.7F,1F);
        if(l.addFreshEntity(shot)){SpearStreak.launched(p,shot);p.playSound(SoundEvents.TRIDENT_THROW.value(),1F,1F);}
    }
    @Override public void appendHoverText(ItemStack stack,Item.TooltipContext context,List<Component> lines,TooltipFlag flags){
        super.appendHoverText(stack,context,lines,flags);
        lines.add(Component.literal("Relentless Precision").withStyle(ChatFormatting.AQUA));
        lines.add(Component.literal("Enemy hits shorten throw cooldown, up to 5 stacks.").withStyle(ChatFormatting.GRAY));
        lines.add(Component.literal("Miss: reset streak and disable ability for 30s.").withStyle(ChatFormatting.GRAY));
    }
}
""")
p=s/"GeneralSpearProjectile.java";t=p.read_text()
t=t.replace('import net.minecraft.world.entity.player.Player;','import net.minecraft.world.entity.player.Player;\nimport net.minecraft.server.level.ServerPlayer;')
assert 'private void finish(){discard();}' in t
t=t.replace('private void finish(){discard();}','private void finish(boolean hit){if(!charged&&getOwner() instanceof ServerPlayer p)SpearStreak.resolved(p,this,hit);discard();}')
i=t.index('    @Override protected void onHitEntity');j=t.index('    @Override public void addAdditionalSaveData',i)
t=t[:i]+'''    @Override protected void onHitEntity(EntityHitResult hit){
        super.onHitEntity(hit);if(level().isClientSide||isRemoved())return;
        Entity target=hit.getEntity();
        if(charged){if(target instanceof Player p&&!p.isCreative()&&!p.isSpectator())p.kill();finish(false);return;}
        boolean enemy=getOwner() instanceof ServerPlayer p&&SpearStreak.enemy(p,target);
        boolean damaged=target.hurt(damageSources().thrown(this,getOwner()),10);
        finish(enemy&&damaged);
    }
    @Override protected void onHitBlock(BlockHitResult hit){super.onHitBlock(hit);if(!level().isClientSide&&!isRemoved())finish(false);}
    @Override public void tick(){super.tick();if(!level().isClientSide&&!isRemoved()&&tickCount>100)finish(false);}
'''+t[j:];p.write_text(t)

# Material and explicit armor attributes: 24 protection, 12 toughness, zero attack-speed bonus.
p=s/"Ironhold.java";t=p.read_text()
t=t.replace('Map.of(ArmorItem.Type.HELMET,1,ArmorItem.Type.CHESTPLATE,4,ArmorItem.Type.LEGGINGS,3,ArmorItem.Type.BOOTS,1,ArmorItem.Type.BODY,4)','Map.of(ArmorItem.Type.HELMET,4,ArmorItem.Type.CHESTPLATE,9,ArmorItem.Type.LEGGINGS,7,ArmorItem.Type.BOOTS,4,ArmorItem.Type.BODY,9)')
assert 'int[] protection={1,4,3,1}' in t
t=t.replace('int[] protection={1,4,3,1}','int[] protection={4,9,7,4}')
t=t.replace('List.of(new ArmorMaterial.Layer(id("gladiator_fitted"))),0,0)','List.of(new ArmorMaterial.Layer(id("gladiator_fitted"))),3,0)')
old='.add(Attributes.ATTACK_SPEED,new AttributeModifier(id(key+"_speed"),.02,AttributeModifier.Operation.ADD_MULTIPLIED_BASE),slots[i])'
assert old in t;t=t.replace(old,'.add(Attributes.ARMOR_TOUGHNESS,new AttributeModifier(id(key+"_toughness"),3,AttributeModifier.Operation.ADD_VALUE),slots[i])')
t=t.replace('literal("Gladiator Upgrade")','literal("Reinforced Steel Upgrade")');p.write_text(t)
for n in (1,2):
 p=a/f"textures/models/armor/gladiator_fitted_layer_{n}.png";im=Image.open(p).convert("RGBA").resize((128,128),Image.Resampling.NEAREST);d=ImageDraw.Draw(im)
 hi=(113,129,141,255);mid=(61,75,86,255);dark=(28,38,47,255);cyan=(53,150,166,255);rivet=(159,171,178,255)
 if n==1:
  d.line((16,18,31,18),fill=hi);d.line((18,20,29,20),fill=dark);d.point((18,19),fill=rivet);d.point((29,19),fill=rivet)
  d.line((41,41,41,55),fill=hi);d.line((54,41,54,55),fill=hi)
  d.line([(42,44),(47,47),(48,47),(53,44)],fill=dark,width=2)
  d.line([(42,43),(47,46),(48,46),(53,43)],fill=hi)
  d.line([(42,50),(47,52),(48,52),(53,50)],fill=mid,width=2)
  d.rectangle((47,48,48,49),fill=cyan)
  for xy in [(42,41),(53,41),(42,54),(53,54)]:d.point(xy,fill=rivet)
  for x in range(80,112,8):
   d.line((x,41,x+7,41),fill=hi);d.line((x,45,x+7,45),fill=dark);d.line((x,55,x+7,55),fill=hi);d.line((x,59,x+7,59),fill=dark);d.point((x+1,42),fill=rivet)
  for x in range(0,32,8):
   d.line((x,52,x+7,52),fill=hi);d.line((x,58,x+7,58),fill=dark);d.point((x+3,54),fill=rivet)
 else:
  d.line((40,58,55,58),fill=hi);d.rectangle((47,59,48,60),fill=cyan)
  for x in (2,10,18,26):d.line((x,42,x,46),fill=hi);d.point((x+1,41),fill=rivet)
 im.save(p);im.save(a/f"textures/models/armor/gladiator_layer_{n}.png")
# Skeleton overlays centered on narrow bones, avoiding the offset full player arms.
p=c/"GladiatorArmorClient.java";t=p.read_text()
t=t.replace('private final java.util.EnumMap<EquipmentSlot,HumanoidModel<LivingEntity>> models=new java.util.EnumMap<>(EquipmentSlot.class);','private final java.util.EnumMap<EquipmentSlot,HumanoidModel<LivingEntity>> models=new java.util.EnumMap<>(EquipmentSlot.class);\n            private final java.util.EnumMap<EquipmentSlot,HumanoidModel<LivingEntity>> npcModels=new java.util.EnumMap<>(EquipmentSlot.class);')
t=t.replace('return models.computeIfAbsent(slot,GladiatorArmorClient::build);','boolean npc=entity instanceof com.glar.ironhold.SpartanGuard||entity instanceof com.glar.ironhold.SpartanCitizen;\n                return (npc?npcModels:models).computeIfAbsent(slot,k->build(k,npc));')
t=t.replace('build(EquipmentSlot slot){','build(EquipmentSlot slot,boolean npc){')
t=t.replace('ra.texOffs(40,16).addBox(-3,-2,-2,4,12,4,new CubeDeformation(.45F));','ra.texOffs(40,16).addBox(npc?-2F:-3F,-2,-2,4,12,4,new CubeDeformation(npc?-.45F:.45F));')
t=t.replace('la.mirror().texOffs(40,16).addBox(-1,-2,-2,4,12,4,new CubeDeformation(.45F));','la.mirror().texOffs(40,16).addBox(npc?-2F:-1F,-2,-2,4,12,4,new CubeDeformation(npc?-.45F:.45F));')
t=t.replace('new CubeDeformation(.6F)','new CubeDeformation(npc?-.35F:.6F)').replace('new CubeDeformation(.25F)','new CubeDeformation(npc?-.35F:.25F)').replace('for(int i=0;i<2;i++){','for(int i=0;i<(npc?0:2);i++){')
p.write_text(t)
p=c/"CivilianClothingLayer.java";t=p.read_text()
t=t.replace('new CubeDeformation(-.15F)','new CubeDeformation(-.35F)')
t=t.replace('clothes.head.visible=false;clothes.hat.visible=false;','clothes.head.visible=false;clothes.hat.visible=false;clothes.right_arm.x= -5F;') if False else t
# The normal humanoid sleeve cube is offset one pixel to the outside of a
# skeleton arm. Shift the clothing pivots inward after copying the pose.
t=t.replace('clothes.hat.visible=false;','clothes.hat.visible=false;clothes.rightArm.x+=1F;clothes.leftArm.x-=1F;')
p.write_text(t)
# Restore vanilla quiet skeletal sound effects rather than synthesized chatter.
p=s/"SpartanCitizen.java";t=p.read_text()
i=t.index('    @Override protected net.minecraft.sounds.SoundEvent getAmbientSound(){');j=t.index('    public SpartanCitizen(',i)
t=t[:i]+'''    @Override protected net.minecraft.sounds.SoundEvent getAmbientSound(){return null;}
    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source){return net.minecraft.sounds.SoundEvents.SKELETON_HURT;}
    @Override public int getAmbientSoundInterval(){return 400;}
'''+t[j:];p.write_text(t)

# Authored trim-like item sprite with diagonally clipped tablet, dark center,
# raised metallic border and cyan rune; preserve the template's registry ID.
# Sample the existing game-version-specific trim silhouette from the client
# assets, transform the colors and keep the original alpha geometry.
def fetch(url):
 with urllib.request.urlopen(url,timeout=90) as f:return f.read()
manifest=json.loads(fetch("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))
v=json.loads(fetch(next(x["url"] for x in manifest["versions"] if x["id"]=="1.21.1")))
with zipfile.ZipFile(io.BytesIO(fetch(v["downloads"]["client"]["url"]))) as z:
 im=Image.open(io.BytesIO(z.read("assets/minecraft/textures/item/silence_armor_trim_smithing_template.png"))).convert("RGBA")
px=im.load()
for y in range(im.height):
 for x in range(im.width):
  r,g,b,al=px[x,y]
  if not al:continue
  lum=.299*r+.587*g+.114*b
  if b>r+15 or g>r+18:
   k=max(28,min(184,int(lum*.95)));px[x,y]=(int(k*.46),k,min(255,k+25),al)
  else:
   k=max(22,min(156,int(lum*.67)));px[x,y]=(max(0,k-8),k,min(255,k+10),al)
im.save(a/"textures/item/gladiator_upgrade_template.png")

# Add arena decoration without changing challenge marker or boundary logic.
p=root/"tools/generate_ironhold.py";t=p.read_text()
i=t.index("# Dedicated 18x19 arena");j=t.index("# Different residents",i)
old=t[i:j];marker=old[old.index("b(32,3,38,'lodestone')"):]
t=t[:i]+'''# Dark steel arena with an unobstructed 16x17 fighting surface.
fill(24,2,40,41,2,58,'polished_deepslate')
for x in range(25,41):
 for z in range(41,58):
  if x in (25,40) or z in (41,57):block='polished_blackstone_bricks'
  elif abs(x-32)+abs(z-49) in (5,6):block='polished_andesite'
  elif x==32 or z==49:block='deepslate_tiles'
  else:block='smooth_stone' if (x+z)%2==0 else 'polished_andesite'
  b(x,2,z,block)
for x in range(24,42):
 for z in (40,58):
  if z==40 and 30<=x<=34:continue
  fill(x,3,z,x,7,z,'deepslate_bricks')
  b(x,3,z,'polished_blackstone');b(x,6,z,'polished_andesite');b(x,8,z,'polished_blackstone_brick_slab',type='bottom',waterlogged='false')
for z in range(41,58):
 for x in (24,41):
  fill(x,3,z,x,7,z,'deepslate_bricks')
  b(x,3,z,'polished_blackstone');b(x,6,z,'polished_andesite');b(x,8,z,'polished_blackstone_brick_slab',type='bottom',waterlogged='false')
# Symmetric masonry buttresses and recessed soul lanterns.
for x in (24,28,37,41):
 for z in (40,58):
  fill(x,3,z,x,10,z,'polished_basalt',axis='y')
  b(x,3,z,'chiseled_deepslate');b(x,9,z,'polished_andesite');b(x,11,z,'chiseled_polished_blackstone')
for z in (45,53):
 for x in (24,41):
  fill(x,3,z,x,10,z,'polished_basalt',axis='y')
  b(x,9,z,'chiseled_deepslate');b(x,11,z,'chiseled_polished_blackstone')
for x in (26,30,35,39):
 b(x,5,58,'sea_lantern');b(x,7,58,'chiseled_deepslate')
for z in (43,47,51,55):
 for x in (24,41):b(x,5,z,'sea_lantern')
# Monumental gate arch; the five-block entrance stays entirely open.
for x in (29,35):
 fill(x,3,40,x,10,40,'polished_blackstone_bricks');b(x,11,40,'chiseled_deepslate')
fill(29,10,40,35,10,40,'polished_blackstone_bricks')
fill(30,11,40,34,11,40,'polished_andesite')
b(32,12,40,'chiseled_deepslate');b(32,9,40,'soul_lantern',hanging='true',waterlogged='false')
# Raised spectator terraces behind the boundary, not in combat space.
for x in range(25,41):
 b(x,3,59,'polished_blackstone_stairs',facing='north',half='bottom',shape='straight',waterlogged='false')
 b(x,4,59,'polished_blackstone_brick_slab',type='bottom',waterlogged='false')
for x in (27,37):
 for z in (37,39):b(x,3,z,'polished_blackstone_wall',up='true',north='none',south='none',east='none',west='none',waterlogged='false');b(x,4,z,'soul_lantern',hanging='false',waterlogged='false')
'''+marker+t[j:];p.write_text(t);subprocess.run([sys.executable,str(p)],check=True)

# Nether weapon bonuses: direct blade damage against already burning targets,
# and flame on projectiles created by the Molten Crossbow. No global bow buff.
(s/"MoltenWeaponBonuses.java").write_text("""package com.glar.ironhold;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
@EventBusSubscriber(modid="glar")
public final class MoltenWeaponBonuses {
    private static boolean named(ItemStack stack,String path){return !stack.isEmpty()&&BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(Ironhold.id(path));}
    @SubscribeEvent public static void blade(LivingIncomingDamageEvent e){
        if(e.getEntity().isOnFire()&&e.getSource().getEntity() instanceof LivingEntity attacker&&e.getSource().getDirectEntity()==attacker&&named(attacker.getMainHandItem(),"sovereign_blade"))e.setAmount(e.getAmount()+2F);
    }
    @SubscribeEvent public static void flame(EntityJoinLevelEvent e){
        if(e.getLevel().isClientSide()||!(e.getEntity() instanceof AbstractArrow arrow)||!(arrow.getOwner() instanceof LivingEntity owner))return;
        if(named(owner.getMainHandItem(),"molten_crossbow")||named(owner.getOffhandItem(),"molten_crossbow"))arrow.setRemainingFireTicks(200);
    }
}
""")
print("4.1.8: spear streak, stronger detailed armor, NPC fitting and sound fixes, trim texture, arena, burning blade bonus and flaming crossbow arrows.")
