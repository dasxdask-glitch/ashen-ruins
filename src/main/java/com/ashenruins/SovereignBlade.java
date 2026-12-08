package com.ashenruins;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import java.util.List;
public final class SovereignBlade extends SwordItem {
    public SovereignBlade(Tier tier,Properties p) { super(tier,p); }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack=player.getItemInHand(hand);
        if(player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
        if(level instanceof ServerLevel server) {
            Vec3 look=player.getLookAngle(); Vec3 flat=new Vec3(look.x,0,look.z).normalize();
            player.setDeltaMovement(flat.scale(1.55).add(0,.15,0));
            player.hurtMarked=true;
            double range=9;
            for(LivingEntity mob: server.getEntitiesOfClass(LivingEntity.class,player.getBoundingBox().inflate(range,3,range), e->e instanceof Enemy && e.isAlive())) {
                Vec3 delta=mob.position().subtract(player.position());
                double len=Math.hypot(delta.x,delta.z);
                if(len>range || len<.01 || !player.hasLineOfSight(mob)) continue;
                if((delta.x*flat.x+delta.z*flat.z)/len<.65) continue;
                if(mob.hurt(player.damageSources().playerAttack(player),6)) mob.igniteForSeconds(4);
            }
            double heading=Math.atan2(flat.z,flat.x);
            for(int i=0;i<90;i++) {
                double a=heading+(i%17-8)*.075;
                double d=1+i%9;
                server.sendParticles(ParticleTypes.FLAME,player.getX()+Math.cos(a)*d,player.getY()+.25,player.getZ()+Math.sin(a)*d,1,0,0,0,0);
            }
            player.getCooldowns().addCooldown(this,100);
            player.playSound(SoundEvents.BLAZE_SHOOT,1F,.7F);
            player.displayClientMessage(Component.translatable("ability.ashenruins.dash"),true);
        }
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.literal("Right-click: Infernal Dash (9-block reach, 5s cooldown)"));
        super.appendHoverText(stack,context,lines,flag);
    }
}
