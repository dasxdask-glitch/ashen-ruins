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
    private final ModelPart root, torso, head, rightArm, leftArm, rightLeg, leftLeg, cape, upperBody, rightElbow, rightWrist, greatsword, rightKnee, rightAnkle, leftElbow, leftWrist, shield, leftKnee, leftAnkle;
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
            .texOffs(366,84).addBox(-5,0,-5,10,10,10)
            .texOffs(408,84).addBox(-5,1,-6,10,2,2), PartPose.offset(-6,0,0));
        PartDefinition rightKneePart=rightLegPart.addOrReplaceChild("right_knee", CubeListBuilder.create()
            .texOffs(74,167).addBox(-4,0,-4,8,11,8)
            .texOffs(108,167).addBox(-4,-1,-5,8,5,9)
            .texOffs(144,167).addBox(-4,-1,-6,8,4,2)
            .texOffs(166,167).addBox(-1,0,-7,2,3,1)
            .texOffs(174,167).addBox(-4,4,-4,8,7,8)
            .texOffs(208,167).addBox(-4,4,-5,8,2,2)
            .texOffs(230,167).addBox(-1,6,-5,2,5,1), PartPose.offset(0,11,0));
        PartDefinition rightAnklePart=rightKneePart.addOrReplaceChild("right_ankle", CubeListBuilder.create()
            .texOffs(238,167).addBox(-5,0,-7,10,3,12)
            .texOffs(284,167).addBox(-5,2,-8,10,1,13), PartPose.offset(0,11,0));
        PartDefinition leftLegPart=root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(434,84).addBox(-4,0,-4,8,11,8)
            .texOffs(468,84).addBox(-5,0,-5,10,10,10)
            .texOffs(0,109).addBox(-5,1,-6,10,2,2), PartPose.offset(6,0,0));
        PartDefinition leftKneePart=leftLegPart.addOrReplaceChild("left_knee", CubeListBuilder.create()
            .texOffs(44,213).addBox(-4,0,-4,8,11,8)
            .texOffs(78,213).addBox(-4,-1,-5,8,5,9)
            .texOffs(114,213).addBox(-4,-1,-6,8,4,2)
            .texOffs(136,213).addBox(-1,0,-7,2,3,1)
            .texOffs(144,213).addBox(-4,4,-4,8,7,8)
            .texOffs(178,213).addBox(-4,4,-5,8,2,2)
            .texOffs(200,213).addBox(-1,6,-5,2,5,1), PartPose.offset(0,11,0));
        PartDefinition leftAnklePart=leftKneePart.addOrReplaceChild("left_ankle", CubeListBuilder.create()
            .texOffs(208,213).addBox(-5,0,-7,10,3,12)
            .texOffs(254,213).addBox(-5,2,-8,10,1,13), PartPose.offset(0,11,0));
        PartDefinition upperBodyPart=root.addOrReplaceChild("upper_body", CubeListBuilder.create(), PartPose.offset(0,-9,0));
        PartDefinition torsoPart=upperBodyPart.addOrReplaceChild("torso", CubeListBuilder.create()
            .texOffs(0,0).addBox(-7,-13,-5,14,24,10)
            .texOffs(50,0).addBox(-9,-12,-6,18,5,12)
            .texOffs(112,0).addBox(-9,-7,-7,18,7,13)
            .texOffs(176,0).addBox(-8,0,-6,16,6,12)
            .texOffs(234,0).addBox(-7,6,-5,14,7,10)
            .texOffs(284,0).addBox(-7,-8,-8,14,6,2)
            .texOffs(318,0).addBox(-6,-7,-9,12,4,1)
            .texOffs(346,0).addBox(-7,-2,-7,14,3,2)
            .texOffs(380,0).addBox(-8,-13,-7,16,2,14)
            .texOffs(442,0).addBox(-9,-11,-7,2,4,2)
            .texOffs(452,0).addBox(7,-11,-7,2,4,2)
            .texOffs(462,0).addBox(-7,-7,-9,2,3,1)
            .texOffs(470,0).addBox(5,-7,-9,2,3,1)
            .texOffs(478,0).addBox(-5,-4,-9,2,2,1)
            .texOffs(486,0).addBox(3,-4,-9,2,2,1)
            .texOffs(494,0).addBox(-3,-2,-8,2,2,1)
            .texOffs(502,0).addBox(1,-2,-8,2,2,1)
            .texOffs(0,36).addBox(-1,-4,-10,2,4,1)
            .texOffs(8,36).addBox(-1,0,-7,2,11,2)
            .texOffs(18,36).addBox(-8,11,-6,16,2,12)
            .texOffs(76,36).addBox(-2,10,-7,4,4,2)
            .texOffs(90,36).addBox(-1,11,-8,2,2,1)
            .texOffs(98,36).addBox(-10,13,-5,20,7,10)
            .texOffs(160,36).addBox(-11,15,-5,5,10,10)
            .texOffs(192,36).addBox(6,15,-5,5,10,10)
            .texOffs(224,36).addBox(-12,15,-6,2,9,12)
            .texOffs(254,36).addBox(10,15,-6,2,9,12)
            .texOffs(284,36).addBox(-4,15,-6,8,16,2)
            .texOffs(306,36).addBox(-4,29,-7,8,2,2)
            .texOffs(328,36).addBox(-7,-8,-10,14,5,2)
            .texOffs(362,36).addBox(-6,-7,-11,12,3,1)
            .texOffs(390,36).addBox(-1,-8,-12,2,6,1)
            .texOffs(398,36).addBox(-7,-9,-11,14,6,1)
            .texOffs(430,36).addBox(-1,-8,-12,2,6,1), PartPose.offset(0,-11,0));
        PartDefinition headPart=upperBodyPart.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(438,36).addBox(-5,-2,-5,10,5,10)
            .texOffs(0,59).addBox(-6,-10,-5,12,10,10)
            .texOffs(46,59).addBox(-5,-13,-5,10,4,10)
            .texOffs(88,59).addBox(-4,-15,-4,8,3,8)
            .texOffs(122,59).addBox(-5,-7,-6,10,6,2)
            .texOffs(148,59).addBox(-6,-8,-7,12,2,2)
            .texOffs(178,59).addBox(-6,-6,-7,1,6,2)
            .texOffs(186,59).addBox(5,-6,-7,1,6,2)
            .texOffs(194,59).addBox(-4,-2,-6,8,3,2)
            .texOffs(216,59).addBox(-4,-6,-8,3,2,1)
            .texOffs(226,59).addBox(1,-6,-8,3,2,1)
            .texOffs(236,59).addBox(-1,-15,-7,2,13,3)
            .texOffs(248,59).addBox(-8,-8,-3,3,7,6)
            .texOffs(268,59).addBox(5,-8,-3,3,7,6)
            .texOffs(288,59).addBox(-9,-10,-3,3,4,5)
            .texOffs(306,59).addBox(6,-10,-3,3,4,5)
            .texOffs(324,59).addBox(-6,-1,-1,2,11,3)
            .texOffs(336,59).addBox(4,-1,-1,2,11,3)
            .texOffs(348,59).addBox(-6,8,-2,2,2,4)
            .texOffs(362,59).addBox(4,8,-2,2,2,4)
            .texOffs(376,59).addBox(-1,-16,-4,2,4,5)
            .texOffs(392,59).addBox(-8,-11,-2,3,4,4)
            .texOffs(408,59).addBox(5,-11,-2,3,4,4)
            .texOffs(424,59).addBox(-9,-13,-1,2,3,3)
            .texOffs(436,59).addBox(7,-13,-1,2,3,3), PartPose.offset(0,-25,0));
        PartDefinition rightArmPart=upperBodyPart.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(448,59).addBox(-3,-2,-3,6,17,6)
            .texOffs(474,59).addBox(-4,-4,-4,8,7,8)
            .texOffs(0,84).addBox(-5,-6,-4,9,4,8)
            .texOffs(36,84).addBox(-5,-3,-5,9,2,10)
            .texOffs(76,84).addBox(-6,-8,-3,3,3,6)
            .texOffs(96,84).addBox(-7,-10,-2,2,4,4)
            .texOffs(110,84).addBox(-3,4,-3,6,12,6), PartPose.offset(-13,-20,0));
        PartDefinition rightElbowPart=rightArmPart.addOrReplaceChild("right_elbow", CubeListBuilder.create()
            .texOffs(454,109).addBox(-3,0,-3,6,13,6)
            .texOffs(480,109).addBox(-3,0,-4,6,3,8)
            .texOffs(0,133).addBox(-3,3,-4,6,9,8)
            .texOffs(30,133).addBox(-3,3,-5,6,2,2)
            .texOffs(48,133).addBox(-3,11,-5,6,2,2)
            .texOffs(66,133).addBox(-1,5,-5,2,5,1), PartPose.offset(0,15,0));
        PartDefinition rightWristPart=rightElbowPart.addOrReplaceChild("right_wrist", CubeListBuilder.create()
            .texOffs(74,133).addBox(-3,0,-3,6,4,6), PartPose.offset(0,13,0));
        PartDefinition greatswordPart=rightWristPart.addOrReplaceChild("greatsword", CubeListBuilder.create()
            .texOffs(100,133).addBox(-1,0,-5,3,4,12)
            .texOffs(132,133).addBox(-2,-1,5,5,6,3)
            .texOffs(150,133).addBox(-6,-1,-8,13,5,3)
            .texOffs(184,133).addBox(-7,-1,-9,3,5,3)
            .texOffs(198,133).addBox(5,-1,-9,3,5,3)
            .texOffs(212,133).addBox(-3,0,-37,7,3,29)
            .texOffs(286,133).addBox(-2,0,-42,5,3,5)
            .texOffs(308,133).addBox(-1,0,-46,3,3,4)
            .texOffs(324,133).addBox(0,0,-48,1,3,2)
            .texOffs(332,133).addBox(-3,-1,-36,1,1,27)
            .texOffs(390,133).addBox(3,-1,-36,1,1,27)
            .texOffs(448,133).addBox(0,-1,-40,1,1,30)
            .texOffs(0,167).addBox(-2,-1,-41,1,1,5)
            .texOffs(14,167).addBox(2,-1,-41,1,1,5)
            .texOffs(28,167).addBox(-1,-1,-45,1,1,4)
            .texOffs(40,167).addBox(1,-1,-45,1,1,4)
            .texOffs(52,167).addBox(-3,3,-12,7,1,3), PartPose.offset(0,0,0));
        PartDefinition leftArmPart=upperBodyPart.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(136,84).addBox(-3,-2,-3,6,17,6)
            .texOffs(162,84).addBox(-4,-4,-4,8,7,8)
            .texOffs(196,84).addBox(-4,-6,-4,9,4,8)
            .texOffs(232,84).addBox(-4,-3,-5,9,2,10)
            .texOffs(272,84).addBox(3,-8,-3,3,3,6)
            .texOffs(292,84).addBox(5,-10,-2,2,4,4)
            .texOffs(306,84).addBox(-3,4,-3,6,12,6), PartPose.offset(13,-20,0));
        PartDefinition leftElbowPart=leftArmPart.addOrReplaceChild("left_elbow", CubeListBuilder.create()
            .texOffs(332,167).addBox(-3,0,-3,6,13,6)
            .texOffs(358,167).addBox(-3,0,-4,6,3,8)
            .texOffs(388,167).addBox(-3,3,-4,6,9,8)
            .texOffs(418,167).addBox(-3,3,-5,6,2,2)
            .texOffs(436,167).addBox(-3,11,-5,6,2,2)
            .texOffs(454,167).addBox(-1,5,-5,2,5,1), PartPose.offset(0,15,0));
        PartDefinition leftWristPart=leftElbowPart.addOrReplaceChild("left_wrist", CubeListBuilder.create()
            .texOffs(462,167).addBox(-3,0,-3,6,4,6), PartPose.offset(0,13,0));
        PartDefinition shieldPart=leftElbowPart.addOrReplaceChild("shield", CubeListBuilder.create()
            .texOffs(0,188).addBox(-9,-10,-11,18,18,4)
            .texOffs(46,188).addBox(-7,8,-11,14,4,4)
            .texOffs(84,188).addBox(-5,12,-11,10,3,4)
            .texOffs(114,188).addBox(-3,15,-11,6,3,4)
            .texOffs(136,188).addBox(-1,18,-11,2,2,4)
            .texOffs(150,188).addBox(-6,-14,-11,12,4,4)
            .texOffs(184,188).addBox(-3,-16,-11,6,2,4)
            .texOffs(206,188).addBox(-7,-12,-12,14,2,5)
            .texOffs(246,188).addBox(-10,-10,-12,2,18,5)
            .texOffs(262,188).addBox(8,-10,-12,2,18,5)
            .texOffs(278,188).addBox(-8,8,-12,3,4,5)
            .texOffs(296,188).addBox(5,8,-12,3,4,5)
            .texOffs(314,188).addBox(-6,12,-12,3,3,5)
            .texOffs(332,188).addBox(3,12,-12,3,3,5)
            .texOffs(350,188).addBox(-4,15,-12,3,3,5)
            .texOffs(368,188).addBox(1,15,-12,3,3,5)
            .texOffs(386,188).addBox(-2,18,-12,4,2,5)
            .texOffs(406,188).addBox(-6,-8,-13,12,14,2)
            .texOffs(436,188).addBox(-5,-7,-14,10,12,1)
            .texOffs(460,188).addBox(-1,-10,-15,2,4,1)
            .texOffs(468,188).addBox(-3,-6,-15,2,2,1)
            .texOffs(476,188).addBox(1,-6,-15,2,2,1)
            .texOffs(484,188).addBox(-5,-4,-15,2,3,1)
            .texOffs(492,188).addBox(3,-4,-15,2,3,1)
            .texOffs(500,188).addBox(-3,-1,-15,2,3,1)
            .texOffs(0,213).addBox(1,-1,-15,2,3,1)
            .texOffs(8,213).addBox(-1,2,-15,2,4,1)
            .texOffs(16,213).addBox(-1,-4,-16,2,5,1)
            .texOffs(24,213).addBox(-4,9,-13,8,2,1), PartPose.offset(0,0,0));
        PartDefinition capePart=upperBodyPart.addOrReplaceChild("cape", CubeListBuilder.create()
            .texOffs(26,109).addBox(-11,0,0,22,12,2)
            .texOffs(76,109).addBox(-13,12,1,26,15,2)
            .texOffs(134,109).addBox(-15,27,2,30,14,2)
            .texOffs(200,109).addBox(-15,41,3,9,10,2)
            .texOffs(224,109).addBox(-5,41,3,10,13,2)
            .texOffs(250,109).addBox(6,41,3,9,8,2)
            .texOffs(274,109).addBox(-12,0,-1,24,2,3)
            .texOffs(330,109).addBox(-12,2,-1,2,10,3)
            .texOffs(342,109).addBox(10,2,-1,2,10,3)
            .texOffs(354,109).addBox(-14,12,0,2,15,3)
            .texOffs(366,109).addBox(12,12,0,2,15,3)
            .texOffs(378,109).addBox(-16,27,1,2,14,3)
            .texOffs(390,109).addBox(14,27,1,2,14,3)
            .texOffs(402,109).addBox(-1,8,2,2,21,1)
            .texOffs(410,109).addBox(-6,15,3,12,2,1)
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
        head.yRot=headYaw*Mth.DEG_TO_RAD*.55F; head.xRot=headPitch*Mth.DEG_TO_RAD*.45F;
        rightLeg.xRot=walk; leftLeg.xRot=-walk;
        rightArm.xRot=-walk*.65F; leftArm.xRot=walk*.65F;
        rightArm.zRot=.19F; leftArm.zRot=-.19F;
        float t=boss.frame()+Math.max(0,age-boss.tickCount)*boss.animationRate();
        cape.xRot=.12F+Math.abs(walk)*.3F+Mth.sin(age*.12F)*.05F;
        // Idle breathing and cloak sway; combat poses blend with movement.
        if(boss.attack()==Sovereign.IDLE) {
            float breath=Mth.sin(age*.12F);
            torso.y+=breath*.35F; head.y+=breath*.30F;
            rightArm.xRot-=.16F+breath*.035F; leftArm.xRot-=.12F;
            cape.zRot=Mth.sin(age*.09F)*.04F;
        }
        if(boss.isDeadOrDying()) {
            float d=boss.deathTime+Math.max(0,age-boss.tickCount);
            float stagger=smooth(d/30F), kneel=smooth((d-30F)/60F), bow=smooth((d-90F)/45F);
            root.y=8.5F*kneel+1.5F*bow;
            upperBody.xRot=.18F*stagger+.22F*kneel+.20F*bow;
            head.xRot=.15F*stagger+.55F*bow;head.yRot=0;
            rightLeg.xRot=.48F*kneel;rightKnee.xRot=1.0F*kneel;rightAnkle.xRot=-.8F*kneel;
            leftLeg.xRot=-1.05F*kneel;leftKnee.xRot=1.25F*kneel;leftAnkle.xRot=-.2F*kneel;
            rightArm.xRot=.45F*stagger-.25F*kneel;rightElbow.xRot=-.25F*kneel;rightWrist.xRot=.32F*kneel;
            leftArm.xRot=-.28F*stagger+.15F*bow;leftElbow.xRot=-.65F*kneel;
            rightArm.zRot=.22F+.30F*bow;leftArm.zRot=-.22F-.38F*bow;
            shield.yRot=-Mth.HALF_PI;
            cape.xRot=.14F+.35F*kneel;cape.zRot=.03F*Mth.sin(d*.17F)*(1F-bow);
            return;
        }
        switch(boss.attack()) {
            case Sovereign.LAST_STAND -> {
                float lift=smooth(t/18F)*(1F-smooth((t-280F)/20F));
                rightArm.xRot=-2.2F*lift;leftArm.zRot=-1.05F*lift;
                head.xRot=-.35F*lift;torso.xRot=-.12F*lift;
                cape.xRot=.4F+.18F*Mth.sin(t*.3F);cape.zRot=.14F*Mth.sin(t*.2F);
            }
            case Sovereign.AWAKENING -> {
                float liftHead=smooth((t-20F)/42F), rise=smooth((t-55F)/82F);
                float crouch=1F-rise, draw=smooth((t-125F)/23F)*(1F-smooth((t-155F)/25F));
                root.y=8.5F*crouch;
                torso.xRot=.23F*crouch;head.xRot=.65F*(1F-liftHead)-.12F*draw;
                head.yRot=0;
                rightLeg.xRot=.48F*crouch;rightKnee.xRot=1.05F*crouch;rightAnkle.xRot=-.8F*crouch;
                leftLeg.xRot=-1.05F*crouch;leftKnee.xRot=1.25F*crouch;leftAnkle.xRot=-.2F*crouch;
                leftArm.xRot=-.35F*crouch-.18F*draw;leftElbow.xRot=-.85F*crouch;leftWrist.xRot=.12F*crouch;
                leftArm.zRot=-.25F*crouch-.17F;
                rightArm.xRot=.15F*crouch-.85F*draw;rightElbow.xRot=-.30F*crouch-.25F*draw;rightWrist.xRot=.40F*crouch;
                rightArm.zRot=.18F;cape.xRot=.12F+.35F*crouch+.18F*draw;
                cape.zRot=.06F*Mth.sin(t*.12F)*(1F-rise);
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
