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
            .texOffs(306,36).addBox(-4,29,-7,8,2,2), PartPose.offset(0,-20,0));
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(328,36).addBox(-5,-2,-5,10,5,10)
            .texOffs(370,36).addBox(-6,-10,-5,12,10,10)
            .texOffs(416,36).addBox(-5,-13,-5,10,4,10)
            .texOffs(458,36).addBox(-4,-15,-4,8,3,8)
            .texOffs(0,59).addBox(-5,-7,-6,10,6,2)
            .texOffs(26,59).addBox(-6,-8,-7,12,2,2)
            .texOffs(56,59).addBox(-6,-6,-7,1,6,2)
            .texOffs(64,59).addBox(5,-6,-7,1,6,2)
            .texOffs(72,59).addBox(-4,-2,-6,8,3,2)
            .texOffs(94,59).addBox(-4,-6,-8,3,1,1)
            .texOffs(104,59).addBox(1,-6,-8,3,1,1)
            .texOffs(114,59).addBox(-1,-15,-7,2,13,3)
            .texOffs(126,59).addBox(-1,-18,-4,2,5,6)
            .texOffs(144,59).addBox(-1,-20,-3,2,3,4)
            .texOffs(158,59).addBox(-8,-8,-3,3,7,6)
            .texOffs(178,59).addBox(5,-8,-3,3,7,6)
            .texOffs(198,59).addBox(-9,-10,-3,3,4,5)
            .texOffs(216,59).addBox(6,-10,-3,3,4,5)
            .texOffs(234,59).addBox(-11,-13,-2,3,4,4)
            .texOffs(250,59).addBox(8,-13,-2,3,4,4)
            .texOffs(266,59).addBox(-12,-16,-1,2,4,3)
            .texOffs(278,59).addBox(10,-16,-1,2,4,3)
            .texOffs(290,59).addBox(-12,-17,0,1,2,1)
            .texOffs(296,59).addBox(11,-17,0,1,2,1)
            .texOffs(302,59).addBox(-6,-1,-1,2,11,3)
            .texOffs(314,59).addBox(4,-1,-1,2,11,3)
            .texOffs(326,59).addBox(-6,8,-2,2,2,4)
            .texOffs(340,59).addBox(4,8,-2,2,2,4), PartPose.offset(0,-34,0));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(354,59).addBox(-3,-2,-3,6,29,6)
            .texOffs(380,59).addBox(-4,-4,-4,8,7,8)
            .texOffs(414,59).addBox(-5,-6,-4,9,4,8)
            .texOffs(450,59).addBox(-5,-3,-5,9,2,10)
            .texOffs(490,59).addBox(-6,-8,-3,3,3,6)
            .texOffs(0,96).addBox(-7,-10,-2,2,4,4)
            .texOffs(14,96).addBox(-3,4,-3,6,12,6)
            .texOffs(40,96).addBox(-3,15,-4,6,3,8)
            .texOffs(70,96).addBox(-3,18,-4,6,9,8)
            .texOffs(100,96).addBox(-3,18,-5,6,2,2)
            .texOffs(118,96).addBox(-3,26,-5,6,2,2)
            .texOffs(136,96).addBox(-1,20,-5,2,5,1)
            .texOffs(144,96).addBox(-3,28,-3,6,4,6)
            .texOffs(170,96).addBox(-1,29,-39,3,3,70)
            .texOffs(318,96).addBox(-2,28,-35,5,5,5)
            .texOffs(340,96).addBox(-2,28,-15,5,5,4)
            .texOffs(360,96).addBox(-2,28,12,5,5,4)
            .texOffs(380,96).addBox(-3,27,-43,7,7,8)
            .texOffs(412,96).addBox(-1,29,-57,3,3,18)
            .texOffs(456,96).addBox(-2,28,-54,5,5,12)
            .texOffs(0,171).addBox(-1,29,-63,3,3,9)
            .texOffs(26,171).addBox(-8,29,-51,4,3,12)
            .texOffs(60,171).addBox(-10,29,-56,3,3,8)
            .texOffs(84,171).addBox(5,29,-51,4,3,12)
            .texOffs(118,171).addBox(8,29,-56,3,3,8)
            .texOffs(142,171).addBox(0,27,-61,1,1,20)
            .texOffs(186,171).addBox(-3,27,30,7,7,5)
            .texOffs(212,171).addBox(3,32,-39,2,12,7), PartPose.offset(-10,-29,0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(232,171).addBox(-3,-2,-3,6,29,6)
            .texOffs(258,171).addBox(-4,-4,-4,8,7,8)
            .texOffs(292,171).addBox(-4,-6,-4,9,4,8)
            .texOffs(328,171).addBox(-4,-3,-5,9,2,10)
            .texOffs(368,171).addBox(3,-8,-3,3,3,6)
            .texOffs(388,171).addBox(5,-10,-2,2,4,4)
            .texOffs(402,171).addBox(-3,4,-3,6,12,6)
            .texOffs(428,171).addBox(-3,15,-4,6,3,8)
            .texOffs(458,171).addBox(-3,18,-4,6,9,8)
            .texOffs(488,171).addBox(-3,18,-5,6,2,2)
            .texOffs(0,208).addBox(-3,26,-5,6,2,2)
            .texOffs(18,208).addBox(-1,20,-5,2,5,1)
            .texOffs(26,208).addBox(-3,28,-3,6,4,6)
            .texOffs(52,208).addBox(-8,5,-9,16,20,3)
            .texOffs(92,208).addBox(-6,25,-9,12,3,3)
            .texOffs(124,208).addBox(-3,28,-9,6,3,3)
            .texOffs(144,208).addBox(-8,4,-10,16,2,4)
            .texOffs(186,208).addBox(-9,6,-10,2,19,4)
            .texOffs(200,208).addBox(7,6,-10,2,19,4)
            .texOffs(214,208).addBox(-6,27,-10,12,2,4)
            .texOffs(248,208).addBox(-3,30,-10,6,2,4)
            .texOffs(270,208).addBox(-5,10,-11,10,10,2)
            .texOffs(296,208).addBox(-3,12,-12,6,6,1)
            .texOffs(312,208).addBox(-1,10,-13,2,10,1)
            .texOffs(320,208).addBox(-4,14,-13,8,2,1), PartPose.offset(10,-29,0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(340,208).addBox(-4,0,-4,8,24,8)
            .texOffs(374,208).addBox(-5,0,-5,10,10,10)
            .texOffs(416,208).addBox(-5,1,-6,10,2,2)
            .texOffs(442,208).addBox(-4,10,-5,8,5,9)
            .texOffs(478,208).addBox(-4,10,-6,8,4,2)
            .texOffs(500,208).addBox(-1,11,-7,2,3,1)
            .texOffs(0,242).addBox(-4,15,-4,8,7,8)
            .texOffs(34,242).addBox(-4,15,-5,8,2,2)
            .texOffs(56,242).addBox(-1,17,-5,2,5,1)
            .texOffs(64,242).addBox(-5,22,-7,10,3,12)
            .texOffs(110,242).addBox(-5,24,-8,10,1,13), PartPose.offset(-6,0,0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(158,242).addBox(-4,0,-4,8,24,8)
            .texOffs(192,242).addBox(-5,0,-5,10,10,10)
            .texOffs(234,242).addBox(-5,1,-6,10,2,2)
            .texOffs(260,242).addBox(-4,10,-5,8,5,9)
            .texOffs(296,242).addBox(-4,10,-6,8,4,2)
            .texOffs(318,242).addBox(-1,11,-7,2,3,1)
            .texOffs(326,242).addBox(-4,15,-4,8,7,8)
            .texOffs(360,242).addBox(-4,15,-5,8,2,2)
            .texOffs(382,242).addBox(-1,17,-5,2,5,1)
            .texOffs(390,242).addBox(-5,22,-7,10,3,12)
            .texOffs(436,242).addBox(-5,24,-8,10,1,13), PartPose.offset(6,0,0));
        root.addOrReplaceChild("cape", CubeListBuilder.create()
            .texOffs(0,276).addBox(-11,0,0,22,12,2)
            .texOffs(50,276).addBox(-13,12,1,26,15,2)
            .texOffs(108,276).addBox(-15,27,2,30,14,2)
            .texOffs(174,276).addBox(-15,41,3,9,10,2)
            .texOffs(198,276).addBox(-5,41,3,10,13,2)
            .texOffs(224,276).addBox(6,41,3,9,8,2)
            .texOffs(248,276).addBox(-12,0,-1,24,2,3)
            .texOffs(304,276).addBox(-12,2,-1,2,10,3)
            .texOffs(316,276).addBox(10,2,-1,2,10,3)
            .texOffs(328,276).addBox(-14,12,0,2,15,3)
            .texOffs(340,276).addBox(12,12,0,2,15,3)
            .texOffs(352,276).addBox(-16,27,1,2,14,3)
            .texOffs(364,276).addBox(14,27,1,2,14,3)
            .texOffs(376,276).addBox(-1,8,2,2,21,1)
            .texOffs(384,276).addBox(-6,15,3,12,2,1)
            .texOffs(412,276).addBox(-3,25,4,6,2,1), PartPose.offset(0,-31,7));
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
                float rise=smooth((t-30F)/58F), settle=smooth((t-100F)/20F);
                float crouch=1F-rise;
                float draw=smooth((t-72F)/24F)*(1F-settle);
                root.y=8.5F*crouch;
                torso.xRot=.28F*crouch;
                head.xRot=.72F*(1F-smooth((t-14F)/32F))+.20F*crouch-.12F*draw;
                head.yRot=0F;
                rightLeg.xRot=-.86F*crouch;
                leftLeg.xRot=1.02F*crouch;
                rightLeg.z=-3.0F*crouch;
                leftLeg.z=2.5F*crouch;
                leftArm.xRot=-.62F*crouch-.38F*draw-.12F*settle;
                leftArm.zRot=-.22F*crouch-.10F*settle;
                // The long spear's tip points down and forward in the crouch.
                // Raise the hand and tilt the shaft back as he straightens.
                rightArm.xRot=.40F*crouch+.38F*rise*(1F-draw)*(1F-settle)-.9F*draw-.16F*settle;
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
