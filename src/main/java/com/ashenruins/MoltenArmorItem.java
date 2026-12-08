package com.ashenruins;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;

/** Uses vanilla diamond by default, with a separate optional Molten-only resource pack. */
public final class MoltenArmorItem extends ArmorItem {
    public MoltenArmorItem(Holder<ArmorMaterial> material,Type type,Properties properties) {
        super(material,type,properties);
    }
    @Override public ResourceLocation getArmorTexture(ItemStack stack,Entity entity,EquipmentSlot slot,ArmorMaterial.Layer layer,boolean innerModel) {
        if(entity!=null && entity.level().isClientSide)
            return com.ashenruins.client.MoltenTextureOverrides.worn(innerModel);
        return null;
    }
}
