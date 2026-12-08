package com.ashenruins;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
public final class AshenSeal extends Item {
    public AshenSeal(Properties properties) { super(properties); }
    @Override public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel(); var player = context.getPlayer();
        BlockPos altar = context.getClickedPos();
        if (!level.getBlockState(altar).is(AshenRuins.ALTAR.get())) {
            if (!level.isClientSide && player != null) player.displayClientMessage(Component.translatable("message.ashenruins.altar"), true);
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        if (!server.dimension().equals(net.minecraft.world.level.Level.NETHER)) {
            if (player != null) player.displayClientMessage(Component.translatable("message.ashenruins.nether"), true);
            return InteractionResult.FAIL;
        }
        if (player instanceof net.minecraft.server.level.ServerPlayer sp && !sp.getAbilities().instabuild) {
            if (sp.getStats().getValue(net.minecraft.stats.Stats.ENTITY_KILLED.get(net.minecraft.world.entity.EntityType.WITHER)) <= 0) {
                sp.displayClientMessage(Component.translatable("message.ashenruins.wither"), true);
                return InteractionResult.FAIL;
            }
            for (String id : new String[]{"end/kill_dragon"}) {
                var advancement = server.getServer().getAdvancements().get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(id));
                if (advancement == null || !sp.getAdvancements().getOrStartProgress(advancement).isDone()) {
                    sp.displayClientMessage(Component.translatable("message.ashenruins.progression"), true);
                    return InteractionResult.FAIL;
                }
            }
        }
        if (server.getDifficulty() == Difficulty.PEACEFUL) {
            if (player != null) player.displayClientMessage(Component.translatable("message.ashenruins.peaceful"), true);
            return InteractionResult.FAIL;
        }
        if (!server.getEntitiesOfClass(Sovereign.class, new AABB(altar).inflate(48), Sovereign::isAlive).isEmpty()) {
            if (player != null) player.displayClientMessage(Component.translatable("message.ashenruins.existing"), true);
            return InteractionResult.FAIL;
        }
        if (server.getBlockState(altar.above()).is(Blocks.CHEST)) {
            if (player != null) player.displayClientMessage(Component.translatable("message.ashenruins.claim_reward"), true);
            return InteractionResult.FAIL;
        }
        ArenaEnvironment.refresh(server,altar);
        Sovereign boss = AshenRuins.SOVEREIGN.get().create(server);
        if (boss == null) return InteractionResult.FAIL;
        boss.bindArena(altar);
        boss.moveTo(altar.getX()+0.5, altar.getY()+1, altar.getZ()+0.5, 0, 0);
        boss.faceSummoner(player);
        if (!server.noCollision(boss) || !server.addFreshEntity(boss)) {
            if (player != null) player.displayClientMessage(Component.translatable("message.ashenruins.space"), true);
            return InteractionResult.FAIL;
        }
        if (player == null || !player.getAbilities().instabuild) context.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }
}
