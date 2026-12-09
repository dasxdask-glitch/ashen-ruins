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
    private static final Direction[] CARDINAL={Direction.NORTH,Direction.EAST,Direction.SOUTH,Direction.WEST};
    private static BlockPos radial(BlockPos altar,Direction side,int distance,int lateral,int height){
        Direction across=side.getClockWise();
        return altar.offset(side.getStepX()*distance+across.getStepX()*lateral,height,side.getStepZ()*distance+across.getStepZ()*lateral);
    }
    // Generated colosseums rotate. Detect the real ladder, not a world-coordinate assumption.
    public static Direction ladderSide(ServerLevel level,BlockPos altar){
        for(Direction side:CARDINAL){
            for(int d=24;d<=26;d++)for(int lateral=-1;lateral<=1;lateral++)for(int y=2;y<=14;y+=2){
                BlockPos p=radial(altar,side,d,lateral,y);
                if(level.hasChunkAt(p)&&level.getBlockState(p).is(Blocks.LADDER))return side;
            }
        }
        return null;
    }
    public static boolean spectatorArea(BlockPos altar,BlockPos pos){
        int x=Math.abs(pos.getX()-altar.getX()),z=Math.abs(pos.getZ()-altar.getZ());
        int rad=Math.max(Math.max(x,z),(x+z+1)/2+3);
        // All four gate axes and royal balconies are forbidden to spectators.
        return x>=5&&z>=5&&rad>=16&&rad<=20&&x+z<=36
            &&!(Math.abs(pos.getX()-altar.getX()-11)<=3&&Math.abs(pos.getZ()-altar.getZ()-11)<=3)
            &&pos.getY()>=altar.getY()+2&&pos.getY()<=altar.getY()+10;
    }
    // Royal platform directly opposite the actual entrance, above the arch, with clear headroom.
    // Return null while the real ladder chunks are loading; never silently place it on the altar.
    public static Vec3 throne(ServerLevel level,BlockPos altar){
        Direction ladder=ladderSide(level,altar);
        if(ladder==null){
            if(ArenaEnvironment.generatedAltar(level,altar)!=null)return null;
            ladder=Direction.EAST;
        }
        Direction side=ladder.getOpposite();
        BlockPos seat=radial(altar,side,19,0,10);
        if(!level.hasChunkAt(seat))return null;
        // Only remove the old platform if its distinctive constructed crest is still present.
        BlockPos old=altar.offset(-20,0,0);
        if(side!=Direction.WEST&&level.hasChunkAt(old)&&level.getBlockState(old.above(9)).is(Blocks.POLISHED_BLACKSTONE_BRICKS)&&level.getBlockState(old.offset(-2,13,0)).is(Blocks.GILDED_BLACKSTONE)){
            for(int dx=-1;dx<=2;dx++)for(int dz=-3;dz<=3;dz++){
                BlockPos p=old.offset(dx,9,dz);
                if(level.getBlockState(p).is(Math.abs(dz)==3||dx==2?Blocks.GILDED_BLACKSTONE:Blocks.POLISHED_BLACKSTONE_BRICKS))level.setBlock(p,Blocks.AIR.defaultBlockState(),3);
            }
            // Do not carve the original outer wall.
        }
        for(int d=17;d<=20;d++)for(int lateral=-3;lateral<=3;lateral++){
            BlockPos p=radial(altar,side,d,lateral,9);
            if(!level.hasChunkAt(p))return null;
            if(level.getBlockState(p).isAir()){
                if(!level.getEntitiesOfClass(Player.class,new AABB(p)).isEmpty())return null;
                level.setBlock(p,(Math.abs(lateral)==3||d==17?Blocks.GILDED_BLACKSTONE:Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState(),3);
            }
        }
        for(int lateral=-2;lateral<=2;lateral++)for(int y=10;y<=13;y++){
            BlockPos p=radial(altar,side,21,lateral,y);
            if(level.getBlockState(p).isAir()&&level.getEntitiesOfClass(Player.class,new AABB(p)).isEmpty())
                level.setBlock(p,(y==13||Math.abs(lateral)==2?Blocks.GILDED_BLACKSTONE:Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState(),3);
        }
        Vec3 center=Vec3.atBottomCenterOf(seat);
        AABB space=new AABB(center.x-.94,center.y,center.z-.94,center.x+.94,center.y+3.9,center.z+.94);
        if(!level.noCollision(null,space))return null;
        return center;
    }
    private static final int[][] WAVE_ROLES={{5,2,1,3,1},{6,3,2,3,2},{7,4,2,4,3}};
    public static int waveSize(int wave){int[] roles=WAVE_ROLES[Math.max(0,Math.min(WAVE_ROLES.length-1,wave-1))];return java.util.Arrays.stream(roles).sum();}
    public static int spawnWave(ServerLevel level,Sovereign boss,BlockPos altar,int wave,int alreadySpawned){
        int[] roles=WAVE_ROLES[Math.max(0,Math.min(WAVE_ROLES.length-1,wave-1))];
        int count=waveSize(wave), spawned=0;
        var players=level.players().stream().filter(p->p.isAlive()&&!p.isSpectator()&&ArenaEnvironment.room(altar,p.blockPosition())).toList();
        if(players.isEmpty())return 0;
        for(int i=alreadySpawned;i<count;i++){
            boolean placed=false;
            int index=i,role=0;
            while(role<roles.length-1&&index>=roles[role]){index-=roles[role];role++;}
            EntityType<? extends Mob> type=switch(role){
                case 0->AshenRuins.IMPERIAL_GUARD.get();
                case 1->AshenRuins.IMPERIAL_PYROMANCER.get();
                case 2->AshenRuins.IMPERIAL_CLERIC.get();
                case 3->AshenRuins.IMPERIAL_SENTINEL.get();
                default->AshenRuins.IMPERIAL_EMBER_KNIGHT.get();
            };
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
