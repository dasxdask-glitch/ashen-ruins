package com.ashenruins.client;
import com.ashenruins.AshenRuins;
import com.ashenruins.EmpressAttendant;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class AttendantRenderer extends MobRenderer<EmpressAttendant,HumanoidModel<EmpressAttendant>> {
    public static final ModelLayerLocation LAYER=new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"empress_attendant"),"main");
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"textures/entity/empress_attendant.png");
    public static LayerDefinition createLayer(){return LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE,0),64,64);}
    public AttendantRenderer(EntityRendererProvider.Context context){super(context,new PraiseModel(context.bakeLayer(LAYER)),.3F);}
    @Override public ResourceLocation getTextureLocation(EmpressAttendant e){return TEXTURE;}
    private static final class PraiseModel extends HumanoidModel<EmpressAttendant>{
        PraiseModel(ModelPart root){super(root);}
        @Override public void setupAnim(EmpressAttendant e,float swing,float amount,float age,float yaw,float pitch){
            super.setupAnim(e,0,0,age,yaw,pitch);
            float wave=.5F+.5F*Mth.sin((age+e.getId()*17)*.09F);
            head.xRot=.18F+.26F*wave; hat.copyFrom(head);
            body.xRot=.08F*wave;
            rightArm.xRot=-1.5F-.65F*wave;leftArm.xRot=rightArm.xRot;
            rightArm.zRot=.28F;leftArm.zRot=-.28F;
            rightLeg.xRot=0;leftLeg.xRot=0;
        }
    }
}
