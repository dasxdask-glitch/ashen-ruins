package com.ashenruins;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
@EventBusSubscriber(modid=AshenRuins.ID,bus=EventBusSubscriber.Bus.GAME)
public final class AscendantTotem extends Item {
    public AscendantTotem(Properties p) { super(p); }
    @Override public boolean isFoil(ItemStack s) { return true; }
    @Override public void appendHoverText(ItemStack s,TooltipContext c,java.util.List<Component> l,TooltipFlag f) { l.add(Component.literal("One use: full health revival and temporary protection.")); }
    @SubscribeEvent public static void rescue(LivingDeathEvent e) {
        if(!(e.getEntity() instanceof Player p)||p.level().isClientSide||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        for(InteractionHand h:InteractionHand.values()) {
            ItemStack held=p.getItemInHand(h);
            if(!held.is(AshenRuins.TOTEM.get())) continue;
            e.setCanceled(true); held.shrink(1); p.setHealth(p.getMaxHealth()); p.removeAllEffects();
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,600,1));
            p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,600,3));
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,200,1));
            p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,1200,0));
            p.level().broadcastEntityEvent(p,(byte)35);
            break;
        }
    }
}
