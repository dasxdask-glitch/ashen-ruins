package com.ashenruins.client;
import com.ashenruins.Sovereign;
import com.ashenruins.AshenRuins;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
public final class SovereignRenderer extends MobRenderer<Sovereign, SovereignModel> {
    private static final ResourceLocation[] TEXTURES = {
            ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"textures/entity/sovereign_1.png"),
            ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"textures/entity/sovereign_2.png"),
            ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"textures/entity/sovereign_3.png")};
    private static final RenderType[] GLOW = {
        RenderType.eyes(ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"textures/entity/sovereign_glow_1.png")),
        RenderType.eyes(ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"textures/entity/sovereign_glow_2.png")),
        RenderType.eyes(ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"textures/entity/sovereign_glow_3.png"))};
    public SovereignRenderer(EntityRendererProvider.Context context) {
        super(context,new SovereignModel(context.bakeLayer(SovereignModel.LAYER)),1.25F);
        addLayer(new RenderLayer<Sovereign,SovereignModel>(this) {
            @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,Sovereign boss,float limbSwing,float limbAmount,float partialTick,float age,float headYaw,float headPitch) {
                if(!boss.isInvisible())
                    getParentModel().renderToBuffer(pose,buffers.getBuffer(GLOW[boss.phase()-1]),15728880,OverlayTexture.NO_OVERLAY,0xffffffff);
            }
        });
    }
    @Override protected void scale(Sovereign boss,com.mojang.blaze3d.vertex.PoseStack stack,float partialTick) {
        stack.scale(.82F,.82F,.82F);
    }
    @Override protected float getFlipDegrees(Sovereign boss) { return 0F; }
    @Override public ResourceLocation getTextureLocation(Sovereign boss) { return TEXTURES[boss.phase()-1]; }
}
