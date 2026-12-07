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
public final class SovereignSpear extends SwordItem {
    public SovereignSpear(Properties p) { super(Tiers.NETHERITE,p); }
    public static ItemAttributeModifiers attributes() {
        return ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE,new AttributeModifier(ResourceLocation.withDefaultNamespace("base_attack_damage"),11,AttributeModifier.Operation.ADD_VALUE),EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED,new AttributeModifier(ResourceLocation.withDefaultNamespace("base_attack_speed"),-2.6,AttributeModifier.Operation.ADD_VALUE),EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ENTITY_INTERACTION_RANGE,new AttributeModifier(ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"spear_reach"),1.5,AttributeModifier.Operation.ADD_VALUE),EquipmentSlotGroup.MAINHAND).build();
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack=player.getItemInHand(hand);
        if(player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
        if(level instanceof ServerLevel server) {
            Vec3 look=player.getLookAngle(); Vec3 flat=new Vec3(look.x,0,look.z).normalize();
            boolean eruption=player.isShiftKeyDown() && look.y < -.65;
            boolean spin=player.isShiftKeyDown() && !eruption;
            boolean dash=!player.isShiftKeyDown() && player.isSprinting();
            double range=eruption?6:spin?5:dash?6:9;
            if(dash) { player.setDeltaMovement(flat.scale(1.25).add(0,.15,0)); player.hurtMarked=true; }
            for(LivingEntity mob: server.getEntitiesOfClass(LivingEntity.class,player.getBoundingBox().inflate(range,3,range), e->e instanceof Enemy && e.isAlive())) {
                Vec3 delta=mob.position().subtract(player.position());
                double len=Math.hypot(delta.x,delta.z);
                if(len>range || !player.hasLineOfSight(mob)) continue;
                if(!spin&&!eruption && (len<.01 || (delta.x*flat.x+delta.z*flat.z)/len<.65)) continue;
                if(mob.hurt(player.damageSources().playerAttack(player), eruption?14:spin?12:dash?10:16)) {
                    mob.igniteForSeconds(4);
                    if(eruption) mob.push(0,.65,0);
                }
            }
            double heading=Math.atan2(flat.z,flat.x);
            for(int i=0;i<80;i++) {
                double a=(spin||eruption)?i*Math.PI*2/80:heading+(i%17-8)*.075;
                double d=eruption?2+(i%4):spin?4.5:dash?1+i%6:2+(i%8);
                server.sendParticles(eruption?ParticleTypes.LAVA:ParticleTypes.FLAME,player.getX()+Math.cos(a)*d,player.getY()+.25+(eruption?(i%5)*.45:0),player.getZ()+Math.sin(a)*d,1,0,0,0,0);
            }
            player.getCooldowns().addCooldown(this,eruption?240:spin?160:dash?100:120);
            player.playSound(SoundEvents.BLAZE_SHOOT,1F,.7F);
            player.displayClientMessage(Component.translatable("ability.ashenruins."+(eruption?"eruption":spin?"cleave":dash?"dash":"wave")),true);
        }
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.literal("Right-click: Flame Wave"));
        lines.add(Component.literal("Sprint + right-click: Infernal Dash"));
        lines.add(Component.literal("Sneak + right-click: Sovereign Cleave"));
        lines.add(Component.literal("Sneak + look down + right-click: Magma Eruption"));
        super.appendHoverText(stack,context,lines,flag);
    }
}
