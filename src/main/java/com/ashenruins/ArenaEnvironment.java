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
        for(BlockPos altar:altars) {ArenaTrial.cleanupOrphaned(level,altar);refresh(level,altar);}
    }
    // The combat room is an octagon, not the full rectangular template or its access shaft.
    static boolean room(BlockPos altar,BlockPos pos) {
        int dx=Math.abs(pos.getX()-altar.getX()),dz=Math.abs(pos.getZ()-altar.getZ()),dy=pos.getY()-altar.getY();
        return dx<=23&&dz<=23&&dx+dz<=38&&dy>=-2&&dy<=15;
    }
    static BlockPos generatedAltar(ServerLevel level,BlockPos pos) {
        var structure=level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE)
            .get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"cinder_colosseum"));
        if(structure==null) return null;
        var start=level.structureManager().getStructureAt(pos,structure);
        if(!start.isValid()) return null;
        var b=start.getBoundingBox();
        return new BlockPos((b.minX()+b.maxX())/2,b.minY()+2,(b.minZ()+b.maxZ())/2);
    }
    public static void refresh(ServerLevel level,BlockPos altar) {
        // Never run the automatic repair around player-placed altars or outside a generated arena.
        BlockPos actual=generatedAltar(level,altar);
        if(actual==null||!actual.equals(altar)) return;
        int ax=altar.getX(),ay=altar.getY(),az=altar.getZ();
        // Only repair lava actually entering the combat room. Leave the lake, roof exterior,
        // natural rock and all access shafts alone. Seal a flooded room edge before drying inside.
        var interior=new java.util.ArrayList<BlockPos>();
        var edges=new java.util.ArrayList<BlockPos>();
        for(int cx=Math.floorDiv(ax-23,16);cx<=Math.floorDiv(ax+23,16);cx++)
            for(int cz=Math.floorDiv(az-23,16);cz<=Math.floorDiv(az+23,16);cz++) {
                LevelChunk chunk=level.getChunkSource().getChunkNow(cx,cz);
                if(chunk==null) continue;
                var sections=chunk.getSections();
                for(int si=0;si<sections.length;si++) {
                    int y0=chunk.getMinBuildHeight()+16*si;
                    if(y0>ay+15||y0+15<ay-2) continue;
                    var section=sections[si];
                    if(!section.maybeHas(st->st.is(Blocks.LAVA))) continue;
                    for(int ly=0;ly<16;ly++) for(int lx=0;lx<16;lx++) for(int lz=0;lz<16;lz++) {
                        if(!section.getBlockState(lx,ly,lz).is(Blocks.LAVA)) continue;
                        BlockPos pos=new BlockPos(cx*16+lx,y0+ly,cz*16+lz);
                        if(!room(altar,pos)) continue;
                        int dx=Math.abs(pos.getX()-ax),dz=Math.abs(pos.getZ()-az),dy=pos.getY()-ay;
                        if(dx==23||dz==23||dx+dz==38||dy<=0||dy==15) edges.add(pos);
                        else interior.add(pos);
                    }
                }
            }
        for(BlockPos pos:edges) if(level.getBlockState(pos).is(Blocks.LAVA)) level.setBlock(pos,Blocks.BLACKSTONE.defaultBlockState(),3);
        for(BlockPos pos:interior) if(level.getBlockState(pos).is(Blocks.LAVA)) level.setBlock(pos,Blocks.AIR.defaultBlockState(),3);
        for(Mob mob:level.getEntitiesOfClass(Mob.class,new AABB(ax-23,ay-2,az-23,ax+24,ay+16,az+24),
            e->room(altar,e.blockPosition())&&!(e instanceof Sovereign)&&!(e instanceof EmpressAttendant)&&!ArenaTrial.isWaveMob(e)&&!e.isPersistenceRequired()&&!e.hasCustomName())) mob.discard();
    }
}
