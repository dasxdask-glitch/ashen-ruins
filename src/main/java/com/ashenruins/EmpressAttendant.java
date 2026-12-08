package com.ashenruins;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class EmpressAttendant extends PathfinderMob {
    private UUID sovereign;
    private int missingTicks;
    private int seat=-1;
    public EmpressAttendant(EntityType<? extends EmpressAttendant> type,Level level){
        super(type,level);
        setNoAi(true);setPersistenceRequired();setInvulnerable(true);xpReward=0;
    }
    public static AttributeSupplier.Builder attributes(){
        return createMobAttributes().add(Attributes.MAX_HEALTH,20).add(Attributes.MOVEMENT_SPEED,0).add(Attributes.KNOCKBACK_RESISTANCE,1);
    }
    @Override public boolean isPushable(){return false;}
    @Override public boolean isPickable(){return false;}
    @Override public void tick(){
        super.tick();
        if(!(level() instanceof ServerLevel server)) return;
        setDeltaMovement(0,getDeltaMovement().y,0);
        if(sovereign==null){discard();return;}
        if(!(server.getEntity(sovereign) instanceof Sovereign boss)||!boss.isAlive()){
            if(++missingTicks>=60)discard();
            return;
        }
        missingTicks=0;
        Vec3 v=boss.position().subtract(position());
        if(v.horizontalDistanceSqr()>.01){
            float yaw=(float)Math.toDegrees(Math.atan2(-v.x,v.z));
            setYRot(yaw);setYHeadRot(yaw);yBodyRot=yaw;
        }
        int cycle=Math.floorMod(tickCount+getId()*37,320);
        if(cycle==0){
            setCustomName(Component.translatable("praise.ashenruins."+(1+random.nextInt(3))));
            setCustomNameVisible(true);
            if(boss.speechTicks()==0&&random.nextInt(3)==0)server.playSound(null,blockPosition(),AshenRuins.VOICE.get("cheer"+(1+random.nextInt(3))).get(),net.minecraft.sounds.SoundSource.NEUTRAL,.65F,.9F+random.nextFloat()*.2F);
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER,getX(),getY()+2.1,getZ(),3,.25,.15,.25,0);
        }else if(cycle==36)setCustomNameVisible(false);
    }
    @Override public void addAdditionalSaveData(CompoundTag tag){super.addAdditionalSaveData(tag);if(sovereign!=null)tag.putUUID("Sovereign",sovereign);tag.putInt("Seat",seat);}
    @Override public void readAdditionalSaveData(CompoundTag tag){super.readAdditionalSaveData(tag);sovereign=tag.hasUUID("Sovereign")?tag.getUUID("Sovereign"):null;setCustomNameVisible(false);seat=tag.contains("Seat")?tag.getInt("Seat"):-1;}
    public static void gather(ServerLevel level,Sovereign boss,BlockPos altar){gatherAt(level,boss,Vec3.atBottomCenterOf(altar.above()),20,2,13);}
    public static void gatherCommand(ServerLevel level,Sovereign boss,Vec3 center){gatherAt(level,boss,center,5,-4,4);}
    private static void gatherAt(ServerLevel level,Sovereign boss,Vec3 center,int radius,int low,int high){
        var existing=level.getEntitiesOfClass(EmpressAttendant.class,new net.minecraft.world.phys.AABB(center,center).inflate(36),a->boss.getUUID().equals(a.sovereign));
        int total=radius>=18?32:8;
        boolean[] occupied=new boolean[total];
        for(var a:existing){if(a.seat>=0&&a.seat<total&&!occupied[a.seat])occupied[a.seat]=true;else a.discard();}
        BlockPos origin=BlockPos.containing(center);
        for(int i=0;i<total;i++)if(!occupied[i]){
            double angle=(i+.5)*2*Math.PI/total;
            boolean spawned=false;
            for(int offset=0;offset<=3&&!spawned;offset++){
                int rr=radius-offset-(i%2==0?0:2);int dx=(int)Math.round(Math.cos(angle)*rr),dz=(int)Math.round(Math.sin(angle)*rr);
                for(int dy=high;dy>=low;dy--){
                    BlockPos pos=origin.offset(dx,dy,dz);
                    if(!level.hasChunkAt(pos)||!level.getBlockState(pos.below()).isFaceSturdy(level,pos.below(),Direction.UP)||!level.getBlockState(pos).isAir()||!level.getBlockState(pos.above()).isAir()||!level.getFluidState(pos).isEmpty())continue;
                    EmpressAttendant a=AshenRuins.ATTENDANT.get().create(level);
                    if(a==null)break;
                    a.sovereign=boss.getUUID();a.seat=i;a.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);
                    a.setCustomName(Component.translatable("praise.ashenruins.1"));a.setCustomNameVisible(true);
                    if(level.noCollision(a)&&level.getEntitiesOfClass(EmpressAttendant.class,a.getBoundingBox().inflate(.3)).isEmpty()&&level.addFreshEntity(a)){spawned=true;break;}
                }
            }
        }
    }
}
