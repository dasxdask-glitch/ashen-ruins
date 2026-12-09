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
    public static final int IDLE=0, SLAM=1, RINGS=2, BURST=3, TRANSITION=4, COMBO=5, ERUPTION=6, DASH=7, GUARD=8, THRUST=9, BASH=10, METEOR=11, TEMPEST=12, CATACLYSM=13, AWAKENING=14, LAST_STAND=15, REPULSE=16, ROYAL_COMBO=17, CRESCENT=18, SOUL_CROWN=19, THRONE=20, THRONE_LEAP=21;
    private static final int LAST_STAND_DURATION=300;
    public static final int AWAKENING_DURATION=180;
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(Sovereign.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK = SynchedEntityData.defineId(Sovereign.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FRAME = SynchedEntityData.defineId(Sovereign.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MUSIC_STAGE=SynchedEntityData.defineId(Sovereign.class,EntityDataSerializers.INT);
    public int musicStage(){return entityData.get(MUSIC_STAGE);}
    private final ServerBossEvent bar = new ServerBossEvent(Component.translatable("entity.ashenruins.ashen_sovereign"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
    private net.minecraft.core.BlockPos arenaAltar;
    private boolean victoryRewardCreated;
    // Stage 0 is an optional audience; 1-3 are trials, 4 is the leap, 5 is normal combat.
    private static final int TRIAL_WAVES=3, TRIAL_LEAP_STAGE=TRIAL_WAVES+1, TRIAL_COMBAT=TRIAL_WAVES+2;
    private int trialStage=TRIAL_COMBAT, trialWait=40, trialSpawned=0, trialLeap;
    private boolean audienceGreeted;
    private Vec3 throneStart=Vec3.ZERO;
    private Vec3 royalSeat;
    private int gateTicks=0;
    private static final EntityDataAccessor<Integer> SPEECH=SynchedEntityData.defineId(Sovereign.class,EntityDataSerializers.INT);
    public int speechTicks(){return entityData.get(SPEECH);}
    private Vec3 commandCourtCenter;
    public boolean boundTo(net.minecraft.core.BlockPos altar){return arenaAltar!=null&&arenaAltar.equals(altar);}
    public boolean locksGates(){return trialStage>0&&!isRemoved();}
    public boolean waitingAudience(){return trialStage==0&&isAlive();}
    private void speak(ServerLevel server,String line) {
        var sound=AshenRuins.VOICE.get(line);
        for(var p:server.players()) if(arenaPlayer(p)&&distanceToSqr(p)<64*64){
            p.displayClientMessage(Component.translatable("dialogue.ashenruins."+line),false);
            if(sound!=null)p.playNotifySound(sound.get(),net.minecraft.sounds.SoundSource.VOICE,1F,1F);
        }
        entityData.set(SPEECH,line.equals("entrance")?240:110);
    }
    public void acceptTrial(ServerLevel server,Player player){
        if(!waitingAudience()||royalSeat==null||!arenaPlayer(player)||player.isSpectator())return;
        trialStage=1;trialSpawned=0;trialWait=50;entityData.set(MUSIC_STAGE,1);
        gateTicks=0;
        playSound(SoundEvents.IRON_DOOR_CLOSE,1.5F,.6F);
        speak(server,"wave1");
    }
    private void audienceTick(ServerLevel server){
        getNavigation().stop();setTarget(null);setDeltaMovement(Vec3.ZERO);
        if(trialStage<TRIAL_LEAP_STAGE) {
            entityData.set(ATTACK,THRONE);
            if(royalSeat==null){if(tickCount%10!=1)return;royalSeat=ArenaTrial.throne(server,arenaAltar);if(royalSeat==null)return;}
            setPos(royalSeat.x,royalSeat.y,royalSeat.z);
            float face=(float)Math.toDegrees(Math.atan2(royalSeat.x-arenaAltar.getX()-.5,arenaAltar.getZ()+.5-royalSeat.z));
            setYRot(face);setYHeadRot(face);yBodyRot=face;
            entityData.set(FRAME,Math.floorMod(tickCount,1200));
            if(trialStage==0){
                if(!audienceGreeted){audienceGreeted=true;speak(server,"entrance");}
                return;
            }
            if(trialWait>0){trialWait--;return;}
            if(trialSpawned<ArenaTrial.waveSize(trialStage)){
                int added=ArenaTrial.spawnWave(server,this,arenaAltar,trialStage,trialSpawned);
                trialSpawned+=added;
                if(trialSpawned<ArenaTrial.waveSize(trialStage))trialWait=20;
                return;
            }
            if(ArenaTrial.remaining(server,this,arenaAltar)>0)return;
            trialSpawned=0;
            if(trialStage<TRIAL_WAVES){trialStage++;trialWait=60;speak(server,"wave"+trialStage);}
            else {trialStage=TRIAL_LEAP_STAGE;entityData.set(MUSIC_STAGE,2);trialLeap=0;throneStart=position();entityData.set(ATTACK,THRONE_LEAP);entityData.set(FRAME,0);speak(server,"leap");}
            return;
        }
        entityData.set(ATTACK,THRONE_LEAP);
        int t=++trialLeap;entityData.set(FRAME,t);
        double q=Math.min(1,t/40.0);
        Vec3 end=new Vec3(arenaAltar.getX()+.5,arenaAltar.getY()+1,arenaAltar.getZ()+.5);
        Vec3 next=throneStart.lerp(end,q).add(0,Math.sin(q*Math.PI)*3.2,0);
        setPos(next.x,next.y,next.z);setDeltaMovement(Vec3.ZERO);
        if(t>=40){
            setPos(end.x,end.y,end.z);setNoGravity(false);trialStage=TRIAL_COMBAT;finish();entryGrace=20;cooldown=10;
            playSound(SoundEvents.GENERIC_EXPLODE.value(),1F,.7F);
            circle(server,getX(),getY(),getZ(),5,ParticleTypes.SOUL_FIRE_FLAME);
        }
    }
    private int strafeSign=1;
    private long emptySince=-1;
    private int entryGrace=60;
    private boolean lastStandUsed;
    private Vec3 lastStandCenter=Vec3.ZERO;
    public float lastStandThreshold() { return getMaxHealth()*.15F; }
    private void checkLastStand() {
        if(!level().isClientSide&&isAlive()&&lastStandPending()&&trialStage>=TRIAL_COMBAT&&attack()!=AWAKENING&&getHealth()<=lastStandThreshold()+.01F) {
            entityData.set(PHASE,3); beginLastStand();
        }
    }
    private java.util.UUID summoner;
    public void faceSummoner(Player player) {
        if(player==null) return;
        summoner=player.getUUID();
        turnToward(player,true);
    }
    private void turnToward(Player p,boolean instant) {
        double dx=p.getX()-getX(),dz=p.getZ()-getZ();
        if(dx*dx+dz*dz<.01) return;
        float desired=(float)Math.toDegrees(Math.atan2(-dx,dz));
        float yaw=instant?desired:getYRot()+net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.wrapDegrees(desired-getYRot()),-8F,8F);
        setYRot(yaw);setYHeadRot(yaw);yBodyRot=yaw;
        if(instant) {yRotO=yaw;yHeadRotO=yaw;yBodyRotO=yaw;}
    }
    private void faceAudience(ServerLevel level) {
        Player p=summoner==null?null:level.getPlayerByUUID(summoner);
        if(p==null||!arenaPlayer(p)||distanceToSqr(p)>48*48)
            p=level.players().stream().filter(this::arenaPlayer).filter(v->distanceToSqr(v)<=48*48).min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if(p!=null) turnToward(p,false);
    }
    private static final class OrbitTrack {
        double angle, swept, path;
        Vec3 last;
        int ticks;
        OrbitTrack(double a,Vec3 p) { angle=a;last=p; }
    }
    private final java.util.Map<java.util.UUID,OrbitTrack> orbitTracks=new java.util.HashMap<>();
    private int repulseCooldown;
    private boolean detectOrbit(ServerLevel server) {
        if(repulseCooldown>0) {repulseCooldown--;orbitTracks.clear();return false;}
        if(attack()==TRANSITION||attack()==REPULSE||attack()==AWAKENING||attack()==LAST_STAND) {orbitTracks.clear();return false;}
        var valid=new java.util.HashSet<java.util.UUID>();
        for(Player p:server.players()) {
            if(!ready(p)||!hasLineOfSight(p)) continue;
            double dx=p.getX()-getX(),dz=p.getZ()-getZ(),radius=Math.hypot(dx,dz);
            if(radius<1.6||radius>5.5||Math.abs(p.getY()-getY())>2.5) continue;
            var id=p.getUUID();valid.add(id);
            double angle=Math.atan2(dz,dx);
            OrbitTrack track=orbitTracks.computeIfAbsent(id,k->new OrbitTrack(angle,p.position()));
            double change=Math.atan2(Math.sin(angle-track.angle),Math.cos(angle-track.angle));
            double moved=Math.hypot(p.getX()-track.last.x,p.getZ()-track.last.z);
            track.angle=angle;track.last=p.position();track.ticks++;
            // Require sustained movement, not just camera rotation or the boss moving past a stationary player.
            if(moved<.025||moved>1.5||Math.abs(change)>.75) {track.swept*=.85;track.path*=.9;}
            else {track.swept+=change;track.path+=moved;}
            if(track.ticks>100) {track.ticks=50;track.swept*=.5;track.path*=.5;}
            if(Math.abs(track.swept)>=Math.PI*1.1&&track.path>=8&&track.ticks>=22) {
                orbitTracks.clear();repulseCooldown=180;begin(REPULSE,null);
                setDeltaMovement(0,getDeltaMovement().y,0);
                return true;
            }
        }
        orbitTracks.keySet().retainAll(valid);
        return false;
    }
    private final java.util.Map<java.util.UUID,Long> entrants=new java.util.HashMap<>();
    private boolean ready(Player p) { return arenaPlayer(p)&&!p.isCreative()&&(arenaAltar==null||entrants.getOrDefault(p.getUUID(),Long.MAX_VALUE)<=level().getGameTime()); }
    public boolean protects(net.minecraft.core.BlockPos p) { return arenaAltar!=null&&ArenaEnvironment.room(arenaAltar,p); }
    public boolean lastStandPending() { return !lastStandUsed; }
    private record SoulOrb(Vec3 pos,Vec3 velocity,int life) {}
    private final java.util.List<SoulOrb> orbs=new java.util.ArrayList<>();
    private void beginLastStand() {
        lastStandUsed=true;
        entityData.set(ATTACK,LAST_STAND); entityData.set(FRAME,0); attackClock=0;
        orbs.clear(); getNavigation().stop(); setDeltaMovement(Vec3.ZERO);
        lastStandCenter=arenaAltar==null?position():new Vec3(arenaAltar.getX()+.5,arenaAltar.getY()+1,arenaAltar.getZ()+.5);
        if(arenaAltar!=null) teleportTo(lastStandCenter.x,lastStandCenter.y,lastStandCenter.z);
        setTarget(null); entryGrace=0; effectQueue.clear();
        playSound(SoundEvents.WITHER_SPAWN,1.3F,.7F);
        if(level() instanceof ServerLevel server)speak(server,"laststand");
    }
    private void lastStand(ServerLevel server) {
        getNavigation().stop(); setTarget(null); setDeltaMovement(0,getDeltaMovement().y,0);
        int t=frame()+1;entityData.set(FRAME,t);
        double x=lastStandCenter.x,y=lastStandCenter.y+1.3,z=lastStandCenter.z;
        if(t%5==0) {circle(server,x,y-.8,z,3,ParticleTypes.SOUL_FIRE_FLAME);circle(server,x,y-.8,z,4,ParticleTypes.CRIT);}
        // Twelve waves: cardinal curtains, diagonal curtains, rotating radial volleys.
        int wave=(t-1)/20,step=(t-1)%20;
        if(wave<12&&step==12) playSound(SoundEvents.WITHER_SHOOT,1.1F,.7F+wave*.035F);
        if(wave<12 && step<=12) {
            double angle=wave*Math.PI/4;
            if(wave>=8) {
                for(int n=0;n<12;n++) {
                    if((n+wave)%4==0) continue;
                    double a=angle+n*Math.PI/6;
                    Vec3 outward=new Vec3(Math.cos(a),0,Math.sin(a));
                    Vec3 origin=new Vec3(x,y,z).add(outward.scale(15));
                    Vec3 velocity=new Vec3(-outward.x,0,-outward.z).scale(.576);
                    warnOrLaunch(server,step,origin,velocity);
                }
            } else {
                Vec3 axis=new Vec3(Math.cos(angle),0,Math.sin(angle));
                Vec3 across=new Vec3(-axis.z,0,axis.x);
                for(int sign:new int[]{-1,1}) for(int lane=-3;lane<=3;lane++) {
                    if(Math.floorMod(lane+wave+(sign>0?1:0),4)==0) continue;
                    double offset=lane*3.4+(wave%2==0?0:1.2);
                    Vec3 origin=new Vec3(x,y,z).add(axis.scale(sign*14.8)).add(across.scale(offset));
                    Vec3 velocity=axis.scale(-sign*(wave<4?.56:.656));
                    warnOrLaunch(server,step,origin,velocity);
                }
            }
        }
        for(var it=orbs.listIterator();it.hasNext();) {
            SoulOrb orb=it.next();Vec3 next=orb.pos().add(orb.velocity());
            boolean hit=false;
            for(Player p:server.players()) if(ready(p)&&p.getBoundingBox().inflate(.25).intersects(new net.minecraft.world.phys.AABB(orb.pos(),next).inflate(.35))) {
                strike(p,13); hit=true;break;
            }
            if(hit||orb.life()<=1||!inside(next.x,next.y,next.z,false)) {it.remove();continue;}
            fx(server,ParticleTypes.SOUL_FIRE_FLAME,next.x,next.y,next.z,6,.12,.12,.12,.01);
            fx(server,ParticleTypes.CRIT,next.x,next.y,next.z,2,.08,.08,.08,.01);
            it.set(new SoulOrb(next,orb.velocity(),orb.life()-1));
        }
        if(t>=LAST_STAND_DURATION) {orbs.clear();finish();cooldown=30;}
    }
    private void warnOrLaunch(ServerLevel server,int step,Vec3 origin,Vec3 velocity) {
        if(step<12&&step%3==0) {
            fx(server,ParticleTypes.SOUL_FIRE_FLAME,origin.x,origin.y,origin.z,7,.2,.3,.2,.01);
            for(int i=1;i<=5;i++) {
                Vec3 p=origin.add(velocity.scale(i*3));
                fx(server,ParticleTypes.SMOKE,p.x,p.y,p.z,1,0,0,0,0);
            }
        }
        if(step==12) orbs.add(new SoulOrb(origin,velocity,66));
    }
    private Vec3 dashStart=Vec3.ZERO;
    private Vec3 dashLastPosition=Vec3.ZERO;
    private int dashLastTick=-1,dashBlockedTicks;
    private boolean dashStopped;
    private final java.util.Set<java.util.UUID> dashHits=new java.util.HashSet<>();
    private static final TicketType<net.minecraft.core.BlockPos> ARENA_TICKET=TicketType.create("ashenruins_arena",java.util.Comparator.comparingLong(net.minecraft.core.BlockPos::asLong),40);
    private boolean inside(double x,double y,double z,boolean boss) {
        if(arenaAltar==null) return true;
        double dx=Math.abs(x-arenaAltar.getX()-.5),dz=Math.abs(z-arenaAltar.getZ()-.5),m=boss?1.5:0;
        if(boss&&trialStage>=TRIAL_COMBAT&&(dx>14.5||dz>14.5||dx+dz>24.5))return false;
        // Keep the Sovereign below the upper terraces, without changing player access.
        return dx<=23.5-m && dz<=23.5-m && dx+dz<=39-2*m && y>=arenaAltar.getY()-.5 && y<=arenaAltar.getY()+(boss?(trialStage<TRIAL_COMBAT?12:4.5):16);
    }
    private boolean arenaPlayer(Player p) { return p.isAlive()&&!p.isSpectator()&&inside(p.getX(),p.getY(),p.getZ(),false); }
    @Override public void move(MoverType type,Vec3 delta) {
        if(arenaAltar!=null&&!level().isClientSide&&trialStage<TRIAL_COMBAT)return;
        if(arenaAltar!=null&&!level().isClientSide&&!inside(getX()+delta.x,getY()+delta.y,getZ()+delta.z,true)) {
            double lo=0,hi=1;
            for(int i=0;i<12;i++) { double mid=(lo+hi)*.5; if(inside(getX()+delta.x*mid,getY()+delta.y*mid,getZ()+delta.z*mid,true)) lo=mid; else hi=mid; }
            delta=delta.scale(lo);
        }
        // Vanilla step-up collision can raise the actual position beyond the requested delta.
        // Validate the final position too, even when a charge climbs a ledge.
        Vec3 before=position();
        super.move(type,delta);
        if(arenaAltar!=null&&!level().isClientSide&&isAlive()&&!inside(getX(),getY(),getZ(),true)) {
            if(inside(before.x,before.y,before.z,true)) setPos(before.x,before.y,before.z);
            else teleportTo(arenaAltar.getX()+.5,arenaAltar.getY()+1,arenaAltar.getZ()+.5);
            setDeltaMovement(Vec3.ZERO);
            getNavigation().stop();
        }
    }
    @Override public void tick() {
        if(!level().isClientSide&&speechTicks()>0)entityData.set(SPEECH,speechTicks()-1);
        if(level() instanceof ServerLevel server && isAlive()&&arenaAltar!=null) {
            if(!inside(getX(),getY(),getZ(),true)) {
                teleportTo(arenaAltar.getX()+.5,arenaAltar.getY()+1,arenaAltar.getZ()+.5);
                setDeltaMovement(Vec3.ZERO);
                getNavigation().stop();
            }
            server.getChunkSource().addRegionTicket(ARENA_TICKET,new net.minecraft.world.level.ChunkPos(blockPosition()),2,arenaAltar);
            if(tickCount%100==0 && !server.players().stream().anyMatch(this::arenaPlayer)) ArenaEnvironment.refresh(server,arenaAltar);
            entrants.keySet().removeIf(id->server.players().stream().noneMatch(p->p.getUUID().equals(id)&&arenaPlayer(p)));
            for(Player p:server.players()) if(arenaPlayer(p)) entrants.putIfAbsent(p.getUUID(),server.getGameTime()+60);
            if(server.players().stream().anyMatch(this::arenaPlayer)) {
                if(emptySince>=0) entryGrace=60;
                emptySince=-1;
                if(trialStage<TRIAL_COMBAT){setNoGravity(true);audienceTick(server);}
                if(tickCount%20==1) EmpressAttendant.gather(server,this,arenaAltar);
                if(trialStage>0){if(gateTicks<30){gateTicks++;if(gateTicks%6==0){ArenaTrial.gateRows(server,arenaAltar,gateTicks/6);playSound(SoundEvents.IRON_DOOR_CLOSE,1.2F,.65F);}}else if(tickCount%20==1)ArenaTrial.gates(server,arenaAltar,true);}
            }
            else {
                if(emptySince<0) emptySince=server.getGameTime();
                long alone=server.getGameTime()-emptySince;
                if(alone>0&&alone%20==0) heal(getMaxHealth()*.05F);
                if(server.getGameTime()-emptySince>=400) { ArenaTrial.release(server,this,arenaAltar);bar.removeAllPlayers(); discard(); return; }
                setTarget(null); getNavigation().stop(); orbs.clear(); orbitTracks.clear(); if(trialStage>=TRIAL_COMBAT&&attack()!=AWAKENING&&attack()!=LAST_STAND) { entityData.set(ATTACK,IDLE); entityData.set(FRAME,0); attackClock=0; }
                setDeltaMovement(0,getDeltaMovement().y,0);
            }
        }
        if(level() instanceof ServerLevel server&&isAlive()&&arenaAltar==null&&tickCount%40==1){if(commandCourtCenter==null)commandCourtCenter=position();EmpressAttendant.gatherCommand(server,this,commandCourtCenter);}
        super.tick();
        if(level() instanceof ServerLevel && !isRemoved()) flushEffects();
    }
    public void bindArena(net.minecraft.core.BlockPos pos) { arenaAltar = pos.immutable();trialStage=0;entityData.set(MUSIC_STAGE,0);entityData.set(ATTACK,THRONE); }
    private final java.util.List<SovereignFx.Puff> effectQueue=new java.util.ArrayList<>();
    private int effectEpoch, effectMove=-1, effectFrame=-1;
    private void fx(ServerLevel server,ParticleOptions type,double x,double y,double z,int count,double sx,double sy,double sz,double speed) {
        if(effectQueue.size()>=900) return;
        int kind=SovereignFx.kind(type);
        if(kind<0) return;
        effectQueue.add(new SovereignFx.Puff(kind,x,y,z,Math.min(64,count), (float)sx,(float)sy,(float)sz,(float)speed));
    }
    private void flushEffects() {
        int move=isDeadOrDying()?-2:attack(), t=isDeadOrDying()?deathTime:frame();
        boolean changed=move!=effectMove||t<effectFrame;
        if(changed) {
            effectEpoch++;
            effectMove=move;
            if(move==IDLE) effectQueue.clear();
        }
        effectFrame=t;
        if(changed||!effectQueue.isEmpty()) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntity(this,
                new SovereignFx(getId(),effectEpoch,move,java.util.List.copyOf(effectQueue)));
            effectQueue.clear();
        }
    }
    private int cooldown = 45;
    private int lastAttack;
    private double attackClock;
    private Vec3 stormCenter=Vec3.ZERO;
    public float animationRate() { return attack()==THRONE||attack()==THRONE_LEAP||attack()==TRANSITION||attack()==AWAKENING||attack()==LAST_STAND||attack()==REPULSE?1F:phase()==1?1.15F:phase()==2?1.35F:1.55F; }
    private float damage(float base) { return base*(phase()==1?1.02F:phase()==2?1.16F:1.32F); }
    private boolean strike(Player p,float base) { return p.hurt(damageSources().mobAttack(this),damage(base)); }
    private Vec3 eruptionCenter = Vec3.ZERO;
    private Vec3 direction = new Vec3(0,0,1);

    public Sovereign(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        xpReward = 0;
    }
    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 750).add(Attributes.ARMOR, 18)
                .add(Attributes.ARMOR_TOUGHNESS, 8).add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.MOVEMENT_SPEED, .27).add(Attributes.STEP_HEIGHT, 1.25).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.ATTACK_DAMAGE, 16);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PHASE, 1); builder.define(ATTACK, AWAKENING); builder.define(FRAME, 0);
        builder.define(MUSIC_STAGE,2);builder.define(SPEECH,0);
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
        tag.putInt("TrialWaveCount",TRIAL_WAVES);tag.putInt("GateTicks",gateTicks);tag.putInt("TrialStage",trialStage);tag.putInt("TrialWait",trialWait);tag.putInt("TrialSpawned",trialSpawned);tag.putInt("TrialLeap",trialLeap);
        tag.putBoolean("AudienceGreeted",audienceGreeted);
        tag.putDouble("ThroneX",throneStart.x);tag.putDouble("ThroneY",throneStart.y);tag.putDouble("ThroneZ",throneStart.z);
        tag.putLong("ArenaEmptySince",emptySince);
        if(attack()==AWAKENING) tag.putInt("AwakeningFrame",frame());
        if(summoner!=null) tag.putUUID("Summoner",summoner);
        tag.putBoolean("LastStandUsed",lastStandUsed);
        if(attack()==LAST_STAND) {tag.putInt("LastStandFrame",frame());tag.putDouble("LastStandX",lastStandCenter.x);tag.putDouble("LastStandY",lastStandCenter.y);tag.putDouble("LastStandZ",lastStandCenter.z);}
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag); entityData.set(PHASE, Math.max(1, Math.min(3, tag.getInt("AshenPhase"))));
        arenaAltar = tag.contains("ArenaAltar") ? net.minecraft.core.BlockPos.of(tag.getLong("ArenaAltar")) : null;
        victoryRewardCreated = tag.getBoolean("VictoryRewardCreated");
        int savedStage=tag.contains("TrialStage")?tag.getInt("TrialStage"):TRIAL_COMBAT;
        int oldWaveCount=tag.contains("TrialWaveCount")?tag.getInt("TrialWaveCount"):3;
        boolean finishingOldTrial=tag.contains("TrialStage")&&savedStage>TRIAL_WAVES&&savedStage<=oldWaveCount;
        if(tag.contains("TrialStage")){
            if(savedStage==oldWaveCount+1)savedStage=TRIAL_LEAP_STAGE;
            else if(savedStage>=oldWaveCount+2)savedStage=TRIAL_COMBAT;
            else if(finishingOldTrial)savedStage=TRIAL_WAVES;
        }
        trialStage=Math.max(0,Math.min(TRIAL_COMBAT,savedStage));
        entityData.set(MUSIC_STAGE,trialStage==0?0:trialStage<TRIAL_LEAP_STAGE?1:2);
        gateTicks=tag.getInt("GateTicks");trialWait=tag.getInt("TrialWait");trialSpawned=finishingOldTrial?ArenaTrial.waveSize(TRIAL_WAVES):tag.getInt("TrialSpawned");trialLeap=tag.getInt("TrialLeap");
        audienceGreeted=tag.getBoolean("AudienceGreeted");throneStart=new Vec3(tag.getDouble("ThroneX"),tag.getDouble("ThroneY"),tag.getDouble("ThroneZ"));
        emptySince=tag.contains("ArenaEmptySince")?tag.getLong("ArenaEmptySince"):-1;
        entityData.set(ATTACK,tag.contains("AwakeningFrame")?AWAKENING:IDLE);
        entityData.set(FRAME,tag.contains("AwakeningFrame")?Math.max(0,Math.min(AWAKENING_DURATION-1,tag.getInt("AwakeningFrame"))):0);
        if(trialStage<TRIAL_COMBAT&&arenaAltar!=null){entityData.set(ATTACK,trialStage==TRIAL_LEAP_STAGE?THRONE_LEAP:THRONE);setNoGravity(true);}else{trialStage=TRIAL_COMBAT;setNoGravity(false);}
        lastStandUsed=tag.getBoolean("LastStandUsed");
        summoner=tag.hasUUID("Summoner")?tag.getUUID("Summoner"):null;
        var movementAttribute=getAttribute(Attributes.MOVEMENT_SPEED);
        if(movementAttribute!=null&&(Math.abs(movementAttribute.getBaseValue()-.26)<.00001||Math.abs(movementAttribute.getBaseValue()-.29)<.00001)) movementAttribute.setBaseValue(.27);
        var healthAttribute=getAttribute(Attributes.MAX_HEALTH);
        if(healthAttribute!=null&&(healthAttribute.getBaseValue()==500||healthAttribute.getBaseValue()==1000)) {
            float oldMax=getMaxHealth(), oldHealth=getHealth();
            healthAttribute.setBaseValue(750);
            setHealth(oldHealth/oldMax*getMaxHealth());
        }
        if(tag.contains("LastStandFrame")) {
            lastStandUsed=true;entityData.set(PHASE,3);entityData.set(ATTACK,LAST_STAND);entityData.set(FRAME,Math.max(0,Math.min(LAST_STAND_DURATION-1,tag.getInt("LastStandFrame"))));
            lastStandCenter=tag.contains("LastStandX")?new Vec3(tag.getDouble("LastStandX"),tag.getDouble("LastStandY"),tag.getDouble("LastStandZ")):arenaAltar==null?position():new Vec3(arenaAltar.getX()+.5,arenaAltar.getY()+1,arenaAltar.getZ()+.5);
        }
    }
    public static final int DEFEAT_DURATION=180;
    @Override protected void tickDeath() {
        deathTime++;
        getNavigation().stop();
        setTarget(null);
        setDeltaMovement(0,getDeltaMovement().y,0);
        if(level() instanceof ServerLevel server) {
            if(arenaAltar!=null) server.getChunkSource().addRegionTicket(ARENA_TICKET,new net.minecraft.world.level.ChunkPos(blockPosition()),2,arenaAltar);
            if(deathTime==1) {speak(server,"defeat");bar.setProgress(0);playSound(SoundEvents.BLAZE_AMBIENT,1F,.45F);}
            if(deathTime==48) playSound(SoundEvents.ANVIL_LAND,.85F,.65F);
            if(deathTime>=125&&deathTime%4==0)
                fx(server,ParticleTypes.SOUL_FIRE_FLAME,getX(),getY()+1.1,getZ(),12,.55,.65,.55,.04);
            if(deathTime>=DEFEAT_DURATION&&!isRemoved()) {
                if(!victoryRewardCreated&&arenaAltar!=null) {
                    victoryRewardCreated=true;
                    if(server.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBLOOT)) VictoryReward.create(server,arenaAltar);
                }
                if(arenaAltar!=null)ArenaTrial.release(server,this,arenaAltar);
                bar.removeAllPlayers();
                server.sendParticles(ParticleTypes.SMOKE,getX(),getY()+1.1,getZ(),60,.65,.8,.65,.08);
                server.broadcastEntityEvent(this,(byte)60);
                remove(RemovalReason.KILLED);
            }
        }
    }
    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel server)) return;
        bar.setProgress(getHealth() / getMaxHealth());
        bar.setName(Component.translatable("boss.ashenruins.phase", getDisplayName(), Component.translatable("phase.ashenruins."+phase())));
        bar.setColor(phase() == 1 ? BossEvent.BossBarColor.YELLOW : phase() == 2 ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.PURPLE);
        if (!isAlive()||trialStage<TRIAL_COMBAT) return;
        if(arenaAltar!=null) {
            if(emptySince>=0) { setTarget(null); getNavigation().stop(); return; }
            if(getTarget() instanceof Player p&&!ready(p)) setTarget(null);
            if(getTarget()==null) {
                Player closest=null; double best=Double.MAX_VALUE;
                for(Player p:server.players()) if(ready(p)&&hasLineOfSight(p)&&distanceToSqr(p)<best) {closest=p;best=distanceToSqr(p);}
                if(closest!=null) setTarget(closest);
            }
        }
        if(attack()==AWAKENING) {
            getNavigation().stop(); setTarget(null); faceAudience(server);
            setDeltaMovement(0,getDeltaMovement().y,0);
            int t=frame()+1;
            entityData.set(FRAME,t);
            if(t==1) playSound(SoundEvents.BLAZE_AMBIENT,1F,.45F);
            if(t==32) playSound(SoundEvents.ANVIL_LAND,.65F,.7F);
            if(t==48) playSound(SoundEvents.IRON_GOLEM_ATTACK,.9F,.8F);
            if(t<=150&&t%5==0) fx(server,ParticleTypes.SMOKE,getX(),getY()+.25,getZ(),12,1.0,.15,1.0,.02);
            if(t>=45&&t<=150&&t%6==0) circle(server,getX(),getY(),getZ(),2.1,ParticleTypes.SOUL_FIRE_FLAME);
            if(t==70) {
                playSound(SoundEvents.ANVIL_LAND,.8F,.65F);
                fx(server,ParticleTypes.CLOUD,getX(),getY()+.2,getZ(),24,.7,.1,.7,.04);
            }
            if(t==139) {
                playSound(SoundEvents.WITHER_SPAWN,1F,.75F);
                fx(server,ParticleTypes.FLAME,getX(),getY()+1.0,getZ(),45,1.2,.7,1.2,.03);
            }
            if(t==160) playSound(SoundEvents.BLAZE_SHOOT,.8F,.65F);
            if(t>=AWAKENING_DURATION) { finish(); entryGrace=60; cooldown=8; }
            return;
        }
        if(attack()==LAST_STAND) {if(entryGrace>0){entryGrace--;getNavigation().stop();setTarget(null);return;}lastStand(server);return;}
        checkLastStand();
        if(attack()==LAST_STAND) return;
        if(entryGrace>0) {entryGrace--;getNavigation().stop();setTarget(null);faceAudience(server);return;}
        int desired = getHealth() <= getMaxHealth() * .30 ? 3 : getHealth() <= getMaxHealth() * .65 ? 2 : 1;
        if (desired > phase()) {
            entityData.set(PHASE, desired); begin(TRANSITION, null); speak(server,desired==2?"phase2":"phase3");
            playSound(SoundEvents.WITHER_SPAWN, 1F, .75F);
        }
        if(detectOrbit(server)) return;
        if (attack() != IDLE) {
            getNavigation().stop();
            if (attack() == BURST || attack() == COMBO || attack() == DASH || attack() == GUARD || attack()==THRUST || attack()==BASH || attack()==ROYAL_COMBO || attack()==CRESCENT) {
                float yaw = (float)(Math.atan2(-direction.x, direction.z) * 180 / Math.PI);
                setYRot(yaw); setYHeadRot(yaw); yBodyRot = yaw;
            }
            // Advance virtual animation frames individually so no impact tick is skipped.
            attackClock += animationRate();
            int active=attack(), until=(int)attackClock;
            while(attack()==active && frame()<until) {
                int tick=frame()+1;
                entityData.set(FRAME,tick);
                perform(server,tick);
            }
            return;
        }
        if (cooldown > 0) cooldown--;
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) { getNavigation().stop(); return; }
        double distance = Math.hypot(target.getX()-getX(),target.getZ()-getZ());
        double heightDifference=Math.abs(target.getY()-getY());
        if(heightDifference>5 && distance<4.5) {if(tickCount%8==0)getNavigation().moveTo(target,1.30+(phase()-1)*.26);return;}
        if(cooldown<=0&&distance<1.6&&heightDifference>1&&heightDifference<=5&&hasLineOfSight(target)) {begin(SLAM,target);return;}
        getLookControl().setLookAt(target, 30F, 30F);
        if (distance > 4.5) {
            if (tickCount % 5 == 0 || getNavigation().isDone()) getNavigation().moveTo(target, 1.30 + (phase()-1)*.26);
        } else if(cooldown>0&&distance>.1&&heightDifference<=3) {
            // Recover while circling rather than remaining motionless between attacks.
            if(tickCount%5==0||getNavigation().isDone()) {
                double dx=(target.getX()-getX())/distance,dz=(target.getZ()-getZ())/distance;
                double forward=distance>3.7?1.0:distance<2.1?-.7:.15;
                double x=getX()+dx*forward-dz*strafeSign*2.7;
                double z=getZ()+dz*forward+dx*strafeSign*2.7;
                if(inside(x,getY(),z,true)) getNavigation().moveTo(x,getY(),z,1.12+(phase()-1)*.13);
                else {strafeSign=-strafeSign;getNavigation().stop();}
            }
        } else getNavigation().stop();
        if (cooldown > 0 || distance > 26 || !hasLineOfSight(target)) return;
        if(distance>10 && lastAttack!=DASH && random.nextFloat()<(phase()==1?.52F:phase()==2?.62F:.72F)) { begin(DASH,target); return; }
        int[] choices = distance > 9 ? (phase()==1?new int[]{BURST,DASH,CRESCENT}:phase()==2?new int[]{BURST,DASH,ERUPTION,METEOR,CRESCENT}:new int[]{DASH,ERUPTION,METEOR,CATACLYSM,SOUL_CROWN,CRESCENT}) :
                phase()==1?new int[]{COMBO,SLAM,GUARD,DASH,THRUST,BASH,ROYAL_COMBO,CRESCENT}:
                phase()==2?new int[]{COMBO,RINGS,ERUPTION,GUARD,DASH,SLAM,THRUST,BASH,METEOR,TEMPEST,ROYAL_COMBO,CRESCENT,SOUL_CROWN}:
                new int[]{COMBO,RINGS,ERUPTION,DASH,THRUST,TEMPEST,CATACLYSM,METEOR,ROYAL_COMBO,CRESCENT,SOUL_CROWN};
        if (phase()==3 && distance<12 && random.nextFloat()<.22F && lastAttack!=CATACLYSM) { begin(CATACLYSM,target); return; }
        int next=choices[random.nextInt(choices.length)];
        if(next==lastAttack) next=choices[(java.util.stream.IntStream.range(0,choices.length).filter(i->choices[i]==lastAttack).findFirst().orElse(0)+1)%choices.length];
        begin(next, target);
    }
    private void begin(int attack, LivingEntity target) {
        entityData.set(ATTACK, attack); entityData.set(FRAME, 0); attackClock=0; getNavigation().stop();
        stormCenter=position();
        if (attack != TRANSITION) lastAttack = attack;
        if (target != null) {
            eruptionCenter=target.position();
            Vec3 delta = new Vec3(target.getX()-getX(), 0, target.getZ()-getZ());
            if (delta.lengthSqr() > .001) direction=delta.normalize();
        }
        playSound(SoundEvents.BLAZE_AMBIENT, 1F, .65F);
    }
    private void finish() {
        entityData.set(ATTACK, IDLE); entityData.set(FRAME, 0); attackClock=0; strafeSign=-strafeSign; cooldown = phase()==1?24:phase()==2?19:15;
    }
    private void perform(ServerLevel server, int t) {
        attackAtmosphere(server,t);
        switch (attack()) {
            case ROYAL_COMBO -> {
                // Three distinct telegraphed hits: shield, blade, then a short final slam.
                if(t<18&&t%4==0) arc(server,4,ParticleTypes.SMOKE);
                if(t==18) {
                    playSound(SoundEvents.SHIELD_BLOCK,1.3F,.7F);
                    arc(server,4,ParticleTypes.CLOUD);
                    for(Player p:players(4.5)) {
                        Vec3 v=p.position().subtract(position());double d=Math.hypot(v.x,v.z);
                        if(d>.01&&d<=4.5&&Math.abs(v.y)<=5&&v.dot(direction)/d>.2&&hasLineOfSight(p)&&strike(p,8+phase()*2)) p.knockback(.8,-v.x,-v.z);
                    }
                }
                if(t>=22&&t<38&&t%4==0) arc(server,7,ParticleTypes.SOUL_FIRE_FLAME);
                if(t==38) {impact();swordSweep(server,7,ParticleTypes.FLAME);hitArc(7,14+phase()*2,.15);}
                if(t>=44&&t<62&&t%4==0) circle(server,getX(),getY(),getZ(),5.5,ParticleTypes.SMOKE);
                if(t==62) {impact();circle(server,getX(),getY(),getZ(),5.5,ParticleTypes.SOUL_FIRE_FLAME);hitCircle(5.5,0,16+phase()*2,true);}
                if(t>=83) finish();
            }
            case CRESCENT -> {
                // Travelling visible crescent, each player can be hit once per wave.
                if(t<24&&t%4==0) lance(server,18,3,ParticleTypes.SMOKE);
                if(t==24) {stormCenter=position();dashHits.clear();playSound(SoundEvents.BLAZE_SHOOT,1.2F,.65F);}
                if(t>=24&&t<=48) {
                    double distance=(t-23)*.75;
                    Vec3 center=stormCenter.add(direction.scale(distance));
                    Vec3 side=new Vec3(-direction.z,0,direction.x);
                    for(int i=-12;i<=12;i++) {
                        double q=i/12.0;
                        Vec3 point=center.add(side.scale(q*3.2)).add(direction.scale(-q*q*1.6));
                        if(inside(point.x,point.y,point.z,false)) fx(server,phase()==3?ParticleTypes.SOUL_FIRE_FLAME:ParticleTypes.FLAME,point.x,point.y+.7,point.z,2,0,.12,0,.01);
                    }
                    for(Player p:players(26)) {
                        Vec3 offset=p.position().subtract(center);
                        double across=offset.dot(side),along=offset.dot(direction);
                        if(Math.abs(across)<3.5&&Math.abs(along+Math.pow(across/3.2,2)*1.6)<1.1&&Math.abs(offset.y)<=5&&hasLineOfSight(p)&&dashHits.add(p.getUUID())) strike(p,12+phase()*2);
                    }
                }
                if(t>=66) finish();
            }
            case SOUL_CROWN -> {
                // Rotating crown of ground sigils, detonating in alternating groups.
                for(int wave=0;wave<3;wave++) {
                    int hit=30+wave*22;
                    for(int n=0;n<6;n++) {
                        double a=n*Math.PI/3+wave*Math.PI/6;
                        double r=wave==1?10:6;
                        Vec3 point=stormCenter.add(Math.cos(a)*r,0,Math.sin(a)*r);
                        if(!inside(point.x,point.y,point.z,false)) continue;
                        if(t>=hit-22&&t<hit&&t%4==0) circle(server,point.x,point.y,point.z,2.1,ParticleTypes.SOUL_FIRE_FLAME);
                        if(t==hit) {column(server,point,2.1,ParticleTypes.SOUL_FIRE_FLAME);hitSpot(point,2.1,12+phase()*2);}
                    }
                    if(t==hit) impact();
                }
                if(t>=94) finish();
            }
            case REPULSE -> {
                if(t<12&&t%3==0) circle(server,getX(),getY(),getZ(),8,ParticleTypes.SOUL_FIRE_FLAME);
                if(t==12) {
                    impact();
                    for(double rad=2;rad<=8;rad+=2) circle(server,getX(),getY(),getZ(),rad,ParticleTypes.CLOUD);
                    for(Player p:players(8)) {
                        Vec3 v=p.position().subtract(position());
                        double d=Math.hypot(v.x,v.z);
                        if(d>8||Math.abs(v.y)>5||!hasLineOfSight(p)) continue;
                        Vec3 out=d>.01?new Vec3(v.x/d,0,v.z/d):direction;
                        strike(p,6);
                        p.setDeltaMovement(out.scale(2.4+phase()*.35).add(0,.65,0));
                        p.hurtMarked=true;
                    }
                }
                if(t>=26) finish();
            }
            case SLAM -> {
                if (t <= 24 && t % 3 == 0) circle(server, getX(), getY(), getZ(), 5.5, ParticleTypes.FLAME);
                if (t == 25) { impact(); hitCircle(5.5, 0, 17 + phase()*3, true); circle(server,getX(),getY(),getZ(),5.5,ParticleTypes.LAVA); }
                if (t >= 43) finish();
            }
            case RINGS -> {
                if (t <= 20 && t%4==0) circle(server,getX(),getY(),getZ(),3,ParticleTypes.SOUL_FIRE_FLAME);
                if (t >= 21 && t <= 41 && (t-21)%5==0) {
                    double radius=3+(t-21)*.45;
                    circle(server,getX(),getY(),getZ(),radius,ParticleTypes.SOUL_FIRE_FLAME);
                    hitCircle(radius+1, Math.max(0,radius-1.5), 13+phase()*2, false);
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
                        if (along>0 && along<18 && side<2.1 && Math.abs(offset.y)<=5 && hasLineOfSight(p)) strike(p, 20+phase()*3);
                    }
                }
                if (t >= 48) finish();
            }
            case COMBO -> {
                if(t<=16 && t%3==0 || t>=24 && t<=34 && t%3==0) arc(server,7,ParticleTypes.FLAME);
                if(t==17 || t==35 || (phase()==3 && t==53)) { arc(server,7,ParticleTypes.LAVA); impact(); hitArc(7,15+phase()*3,.25); }
                if(phase()==3 && t>=40 && t<53 && t%3==0) arc(server,7,ParticleTypes.SOUL_FIRE_FLAME);
                if(t >= (phase()==3?70:52)) finish();
            }
            case ERUPTION -> {
                if(t<=32 && t%4==0) circle(server,eruptionCenter.x,eruptionCenter.y,eruptionCenter.z,4,ParticleTypes.SOUL_FIRE_FLAME);
                if(t==33) {
                    impact();
                    for(int i=0;i<90;i++) { double a=i*Math.PI*2/90; double d=(i%5)*.8;
                        fx(server,ParticleTypes.LAVA,eruptionCenter.x+Math.cos(a)*d,eruptionCenter.y+(i%6)*.65,eruptionCenter.z+Math.sin(a)*d,1,0,0,0,0);
                    }
                    for(Player p:players(26)) if(Math.hypot(p.getX()-eruptionCenter.x,p.getZ()-eruptionCenter.z)<4.5 && Math.abs(p.getY()-eruptionCenter.y)<=5 && hasLineOfSight(p) && strike(p,22+phase()*3)) p.push(0,.8,0);
                }
                if(t>=55) finish();
            }
            case DASH -> {
                if(t<=18 && t%3==0) lance(server,phase()==1?12:phase()==2?16:20,1.8,ParticleTypes.FLAME);
                if(t==19) {dashStart=position();dashLastPosition=position();dashLastTick=tickCount;dashBlockedTicks=0;dashStopped=false;dashHits.clear();playSound(SoundEvents.SHIELD_BLOCK,1.3F,.7F);}
                int end=phase()==1?33:phase()==2?38:43;
                double maxTravel=phase()==1?12:phase()==2?16:20;
                if(t>=19 && t<=end && !dashStopped) {
                    // Vanilla step-height collision resolution handles low ledges, including snow.
                    // Check once per real tick, not once per accelerated animation frame.
                    if(dashLastTick!=tickCount) {
                        double progress=Math.hypot(getX()-dashLastPosition.x,getZ()-dashLastPosition.z);
                        if(horizontalCollision&&progress<.08) dashBlockedTicks++; else dashBlockedTicks=0;
                        dashLastPosition=position();dashLastTick=tickCount;
                        if(dashBlockedTicks>=3) {
                            dashStopped=true;
                            setDeltaMovement(0,getDeltaMovement().y,0);
                            impact();circle(server,getX(),getY(),getZ(),3.5,ParticleTypes.CLOUD);
                            break;
                        }
                    }
                    double remaining=maxTravel-Math.hypot(getX()-dashStart.x,getZ()-dashStart.z);
                    double speed=Math.min(Math.max(0,remaining),(1.0+phase()*.20)*1.04);
                    setDeltaMovement(direction.scale(speed).add(0,getDeltaMovement().y,0));
                    fx(server,phase()==3?ParticleTypes.SOUL_FIRE_FLAME:ParticleTypes.FLAME,getX(),getY()+1,getZ(),20,.7,.5,.7,.03);
                    for(Player p:players(4.0)) {
                        Vec3 v=p.position().subtract(position());
                        double along=v.x*direction.x+v.z*direction.z,side=Math.abs(v.x*direction.z-v.z*direction.x);
                        if(along>=-.75&&along<=3.8&&side<=2.4&&Math.abs(v.y)<=5&&hasLineOfSight(p)&&dashHits.add(p.getUUID())) {
                            if(strike(p,12+phase()*2)) {
                                p.setDeltaMovement(direction.scale(1.7+phase()*.2).add(0,.35,0));
                                p.hurtMarked=true;
                            }
                        }
                    }
                }
                if(t==end+1) {setDeltaMovement(0,getDeltaMovement().y,0);if(!dashStopped){impact();circle(server,getX(),getY(),getZ(),3.5,ParticleTypes.CLOUD);}}
                if(t>=end+10) finish();
            }
            case GUARD -> {
                if(t<=30 && t%5==0) circle(server,getX(),getY(),getZ(),2.8,ParticleTypes.SMOKE);
                if(t==31) { impact(); arc(server,7,ParticleTypes.FLAME); hitArc(7,21+phase()*2,.1); }
                if(t>=50) finish();
            }
            case THRUST -> {
                if(t<18 && t%3==0) lance(server,9,1.2,ParticleTypes.SMOKE);
                if(t==18 || (phase()>1 && t==36)) { impact(); lance(server,9,1.2,ParticleTypes.FLAME); hitLance(9,1.2,20+phase()*3); }
                if(phase()>1 && t>=23 && t<36 && t%3==0) lance(server,9,1.2,ParticleTypes.SOUL_FIRE_FLAME);
                if(t>=(phase()>1?50:34)) finish();
            }
            case BASH -> {
                if(t<19 && t%3==0) arc(server,4,ParticleTypes.SMOKE);
                if(t==19) { impact(); hitArc(5,20+phase()*3,.2); circle(server,getX(),getY(),getZ(),4.5,ParticleTypes.FLAME); }
                if(t==35) { impact(); hitArc(7,22+phase()*3,.35); arc(server,7,ParticleTypes.FLAME); }
                if(t>=23 && t<35 && t%3==0) arc(server,7,ParticleTypes.SMOKE);
                if(t>=49) finish();
            }
            case METEOR -> {
                // Three separately telegraphed columns around the initial target location.
                for(int n=0;n<3;n++) {
                    int hit=27+n*17;
                    double a=n*Math.PI*2/3;
                    Vec3 point=eruptionCenter.add(Math.cos(a)*3.3,0,Math.sin(a)*3.3);
                    if(t>=hit-24 && t<hit && t%3==0) circle(server,point.x,point.y,point.z,3,ParticleTypes.SOUL_FIRE_FLAME);
                    if(t==hit) { impact(); column(server,point,3,phase()==3?ParticleTypes.SOUL_FIRE_FLAME:ParticleTypes.LAVA); hitSpot(point,3.2,24+phase()*3); }
                }
                if(t>=75) finish();
            }
            case TEMPEST -> {
                if(t<25 && t%3==0) circle(server,getX(),getY(),getZ(),7,ParticleTypes.SMOKE);
                if(t==25 || t==45 || (phase()==3 && t==65)) {
                    impact(); circle(server,getX(),getY(),getZ(),7,ParticleTypes.SOUL_FIRE_FLAME);
                    hitCircle(7,0,20+phase()*3,true);
                }
                if(t>25 && t%4==0) circle(server,getX(),getY(),getZ(),6.5,ParticleTypes.FLAME);
                if(t>=(phase()==3?79:59)) finish();
            }
            case CATACLYSM -> {
                // Final-phase ultimate: alternating inner and outer rings, with a safe gap.
                if(t<=35 && t%4==0) {
                    circle(server,stormCenter.x,stormCenter.y,stormCenter.z,5,ParticleTypes.SOUL_FIRE_FLAME);
                    circle(server,stormCenter.x,stormCenter.y,stormCenter.z,10,ParticleTypes.SOUL_FIRE_FLAME);
                }
                if(t==36) { impact(); blastRing(server,5,0,30); }
                if(t>36 && t<58 && t%3==0) { circle(server,stormCenter.x,stormCenter.y,stormCenter.z,9,ParticleTypes.FLAME); circle(server,stormCenter.x,stormCenter.y,stormCenter.z,16,ParticleTypes.FLAME); }
                if(t==58) { impact(); blastRing(server,16,9,33); }
                if(t>58 && t<82 && t%3==0) circle(server,stormCenter.x,stormCenter.y,stormCenter.z,7,ParticleTypes.SOUL_FIRE_FLAME);
                if(t==82) { impact(); blastRing(server,8,0,36); }
                if(t>=104) finish();
            }
            case TRANSITION -> {
                if (t%4==0) {circle(server,getX(),getY(),getZ(),2.5+t*.09,ParticleTypes.SOUL_FIRE_FLAME); fx(server,ParticleTypes.FLAME,getX(),getY()+2,getZ(),24,.7,1.3,.7,.04);}
                if (t==38) { impact(); hitCircle(8,0,18,true); }
                if (t>=55) finish();
            }
        }
    }
    private java.util.List<Player> players(double range) {
        return level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(range,6,range), this::ready);
    }
    private void hitCircle(double outer, double inner, float damage, boolean knockback) {
        for (Player p : players(outer)) {
            double dx=p.getX()-getX(), dz=p.getZ()-getZ(), d=Math.hypot(dx,dz);
            if (d>=inner && d<=outer && Math.abs(p.getY()-getY())<=5 && hasLineOfSight(p)) {
                if (strike(p,damage) && knockback) p.knockback(1.2, -dx, -dz);
            }
        }
    }
    private void circle(ServerLevel server,double x,double y,double z,double r,ParticleOptions particle) {
        int count=Math.max(24,(int)(r*9));
        for(int i=0;i<count;i++) { double a=i*Math.PI*2/count; fx(server,particle,x+Math.cos(a)*r,y+.2,z+Math.sin(a)*r,2,.035,.03,.035,0); }
    }
    private void beam(ServerLevel server, ParticleOptions particle) {
        for(int i=1;i<=36;i++) for(int edge=-1;edge<=1;edge++) {
            double d=i*.5, w=edge*1.8;
            fx(server,particle,getX()+direction.x*d-direction.z*w,getY()+.4,getZ()+direction.z*d+direction.x*w,1,0,0,0,0);
        }
    }
    @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source,float amount) {
        if((trialStage<TRIAL_COMBAT||attack()==AWAKENING||attack()==LAST_STAND) && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        boolean guarding=(attack()==GUARD&&frame()>=8&&frame()<31)
            ||(attack()==DASH&&frame()>=18&&frame()<=(phase()==1?33:phase()==2?38:43))
            ||(attack()==BASH&&frame()>=8&&frame()<=19)
            ||(attack()==ROYAL_COMBO&&frame()>=8&&frame()<=18);
        if(guarding&&source.getEntity()!=null&&!source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            Vec3 v=source.getEntity().position().subtract(position());
            double d=Math.hypot(v.x,v.z);
            if(d>.01&&(v.x*direction.x+v.z*direction.z)/d>.35) {
                playSound(SoundEvents.SHIELD_BLOCK,1F,.85F);
                amount*=.25F;
            }
        }
        boolean damaged=super.hurt(source,amount);
        if(!source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) checkLastStand();
        return damaged;
    }
    private void swordSweep(ServerLevel server,double radius,ParticleOptions type) {
        double heading=Math.atan2(direction.z,direction.x);
        for(int i=0;i<64;i++) {
            double a=heading+(i-31.5)*.045;
            for(int j=0;j<3;j++) {
                double r=radius-j*.6;
                fx(server,type,getX()+Math.cos(a)*r,getY()+1.3+j*.24,getZ()+Math.sin(a)*r,1,0,0,0,0);
            }
        }
        fx(server,ParticleTypes.SWEEP_ATTACK,getX()+direction.x*2,getY()+1.5,getZ()+direction.z*2,5,.9,.3,.9,0);
    }
    private void arc(ServerLevel server,double radius,ParticleOptions type) {
        double heading=Math.atan2(direction.z,direction.x);
        for(int i=0;i<48;i++) {
            double a=heading+(i-23.5)*.045;
            fx(server,type,getX()+Math.cos(a)*radius,getY()+.35,getZ()+Math.sin(a)*radius,1,0,0,0,0);
        }
    }
    private void hitArc(double radius,float damage,double dot) {
        for(Player p:players(radius)) {
            Vec3 v=p.position().subtract(position()); double d=Math.hypot(v.x,v.z);
            if(d>.01 && d<=radius && Math.abs(v.y)<=5 && (v.x*direction.x+v.z*direction.z)/d>=dot && hasLineOfSight(p))
                if(strike(p,damage)) p.igniteForSeconds(3);
        }
    }
    private void lance(ServerLevel server,double range,double width,ParticleOptions type) {
        for(int i=1;i<=range*4;i++) for(int edge=-1;edge<=1;edge++) {
            double d=i*.25,w=edge*width;
            fx(server,type,getX()+direction.x*d-direction.z*w,getY()+.45,getZ()+direction.z*d+direction.x*w,1,0,0,0,0);
        }
    }
    private void hitLance(double range,double width,float power) {
        for(Player p:players(range)) {
            Vec3 v=p.position().subtract(position());
            double along=v.x*direction.x+v.z*direction.z,side=Math.abs(v.x*direction.z-v.z*direction.x);
            if(along>=0 && along<=range && side<=width && Math.abs(v.y)<=5 && hasLineOfSight(p)) strike(p,power);
        }
    }
    private void column(ServerLevel server,Vec3 center,double radius,ParticleOptions particle) {
        for(int n=0;n<96;n++) {
            double a=n*Math.PI*2/96, d=(n%5)*radius/5;
            fx(server,particle,center.x+Math.cos(a)*d,center.y+(n%9)*.55,center.z+Math.sin(a)*d,1,0,0,0,0);
        }
    }
    private void hitSpot(Vec3 spot,double radius,float power) {
        for(Player p:players(28)) if(Math.hypot(p.getX()-spot.x,p.getZ()-spot.z)<=radius && Math.abs(p.getY()-spot.y)<=5&&hasLineOfSight(p))
            if(strike(p,power)) p.push(0,.65,0);
    }
    private void blastRing(ServerLevel server,double outer,double inner,float power) {
        for(double rad=Math.max(1,inner);rad<=outer;rad+=2) circle(server,stormCenter.x,stormCenter.y,stormCenter.z,rad,ParticleTypes.SOUL_FIRE_FLAME);
        for(Player p:players(24)) {
            double d=Math.hypot(p.getX()-stormCenter.x,p.getZ()-stormCenter.z);
            if(d>=inner && d<=outer && Math.abs(p.getY()-stormCenter.y)<=5 && hasLineOfSight(p)) strike(p,power);
        }
    }
    private void attackAtmosphere(ServerLevel server,int t) {
        ParticleOptions flame=phase()==3?ParticleTypes.SOUL_FIRE_FLAME:ParticleTypes.FLAME;
        if(t==1) {
            switch(attack()) {
                case SLAM, CATACLYSM, TEMPEST, TRANSITION -> playSound(SoundEvents.WITHER_AMBIENT,.8F,.65F);
                case DASH,GUARD,BASH,ROYAL_COMBO -> playSound(SoundEvents.SHIELD_BLOCK,1F,.9F);
                case COMBO,THRUST,CRESCENT -> playSound(SoundEvents.PLAYER_ATTACK_SWEEP,1F,.65F);
                default -> playSound(SoundEvents.BLAZE_SHOOT,.8F,.65F);
            }
        }
        if(t%3==0) {
            double a=t*.22;
            for(int n=0;n<6;n++) {
                double angle=a+n*Math.PI/3, r=1.2+(n%2)*.5;
                fx(server,flame,getX()+Math.cos(angle)*r,getY()+.5+(n%3)*.65,getZ()+Math.sin(angle)*r,2,.08,.08,.08,.02);
            }
        }
        boolean sweep=switch(attack()) {
            case COMBO -> t==17||t==35||(phase()==3&&t==53);
            case BASH -> t==35;
            case GUARD -> t==31;
            case ROYAL_COMBO -> t==38;
            case CRESCENT -> t==24;
            default -> false;
        };
        if(sweep) {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP,1.3F,.65F+phase()*.1F);
            swordSweep(server,attack()==CRESCENT?5:7,flame);
        }
        if(attack()==THRUST&&(t==18||phase()>1&&t==36)) {
            playSound(SoundEvents.PLAYER_ATTACK_STRONG,1.2F,.8F);
            lance(server,9,.65,ParticleTypes.CRIT);
        }
        if(attack()==BURST&&t==29) playSound(SoundEvents.GHAST_SHOOT,1.2F,.7F);
        if(attack()==ERUPTION&&t==33||attack()==METEOR&&(t==27||t==44||t==61)||attack()==SOUL_CROWN&&(t==30||t==52||t==74)) playSound(SoundEvents.BLAZE_SHOOT,1.3F,.55F);
        if(attack()==RINGS&&t>=21&&t<=41&&(t-21)%5==0) playSound(SoundEvents.FIRECHARGE_USE,.95F,.6F+(t-21)*.025F);
        if(attack()==DASH&&t==19||attack()==BASH&&t==19||attack()==ROYAL_COMBO&&t==18) playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK,1.1F,.7F);
        if(attack()==REPULSE&&t==12) playSound(SoundEvents.WITHER_SHOOT,1.3F,.65F);
    }
    private void impact() {
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.25F, .65F);
        playSound(SoundEvents.ANVIL_LAND,.55F,.8F);
        if(level() instanceof ServerLevel server) {
            fx(server,ParticleTypes.CRIT,getX(),getY()+.65,getZ(),24,1,.25,1,.12);
            fx(server,ParticleTypes.CLOUD,getX(),getY()+.25,getZ(),18,.75,.1,.75,.07);
        }
    }
}
