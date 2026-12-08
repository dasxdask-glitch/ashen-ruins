package com.ashenruins;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class ImperialTroop extends Monster {
    private int abilityCooldown=40;
    public ImperialTroop(EntityType<? extends ImperialTroop> type,Level level){super(type,level);}
    public int role(){return getType()==AshenRuins.IMPERIAL_GUARD.get()?0:getType()==AshenRuins.IMPERIAL_PYROMANCER.get()?1:2;}
    public static AttributeSupplier.Builder attributes(double hp,double armor,double speed,double damage){
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,hp).add(Attributes.ARMOR,armor).add(Attributes.MOVEMENT_SPEED,speed).add(Attributes.ATTACK_DAMAGE,damage).add(Attributes.FOLLOW_RANGE,36).add(Attributes.KNOCKBACK_RESISTANCE,.15);
    }
    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new FloatGoal(this));
        goalSelector.addGoal(4,new MeleeAttackGoal(this,1.05,true){
            @Override public boolean canUse(){return role()==0&&super.canUse();}
            @Override public boolean canContinueToUse(){return role()==0&&super.canContinueToUse();}
        });
        goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,20));
        goalSelector.addGoal(7,new RandomLookAroundGoal(this));
        targetSelector.addGoal(1,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    public void equip(int wave){
        var armor=getAttribute(Attributes.ARMOR);
        if(armor!=null)armor.setBaseValue((role()==0?9:role()==1?5:4)+(Math.min(3,wave)-1)*2);
        if(role()==0)setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));
        else if(role()==1)setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.BLAZE_ROD));
        else setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.AMETHYST_SHARD));
        setDropChance(EquipmentSlot.MAINHAND,0);
    }
    @Override protected void customServerAiStep(){
        super.customServerAiStep();
        if(!(level() instanceof ServerLevel server)||!isAlive())return;
        if(abilityCooldown>0)abilityCooldown--;
        if(role()==0)return;
        LivingEntity target=getTarget();
        if(role()==2){
            ImperialTroop ally=server.getEntitiesOfClass(ImperialTroop.class,getBoundingBox().inflate(10),e->e!=this&&e.isAlive()&&e.getHealth()<e.getMaxHealth()&&ArenaTrial.sameWave(this,e)).stream().min(java.util.Comparator.comparingDouble(e->e.getHealth()/e.getMaxHealth())).orElse(null);
            if(ally!=null){
                getLookControl().setLookAt(ally,30,30);
                if(distanceToSqr(ally)>36)getNavigation().moveTo(ally,1);
                else {getNavigation().stop();if(abilityCooldown<=0&&hasLineOfSight(ally)){
                    ally.heal(6);abilityCooldown=100;
                    server.sendParticles(ParticleTypes.HAPPY_VILLAGER,ally.getX(),ally.getY()+1,ally.getZ(),12,.35,.5,.35,.02);
                    playSound(SoundEvents.EXPERIENCE_ORB_PICKUP,1,.75F);
                }}
                return;
            }
        }
        if(target==null||!target.isAlive()||target instanceof Player p&&(p.isCreative()||p.isSpectator())){getNavigation().stop();return;}
        getLookControl().setLookAt(target,30,30);
        double dist=distanceTo(target);
        if(dist<4){
            Vec3 away=position().subtract(target.position()).multiply(1,0,1).normalize();
            getNavigation().moveTo(getX()+away.x*3,getY(),getZ()+away.z*3,1.1);
        }else if(dist>12||!hasLineOfSight(target))getNavigation().moveTo(target,1);
        else getNavigation().stop();
        if(role()==1&&dist<=14&&hasLineOfSight(target)){
            if(abilityCooldown==12)server.sendParticles(ParticleTypes.FLAME,getX(),getEyeY(),getZ(),9,.3,.2,.3,.02);
            if(abilityCooldown<=0){
                Vec3 direction=target.getEyePosition().subtract(getEyePosition()).normalize();
                SmallFireball bolt=new SmallFireball(server,this,direction);
                bolt.setPos(getX()+direction.x*.7,getEyeY()-.2,getZ()+direction.z*.7);
                server.addFreshEntity(bolt);playSound(SoundEvents.BLAZE_SHOOT,1,.9F);abilityCooldown=65;
            }
        }else if(role()==2&&dist<3&&abilityCooldown<=0&&hasLineOfSight(target)){doHurtTarget(target);abilityCooldown=40;}
    }
}
