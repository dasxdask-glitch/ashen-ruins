from pathlib import Path
import sys
from PIL import Image
root=Path(sys.argv[1])
src=root/"src/main/java/com/glar/ironhold"
def edit(p,old,new):
 s=p.read_text()
 assert s.count(old)==1,(str(p),old,s.count(old))
 p.write_text(s.replace(old,new,1))
p=src/"Ironhold.java"
edit(p,"    public static EntityType<GeneralSpearProjectile> SPEAR_PROJECTILE;","    public static EntityType<GeneralSpearProjectile> SPEAR_PROJECTILE;\n    public static EntityType<ImperialMerchant> NETHER_MERCHANT;")
edit(p,'            GENERAL=type("iron_general"','            NETHER_MERCHANT=type("imperial_merchant",ImperialMerchant::new,MobCategory.MISC,.65F,1.9F);r.register(id("imperial_merchant"),NETHER_MERCHANT);\n            GENERAL=type("iron_general"')
edit(p,"        e.put(GENERAL,IronGeneral.attributes().build());","        e.put(NETHER_MERCHANT,SpartanCitizen.attributes().build());\n        e.put(GENERAL,IronGeneral.attributes().build());")
p=src/"client/IronholdClient.java"
edit(p,"        e.registerEntityRenderer(Ironhold.GENERAL,","        e.registerEntityRenderer(Ironhold.NETHER_MERCHANT,c->new Renderer<ImperialMerchant>(c,CITIZEN,\"imperial_merchant\",false,false,false,1.02F));\n        e.registerEntityRenderer(Ironhold.GENERAL,")
(src/"ImperialMerchant.java").write_text("""package com.glar.ironhold;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.*;
import net.minecraft.world.level.Level;

public final class ImperialMerchant extends SpartanCitizen {
    public ImperialMerchant(EntityType<? extends AbstractVillager> t, Level l){
        super(t,l);setPersistenceRequired();setCustomName(Component.literal("Imperial Merchant"));
    }
    @Override public boolean fireImmune(){return true;}
    @Override protected void updateTrades(){
        stock(Items.GOLD_INGOT,24,Items.ANCIENT_DEBRIS,1,2);
        stock(Items.ANCIENT_DEBRIS,1,Items.GOLD_INGOT,16,4);
        stock(Items.ANCIENT_DEBRIS,1,Items.BLAZE_POWDER,8,4);
        stock(Items.ANCIENT_DEBRIS,1,Items.GHAST_TEAR,4,3);
        stock(Items.GOLD_INGOT,4,Items.NETHER_WART,8,8);
        stock(Items.GOLD_INGOT,8,Items.MAGMA_CREAM,4,6);
    }
    private void stock(Item in,int price,Item out,int count,int uses){
        offers.add(new MerchantOffer(new ItemCost(in,price),new ItemStack(out,count),uses,2,0F));
    }
    @Override protected InteractionResult mobInteract(Player p,InteractionHand hand){
        if(level().isClientSide)return InteractionResult.SUCCESS;
        if(!ImperialRelations.recognized(p)||ImperialRelations.hostile(this,p)){
            p.displayClientMessage(Component.literal("Imperial Merchant: Only recognized members of the court may trade."),false);
            return InteractionResult.CONSUME;
        }
        setTradingPlayer(p);openTradingScreen(p,getDisplayName(),1);return InteractionResult.CONSUME;
    }
}
""")
(src/"ImperialRelations.java").write_text("""package com.glar.ironhold;

import com.ashenruins.ArenaTrial;
import com.ashenruins.AshenRuins;
import com.ashenruins.ImperialTroop;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BannerPatterns;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import java.util.List;

@EventBusSubscriber(modid="glar")
public final class ImperialRelations {
    private static final String SHIELD="Juggernaut's Bulwark";
    public static boolean recognized(Player p){
        return p.getItemBySlot(EquipmentSlot.HEAD).is(AshenRuins.HELMET.get())
            &&p.getItemBySlot(EquipmentSlot.CHEST).is(AshenRuins.CHESTPLATE.get())
            &&p.getItemBySlot(EquipmentSlot.LEGS).is(AshenRuins.LEGGINGS.get())
            &&p.getItemBySlot(EquipmentSlot.FEET).is(AshenRuins.BOOTS.get());
    }
    private static String enemy(Player p){return "glar.imperial.enemy."+p.getUUID();}
    static boolean hostile(LivingEntity e,Player p){
        return e.getPersistentData().getLong(enemy(p))>e.level().getGameTime();
    }
    private static boolean protectedVisitor(ImperialTroop t,Player p){
        return !ArenaTrial.isWaveMob(t)&&recognized(p)&&!hostile(t,p);
    }
    private static void equipShield(ImperialTroop t){
        if(t.role()!=3||!(t.level() instanceof ServerLevel l))return;
        if(t.getOffhandItem().is(Items.SHIELD)&&t.getOffhandItem().getHoverName().getString().equals(SHIELD))return;
        var patterns=l.registryAccess().registryOrThrow(Registries.BANNER_PATTERN);
        ItemStack shield=new ItemStack(Items.SHIELD);
        shield.set(DataComponents.CUSTOM_NAME,Component.literal(SHIELD));
        shield.set(DataComponents.BASE_COLOR,DyeColor.BLACK);
        shield.set(DataComponents.BANNER_PATTERNS,new BannerPatternLayers(List.of(
            new BannerPatternLayers.Layer(patterns.getHolderOrThrow(BannerPatterns.STRIPE_CENTER),DyeColor.RED),
            new BannerPatternLayers.Layer(patterns.getHolderOrThrow(BannerPatterns.RHOMBUS_MIDDLE),DyeColor.ORANGE),
            new BannerPatternLayers.Layer(patterns.getHolderOrThrow(BannerPatterns.BORDER),DyeColor.YELLOW))));
        shield.set(DataComponents.UNBREAKABLE,new Unbreakable(false));
        t.setItemSlot(EquipmentSlot.OFFHAND,shield);t.setDropChance(EquipmentSlot.OFFHAND,0F);
    }
    @SubscribeEvent public static void join(EntityJoinLevelEvent e){
        if(e.getEntity() instanceof ImperialTroop t && e.getLevel() instanceof ServerLevel){
            equipShield(t);
            if(!ArenaTrial.isWaveMob(t)){
                if(!t.getPersistentData().contains("glar.patrol_home"))t.getPersistentData().putLong("glar.patrol_home",t.blockPosition().asLong());
                t.setPersistenceRequired();
                t.restrictTo(BlockPos.of(t.getPersistentData().getLong("glar.patrol_home")),12);
            }
        }
    }
    @SubscribeEvent public static void target(LivingChangeTargetEvent e){
        if(e.getEntity() instanceof ImperialTroop t&&e.getNewAboutToBeSetTarget() instanceof Player p&&protectedVisitor(t,p))
            e.setNewAboutToBeSetTarget(null);
    }
    @SubscribeEvent public static void damage(LivingIncomingDamageEvent e){
        if(e.getEntity() instanceof Player p&&e.getSource().getEntity() instanceof ImperialTroop t&&protectedVisitor(t,p)){
            e.setCanceled(true);return;
        }
        if(e.getEntity().level() instanceof ServerLevel l&&e.getSource().getEntity() instanceof Player p&&!p.isCreative()&&!p.isSpectator()){
            if(e.getEntity() instanceof ImperialMerchant||(e.getEntity() instanceof ImperialTroop t&&!ArenaTrial.isWaveMob(t))){
                long until=l.getGameTime()+1200L;
                for(ImperialTroop t:l.getEntitiesOfClass(ImperialTroop.class,e.getEntity().getBoundingBox().inflate(40),v->!ArenaTrial.isWaveMob(v))){
                    t.getPersistentData().putLong(enemy(p),until);t.setTarget(p);
                }
                for(ImperialMerchant m:l.getEntitiesOfClass(ImperialMerchant.class,e.getEntity().getBoundingBox().inflate(40))){
                    m.getPersistentData().putLong(enemy(p),until);
                }
            }
        }
        if(e.getEntity() instanceof ImperialTroop t&&t.role()==3&&t.abilityFrame()>0&&t.abilityFrame()<20&&e.getSource().getEntity()!=null){
            Vec3 toward=e.getSource().getEntity().position().subtract(t.position()).multiply(1,0,1).normalize();
            Vec3 look=t.getLookAngle().multiply(1,0,1).normalize();
            if(toward.dot(look)>.45)e.setAmount(e.getAmount()*.65F);
        }
    }
    @SubscribeEvent public static void tick(EntityTickEvent.Post e){
        if(!(e.getEntity() instanceof ImperialTroop t)||!(t.level() instanceof ServerLevel l)||!t.isAlive())return;
        if(t.role()==3&&t.tickCount%40==0)equipShield(t);
        if(ArenaTrial.isWaveMob(t))return;
        if(t.getTarget() instanceof Player p&&protectedVisitor(t,p)){t.setTarget(null);t.getNavigation().stop();}
        if(t.getTarget()==null&&t.getNavigation().isDone()&&t.tickCount%40==0&&t.getRandom().nextFloat()<.6F){
            Vec3 to=DefaultRandomPos.getPos(t,8,2);
            if(to!=null)t.getNavigation().moveTo(to.x,to.y,to.z,t.role()==3?.62:.85);
        }
    }
}
""")
a=root/"src/main/resources/assets/glar"
# Use the new skeletal humanoid rig with separate gold-trimmed crimson merchant clothing.
im=Image.open(a/"textures/entity/spartan_merchant.png").convert("RGBA")
pix=im.load()
for y in range(im.height):
 for x in range(im.width):
  r,g,b,al=pix[x,y]
  if al and x<192 and r>g*1.35 and r>b*1.35 and r>45:
   pix[x,y]=(min(255,int(r*.86+22)),min(255,int(g*.75+5)),min(255,int(b*.62+10)),al)
im.save(a/"textures/entity/imperial_merchant.png")
print("Registered Imperial Merchant, full Molten Armor recognition, roaming garrison, wave exemptions and Juggernaut's Bulwark.")
