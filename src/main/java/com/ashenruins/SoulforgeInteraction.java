package com.ashenruins;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
@EventBusSubscriber(modid=AshenRuins.ID,bus=EventBusSubscriber.Bus.GAME)
public final class SoulforgeInteraction {
    @SubscribeEvent public static void forge(PlayerInteractEvent.RightClickBlock event) {
        if(!event.getLevel().getBlockState(event.getPos()).is(AshenRuins.SOULFORGE.get())) return;
        if(event.getHand()!=InteractionHand.MAIN_HAND) return;
        var player=event.getEntity();
        if(player.isSpectator()) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        if(!(event.getLevel() instanceof ServerLevel level)) return;
        ItemStack main=player.getMainHandItem(),off=player.getOffhandItem();
        if(!main.is(Items.NETHERITE_INGOT)||!off.is(Items.GHAST_TEAR)||off.getCount()<2) {
            player.displayClientMessage(Component.translatable("message.ashenruins.soulforge_hint"),true);
            return;
        }
        if(!player.getAbilities().instabuild) {main.shrink(1);off.shrink(2);}
        ItemStack result=new ItemStack(AshenRuins.INGOT.get());
        if(!player.getInventory().add(result)) player.drop(result,false);
        var p=event.getPos();
        level.playSound(null,p,SoundEvents.ANVIL_USE,SoundSource.BLOCKS,.8F,1.15F);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,p.getX()+.5,p.getY()+1.05,p.getZ()+.5,24,.35,.15,.35,.02);
        player.displayClientMessage(Component.translatable("message.ashenruins.soulforge_success"),true);
    }
}
