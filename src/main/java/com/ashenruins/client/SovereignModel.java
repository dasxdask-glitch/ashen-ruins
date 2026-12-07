package com.ashenruins.client;
import com.ashenruins.Sovereign;
import com.ashenruins.AshenRuins;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
public final class SovereignModel extends HierarchicalModel<Sovereign> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"sovereign"),"main");
    private final ModelPart root, head, torso, rightArm, leftArm, rightLeg, leftLeg;
    public SovereignModel(ModelPart root) {
        this.root=root; head=root.getChild("head"); torso=root.getChild("torso");
        rightArm=root.getChild("right_arm"); leftArm=root.getChild("left_arm");
        rightLeg=root.getChild("right_leg"); leftLeg=root.getChild("left_leg");
    }
    @Override public ModelPart root() { return root; }
    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("torso", CubeListBuilder.create()
            .texOffs(0,0).addBox(-13,-12,-7,26,22,14)
            .texOffs(81,0).addBox(-10,-15,-8,20,5,16)
            .texOffs(154,0).addBox(-7,-8,-8,14,13,2)
            .texOffs(187,0).addBox(-12,10,-7,24,5,14)
            .texOffs(264,0).addBox(-10,15,-5,20,5,10)
            .texOffs(325,0).addBox(-3,-8,7,6,16,4), PartPose.offset(0,-20,0));
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(346,0).addBox(-7,-10,-6,14,12,12)
            .texOffs(399,0).addBox(-8,-11,-7,16,3,14)
            .texOffs(460,0).addBox(-6,-5,-7,12,3,2)
            .texOffs(489,0).addBox(-4,0,-7,8,2,2)
            .texOffs(0,37).addBox(-9,-16,-4,4,9,8)
            .texOffs(25,37).addBox(5,-16,-4,4,9,8)
            .texOffs(50,37).addBox(-2,-18,-3,4,9,6), PartPose.offset(0,-34,0));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(71,37).addBox(-7,-4,-7,14,10,14)
            .texOffs(128,37).addBox(-6,6,-5,12,14,10)
            .texOffs(173,37).addBox(-7,20,-7,14,12,14)
            .texOffs(230,37).addBox(-6,22,-8,12,5,2)
            .texOffs(259,37).addBox(-8,-9,-4,5,6,8), PartPose.offset(-15,-29,0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(286,37).addBox(-7,-4,-7,14,10,14)
            .texOffs(343,37).addBox(-6,6,-5,12,14,10)
            .texOffs(388,37).addBox(-7,20,-7,14,12,14)
            .texOffs(445,37).addBox(-6,22,-8,12,5,2)
            .texOffs(474,37).addBox(3,-9,-4,5,6,8), PartPose.offset(15,-29,0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(0,64).addBox(-6,0,-5,12,13,10)
            .texOffs(45,64).addBox(-6,11,-6,12,4,12)
            .texOffs(94,64).addBox(-6,15,-8,12,9,16)
            .texOffs(151,64).addBox(-5,17,-9,10,3,2), PartPose.offset(-7,0,0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(176,64).addBox(-6,0,-5,12,13,10)
            .texOffs(221,64).addBox(-6,11,-6,12,4,12)
            .texOffs(270,64).addBox(-6,15,-8,12,9,16)
            .texOffs(327,64).addBox(-5,17,-9,10,3,2), PartPose.offset(7,0,0));
        return LayerDefinition.create(mesh,512,256);
    }
    @Override public void setupAnim(Sovereign boss,float limbSwing,float limbAmount,float age,float headYaw,float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float walk=Mth.cos(limbSwing*.55F)*Math.min(1,limbAmount)*.55F;
        head.yRot=headYaw*Mth.DEG_TO_RAD*.55F; head.xRot=headPitch*Mth.DEG_TO_RAD*.45F;
        rightLeg.xRot=walk; leftLeg.xRot=-walk;
        rightArm.xRot=-walk*.65F; leftArm.xRot=walk*.65F;
        rightArm.zRot=.10F; leftArm.zRot=-.10F;
        float t=boss.frame()+Math.max(0,age-boss.tickCount);
        switch(boss.attack()) {
            case Sovereign.SLAM -> {
                float wind=Mth.clamp(t/24F,0,1);
                float pose=t<25 ? -2.7F*wind : .65F*(1-Mth.clamp((t-25)/18F,0,1));
                rightArm.xRot=pose; leftArm.xRot=pose;
                torso.xRot=t<25?-.12F*wind:.28F*(1-Mth.clamp((t-25)/18F,0,1));
            }
            case Sovereign.RINGS -> {
                float a=Mth.clamp(t/20F,0,1)*1.25F*(1-Mth.clamp((t-42)/12F,0,1));
                rightArm.zRot=a; leftArm.zRot=-a; rightArm.xRot=-.5F; leftArm.xRot=-.5F;
            }
            case Sovereign.BURST -> { rightArm.xRot=-1.55F*Mth.clamp(t/14F,0,1); leftArm.xRot=-1.55F*Mth.clamp(t/14F,0,1); }
            case Sovereign.TRANSITION -> { rightArm.zRot=1.25F; leftArm.zRot=-1.25F; head.xRot=-.2F+Mth.sin(t*.3F)*.1F; }
        }
    }
}
