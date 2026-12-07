package com.ashenruins;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;

public final class Sovereign extends Monster {
    public static final int IDLE=0, SLAM=1, RINGS=2, BURST=3, TRANSITION=4;
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(Sovereign.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK = SynchedEntityData.defineId(Sovereign.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FRAME = SynchedEntityData.defineId(Sovereign.class, EntityDataSerializers.INT);
    private final ServerBossEvent bar = new ServerBossEvent(Component.translatable("entity.ashenruins.ashen_sovereign"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
    private int cooldown = 45;
    private int lastAttack;
    private Vec3 direction = new Vec3(0,0,1);

    public Sovereign(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        xpReward = 150;
    }
    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 500).add(Attributes.ARMOR, 18)
                .add(Attributes.ARMOR_TOUGHNESS, 8).add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.MOVEMENT_SPEED, .26).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.ATTACK_DAMAGE, 16);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PHASE, 1); builder.define(ATTACK, IDLE); builder.define(FRAME, 0);
    }
    public int phase() { return entityData.get(PHASE); }
    public int attack() { return entityData.get(ATTACK); }
    public int frame() { return entityData.get(FRAME); }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }
    @Override public void startSeenByPlayer(ServerPlayer player) { super.startSeenByPlayer(player); bar.addPlayer(player); }
    @Override public void stopSeenByPlayer(ServerPlayer player) { super.stopSeenByPlayer(player); bar.removePlayer(player); }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag); tag.putInt("AshenPhase", phase());
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag); entityData.set(PHASE, Math.max(1, Math.min(3, tag.getInt("AshenPhase"))));
    }
    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel server)) return;
        bar.setProgress(getHealth() / getMaxHealth());
        bar.setName(Component.translatable("boss.ashenruins.phase", getDisplayName(), phase()));
        bar.setColor(phase() == 1 ? BossEvent.BossBarColor.YELLOW : phase() == 2 ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.PURPLE);
        if (!isAlive()) return;
        int desired = getHealth() <= getMaxHealth() * .30 ? 3 : getHealth() <= getMaxHealth() * .65 ? 2 : 1;
        if (desired > phase()) {
            entityData.set(PHASE, desired); begin(TRANSITION, null);
            playSound(SoundEvents.WITHER_SPAWN, 1F, .75F);
        }
        if (attack() != IDLE) {
            getNavigation().stop();
            if (attack() == BURST) {
                float yaw = (float)(Math.atan2(-direction.x, direction.z) * 180 / Math.PI);
                setYRot(yaw); setYHeadRot(yaw); yBodyRot = yaw;
            }
            int tick = frame() + 1; entityData.set(FRAME, tick);
            perform(server, tick);
            return;
        }
        if (cooldown > 0) cooldown--;
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) { getNavigation().stop(); return; }
        double distance = distanceTo(target);
        getLookControl().setLookAt(target, 30F, 30F);
        if (distance > 4.5) {
            if (tickCount % 8 == 0) getNavigation().moveTo(target, 1.0 + (phase()-1)*.15);
        } else getNavigation().stop();
        if (cooldown > 0 || distance > 18 || !hasLineOfSight(target)) return;
        int next;
        if (distance > 8) next = BURST;
        else if (phase() > 1 && lastAttack != RINGS && random.nextBoolean()) next = RINGS;
        else if (distance < 7 && lastAttack != SLAM) next = SLAM;
        else next = phase() > 1 ? RINGS : BURST;
        begin(next, target);
    }
    private void begin(int attack, LivingEntity target) {
        entityData.set(ATTACK, attack); entityData.set(FRAME, 0); getNavigation().stop();
        if (attack != TRANSITION) lastAttack = attack;
        if (target != null) {
            Vec3 delta = new Vec3(target.getX()-getX(), 0, target.getZ()-getZ());
            if (delta.lengthSqr() > .001) direction=delta.normalize();
        }
        playSound(SoundEvents.BLAZE_AMBIENT, 1F, .65F);
    }
    private void finish() {
        entityData.set(ATTACK, IDLE); entityData.set(FRAME, 0); cooldown = phase()==1?40:phase()==2?28:18;
    }
    private void perform(ServerLevel server, int t) {
        switch (attack()) {
            case SLAM -> {
                if (t <= 24 && t % 3 == 0) circle(server, getX(), getY(), getZ(), 5.5, ParticleTypes.FLAME);
                if (t == 25) { impact(); hitCircle(5.5, 0, 13 + phase()*3, true); circle(server,getX(),getY(),getZ(),5.5,ParticleTypes.LAVA); }
                if (t >= 43) finish();
            }
            case RINGS -> {
                if (t <= 20 && t%4==0) circle(server,getX(),getY(),getZ(),3,ParticleTypes.SOUL_FIRE_FLAME);
                if (t >= 21 && t <= 41 && (t-21)%5==0) {
                    double radius=3+(t-21)*.45;
                    circle(server,getX(),getY(),getZ(),radius,ParticleTypes.SOUL_FIRE_FLAME);
                    hitCircle(radius+1, Math.max(0,radius-1.5), 10+phase()*2, false);
                    if (t==21) impact();
                }
                if (t >= 54) finish();
            }
            case BURST -> {
                if (t <= 28 && t % 3 == 0) beam(server, ParticleTypes.SMOKE);
                if (t == 29) {
                    beam(server, ParticleTypes.FLAME); impact();
                    for (Player p : players(19)) {
                        Vec3 offset=p.position().subtract(position());
                        double along=offset.x*direction.x+offset.z*direction.z;
                        double side=Math.abs(offset.x*direction.z-offset.z*direction.x);
                        if (along>0 && along<18 && side<2.1 && Math.abs(offset.y)<4 && hasLineOfSight(p)) p.hurt(damageSources().mobAttack(this), 16+phase()*3);
                    }
                }
                if (t >= 48) finish();
            }
            case TRANSITION -> {
                if (t%4==0) circle(server,getX(),getY(),getZ(),2.5+t*.09,ParticleTypes.SOUL_FIRE_FLAME);
                if (t==38) { impact(); hitCircle(6,0,12,true); }
                if (t>=55) finish();
            }
        }
    }
    private java.util.List<Player> players(double range) {
        return level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(range,4,range), p->p.isAlive()&&!p.isSpectator()&&!p.isCreative());
    }
    private void hitCircle(double outer, double inner, float damage, boolean knockback) {
        for (Player p : players(outer)) {
            double dx=p.getX()-getX(), dz=p.getZ()-getZ(), d=Math.hypot(dx,dz);
            if (d>=inner && d<=outer && Math.abs(p.getY()-getY())<3 && hasLineOfSight(p)) {
                if (p.hurt(damageSources().mobAttack(this),damage) && knockback) p.knockback(1.2, -dx, -dz);
            }
        }
    }
    private void circle(ServerLevel server,double x,double y,double z,double r,ParticleOptions particle) {
        int count=Math.max(24,(int)(r*9));
        for(int i=0;i<count;i++) { double a=i*Math.PI*2/count; server.sendParticles(particle,x+Math.cos(a)*r,y+.2,z+Math.sin(a)*r,1,0,.03,0,0); }
    }
    private void beam(ServerLevel server, ParticleOptions particle) {
        for(int i=1;i<=36;i++) for(int edge=-1;edge<=1;edge++) {
            double d=i*.5, w=edge*1.8;
            server.sendParticles(particle,getX()+direction.x*d-direction.z*w,getY()+.4,getZ()+direction.z*d+direction.x*w,1,0,0,0,0);
        }
    }
    private void impact() { playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.5F, .65F); }
}
