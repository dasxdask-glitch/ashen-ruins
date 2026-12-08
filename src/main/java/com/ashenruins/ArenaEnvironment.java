package com.ashenruins;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber(modid=AshenRuins.ID,bus=EventBusSubscriber.Bus.GAME)
public final class ArenaEnvironment {
    private ArenaEnvironment() {}
    @SubscribeEvent public static void maintain(LevelTickEvent.Post event) {
        if(!(event.getLevel() instanceof ServerLevel level)||!level.dimension().equals(net.minecraft.world.level.Level.NETHER)||level.getGameTime()%40!=0) return;
        var seenChunks=new HashSet<Long>();
        var altars=new HashSet<BlockPos>();
        // Discover the actual altar in already loaded chunks, not a guessed structure bounding-box center.
        for(var player:level.players()) {
            int cx=player.chunkPosition().x,cz=player.chunkPosition().z;
            for(int x=cx-3;x<=cx+3;x++) for(int z=cz-3;z<=cz+3;z++) {
                long key=net.minecraft.world.level.ChunkPos.asLong(x,z);
                if(!seenChunks.add(key)) continue;
                LevelChunk chunk=level.getChunkSource().getChunkNow(x,z);
                if(chunk==null) continue;
                var sections=chunk.getSections();
                for(int si=0;si<sections.length;si++) {
                    var section=sections[si];
                    if(!section.maybeHas(s->s.is(AshenRuins.ALTAR.get()))) continue;
                    int y0=chunk.getMinBuildHeight()+si*16;
                    for(int ly=0;ly<16;ly++) for(int lz=0;lz<16;lz++) for(int lx=0;lx<16;lx++)
                        if(section.getBlockState(lx,ly,lz).is(AshenRuins.ALTAR.get()))
                            altars.add(new BlockPos(x*16+lx,y0+ly,z*16+lz));
                }
            }
        }
        for(BlockPos altar:altars) refresh(level,altar);
    }
    public static void refresh(ServerLevel level,BlockPos altar) {
        int ax=altar.getX(),ay=altar.getY(),az=altar.getZ();
        // Inspect only loaded sections that contain lava; this also works on older arena layouts.
        for(int cx=Math.floorDiv(ax-28,16);cx<=Math.floorDiv(ax+28,16);cx++)
            for(int cz=Math.floorDiv(az-28,16);cz<=Math.floorDiv(az+28,16);cz++) {
                LevelChunk chunk=level.getChunkSource().getChunkNow(cx,cz);
                if(chunk==null) continue;
                var sections=chunk.getSections();
                for(int si=0;si<sections.length;si++) {
                    int y0=chunk.getMinBuildHeight()+16*si;
                    if(y0>ay+37||y0+15<ay-2) continue;
                    var section=sections[si];
                    if(!section.maybeHas(s->s.is(Blocks.LAVA))) continue;
                    for(int ly=0;ly<16;ly++) {
                        int dy=y0+ly-ay;
                        if(dy<-2||dy>37) continue;
                        for(int lx=0;lx<16;lx++) for(int lz=0;lz<16;lz++) {
                            int dx=cx*16+lx-ax,dz=cz*16+lz-az;
                            int edge=Math.max(Math.abs(dx),Math.abs(dz)),side=Math.min(Math.abs(dx),Math.abs(dz));
                            if(edge>28) continue;
                            boolean shaft=edge>=22&&side<=2&&dy>=16;
                            if(dy>18&&!shaft) continue;
                            if(!section.getBlockState(lx,ly,lz).is(Blocks.LAVA)) continue;
                            BlockPos pos=new BlockPos(ax+dx,ay+dy,az+dz);
                            boolean shell=!shaft&&(edge>=24||Math.abs(dx)+Math.abs(dz)>=39||dy>=16||dy<0);
                            level.setBlock(pos,(shell?Blocks.BLACKSTONE:Blocks.AIR).defaultBlockState(),3);
                        }
                    }
                }
            }
        for(Mob mob:level.getEntitiesOfClass(Mob.class,new AABB(ax-23,ay-2,az-23,ax+24,ay+16,az+24),
            e->!(e instanceof Sovereign)&&!e.isPersistenceRequired()&&!e.hasCustomName())) mob.discard();
    }
}
