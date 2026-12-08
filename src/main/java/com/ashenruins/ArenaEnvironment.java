package com.ashenruins;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Mob;

@net.neoforged.fml.common.EventBusSubscriber(modid=AshenRuins.ID,bus=net.neoforged.fml.common.EventBusSubscriber.Bus.GAME)
public final class ArenaEnvironment {
    @net.neoforged.bus.api.SubscribeEvent
    public static void maintain(net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) {
        if(!(event.getLevel() instanceof ServerLevel level)||!level.dimension().equals(net.minecraft.world.level.Level.NETHER)||level.getGameTime()%100!=0) return;
        var structure=level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"cinder_colosseum"));
        if(structure==null) return;
        var seen=new java.util.HashSet<BlockPos>();
        for(var player:level.players()) {
            var start=level.structureManager().getStructureAt(player.blockPosition(),structure);
            if(!start.isValid()) continue;
            var bounds=start.getBoundingBox();
            BlockPos center=new BlockPos((bounds.minX()+bounds.maxX())/2,bounds.minY()+2,(bounds.minZ()+bounds.maxZ())/2);
            if(level.hasChunkAt(center)&&level.getBlockState(center).is(AshenRuins.ALTAR.get())&&seen.add(center)) refresh(level,center);
        }
    }
    private ArenaEnvironment() {}
    public static void refresh(ServerLevel level,BlockPos altar) {
        // Only replace lava, not builds or bedrock. Solidify perimeter lava, drain the interior.
        for(int dx=-28;dx<=28;dx++) for(int dz=-28;dz<=28;dz++) {
            BlockPos column=altar.offset(dx,0,dz);
            if(!level.hasChunkAt(column)) continue;
            for(int dy=-1;dy<=18;dy++) {
                BlockPos p=column.above(dy);
                if(!level.getFluidState(p).is(FluidTags.LAVA)) continue;
                if(level.getBlockState(p).is(Blocks.LAVA)) {
                    boolean perimeter=Math.max(Math.abs(dx),Math.abs(dz))>=24||Math.abs(dx)+Math.abs(dz)>=39||dy>=16||dy<0;
                    level.setBlock(p,(perimeter?Blocks.BLACKSTONE:Blocks.AIR).defaultBlockState(),2);
                }
            }
        }
        for(Mob mob:level.getEntitiesOfClass(Mob.class,new AABB(altar.getX()-23,altar.getY()-2,altar.getZ()-23,altar.getX()+24,altar.getY()+16,altar.getZ()+24),
            e->!(e instanceof Sovereign)&&!e.isPersistenceRequired()&&!e.hasCustomName())) mob.discard();
    }
}
