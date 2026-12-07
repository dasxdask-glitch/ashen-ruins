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
    public static final int IDLE=0, SLAM=1, RINGS=2, BURST=3, TRANSITION=4, COMBO=5, ERUPTION=6, DASH=7, GUARD=8;
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(Sovereign.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK = SynchedEntityData.defineId(Sovereign.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FRAME = SynchedEntityData.defineId(Sovereign.class, EntityDataSerializers.INT);
    private final ServerBossEvent bar = new ServerBossEvent(Component.translatable("entity.ashenruins.ashen_sovereign"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
    private net.minecraft.core.BlockPos arenaAltar;
    private boolean victoryRewardCreated;
    public void bindArena(net.minecraft.core.BlockPos pos) { arenaAltar = pos.immutable(); }
    private int cooldown = 45;
    private int lastAttack;
    private Vec3 eruptionCenter = Vec3.ZERO;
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
        if (arenaAltar != null) tag.putLong("ArenaAltar", arenaAltar.asLong());
        tag.putBoolean("VictoryRewardCreated", victoryRewardCreated);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag); entityData.set(PHASE, Math.max(1, Math.min(3, tag.getInt("AshenPhase"))));
        arenaAltar = tag.contains("ArenaAltar") ? net.minecraft.core.BlockPos.of(tag.getLong("ArenaAltar")) : null;
        victoryRewardCreated = tag.getBoolean("VictoryRewardCreated");
    }
    @Override protected void tickDeath() {
        if (!victoryRewardCreated && arenaAltar != null && level() instanceof ServerLevel server) {
            victoryRewardCreated = true;
            if (server.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBLOOT))
                VictoryReward.create(server, arenaAltar);
            bar.removeAllPlayers();
        }
        super.tickDeath();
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
            if (attack() == BURST || attack() == COMBO || attack() == DASH || attack() == GUARD) {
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
        int[] choices = distance > 9 ? (phase()==1?new int[]{BURST,DASH}:new int[]{BURST,DASH,ERUPTION}) :
                phase()==1?new int[]{COMBO,SLAM,GUARD,DASH}:phase()==2?new int[]{COMBO,RINGS,ERUPTION,GUARD,DASH,SLAM}:new int[]{COMBO,RINGS,ERUPTION,DASH,SLAM,BURST};
        int next=choices[random.nextInt(choices.length)];
        if(next==lastAttack) next=choices[(java.util.stream.IntStream.range(0,choices.length).filter(i->choices[i]==lastAttack).findFirst().orElse(0)+1)%choices.length];
        begin(next, target);
    }
    private void begin(int attack, LivingEntity target) {
        entityData.set(ATTACK, attack); entityData.set(FRAME, 0); getNavigation().stop();
        if (attack != TRANSITION) lastAttack = attack;
        if (target != null) {
            eruptionCenter=target.position();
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
            case COMBO -> {
                if(t<=16 && t%3==0 || t>=24 && t<=34 && t%3==0) arc(server,7,ParticleTypes.FLAME);
                if(t==17 || t==35 || (phase()==3 && t==53)) { arc(server,7,ParticleTypes.LAVA); impact(); hitArc(7,11+phase()*3,.25); }
                if(phase()==3 && t>=40 && t<53 && t%3==0) arc(server,7,ParticleTypes.SOUL_FIRE_FLAME);
                if(t >= (phase()==3?70:52)) finish();
            }
            case ERUPTION -> {
                if(t<=32 && t%4==0) circle(server,eruptionCenter.x,eruptionCenter.y,eruptionCenter.z,4,ParticleTypes.SOUL_FIRE_FLAME);
                if(t==33) {
                    impact();
                    for(int i=0;i<90;i++) { double a=i*Math.PI*2/90; double d=(i%5)*.8;
                        server.sendParticles(ParticleTypes.LAVA,eruptionCenter.x+Math.cos(a)*d,eruptionCenter.y+(i%6)*.65,eruptionCenter.z+Math.sin(a)*d,1,0,0,0,0);
                    }
                    for(Player p:players(26)) if(p.position().distanceTo(eruptionCenter)<4.5 && p.hurt(damageSources().mobAttack(this),18+phase()*3)) p.push(0,.8,0);
                }
                if(t>=55) finish();
            }
            case DASH -> {
                if(t<=20 && t%4==0) beam(server,ParticleTypes.FLAME);
                if(t>=21 && t<=29) {
                    setDeltaMovement(direction.scale(.7+phase()*.1).add(0,getDeltaMovement().y,0));
                    server.sendParticles(ParticleTypes.FLAME,getX(),getY()+1,getZ(),24,.7,.5,.7,.03);
                    if(t==23 || t==29) hitCircle(3.5,0,14+phase()*2,true);
                }
                if(t==30) { setDeltaMovement(0,getDeltaMovement().y,0); impact(); hitCircle(5,0,12,true); }
                if(t>=48) finish();
            }
            case GUARD -> {
                if(t<=30 && t%5==0) circle(server,getX(),getY(),getZ(),2.8,ParticleTypes.SMOKE);
                if(t==31) { impact(); arc(server,7,ParticleTypes.FLAME); hitArc(7,17+phase()*2,.1); }
                if(t>=50) finish();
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
    @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source,float amount) {
        if(attack()==GUARD && frame()<30 && source.getEntity()!=null) {
            Vec3 v=source.getEntity().position().subtract(position());
            if(v.x*direction.x+v.z*direction.z>0) amount*=.25F;
        }
        return super.hurt(source,amount);
    }
    private void arc(ServerLevel server,double radius,ParticleOptions type) {
        double heading=Math.atan2(direction.z,direction.x);
        for(int i=0;i<48;i++) {
            double a=heading+(i-23.5)*.045;
            server.sendParticles(type,getX()+Math.cos(a)*radius,getY()+.35,getZ()+Math.sin(a)*radius,1,0,0,0,0);
        }
    }
    private void hitArc(double radius,float damage,double dot) {
        for(Player p:players(radius)) {
            Vec3 v=p.position().subtract(position()); double d=Math.hypot(v.x,v.z);
            if(d>.01 && d<=radius && Math.abs(v.y)<3 && (v.x*direction.x+v.z*direction.z)/d>=dot && hasLineOfSight(p))
                if(p.hurt(damageSources().mobAttack(this),damage)) p.igniteForSeconds(3);
        }
    }
    private void impact() { playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.5F, .65F); }
}
