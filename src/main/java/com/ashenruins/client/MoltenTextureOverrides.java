package com.ashenruins.client;
import com.ashenruins.AshenRuins;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

public final class MoltenTextureOverrides {
    private static final ResourceLocation OUTER=ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"textures/models/armor/molten_recolor_layer_1.png");
    private static final ResourceLocation INNER=ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"textures/models/armor/molten_recolor_layer_2.png");
    public static ResourceLocation worn(boolean inner) {
        ResourceLocation texture=inner?INNER:OUTER;
        return Minecraft.getInstance().getResourceManager().getResource(texture).isPresent()?texture:null;
    }
}
