package com.ashenruins;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Mob;

public final class ArenaEnvironment {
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
        for(Mob mob:level.getEntitiesOfClass(Mob.class,new AABB(altar.offset(-23,-2,-23),altar.offset(24,16,24)),
            e->!(e instanceof Sovereign)&&!e.isPersistenceRequired()&&!e.hasCustomName())) mob.discard();
    }
}
