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
    private final ModelPart root, head, torso, rightArm, leftArm, rightLeg, leftLeg, cape;
    public SovereignModel(ModelPart root) {
        this.root=root; head=root.getChild("head"); torso=root.getChild("torso");
        rightArm=root.getChild("right_arm"); leftArm=root.getChild("left_arm");
        rightLeg=root.getChild("right_leg"); leftLeg=root.getChild("left_leg"); cape=root.getChild("cape");
    }
    @Override public ModelPart root() { return root; }
    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("torso", CubeListBuilder.create()
            .texOffs(0,0).addBox(-13,-12,-7,26,22,14)
            .texOffs(82,0).addBox(-10,-15,-8,20,5,16)
            .texOffs(156,0).addBox(-7,-8,-8,14,13,2)
            .texOffs(190,0).addBox(-12,10,-7,24,5,14)
            .texOffs(268,0).addBox(-10,15,-5,20,5,10)
            .texOffs(330,0).addBox(-3,-8,7,6,16,4)
            .texOffs(352,0).addBox(-11,-10,-9,22,8,2)
            .texOffs(402,0).addBox(-11,-11,-10,22,2,2)
            .texOffs(452,0).addBox(-3,-8,-11,6,6,2)
            .texOffs(0,38).addBox(-12,11,-8,24,3,16)
            .texOffs(82,38).addBox(-5,14,-7,10,17,2)
            .texOffs(108,38).addBox(-5,29,-8,10,2,2)
            .texOffs(134,38).addBox(-12,14,2,5,15,4)
            .texOffs(154,38).addBox(7,14,2,5,15,4), PartPose.offset(0,-20,0));
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(174,38).addBox(-7,-10,-6,14,12,12)
            .texOffs(228,38).addBox(-8,-11,-7,16,3,14)
            .texOffs(290,38).addBox(-6,-5,-7,12,3,2)
            .texOffs(320,38).addBox(-4,0,-7,8,2,2)
            .texOffs(342,38).addBox(-9,-16,-4,4,9,8)
            .texOffs(368,38).addBox(5,-16,-4,4,9,8)
            .texOffs(394,38).addBox(-2,-18,-3,4,9,6)
            .texOffs(416,38).addBox(-6,-6,-8,12,5,2)
            .texOffs(446,38).addBox(-5,-5,-10,4,2,2)
            .texOffs(460,38).addBox(1,-5,-10,4,2,2)
            .texOffs(474,38).addBox(-1,-7,-10,2,9,2)
            .texOffs(484,38).addBox(-2,-22,-3,4,9,6)
            .texOffs(0,64).addBox(-12,-14,-2,3,7,5)
            .texOffs(18,64).addBox(9,-14,-2,3,7,5), PartPose.offset(0,-34,0));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(36,64).addBox(-7,-4,-7,14,10,14)
            .texOffs(94,64).addBox(-6,6,-5,12,14,10)
            .texOffs(140,64).addBox(-7,20,-7,14,12,14)
            .texOffs(198,64).addBox(-6,22,-8,12,5,2)
            .texOffs(228,64).addBox(-8,-9,-4,5,6,8)
            .texOffs(256,64).addBox(-8,-5,-8,16,3,16)
            .texOffs(322,64).addBox(-8,-9,-6,16,4,12)
            .texOffs(380,64).addBox(-5,-2,-9,10,3,2)
            .texOffs(406,64).addBox(-7,19,-8,14,3,16)
            .texOffs(0,92).addBox(-8,27,-8,16,3,16)
            .texOffs(66,92).addBox(-2,29,-39,4,4,70)
            .texOffs(216,92).addBox(-3,28,-35,6,6,5)
            .texOffs(240,92).addBox(-3,28,-15,6,6,4)
            .texOffs(262,92).addBox(-3,28,12,6,6,4)
            .texOffs(284,92).addBox(-4,27,-43,8,8,8)
            .texOffs(318,92).addBox(-2,29,-57,4,4,18)
            .texOffs(364,92).addBox(-3,28,-54,6,6,12)
            .texOffs(402,92).addBox(-2,29,-63,4,4,9)
            .texOffs(430,92).addBox(-9,29,-51,5,4,12)
            .texOffs(466,92).addBox(-11,29,-56,4,4,8)
            .texOffs(0,168).addBox(4,29,-51,5,4,12)
            .texOffs(36,168).addBox(7,29,-56,4,4,8)
            .texOffs(62,168).addBox(-1,27,-61,2,2,20)
            .texOffs(108,168).addBox(-4,27,30,8,8,5)
            .texOffs(136,168).addBox(4,33,-39,2,12,8), PartPose.offset(-15,-29,0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(158,168).addBox(-7,-4,-7,14,10,14)
            .texOffs(216,168).addBox(-6,6,-5,12,14,10)
            .texOffs(262,168).addBox(-7,20,-7,14,12,14)
            .texOffs(320,168).addBox(-6,22,-8,12,5,2)
            .texOffs(350,168).addBox(3,-9,-4,5,6,8)
            .texOffs(378,168).addBox(-8,-5,-8,16,3,16)
            .texOffs(444,168).addBox(-8,-9,-6,16,4,12)
            .texOffs(0,196).addBox(-5,-2,-9,10,3,2)
            .texOffs(26,196).addBox(-7,19,-8,14,3,16)
            .texOffs(88,196).addBox(-8,27,-8,16,3,16)
            .texOffs(154,196).addBox(-10,4,-11,20,26,5)
            .texOffs(206,196).addBox(-11,3,-12,22,3,6)
            .texOffs(264,196).addBox(-11,27,-12,22,3,6)
            .texOffs(322,196).addBox(-11,6,-12,3,21,6)
            .texOffs(342,196).addBox(8,6,-12,3,21,6)
            .texOffs(362,196).addBox(-7,8,-13,14,17,3)
            .texOffs(398,196).addBox(-5,10,-14,10,13,2)
            .texOffs(424,196).addBox(-2,12,-15,4,9,2)
            .texOffs(438,196).addBox(-5,15,-15,10,3,2), PartPose.offset(15,-29,0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(464,196).addBox(-6,0,-5,12,13,10)
            .texOffs(0,229).addBox(-6,11,-6,12,4,12)
            .texOffs(50,229).addBox(-6,15,-8,12,9,16)
            .texOffs(108,229).addBox(-5,17,-9,10,3,2)
            .texOffs(134,229).addBox(-7,0,-6,14,3,12)
            .texOffs(188,229).addBox(-3,11,-8,6,3,2)
            .texOffs(206,229).addBox(-7,17,-9,14,3,18), PartPose.offset(-7,0,0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(272,229).addBox(-6,0,-5,12,13,10)
            .texOffs(318,229).addBox(-6,11,-6,12,4,12)
            .texOffs(368,229).addBox(-6,15,-8,12,9,16)
            .texOffs(426,229).addBox(-5,17,-9,10,3,2)
            .texOffs(452,229).addBox(-7,0,-6,14,3,12)
            .texOffs(0,256).addBox(-3,11,-8,6,3,2)
            .texOffs(18,256).addBox(-7,17,-9,14,3,18), PartPose.offset(7,0,0));
        root.addOrReplaceChild("cape", CubeListBuilder.create()
            .texOffs(84,256).addBox(-13,0,0,26,15,2)
            .texOffs(142,256).addBox(-15,15,0,30,17,2)
            .texOffs(208,256).addBox(-15,32,0,8,13,2)
            .texOffs(230,256).addBox(-5,32,0,10,16,2)
            .texOffs(256,256).addBox(7,32,0,8,11,2)
            .texOffs(278,256).addBox(-14,0,-1,28,2,3)
            .texOffs(342,256).addBox(-14,2,-1,2,30,3)
            .texOffs(354,256).addBox(12,2,-1,2,30,3)
            .texOffs(366,256).addBox(-1,8,2,2,19,1)
            .texOffs(374,256).addBox(-6,14,2,12,2,1), PartPose.offset(0,-31,7));
        return LayerDefinition.create(mesh,512,512);
    }
    private static float smooth(float x) { x=Mth.clamp(x,0F,1F); return x*x*(3F-2F*x); }
    @Override public void setupAnim(Sovereign boss,float limbSwing,float limbAmount,float age,float headYaw,float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float walk=Mth.cos(limbSwing*.55F)*Math.min(1,limbAmount)*.55F;
        head.yRot=headYaw*Mth.DEG_TO_RAD*.55F; head.xRot=headPitch*Mth.DEG_TO_RAD*.45F;
        rightLeg.xRot=walk; leftLeg.xRot=-walk;
        rightArm.xRot=-walk*.65F; leftArm.xRot=walk*.65F;
        rightArm.zRot=.10F; leftArm.zRot=-.10F;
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
            float fall=Mth.clamp(boss.deathTime/20F,0,1);
            root.xRot=fall*.28F; torso.xRot=fall*.4F; head.xRot=fall*.7F;
            rightArm.xRot=.6F*fall; leftArm.xRot=.8F*fall; cape.xRot=.6F*fall;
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
                // Three continuous stages: resting on the planted spear, rising, and taking guard.
                float rise=smooth((t-18F)/40F), settle=smooth((t-58F)/22F);
                float crouch=1F-rise;
                float draw=smooth((t-42F)/16F)*(1F-settle);
                root.y=8.5F*crouch;
                torso.xRot=.28F*crouch;
                head.xRot=.48F*crouch-.12F*draw;
                head.yRot=0F;
                rightLeg.xRot=-.86F*crouch;
                leftLeg.xRot=1.02F*crouch;
                rightLeg.z=-3.0F*crouch;
                leftLeg.z=2.5F*crouch;
                leftArm.xRot=-.62F*crouch-.38F*draw-.12F*settle;
                leftArm.zRot=-.22F*crouch-.10F*settle;
                // The long spear's tip points down and forward in the crouch.
                // Raise the hand and tilt the shaft back as he straightens.
                rightArm.xRot=.26F*crouch+.38F*rise*(1F-draw)*(1F-settle)-.9F*draw-.16F*settle;
                rightArm.zRot=.06F*crouch+.10F*settle;
                rightArm.yRot=-.08F*crouch;
                cape.xRot=.12F+.35F*crouch+.18F*draw;
                cape.zRot=.06F*Mth.sin(t*.12F)*(1F-settle);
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
                rightArm.yRot=a*1.1F; rightArm.xRot=-.65F+a*.25F; torso.yRot=a*.25F; leftArm.xRot=-.3F;
            }
            case Sovereign.ERUPTION -> { rightArm.xRot=t<33?-2.5F*Mth.clamp(t/24F,0,1):.45F; torso.xRot=t<33?-.12F:.25F; }
            case Sovereign.DASH -> { rightArm.xRot=-.65F; leftArm.xRot=-.85F; torso.xRot=.25F; cape.xRot=.85F; }
            case Sovereign.GUARD -> { leftArm.xRot=-1.2F; leftArm.yRot=-.25F; rightArm.xRot=t<30?-.4F:-1.35F; }
            case Sovereign.THRUST -> {
                float cycle=t>=23?t-18:t;
                float drive=cycle<18?Mth.clamp(cycle/18F,0,1):1-Mth.clamp((cycle-18)/13F,0,1);
                rightArm.xRot=-.35F-.9F*drive;
                rightArm.z=-10F*drive; rightArm.yRot=-.2F;
                torso.xRot=.23F*drive; head.xRot=.1F; leftArm.xRot=-.6F;
                rightLeg.xRot=-.45F*drive; leftLeg.xRot=.35F*drive;
            }
            case Sovereign.BASH -> {
                float drive=t<19?Mth.clamp(t/19F,0,1):1-Mth.clamp((t-19)/15F,0,1);
                leftArm.xRot=-.3F-1.25F*drive; leftArm.z=-7F*drive;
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
    }
}
