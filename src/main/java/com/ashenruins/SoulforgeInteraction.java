package com.ashenruins;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
@EventBusSubscriber(modid=AshenRuins.ID,bus=EventBusSubscriber.Bus.GAME)
public final class SoulforgeInteraction {
    @SubscribeEvent public static void forge(PlayerInteractEvent.RightClickBlock event) {
        if(!event.getLevel().getBlockState(event.getPos()).is(AshenRuins.SOULFORGE.get())) return;
        if(event.getHand()!=InteractionHand.MAIN_HAND||event.getEntity().isSpectator()) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        if(event.getLevel() instanceof ServerLevel level) {
            var pos=event.getPos().immutable();
            event.getEntity().openMenu(new SimpleMenuProvider((id,inv,player)->new MoltenForgeMenu(id,inv,ContainerLevelAccess.create(level,pos)),Component.translatable("container.ashenruins.molten_forge")));
        }
    }
}
