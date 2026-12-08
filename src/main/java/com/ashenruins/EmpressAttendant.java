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
        int cycle=Math.floorMod(tickCount+getId()*17,120);
        if(cycle==0){
            setCustomName(Component.translatable("praise.ashenruins."+(1+random.nextInt(3))));
            setCustomNameVisible(true);
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER,getX(),getY()+2.1,getZ(),3,.25,.15,.25,0);
        }else if(cycle==36)setCustomNameVisible(false);
    }
    @Override public void addAdditionalSaveData(CompoundTag tag){super.addAdditionalSaveData(tag);if(sovereign!=null)tag.putUUID("Sovereign",sovereign);}
    @Override public void readAdditionalSaveData(CompoundTag tag){super.readAdditionalSaveData(tag);sovereign=tag.hasUUID("Sovereign")?tag.getUUID("Sovereign"):null;setCustomNameVisible(false);}
    public static void gather(ServerLevel level,Sovereign boss,BlockPos altar){
        // Stationary spectators on the existing terraces, not on the combat floor.
        for(int i=0;i<6;i++){
            double angle=(i+.5)*Math.PI/3;
            int dx=(int)Math.round(Math.cos(angle)*18),dz=(int)Math.round(Math.sin(angle)*18);
            for(int dy=10;dy>=3;dy--){
                BlockPos pos=altar.offset(dx,dy,dz);
                if(!level.getBlockState(pos.below()).isFaceSturdy(level,pos.below(),Direction.UP)||!level.getFluidState(pos).isEmpty())continue;
                EmpressAttendant attendant=AshenRuins.ATTENDANT.get().create(level);
                if(attendant==null)break;
                attendant.sovereign=boss.getUUID();
                attendant.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);
                if(level.noCollision(attendant)&&level.addFreshEntity(attendant))break;
            }
        }
    }
}
