package com.ashenruins.client;
import com.ashenruins.AshenRuins;
import com.ashenruins.ImperialTroop;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
public final class ImperialTroopRenderer extends MobRenderer<ImperialTroop,HumanoidModel<ImperialTroop>>{
    public static final ModelLayerLocation LAYER=new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"imperial_troop"),"main");
    private static final ResourceLocation[] TEXTURES={texture("guard"),texture("pyromancer"),texture("cleric")};
    private static ResourceLocation texture(String name){return ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"textures/entity/imperial_"+name+".png");}
    public static LayerDefinition createLayer(){return LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE,0),64,64);}
    public ImperialTroopRenderer(EntityRendererProvider.Context context){super(context,new TroopModel(context.bakeLayer(LAYER)),.4F);addLayer(new ItemInHandLayer<>(this,context.getItemInHandRenderer()));}
    @Override public ResourceLocation getTextureLocation(ImperialTroop e){return TEXTURES[e.role()];}
    private static final class TroopModel extends HumanoidModel<ImperialTroop>{
        TroopModel(ModelPart root){super(root);}
        @Override public void setupAnim(ImperialTroop e,float swing,float amount,float age,float yaw,float pitch){
            super.setupAnim(e,swing,amount,age,yaw,pitch);
            if(e.role()==1){rightArm.xRot=-1.05F+.1F*Mth.sin(age*.17F);leftArm.xRot=-.65F;}
            if(e.role()==2){rightArm.xRot=-.8F;leftArm.xRot=-.7F+.12F*Mth.sin(age*.12F);}
        }
    }
}
