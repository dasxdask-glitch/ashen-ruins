package com.ashenruins;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid=AshenRuins.ID,bus=EventBusSubscriber.Bus.GAME)
public final class ArenaTrial {
    private static final String OWNER="AshenTrialOwner";
    private ArenaTrial(){}
    public static boolean isWaveMob(Entity e){return e.getPersistentData().hasUUID(OWNER);}
    public static boolean sameWave(Entity a,Entity b){return isWaveMob(a)&&isWaveMob(b)&&a.getPersistentData().getUUID(OWNER).equals(b.getPersistentData().getUUID(OWNER));}
    private static boolean owned(Mob m,UUID owner){return isWaveMob(m)&&m.getPersistentData().getUUID(OWNER).equals(owner);}
    private static AABB bounds(BlockPos altar){return new AABB(altar).inflate(32,18,32);}
    @SubscribeEvent public static void accept(PlayerInteractEvent.RightClickBlock event){
        if(event.getHand()!=InteractionHand.MAIN_HAND||!event.getItemStack().isEmpty()||!(event.getLevel() instanceof ServerLevel level))return;
        if(!level.getBlockState(event.getPos()).is(AshenRuins.ALTAR.get()))return;
        var boss=level.getEntitiesOfClass(Sovereign.class,bounds(event.getPos()),b->b.boundTo(event.getPos())&&b.waitingAudience()).stream().findFirst().orElse(null);
        if(boss!=null){boss.acceptTrial(level,event.getEntity());event.setCancellationResult(InteractionResult.SUCCESS);event.setCanceled(true);}
    }
    // Only fill existing arena door openings. Never replace terrain or player blocks.
    public static void gates(ServerLevel level,BlockPos altar,boolean closed){gateRows(level,altar,closed?5:0);}
    public static void gateRows(ServerLevel level,BlockPos altar,int rows){
        boolean closed=rows>0;
        for(int axis=0;axis<2;axis++)for(int sign:new int[]{-1,1}){
            BlockPos center=axis==0?altar.offset(sign*23,0,0):altar.offset(0,0,sign*23);
            if(!level.hasChunkAt(center))continue;
            boolean doorway=level.getBlockState(center).isFaceSturdy(level,center,Direction.UP)
                &&!level.getBlockState(center.above(6)).isAir();
            for(int side=-2;side<=2;side++)for(int dy=1;dy<=5;dy++){
                BlockPos pos=center.offset(axis==0?0:side,dy,axis==0?side:0);
                if(!closed){
                    if(level.getBlockState(pos).is(AshenRuins.ARENA_GATE.get()))level.setBlock(pos,Blocks.AIR.defaultBlockState(),3);
                }else if(dy>=6-rows&&doorway&&level.getBlockState(pos).isAir()&&level.getEntitiesOfClass(Player.class,new AABB(pos)).isEmpty()){
                    level.setBlock(pos,AshenRuins.ARENA_GATE.get().defaultBlockState(),3);
                }
            }
        }
    }
    // Elevated diagonal balcony, clear of all four cardinal gate lanes.
    public static Vec3 throne(ServerLevel level,BlockPos altar){
        // Remove the previous version's throne only when its distinctive blocks still match.
        BlockPos old=altar.offset(0,0,13);
        if(level.getBlockState(old.above(3)).is(Blocks.POLISHED_BLACKSTONE_BRICKS)&&level.getBlockState(old.offset(0,6,2)).is(Blocks.GILDED_BLACKSTONE)){
            for(int dx=-2;dx<=2;dx++)for(int dz=-1;dz<=1;dz++)for(int y=1;y<=3;y++){
                BlockPos p=old.offset(dx,y,dz);
                if(level.getBlockState(p).is(y==3?Blocks.POLISHED_BLACKSTONE_BRICKS:Blocks.BLACKSTONE))level.setBlock(p,Blocks.AIR.defaultBlockState(),3);
            }
            for(int dx=-2;dx<=2;dx++)for(int y=4;y<=6;y++){
                BlockPos p=old.offset(dx,y,2);
                if(level.getBlockState(p).is(y==6||Math.abs(dx)==2?Blocks.GILDED_BLACKSTONE:Blocks.POLISHED_BLACKSTONE_BRICKS))level.setBlock(p,Blocks.AIR.defaultBlockState(),3);
            }
        }
        BlockPos seat=altar.offset(11,0,11);
        if(!level.hasChunkAt(seat))return Vec3.atBottomCenterOf(altar.above());
        for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++){
            BlockPos p=seat.offset(dx,7,dz);
            if(level.getBlockState(p).isAir()&&level.getEntitiesOfClass(Player.class,new AABB(p)).isEmpty())
                level.setBlock(p,(Math.abs(dx)==2||Math.abs(dz)==2?Blocks.GILDED_BLACKSTONE:Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState(),3);
        }
        for(int dx:new int[]{-2,2})for(int dz:new int[]{-2,2})for(int y=1;y<7;y++){
            BlockPos p=seat.offset(dx,y,dz);
            if(level.getBlockState(p).isAir()&&level.getEntitiesOfClass(Player.class,new AABB(p)).isEmpty())
                level.setBlock(p,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),3);
        }
        for(int dx=-2;dx<=2;dx++)for(int y=8;y<=11;y++){
            BlockPos p=seat.offset(dx,y,2);
            if(level.getBlockState(p).isAir()&&level.getEntitiesOfClass(Player.class,new AABB(p)).isEmpty())
                level.setBlock(p,(y==11||Math.abs(dx)==2?Blocks.GILDED_BLACKSTONE:Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState(),3);
        }
        return Vec3.atBottomCenterOf(seat.above(8));
    }
    private static final int[][] WAVE_ROLES={{4,2,1},{5,3,1},{6,3,2},{7,4,2},{8,5,2}};
    public static int waveSize(int wave){int[] roles=WAVE_ROLES[Math.max(0,Math.min(WAVE_ROLES.length-1,wave-1))];return roles[0]+roles[1]+roles[2];}
    public static int spawnWave(ServerLevel level,Sovereign boss,BlockPos altar,int wave,int alreadySpawned){
        int[] roles=WAVE_ROLES[Math.max(0,Math.min(WAVE_ROLES.length-1,wave-1))];
        int count=waveSize(wave), spawned=0;
        var players=level.players().stream().filter(p->p.isAlive()&&!p.isSpectator()&&ArenaEnvironment.room(altar,p.blockPosition())).toList();
        if(players.isEmpty())return 0;
        for(int i=alreadySpawned;i<count;i++){
            boolean placed=false;
            EntityType<? extends Mob> type=i<roles[0]?AshenRuins.IMPERIAL_GUARD.get():i<roles[0]+roles[1]?AshenRuins.IMPERIAL_PYROMANCER.get():AshenRuins.IMPERIAL_CLERIC.get();
            for(int attempt=0;attempt<60;attempt++){
                int slot=(i*7+attempt)%60;
                int gate=slot%4, axis=gate/2, sign=gate%2==0?-1:1,dist=20-(slot/4)%5, side=(slot/20)-1;
                BlockPos pos=axis==0?altar.offset(sign*dist,1,side):altar.offset(side,1,sign*dist);
                if(!level.hasChunkAt(pos)||!level.getBlockState(pos.below()).isFaceSturdy(level,pos.below(),Direction.UP)||!level.getFluidState(pos).isEmpty())continue;
                Mob mob=type.create(level);
                if(mob==null)break;
                mob.getPersistentData().putUUID(OWNER,boss.getUUID());
                mob.setPersistenceRequired();
                if(mob instanceof ImperialTroop troop)troop.equip(wave);
                mob.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);
                if(!level.noCollision(mob)||!level.getEntitiesOfClass(Mob.class,mob.getBoundingBox().inflate(.25),m->m.isAlive()).isEmpty())continue;
                if(level.addFreshEntity(mob)){
                    var target=players.stream().min(java.util.Comparator.comparingDouble(mob::distanceToSqr)).orElse(players.get(0));
                    if(!target.isCreative())mob.setTarget(target);
                    spawned++;placed=true;break;
                }
            }
            if(!placed)break; // Retry the same unfilled roster slot on a later tick.
        }
        return spawned;
    }
    public static int remaining(ServerLevel level,Sovereign boss,BlockPos altar){
        var mobs=level.getEntitiesOfClass(Mob.class,bounds(altar),m->m.isAlive()&&owned(m,boss.getUUID()));
        for(Mob mob:mobs){
            if(!ArenaEnvironment.room(altar,mob.blockPosition())){
                mob.teleportTo(altar.getX()+.5,altar.getY()+1,altar.getZ()+.5);mob.setDeltaMovement(Vec3.ZERO);
            }
            if(mob.getTarget()==null||!mob.getTarget().isAlive())
                level.players().stream().filter(p->p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&ArenaEnvironment.room(altar,p.blockPosition()))
                    .min(java.util.Comparator.comparingDouble(mob::distanceToSqr)).ifPresent(mob::setTarget);
        }
        return mobs.size();
    }
    public static void release(ServerLevel level,Sovereign boss,BlockPos altar){
        gates(level,altar,false);
        for(Mob mob:level.getEntitiesOfClass(Mob.class,bounds(altar),m->owned(m,boss.getUUID())))mob.discard();
    }
    public static void cleanupOrphaned(ServerLevel level,BlockPos altar){
        var bosses=level.getEntitiesOfClass(Sovereign.class,bounds(altar),b->b.boundTo(altar)&&b.locksGates());
        if(bosses.isEmpty())gates(level,altar,false);
        for(Mob mob:level.getEntitiesOfClass(Mob.class,bounds(altar),ArenaTrial::isWaveMob)){
            UUID owner=mob.getPersistentData().getUUID(OWNER);
            if(bosses.stream().noneMatch(b->b.getUUID().equals(owner))&&!(level.getEntity(owner) instanceof Sovereign))mob.discard();
        }
    }
}
