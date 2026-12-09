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
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> ABILITY=net.minecraft.network.syncher.SynchedEntityData.defineId(ImperialTroop.class,net.minecraft.network.syncher.EntityDataSerializers.INT);
    @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder){super.defineSynchedData(builder);builder.define(ABILITY,0);}
    public int abilityFrame(){return entityData.get(ABILITY);}
    private boolean meleeRole(){return role()==0||role()==3||role()==4;}
    public ImperialTroop(EntityType<? extends ImperialTroop> type,Level level){super(type,level);}
    public int role(){return getType()==AshenRuins.IMPERIAL_GUARD.get()?0:getType()==AshenRuins.IMPERIAL_PYROMANCER.get()?1:getType()==AshenRuins.IMPERIAL_CLERIC.get()?2:getType()==AshenRuins.IMPERIAL_SENTINEL.get()?3:4;}
    public static AttributeSupplier.Builder attributes(double hp,double armor,double speed,double damage){
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,hp).add(Attributes.ARMOR,armor).add(Attributes.MOVEMENT_SPEED,speed).add(Attributes.ATTACK_DAMAGE,damage).add(Attributes.FOLLOW_RANGE,36).add(Attributes.KNOCKBACK_RESISTANCE,.15);
    }
    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new FloatGoal(this));
        goalSelector.addGoal(4,new MeleeAttackGoal(this,1.05,true){
            @Override public boolean canUse(){return meleeRole()&&abilityFrame()==0&&super.canUse();}
            @Override public boolean canContinueToUse(){return meleeRole()&&abilityFrame()==0&&super.canContinueToUse();}
        });
        goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,20));
        goalSelector.addGoal(7,new RandomLookAroundGoal(this));
        targetSelector.addGoal(1,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    public void equip(int wave){
        var armor=getAttribute(Attributes.ARMOR);
        if(armor!=null)armor.setBaseValue((role()==3?11:meleeRole()?9:role()==1?5:4)+(Math.min(3,wave)-1)*2);
        if(meleeRole()){
            setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(role()==4?Items.GOLDEN_AXE:Items.IRON_SWORD));
            if(role()==3){setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));setDropChance(EquipmentSlot.OFFHAND,0F);}
        }
        else if(role()==1)setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.BLAZE_ROD));
        else setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.AMETHYST_SHARD));
        setDropChance(EquipmentSlot.MAINHAND,0);
    }
    @Override protected void customServerAiStep(){
        super.customServerAiStep();
        if(!(level() instanceof ServerLevel server)||!isAlive())return;
        if(abilityCooldown>0)abilityCooldown--;
        if(meleeRole()){guardAbility(server);return;}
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
            if(abilityCooldown==12){server.sendParticles(ParticleTypes.FLAME,getX(),getEyeY(),getZ(),9,.3,.2,.3,.02);playSound(SoundEvents.BLAZE_AMBIENT,.8F,1.3F);}
            if(abilityCooldown<=0){
                Vec3 direction=target.getEyePosition().subtract(getEyePosition()).normalize();
                SmallFireball bolt=new SmallFireball(server,this,direction);
                bolt.setPos(getX()+direction.x*.7,getEyeY()-.2,getZ()+direction.z*.7);
                server.addFreshEntity(bolt);playSound(SoundEvents.BLAZE_SHOOT,1,.9F);abilityCooldown=65;
            }
        }else if(role()==2&&dist<3&&abilityCooldown<=0&&hasLineOfSight(target)){doHurtTarget(target);abilityCooldown=40;}
    }

    private void guardAbility(ServerLevel server){
        int frame=abilityFrame(), role=role();
        LivingEntity target=getTarget();
        if(frame==0){
            if(abilityCooldown>0||!(target instanceof Player p)||p.isCreative()||p.isSpectator()||!p.isAlive()||distanceTo(p)>4.5||!hasLineOfSight(p))return;
            entityData.set(ABILITY,1);
            getNavigation().stop();
            playSound(role==3?SoundEvents.SHIELD_BLOCK:role==4?SoundEvents.BLAZE_AMBIENT:SoundEvents.PLAYER_ATTACK_SWEEP,.95F,role==3?.7F:1F);
            return;
        }
        getNavigation().stop();
        frame++;entityData.set(ABILITY,frame);
        int impact=role==3?20:role==4?22:14;
        double radius=role==3?4:role==4?4.5:3.2;
        if(frame<impact&&frame%4==0){
            for(int i=0;i<16;i++){
                double angle=i*Math.PI/8;
                server.sendParticles(role==4?ParticleTypes.FLAME:ParticleTypes.SMOKE,getX()+Math.cos(angle)*radius,getY()+.15,getZ()+Math.sin(angle)*radius,1,0,0,0,0);
            }
        }
        if(frame==impact){
            playSound(role==3?SoundEvents.ANVIL_LAND:role==4?SoundEvents.BLAZE_SHOOT:SoundEvents.PLAYER_ATTACK_SWEEP,1.2F,role==3?.7F:.9F);
            server.sendParticles(role==4?ParticleTypes.FLAME:ParticleTypes.CLOUD,getX(),getY()+.3,getZ(),24,radius*.45,.18,radius*.45,.04);
            for(Player p:server.getEntitiesOfClass(Player.class,getBoundingBox().inflate(radius,2,radius),p->p.isAlive()&&!p.isCreative()&&!p.isSpectator())){
                Vec3 delta=p.position().subtract(position());
                if(delta.horizontalDistanceSqr()>radius*radius||Math.abs(delta.y)>2||!hasLineOfSight(p))continue;
                if(p.hurt(damageSources().mobAttack(this),role==3?7:role==4?9:6)){
                    if(role==4)p.igniteForSeconds(2);
                    if(role==3)p.knockback(.75,-delta.x,-delta.z);
                }
            }
        }
        if(frame>=impact+10){entityData.set(ABILITY,0);abilityCooldown=100+random.nextInt(45);}
    }
}
