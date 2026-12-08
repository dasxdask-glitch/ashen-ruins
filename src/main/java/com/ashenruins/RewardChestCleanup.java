package com.ashenruins;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
@EventBusSubscriber(modid=AshenRuins.ID,bus=EventBusSubscriber.Bus.GAME)
public final class RewardChestCleanup {
    private static final String MARK="ashenruins_victory_chest";
    private static final Map<ServerLevel,Set<BlockPos>> TRACKED=new WeakHashMap<>();
    static void track(ServerLevel level,BlockPos pos,ChestBlockEntity chest) {
        chest.getPersistentData().putBoolean(MARK,true);
        chest.setChanged();
        TRACKED.computeIfAbsent(level,k->new HashSet<>()).add(pos.immutable());
    }
    @SubscribeEvent public static void load(ChunkEvent.Load event) {
        if(event.getLevel() instanceof ServerLevel level&&event.getChunk() instanceof LevelChunk chunk)
            for(var entry:chunk.getBlockEntities().entrySet())
                if(entry.getValue() instanceof ChestBlockEntity chest&&chest.getPersistentData().getBoolean(MARK))
                    TRACKED.computeIfAbsent(level,k->new HashSet<>()).add(entry.getKey().immutable());
    }
    @SubscribeEvent public static void tick(LevelTickEvent.Post event) {
        if(!(event.getLevel() instanceof ServerLevel level)||level.getGameTime()%10!=0) return;
        var positions=TRACKED.get(level);if(positions==null) return;
        for(var it=positions.iterator();it.hasNext();) {
            BlockPos pos=it.next();
            if(!level.hasChunkAt(pos)) {it.remove();continue;}
            if(!(level.getBlockEntity(pos) instanceof ChestBlockEntity chest)||!chest.getPersistentData().getBoolean(MARK)) {it.remove();continue;}
            if(chest.isEmpty()) {
                level.removeBlock(pos,false);
                it.remove();
            }
        }
    }
}
