package com.ashenruins.client;
import com.ashenruins.AshenRuins;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
@EventBusSubscriber(modid=AshenRuins.ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class SlimSoulforgedArmor {
    @SubscribeEvent public static void register(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private HumanoidModel<LivingEntity> outer,inner;
            private HumanoidModel<LivingEntity> build(float dilation) {
                return new HumanoidArmorModel<>(LayerDefinition.create(HumanoidArmorModel.createBodyLayer(new CubeDeformation(dilation)),64,32).bakeRoot());
            }
            @Override public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity,ItemStack stack,EquipmentSlot slot,HumanoidModel<?> original) {
                if(slot==EquipmentSlot.LEGS) { if(inner==null) inner=build(.45F);return inner; }
                if(outer==null) outer=build(.68F);
                return outer;
            }
        },AshenRuins.HELMET.get(),AshenRuins.CHESTPLATE.get(),AshenRuins.LEGGINGS.get(),AshenRuins.BOOTS.get());
    }
}
