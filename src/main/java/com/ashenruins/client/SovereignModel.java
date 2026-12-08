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
    private final ModelPart root, torso, head, rightArm, leftArm, rightLeg, leftLeg, cape, upperBody, rightElbow, rightWrist, greatsword, rightKnee, rightAnkle, leftElbow, leftWrist, shield, leftKnee, leftAnkle, plume, plumeTail;
    public SovereignModel(ModelPart root) {
        this.root=root;
        rightLeg=root.getChild("right_leg");
        rightKnee=rightLeg.getChild("right_knee");
        rightAnkle=rightKnee.getChild("right_ankle");
        leftLeg=root.getChild("left_leg");
        leftKnee=leftLeg.getChild("left_knee");
        leftAnkle=leftKnee.getChild("left_ankle");
        upperBody=root.getChild("upper_body");
        torso=upperBody.getChild("torso");
        head=upperBody.getChild("head");
        plume=head.getChild("plume");plumeTail=plume.getChild("plume_tail");
        rightArm=upperBody.getChild("right_arm");
        rightElbow=rightArm.getChild("right_elbow");
        rightWrist=rightElbow.getChild("right_wrist");
        greatsword=rightWrist.getChild("greatsword");
        leftArm=upperBody.getChild("left_arm");
        leftElbow=leftArm.getChild("left_elbow");
        leftWrist=leftElbow.getChild("left_wrist");
        shield=leftElbow.getChild("shield");
        cape=upperBody.getChild("cape");
    }
    @Override public ModelPart root() { return root; }
    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition rightLegPart=root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(332,84).addBox(-4,0,-4,8,11,8)
            .texOffs(366,84).addBox(-5,0,-5,10,10,10,new CubeDeformation(-0.0137F))
            .texOffs(408,84).addBox(-5,1,-6,10,2,2,new CubeDeformation(-0.0154F)), PartPose.offset(-6,0,0));
        PartDefinition rightKneePart=rightLegPart.addOrReplaceChild("right_knee", CubeListBuilder.create()
            .texOffs(74,167).addBox(-4,0,-4,8,11,8)
            .texOffs(108,167).addBox(-4,-1,-5,8,5,9,new CubeDeformation(-0.0137F))
            .texOffs(144,167).addBox(-4,-1,-6,8,4,2,new CubeDeformation(-0.0154F))
            .texOffs(166,167).addBox(-1,0,-7,2,3,1,new CubeDeformation(-0.0171F))
            .texOffs(174,167).addBox(-4,4,-4,8,7,8,new CubeDeformation(-0.0188F))
            .texOffs(208,167).addBox(-4,4,-5,8,2,2,new CubeDeformation(-0.0205F))
            .texOffs(230,167).addBox(-1,6,-5,2,5,1,new CubeDeformation(-0.0222F)), PartPose.offset(0,11,0));
        PartDefinition rightAnklePart=rightKneePart.addOrReplaceChild("right_ankle", CubeListBuilder.create()
            .texOffs(238,167).addBox(-5,0,-7,10,3,12)
            .texOffs(284,167).addBox(-5,2,-8,10,1,13,new CubeDeformation(-0.0137F)), PartPose.offset(0,11,0));
        PartDefinition leftLegPart=root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(434,84).addBox(-4,0,-4,8,11,8)
            .texOffs(468,84).addBox(-5,0,-5,10,10,10,new CubeDeformation(-0.0137F))
            .texOffs(0,109).addBox(-5,1,-6,10,2,2,new CubeDeformation(-0.0154F)), PartPose.offset(6,0,0));
        PartDefinition leftKneePart=leftLegPart.addOrReplaceChild("left_knee", CubeListBuilder.create()
            .texOffs(44,213).addBox(-4,0,-4,8,11,8)
            .texOffs(78,213).addBox(-4,-1,-5,8,5,9,new CubeDeformation(-0.0137F))
            .texOffs(114,213).addBox(-4,-1,-6,8,4,2,new CubeDeformation(-0.0154F))
            .texOffs(136,213).addBox(-1,0,-7,2,3,1,new CubeDeformation(-0.0171F))
            .texOffs(144,213).addBox(-4,4,-4,8,7,8,new CubeDeformation(-0.0188F))
            .texOffs(178,213).addBox(-4,4,-5,8,2,2,new CubeDeformation(-0.0205F))
            .texOffs(200,213).addBox(-1,6,-5,2,5,1,new CubeDeformation(-0.0222F)), PartPose.offset(0,11,0));
        PartDefinition leftAnklePart=leftKneePart.addOrReplaceChild("left_ankle", CubeListBuilder.create()
            .texOffs(208,213).addBox(-5,0,-7,10,3,12)
            .texOffs(254,213).addBox(-5,2,-8,10,1,13,new CubeDeformation(-0.0137F)), PartPose.offset(0,11,0));
        PartDefinition upperBodyPart=root.addOrReplaceChild("upper_body", CubeListBuilder.create(), PartPose.offset(0,-9,0));
        PartDefinition torsoPart=upperBodyPart.addOrReplaceChild("torso", CubeListBuilder.create()
            .texOffs(0,0).addBox(-7,-13,-5,14,24,10)
            .texOffs(50,0).addBox(-9,-12,-6,18,5,12,new CubeDeformation(-0.0137F))
            .texOffs(112,0).addBox(-9,-7,-7,18,7,13,new CubeDeformation(-0.0154F))
            .texOffs(176,0).addBox(-8,0,-6,16,6,12,new CubeDeformation(-0.0171F))
            .texOffs(234,0).addBox(-7,6,-5,14,7,10,new CubeDeformation(-0.0188F))
            .texOffs(380,0).addBox(-8,-13,-7,16,2,14,new CubeDeformation(-0.0205F))
            .texOffs(442,0).addBox(-9,-11,-7,2,4,2,new CubeDeformation(-0.0222F))
            .texOffs(452,0).addBox(7,-11,-7,2,4,2,new CubeDeformation(-0.0239F))
            .texOffs(8,36).addBox(-1,0,-7,2,11,2,new CubeDeformation(-0.0256F))
            .texOffs(18,36).addBox(-8,11,-6,16,2,12,new CubeDeformation(-0.0273F))
            .texOffs(76,36).addBox(-2,10,-7,4,4,2,new CubeDeformation(-0.0290F))
            .texOffs(90,36).addBox(-1,11,-8,2,2,1,new CubeDeformation(-0.0307F))
            .texOffs(98,36).addBox(-10,13,-5,20,7,10,new CubeDeformation(-0.0324F))
            .texOffs(160,36).addBox(-11,15,-5,5,10,10,new CubeDeformation(-0.0341F))
            .texOffs(192,36).addBox(6,15,-5,5,10,10,new CubeDeformation(-0.0358F))
            .texOffs(224,36).addBox(-12,15,-6,2,9,12,new CubeDeformation(-0.0375F))
            .texOffs(254,36).addBox(10,15,-6,2,9,12,new CubeDeformation(-0.0392F))
            .texOffs(284,36).addBox(-4,15,-6,8,16,2,new CubeDeformation(-0.0409F))
            .texOffs(306,36).addBox(-4,29,-7,8,2,2,new CubeDeformation(-0.0426F)), PartPose.offset(0,-11,0));
        PartDefinition cuirassPart=torsoPart.addOrReplaceChild("cuirass", CubeListBuilder.create()
            .texOffs(0,470).addBox(-8,-5,-3,16,9,4)
            .texOffs(42,470).addBox(-7,-4,-4,14,2,1,new CubeDeformation(-0.0137F))
            .texOffs(74,470).addBox(-8,-5,-4,16,1,1,new CubeDeformation(-0.0154F))
            .texOffs(110,470).addBox(-7,3,-4,14,1,1,new CubeDeformation(-0.0171F))
            .texOffs(142,470).addBox(-1,-3,-5,2,6,1,new CubeDeformation(-0.0188F))
            .texOffs(150,470).addBox(-1,-1,-6,2,2,1,new CubeDeformation(-0.0205F))
            .texOffs(158,470).addBox(-8,-3,-4,1,6,1,new CubeDeformation(-0.0222F))
            .texOffs(164,470).addBox(7,-3,-4,1,6,1,new CubeDeformation(-0.0239F)), PartPose.offsetAndRotation(0,-5,-7,.18F,0F,0F));
        PartDefinition headPart=upperBodyPart.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0,420).addBox(-5,-2,-4,10,5,8)
            .texOffs(38,420).addBox(-6,-12,-5,12,11,11,new CubeDeformation(-0.010F))
            .texOffs(86,420).addBox(-5,-15,-4,10,3,9,new CubeDeformation(-0.011F))
            .texOffs(126,420).addBox(-4,-16,-3,8,2,7,new CubeDeformation(-0.012F))
            .texOffs(158,420).addBox(-6,-12,-6,12,2,2,new CubeDeformation(-0.013F))
            .texOffs(188,420).addBox(-7,-10,-3,2,6,6,new CubeDeformation(-0.014F))
            .texOffs(206,420).addBox(5,-10,-3,2,6,6,new CubeDeformation(-0.015F))
            .texOffs(224,420).addBox(-2,-15,-6,4,4,2,new CubeDeformation(-0.016F))
            .texOffs(238,420).addBox(-1,-14,-7,2,2,1,new CubeDeformation(-0.017F))
            .texOffs(246,420).addBox(-3,-17,0,6,3,5,new CubeDeformation(-0.018F)), PartPose.offset(0,-25,0));
        PartDefinition visorPart=headPart.addOrReplaceChild("visor", CubeListBuilder.create()
            .texOffs(270,420).addBox(-4,-3,-4,8,7,8)
            .texOffs(304,420).addBox(-4,-4,-4,8,1,8,new CubeDeformation(-0.010F))
            .texOffs(338,420).addBox(-4,4,-4,8,1,8,new CubeDeformation(-0.011F))
            .texOffs(372,420).addBox(-3,-2,-5,6,2,1,new CubeDeformation(-0.012F))
            .texOffs(388,420).addBox(-5,-2,-3,1,2,6,new CubeDeformation(-0.013F))
            .texOffs(404,420).addBox(-2,-2,-6,4,1,1,new CubeDeformation(-0.014F))
            .texOffs(416,420).addBox(-6,-2,-2,1,1,4,new CubeDeformation(-0.015F))
            .texOffs(428,420).addBox(-2,1,-5,1,2,1,new CubeDeformation(-0.016F))
            .texOffs(434,420).addBox(1,1,-5,1,2,1,new CubeDeformation(-0.017F))
            .texOffs(440,420).addBox(-5,1,-2,1,2,1,new CubeDeformation(-0.018F))
            .texOffs(446,420).addBox(-5,1,1,1,2,1,new CubeDeformation(-0.019F)), PartPose.offsetAndRotation(0,-5,-5,0F,-Mth.PI/4F,0F));
        PartDefinition plumePart=headPart.addOrReplaceChild("plume", CubeListBuilder.create()
            .texOffs(452,420).addBox(-2,-8,0,4,8,3)
            .texOffs(468,420).addBox(-3,-11,2,6,4,7,new CubeDeformation(-0.010F))
            .texOffs(0,444).addBox(-3,-10,8,6,5,5,new CubeDeformation(-0.011F))
            .texOffs(24,444).addBox(-3,-2,-1,6,2,5,new CubeDeformation(-0.012F)), PartPose.offset(0,-16,1));
        PartDefinition plumeTailPart=plumePart.addOrReplaceChild("plume_tail", CubeListBuilder.create()
            .texOffs(48,444).addBox(-3,-1,0,6,6,6)
            .texOffs(74,444).addBox(-2,4,3,4,7,5,new CubeDeformation(-0.010F))
            .texOffs(94,444).addBox(-1,10,5,2,5,3,new CubeDeformation(-0.011F))
            .texOffs(106,444).addBox(-1,14,6,2,2,2,new CubeDeformation(-0.012F)), PartPose.offset(0,-8,12));
        PartDefinition rightArmPart=upperBodyPart.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(448,59).addBox(-3,-2,-3,6,17,6)
            .texOffs(474,59).addBox(-4,-4,-4,8,7,8)
            .texOffs(0,84).addBox(-5,-6,-4,9,4,8,new CubeDeformation(-0.0154F))
            .texOffs(36,84).addBox(-5,-3,-5,9,2,10,new CubeDeformation(-0.0171F))
            .texOffs(76,84).addBox(-6,-8,-3,3,3,6)
            .texOffs(96,84).addBox(-7,-10,-2,2,4,4)
            .texOffs(110,84).addBox(-3,4,-3,6,12,6,new CubeDeformation(-0.0222F)), PartPose.offset(-13,-20,0));
        PartDefinition rightElbowPart=rightArmPart.addOrReplaceChild("right_elbow", CubeListBuilder.create()
            .texOffs(454,109).addBox(-3,0,-3,6,13,6)
            .texOffs(480,109).addBox(-3,0,-4,6,3,8,new CubeDeformation(-0.0137F))
            .texOffs(0,133).addBox(-3,3,-4,6,9,8,new CubeDeformation(-0.0154F))
            .texOffs(30,133).addBox(-3,3,-5,6,2,2,new CubeDeformation(-0.0171F))
            .texOffs(48,133).addBox(-3,11,-5,6,2,2,new CubeDeformation(-0.0188F))
            .texOffs(66,133).addBox(-1,5,-5,2,5,1,new CubeDeformation(-0.0205F)), PartPose.offset(0,15,0));
        PartDefinition rightWristPart=rightElbowPart.addOrReplaceChild("right_wrist", CubeListBuilder.create()
            .texOffs(74,133).addBox(-3,0,-3,6,4,6), PartPose.offset(0,13,0));
        PartDefinition greatswordPart=rightWristPart.addOrReplaceChild("greatsword", CubeListBuilder.create()
            .texOffs(374,350).addBox(-1,0,-5,3,4,12)
            .texOffs(406,350).addBox(-2,-1,6,5,6,3,new CubeDeformation(-0.010F))
            .texOffs(424,350).addBox(-5,-1,-9,11,5,4,new CubeDeformation(-0.011F))
            .texOffs(456,350).addBox(-8,-1,-11,3,5,5,new CubeDeformation(-0.012F))
            .texOffs(474,350).addBox(6,-1,-11,3,5,5,new CubeDeformation(-0.013F))
            .texOffs(492,350).addBox(-10,0,-9,2,3,3,new CubeDeformation(-0.014F))
            .texOffs(0,374).addBox(9,0,-9,2,3,3,new CubeDeformation(-0.015F))
            .texOffs(12,374).addBox(-4,0,-34,9,3,25,new CubeDeformation(-0.016F))
            .texOffs(82,374).addBox(-3,0,-43,7,3,9,new CubeDeformation(-0.017F))
            .texOffs(116,374).addBox(-2,0,-49,5,3,6,new CubeDeformation(-0.018F))
            .texOffs(140,374).addBox(-1,0,-53,3,3,4,new CubeDeformation(-0.019F))
            .texOffs(156,374).addBox(0,0,-55,1,3,2,new CubeDeformation(-0.020F))
            .texOffs(164,374).addBox(-2,-1,-12,5,1,3,new CubeDeformation(-0.021F))
            .texOffs(182,374).addBox(-2,3,-12,5,1,3,new CubeDeformation(-0.022F)), PartPose.offset(0,0,0));
        PartDefinition leftArmPart=upperBodyPart.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(136,84).addBox(-3,-2,-3,6,17,6)
            .texOffs(162,84).addBox(-4,-4,-4,8,7,8)
            .texOffs(196,84).addBox(-4,-6,-4,9,4,8,new CubeDeformation(-0.0154F))
            .texOffs(232,84).addBox(-4,-3,-5,9,2,10,new CubeDeformation(-0.0171F))
            .texOffs(272,84).addBox(3,-8,-3,3,3,6)
            .texOffs(292,84).addBox(5,-10,-2,2,4,4)
            .texOffs(306,84).addBox(-3,4,-3,6,12,6,new CubeDeformation(-0.0222F)), PartPose.offset(13,-20,0));
        PartDefinition leftElbowPart=leftArmPart.addOrReplaceChild("left_elbow", CubeListBuilder.create()
            .texOffs(332,167).addBox(-3,0,-3,6,13,6)
            .texOffs(358,167).addBox(-3,0,-4,6,3,8,new CubeDeformation(-0.0137F))
            .texOffs(388,167).addBox(-3,3,-4,6,9,8,new CubeDeformation(-0.0154F))
            .texOffs(418,167).addBox(-3,3,-5,6,2,2,new CubeDeformation(-0.0171F))
            .texOffs(436,167).addBox(-3,11,-5,6,2,2,new CubeDeformation(-0.0188F))
            .texOffs(454,167).addBox(-1,5,-5,2,5,1,new CubeDeformation(-0.0205F)), PartPose.offset(0,15,0));
        PartDefinition leftWristPart=leftElbowPart.addOrReplaceChild("left_wrist", CubeListBuilder.create()
            .texOffs(462,167).addBox(-3,0,-3,6,4,6), PartPose.offset(0,13,0));
        PartDefinition shieldPart=leftElbowPart.addOrReplaceChild("shield", CubeListBuilder.create()
            .texOffs(0,188).addBox(-9,-10,-9,18,18,2)
            .texOffs(46,188).addBox(-7,8,-9,14,4,2,new CubeDeformation(-0.0137F))
            .texOffs(84,188).addBox(-5,12,-9,10,3,2,new CubeDeformation(-0.0154F))
            .texOffs(114,188).addBox(-3,15,-9,6,3,2,new CubeDeformation(-0.0171F))
            .texOffs(136,188).addBox(-1,18,-9,2,2,2,new CubeDeformation(-0.0188F))
            .texOffs(150,188).addBox(-6,-14,-9,12,4,2,new CubeDeformation(-0.0205F))
            .texOffs(184,188).addBox(-3,-16,-9,6,2,2,new CubeDeformation(-0.0222F))
            .texOffs(206,188).addBox(-7,-12,-10,14,2,2,new CubeDeformation(-0.0239F))
            .texOffs(246,188).addBox(-10,-10,-10,2,18,2,new CubeDeformation(-0.0256F))
            .texOffs(262,188).addBox(8,-10,-10,2,18,2,new CubeDeformation(-0.0273F))
            .texOffs(278,188).addBox(-8,8,-10,3,4,2,new CubeDeformation(-0.0290F))
            .texOffs(296,188).addBox(5,8,-10,3,4,2,new CubeDeformation(-0.0307F))
            .texOffs(314,188).addBox(-6,12,-10,3,3,2,new CubeDeformation(-0.0324F))
            .texOffs(332,188).addBox(3,12,-10,3,3,2,new CubeDeformation(-0.0341F))
            .texOffs(350,188).addBox(-4,15,-10,3,3,2,new CubeDeformation(-0.0358F))
            .texOffs(368,188).addBox(1,15,-10,3,3,2,new CubeDeformation(-0.0375F))
            .texOffs(386,188).addBox(-2,18,-10,4,2,2,new CubeDeformation(-0.0392F))
            .texOffs(406,188).addBox(-6,-8,-11,12,14,1,new CubeDeformation(-0.0409F))
            .texOffs(436,188).addBox(-5,-7,-12,10,12,1,new CubeDeformation(-0.0426F))
            .texOffs(460,188).addBox(-1,-10,-13,2,4,1,new CubeDeformation(-0.0443F))
            .texOffs(468,188).addBox(-3,-6,-13,2,2,1,new CubeDeformation(-0.0460F))
            .texOffs(476,188).addBox(1,-6,-13,2,2,1,new CubeDeformation(-0.0477F))
            .texOffs(484,188).addBox(-5,-4,-13,2,3,1,new CubeDeformation(-0.0494F))
            .texOffs(492,188).addBox(3,-4,-13,2,3,1,new CubeDeformation(-0.0511F))
            .texOffs(500,188).addBox(-3,-1,-13,2,3,1,new CubeDeformation(-0.0528F))
            .texOffs(0,213).addBox(1,-1,-13,2,3,1,new CubeDeformation(-0.0545F))
            .texOffs(8,213).addBox(-1,2,-13,2,4,1,new CubeDeformation(-0.0562F))
            .texOffs(16,213).addBox(-1,-4,-14,2,5,1,new CubeDeformation(-0.0579F))
            .texOffs(24,213).addBox(-4,9,-11,8,2,1,new CubeDeformation(-0.0596F)), PartPose.offset(0,6,0));
        PartDefinition shieldMountPart=shieldPart.addOrReplaceChild("shield_mount", CubeListBuilder.create()
            .texOffs(116,444).addBox(-4,1,-5,8,3,10)
            .texOffs(154,444).addBox(-4,9,-5,8,3,10,new CubeDeformation(-0.010F))
            .texOffs(192,444).addBox(-3,-1,-8,6,4,5,new CubeDeformation(-0.011F))
            .texOffs(216,444).addBox(-3,6,-8,6,4,5,new CubeDeformation(-0.012F)), PartPose.offset(0,0,0));
        PartDefinition capePart=upperBodyPart.addOrReplaceChild("cape", CubeListBuilder.create()
            .texOffs(26,109).addBox(-11,0,0,22,12,2)
            .texOffs(76,109).addBox(-13,12,1,26,15,2,new CubeDeformation(-0.0137F))
            .texOffs(134,109).addBox(-15,27,2,30,14,2,new CubeDeformation(-0.0154F))
            .texOffs(200,109).addBox(-15,41,3,9,10,2,new CubeDeformation(-0.0171F))
            .texOffs(224,109).addBox(-5,41,3,10,13,2,new CubeDeformation(-0.0188F))
            .texOffs(250,109).addBox(6,41,3,9,8,2,new CubeDeformation(-0.0205F))
            .texOffs(274,109).addBox(-12,0,-1,24,2,3,new CubeDeformation(-0.0222F))
            .texOffs(330,109).addBox(-12,2,-1,2,10,3,new CubeDeformation(-0.0239F))
            .texOffs(342,109).addBox(10,2,-1,2,10,3,new CubeDeformation(-0.0256F))
            .texOffs(354,109).addBox(-14,12,0,2,15,3,new CubeDeformation(-0.0273F))
            .texOffs(366,109).addBox(12,12,0,2,15,3,new CubeDeformation(-0.0290F))
            .texOffs(378,109).addBox(-16,27,1,2,14,3,new CubeDeformation(-0.0307F))
            .texOffs(390,109).addBox(14,27,1,2,14,3,new CubeDeformation(-0.0324F))
            .texOffs(402,109).addBox(-1,8,2,2,21,1,new CubeDeformation(-0.0341F))
            .texOffs(410,109).addBox(-6,15,3,12,2,1,new CubeDeformation(-0.0358F))
            .texOffs(438,109).addBox(-3,25,4,6,2,1), PartPose.offset(0,-22,7));
        return LayerDefinition.create(mesh,512,512);
    }
    private static float smooth(float x) { x=Mth.clamp(x,0F,1F); return x*x*(3F-2F*x); }
    @Override public void setupAnim(Sovereign boss,float limbSwing,float limbAmount,float age,float headYaw,float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float walk=Mth.cos(limbSwing*.55F)*Math.min(1,limbAmount)*.55F;
        rightKnee.xRot=Math.max(0,-walk)*.75F;leftKnee.xRot=Math.max(0,walk)*.75F;
        rightAnkle.xRot=-rightKnee.xRot*.45F;leftAnkle.xRot=-leftKnee.xRot*.45F;
        rightElbow.xRot=-.12F-Math.max(0,walk)*.3F;leftElbow.xRot=-.15F-Math.max(0,-walk)*.3F;
        shield.yRot=-Mth.HALF_PI;
        shield.xScale=1.18F;shield.yScale=1.16F;
        greatsword.zRot=Mth.HALF_PI;
        head.yRot=headYaw*Mth.DEG_TO_RAD*.55F; head.xRot=headPitch*Mth.DEG_TO_RAD*.45F;
        rightLeg.xRot=walk; leftLeg.xRot=-walk;
        rightArm.xRot=-walk*.65F; leftArm.xRot=walk*.65F;
        rightArm.zRot=.19F; leftArm.zRot=-.19F;
        float t=boss.frame()+Math.max(0,age-boss.tickCount)*boss.animationRate();
        cape.xRot=.12F+Math.abs(walk)*.3F+Mth.sin(age*.12F)*.05F;
        plume.xRot=.10F+Math.abs(walk)*.15F+Mth.sin(age*.11F)*.035F;
        plumeTail.xRot=.08F+Math.abs(walk)*.25F+Mth.sin(age*.13F-.6F)*.06F;
        plumeTail.zRot=Mth.sin(age*.08F)*.045F;
        // Idle breathing and cloak sway; combat poses blend with movement.
        if(boss.attack()==Sovereign.IDLE) {
            float breath=Mth.sin(age*.12F);
            torso.y+=breath*.35F; head.y+=breath*.30F;
            rightArm.xRot-=.16F+breath*.035F; leftArm.xRot-=.12F;
            upperBody.y+=breath*.10F;
            rightWrist.yRot=.08F;leftElbow.xRot=-.22F;
            cape.zRot=Mth.sin(age*.09F)*.04F;
        }
        if(boss.isDeadOrDying()) {
            float d=boss.deathTime+Math.max(0,age-boss.tickCount);
            float stagger=smooth(d/14F), kneel=smooth((d-24F)/24F), bow=smooth((d-82F)/18F);
            float brace=smooth((d-50F)/14F)*(1F-smooth((d-116F)/14F));
            root.y=8.5F*kneel+1.5F*bow;
            upperBody.xRot=.18F*stagger+.22F*kneel+.20F*bow;
            upperBody.yRot=.12F*brace;
            head.xRot=.15F*stagger+.55F*bow;head.yRot=.12F*brace;
            rightLeg.xRot=.48F*kneel;rightKnee.xRot=1.0F*kneel;rightAnkle.xRot=-.8F*kneel;
            leftLeg.xRot=-1.05F*kneel;leftKnee.xRot=1.25F*kneel;leftAnkle.xRot=-.2F*kneel;
            rightArm.xRot=.45F*stagger-.25F*kneel;rightElbow.xRot=-.25F*kneel-.20F*brace;
            rightWrist.xRot=.32F*kneel;greatsword.xRot=.18F*brace;
            leftArm.xRot=-.28F*stagger+.15F*bow;leftElbow.xRot=-.65F*kneel;
            rightArm.zRot=.22F+.30F*bow;leftArm.zRot=-.22F-.38F*bow;
            shield.yRot=-Mth.HALF_PI+.18F*brace;
            cape.xRot=.14F+.35F*kneel;cape.zRot=.03F*Mth.sin(d*.17F)*(1F-bow);
            plume.xRot=.12F-.28F*bow;plumeTail.xRot=.18F-.23F*bow;
            return;
        }
        switch(boss.attack()) {
            case Sovereign.THRONE -> {
                root.y=11F;rightLeg.xRot=-1.52F;leftLeg.xRot=-1.52F;
                rightKnee.xRot=1.55F;leftKnee.xRot=1.55F;rightAnkle.xRot=0;leftAnkle.xRot=0;
                rightArm.xRot=-.35F;leftArm.xRot=-.35F;rightElbow.xRot=-.7F;leftElbow.xRot=-.7F;
                head.xRot=.18F;cape.xRot=.05F;greatsword.xRot=.55F;
            }
            case Sovereign.THRONE_LEAP -> {
                float arc=Mth.sin(Mth.PI*Mth.clamp(t/40F,0,1));
                rightLeg.xRot=-.65F*arc;leftLeg.xRot=.55F*arc;
                rightKnee.xRot=.95F*arc;leftKnee.xRot=.75F*arc;
                rightArm.xRot=-1.35F*arc;leftArm.xRot=-.85F*arc;cape.xRot=.9F*arc;
                torso.xRot=.22F*arc;
            }
            case Sovereign.LAST_STAND -> {
                float lift=smooth(t/18F)*(1F-smooth((t-280F)/20F));
                rightArm.xRot=-2.2F*lift;leftArm.zRot=-1.05F*lift;
                head.xRot=-.35F*lift;torso.xRot=-.12F*lift;
                cape.xRot=.4F+.18F*Mth.sin(t*.3F);cape.zRot=.14F*Mth.sin(t*.2F);
            }
            case Sovereign.AWAKENING -> {
                // Short, decisive motions separated by dramatic beats, not slow motion.
                float headUp=smooth((t-16F)/14F);
                float rise=smooth((t-48F)/22F);
                float pull=smooth((t-32F)/16F);
                float inspect=smooth((t-83F)/14F)*(1F-smooth((t-111F)/12F));
                float salute=smooth((t-124F)/15F)*(1F-smooth((t-154F)/14F));
                float crouch=1F-rise;
                root.y=8.5F*crouch;
                torso.xRot=.23F*crouch;torso.yRot=.17F*inspect-.12F*salute;
                head.xRot=.65F*(1F-headUp)-.16F*salute;head.yRot=.13F*inspect;
                rightLeg.xRot=.48F*crouch;rightKnee.xRot=1.05F*crouch;rightAnkle.xRot=-.8F*crouch;
                leftLeg.xRot=-1.05F*crouch;leftKnee.xRot=1.25F*crouch;leftAnkle.xRot=-.2F*crouch;
                leftArm.xRot=-.35F*crouch-.30F*inspect;leftElbow.xRot=-.85F*crouch-.25F*inspect;
                leftArm.zRot=-.25F*crouch-.19F;shield.yRot=-Mth.HALF_PI+.75F*inspect;
                rightArm.xRot=.15F*crouch-.65F*pull*crouch-.35F*inspect-1.10F*salute;
                rightElbow.xRot=-.30F*crouch-.65F*pull*crouch-.30F*inspect-.45F*salute;
                rightWrist.xRot=.28F*crouch-.65F*pull*crouch+.18F*inspect;
                // Tip angles down toward the floor before a sharp extraction and upward flourish.
                greatsword.xRot=.12F*crouch-.25F*pull*crouch+.20F*salute;
                rightArm.zRot=.18F+.14F*inspect;rightWrist.yRot=.30F*inspect;
                cape.xRot=.12F+.35F*crouch+.30F*salute;
                cape.zRot=.07F*Mth.sin(t*.16F);
                plume.xRot=.12F+.25F*crouch+.25F*salute;
                plumeTail.xRot=.12F+.30F*salute+Mth.sin(t*.2F)*.065F;
            }
            case Sovereign.ROYAL_COMBO -> {
                float bash=smooth(t/14F)*(1F-smooth((t-18F)/10F));
                float wind=smooth((t-22F)/10F)*(1F-smooth((t-32F)/6F));
                float cut=smooth((t-32F)/6F)*(1F-smooth((t-38F)/10F));
                float lift=smooth((t-44F)/12F)*(1F-smooth((t-56F)/6F));
                float slam=smooth((t-56F)/6F)*(1F-smooth((t-62F)/18F));
                shield.yRot=-Mth.HALF_PI*(1F-bash);
                leftArm.xRot=-.65F*bash;leftElbow.xRot=-.60F*bash;leftArm.zRot=-.20F;
                rightArm.xRot=-.35F-1.6F*lift+.65F*slam;
                rightArm.yRot=1.05F*wind-1.45F*cut;rightElbow.xRot=-.55F*wind-.25F*lift;
                rightWrist.yRot=.35F*cut;torso.yRot=.28F*wind-.42F*cut;
                torso.xRot=.18F*bash+.36F*slam;
                rightLeg.xRot=-.3F*bash;leftKnee.xRot=.28F*slam;
                cape.xRot=.15F+.50F*cut+.35F*slam;
            }
            case Sovereign.CRESCENT -> {
                float wind=smooth(t/18F)*(1F-smooth((t-18F)/6F));
                float cut=smooth((t-18F)/6F)*(1F-smooth((t-24F)/16F));
                rightArm.xRot=-.65F-.65F*wind;rightArm.yRot=1.2F*wind-1.5F*cut;
                rightElbow.xRot=-.65F*wind;rightWrist.yRot=.42F*cut;
                torso.yRot=.35F*wind-.45F*cut;torso.xRot=.12F*cut;
                leftArm.xRot=-.25F*wind;cape.zRot=.18F*wind-.24F*cut;
            }
            case Sovereign.SOUL_CROWN -> {
                float rise=smooth(t/18F)*(1F-smooth((t-76F)/18F));
                float pulse=Mth.sin(t*.28F)*.15F*rise;
                rightArm.xRot=-2.2F*rise+pulse;rightElbow.xRot=-.3F*rise;
                leftArm.zRot=-.85F*rise;leftElbow.xRot=-.35F*rise;
                head.xRot=-.22F*rise;torso.xRot=-.1F*rise;
                cape.xRot=.18F+.55F*rise;cape.zRot=pulse;
            }
            case Sovereign.REPULSE -> {
                float wind=smooth(t/12F), relax=smooth((t-12F)/14F);
                float pose=wind*(1F-relax);
                torso.xRot=.24F*pose;head.xRot=.18F*pose;
                rightArm.xRot=-1.9F*pose;leftArm.xRot=-1.2F*pose;
                rightArm.zRot=.72F*pose;leftArm.zRot=-.72F*pose;
                cape.xRot=.15F+.65F*pose;
            }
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
            case Sovereign.COMBO -> {
                float a=Mth.sin(t*.19F);
                rightArm.yRot=a*1.1F; rightArm.xRot=-.65F+a*.25F;rightElbow.xRot=-.35F+.25F*a;rightWrist.yRot=.2F*a; torso.yRot=a*.25F; leftArm.xRot=-.3F;
            }
            case Sovereign.ERUPTION -> { rightArm.xRot=t<33?-2.5F*Mth.clamp(t/24F,0,1):.45F; torso.xRot=t<33?-.12F:.25F; }
            case Sovereign.DASH -> {
                float raise=smooth(t/18F), release=smooth((t-(boss.phase()==1?34:boss.phase()==2?39:44))/9F);
                float pose=raise*(1F-release);
                shield.yRot=-Mth.HALF_PI*(1F-pose);leftArm.xRot=-.55F*pose;leftElbow.xRot=-.35F*pose;
                leftArm.zRot=-.18F;rightArm.xRot=.45F*pose;rightElbow.xRot=-.2F;
                torso.xRot=.28F*pose;rightLeg.xRot=-.32F*pose;leftLeg.xRot=.32F*pose;
                rightKnee.xRot=.4F*pose;leftKnee.xRot=.22F*pose;cape.xRot=.85F*pose;
            }
            case Sovereign.GUARD -> {
                float guard=smooth(t/8F)*(1F-smooth((t-30F)/15F));
                shield.yRot=-Mth.HALF_PI*(1F-guard);leftArm.xRot=-.42F*guard;leftElbow.xRot=-.48F*guard;
                leftArm.yRot=-.20F*guard;rightArm.xRot=t<30?-.4F:-1.35F;rightElbow.xRot=-.35F;
            }
            case Sovereign.THRUST -> {
                float cycle=t>=23?t-18:t;
                float drive=cycle<18?Mth.clamp(cycle/18F,0,1):1-Mth.clamp((cycle-18)/13F,0,1);
                rightArm.xRot=-.35F-.9F*drive;rightElbow.xRot=-.35F*(1F-drive);rightWrist.xRot=.1F*drive;
                rightArm.z=-10F*drive; rightArm.yRot=-.2F;
                torso.xRot=.23F*drive; head.xRot=.1F; leftArm.xRot=-.6F;
                rightLeg.xRot=-.45F*drive; leftLeg.xRot=.35F*drive;rightKnee.xRot=.3F*drive;leftKnee.xRot=.25F*drive;
            }
            case Sovereign.BASH -> {
                float drive=t<19?Mth.clamp(t/19F,0,1):1-Mth.clamp((t-19)/15F,0,1);
                leftArm.xRot=-.35F-.45F*drive; leftArm.z=-7F*drive;leftElbow.xRot=-.6F*drive;
                shield.yRot=-Mth.HALF_PI*(1F-drive);
                torso.yRot=-.35F*drive;
                rightArm.yRot=t<23?.8F:-.9F*Mth.clamp((t-23)/12F,0,1);
                rightArm.xRot=-.6F;
            }
            case Sovereign.METEOR -> {
                float lift=Mth.clamp(t/17F,0,1)*(1-Mth.clamp((t-61)/14F,0,1));
                rightArm.xRot=-2.2F*lift; leftArm.xRot=-.9F*lift;
                head.xRot=-.25F*lift; cape.xRot=.25F+.12F*Mth.sin(t*.25F);
                torso.yRot=.12F*Mth.sin(t*.2F);
            }
            case Sovereign.TEMPEST -> {
                float charge=Mth.clamp(t/25F,0,1);
                float spin=charge*(1-Mth.clamp((t-(boss.phase()==3?65:45))/14F,0,1));
                root.yRot=spin*Mth.sin(t*.32F)*.7F;
                rightArm.yRot=Mth.sin(t*.32F)*1.5F*spin;
                rightArm.xRot=-.8F; leftArm.zRot=-.9F*spin;
                cape.xRot=.6F*spin; cape.zRot=Mth.sin(t*.32F)*.18F;
            }
            case Sovereign.CATACLYSM -> {
                float rise=Mth.clamp(t/35F,0,1);
                float pulse=Mth.sin(t*.24F);
                rightArm.xRot=-2.3F*rise+.25F*pulse; leftArm.zRot=-1.2F*rise;
                torso.xRot=-.18F*rise; head.xRot=-.42F*rise;
                cape.xRot=.5F+.25F*pulse; cape.zRot=.15F*pulse;
                if(t>82) { float relax=1-Mth.clamp((t-82)/22F,0,1); rightArm.xRot*=relax; leftArm.zRot*=relax; }
            }
            case Sovereign.TRANSITION -> { rightArm.zRot=1.25F; leftArm.zRot=-1.25F; head.xRot=-.2F+Mth.sin(t*.3F)*.1F; }
        }
        // Pivot upper torso, shoulders, head and cape together around the hips.
        upperBody.xRot=torso.xRot;upperBody.yRot=torso.yRot;upperBody.zRot=torso.zRot;
        torso.xRot=0;torso.yRot=0;torso.zRot=0;
    }
}
