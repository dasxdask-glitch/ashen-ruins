package com.ashenruins;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class VictoryReward {
    private VictoryReward() {}

    public static void create(ServerLevel level, BlockPos altar) {
        BlockPos center = altar.above();
        var rng = level.getRandom();
        List<ItemStack> loot = new ArrayList<>();
        loot.add(new ItemStack(Items.NETHERITE_INGOT, 1 + rng.nextInt(2)));
        loot.add(new ItemStack(Items.DIAMOND, 6 + rng.nextInt(7)));
        loot.add(new ItemStack(Items.ANCIENT_DEBRIS, 2 + rng.nextInt(3)));
        loot.add(new ItemStack(Items.GOLD_INGOT, 12 + rng.nextInt(13)));
        loot.add(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE));
        loot.add(new ItemStack(Items.GOLDEN_APPLE, 2 + rng.nextInt(3)));
        loot.add(new ItemStack(Items.EXPERIENCE_BOTTLE, 16 + rng.nextInt(17)));
        loot.add(new ItemStack(Items.BLAZE_ROD, 4 + rng.nextInt(5)));
        loot.add(new ItemStack(Items.GILDED_BLACKSTONE, 8 + rng.nextInt(9)));
        if (rng.nextFloat() < .25F) loot.add(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE));
        if (rng.nextFloat() < .15F) loot.add(new ItemStack(Items.NETHERITE_SCRAP, 4));
        BlockPos rewardPos = null;
        // Prefer the exact center. If blocked, choose another clear floor-level
        // location within three blocks of the altar; never overwrite a chest or build.
        for (int radius=0; radius<=3 && rewardPos==null; radius++) {
            for (int dx=-radius; dx<=radius && rewardPos==null; dx++) {
                for (int dz=-radius; dz<=radius; dz++) {
                    if (Math.max(Math.abs(dx),Math.abs(dz))!=radius) continue;
                    BlockPos p=center.offset(dx,0,dz);
                    if (level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()
                        && level.getBlockState(p.below()).isFaceSturdy(level,p.below(),net.minecraft.core.Direction.UP)) {
                        if (level.setBlock(p,Blocks.CHEST.defaultBlockState(),3)
                            && level.getBlockEntity(p) instanceof ChestBlockEntity chest) {
                            chest.setCustomName(Component.translatable("container.ashenruins.victory"));
                            // Scatter rewards among unique slots.
                            List<Integer> slots = new ArrayList<>();
                            for (int slot=0; slot<chest.getContainerSize(); slot++) slots.add(slot);
                            for (ItemStack stack : loot) chest.setItem(slots.remove(rng.nextInt(slots.size())),stack);
                            chest.setChanged();
                            rewardPos=p;
                            break;
                        }
                    }
                }
            }
        }
        // A completely obstructed altar must not destroy player blocks or lose rewards.
        boolean chestCreated=rewardPos!=null;
        if (!chestCreated) {
            rewardPos=center;
            while (!level.getBlockState(rewardPos).isAir() && rewardPos.getY()<level.getMaxBuildHeight()-2)
                rewardPos=rewardPos.above();
            for(ItemStack stack:loot) {
                ItemEntity item=new ItemEntity(level,rewardPos.getX()+.5,rewardPos.getY()+.25,rewardPos.getZ()+.5,stack);
                item.setDefaultPickUpDelay();
                level.addFreshEntity(item);
            }
        }
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,rewardPos.getX()+.5,rewardPos.getY()+.8,rewardPos.getZ()+.5,100,.7,.8,.7,.12);
        level.playSound(null,rewardPos,SoundEvents.PLAYER_LEVELUP,SoundSource.BLOCKS,1F,.9F);
        for (var player:level.players()) {
            if (player.blockPosition().distSqr(altar)<64*64)
                player.displayClientMessage(Component.translatable(chestCreated?"message.ashenruins.victory":"message.ashenruins.reward_dropped"),false);
        }
    }
}
