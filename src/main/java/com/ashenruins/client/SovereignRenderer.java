package com.ashenruins.client;
import com.ashenruins.Sovereign;
import com.ashenruins.AshenRuins;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
public final class SovereignRenderer extends MobRenderer<Sovereign, SovereignModel> {
    private static final ResourceLocation[] TEXTURES = {
            ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"textures/entity/sovereign_1.png"),
            ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"textures/entity/sovereign_2.png"),
            ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"textures/entity/sovereign_3.png")};
    private static final RenderType GLOW = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"textures/entity/sovereign_glow_1.png"));
    public SovereignRenderer(EntityRendererProvider.Context context) {
        super(context,new SovereignModel(context.bakeLayer(SovereignModel.LAYER)),1.25F);
        addLayer(new EyesLayer<Sovereign,SovereignModel>(this) {
            @Override public RenderType renderType() { return GLOW; }
        });
    }
    @Override protected void scale(Sovereign boss,com.mojang.blaze3d.vertex.PoseStack stack,float partialTick) {
        stack.scale(.82F,.82F,.82F);
    }
    @Override protected float getFlipDegrees(Sovereign boss) { return 0F; }
    @Override public ResourceLocation getTextureLocation(Sovereign boss) { return TEXTURES[boss.phase()-1]; }
}
