from pathlib import Path
import sys,json,re,subprocess
from PIL import Image,ImageDraw
root=Path(sys.argv[1]).resolve();s=root/"src/main/java/com/glar/ironhold";c=s/"client";a=root/"src/main/resources/assets/glar"
def swap(t,old,new):
 assert old in t,old[:150]
 return t.replace(old,new,1)

# Three combat phases on the existing server-authoritative state machine.
p=s/"IronGeneral.java";t=p.read_text()
t=swap(t,"Attributes.MAX_HEALTH,500","Attributes.MAX_HEALTH,700")
t=swap(t,"getHealth()<=250","getHealth()<=350")
t=swap(t,"getHealth()<=50","getHealth()<=70")
t=swap(t,"public boolean hasSpear(){return entityData.get(SPEAR);}","""public int phase(){return getHealth()<=getMaxHealth()*.1F?3:getHealth()<=getMaxHealth()*.5F?2:1;}
    public boolean hasSpear(){return entityData.get(SPEAR)&&(phase()==1||state()==CHARGE||state()==RELEASE);}
    private float power(){return phase()==3?1.5F:phase()==2?1.25F:1F;}
    private int recovery(int base){return Math.max(10,Math.round(base/(phase()==3?1.4F:phase()==2?1.2F:1F)));}
""")
t=swap(t,"bar.addPlayer(p);bar.setProgress(getHealth()/getMaxHealth());", """bar.addPlayer(p);bar.setProgress(getHealth()/getMaxHealth());
        var speed=getAttribute(Attributes.MOVEMENT_SPEED);if(speed!=null)speed.setBaseValue(.24*(phase()==3?1.35:phase()==2?1.2:1));
        var attack=getAttribute(Attributes.ATTACK_DAMAGE);if(attack!=null)attack.setBaseValue(18*power());
        if(phase()>1&&tickCount%(phase()==3?2:4)==0){
            Vec3 forward=Vec3.directionFromRotation(0,getYHeadRot()),side=new Vec3(forward.z,0,-forward.x);
            for(int sign:new int[]{-1,1}){
                Vec3 eye=position().add(0,getEyeY()-getY()-.12,0).add(forward.scale(.52)).add(side.scale(sign*.22));
                l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,eye.x,eye.y,eye.z,phase()==3?3:1,.045,.045,.045,.012);
                if(phase()==3)l.sendParticles(ParticleTypes.ELECTRIC_SPARK,eye.x,eye.y,eye.z,2,.07,.07,.07,.03);
            }
        }
        bar.setName(Component.literal(phase()==3?"Atreyos — Last Stand":phase()==2?"Atreyos — Unchained General":"Atreyos — Iron Warlord"));""")
t=swap(t,'halfSpoken=true;say("Good. You still stand. Then let us finish this with honor.");','halfSpoken=true;say("The steel oath is unbroken.");sound(SoundEvents.ANVIL_LAND,1.8F,.65F);l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,getX(),getY()+2.5,getZ(),65,.65,.8,.65,.035);state(IDLE);cooldown=10;')
t=swap(t,'finalUsed=true;floorY=getY();','finalUsed=true;l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,getX(),getY()+2.8,getZ(),90,.8,1,.8,.045);floorY=getY();')
t=swap(t,"if(f==55)","if(f==44)")
t=t.replace('say("My shield remains.");','say("Steel remains.");')
t=t.replace("cooldown=22;","cooldown=recovery(22);").replace("cooldown=30;","cooldown=recovery(30);").replace("cooldown=25;","cooldown=recovery(25);").replace("cooldown=28;","cooldown=recovery(28);")
t=t.replace("hasSpear()?21:17","(hasSpear()?21:17)*power()").replace("f==48?22:14","(f==48?22:14)*power()")
# Stronger shield slam: clear telegraph, hard impact and expanding ring.
i=t.index("            case SLAM ->");j=t.index("            case ",i+20)
t=t[:i]+'''            case SLAM -> {
                if(f<34&&f%4==0){
                    for(int n=0;n<36;n++){double a=n*Math.PI/18;
                        l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,getX()+Math.cos(a)*6,getY()+.12,getZ()+Math.sin(a)*6,1,0,0,0,0);}
                }
                if(f==36){
                    if(distanceTo(p)<=6&&p.getY()<=getY()+1.0&&hasLineOfSight(p))p.hurt(damageSources().mobAttack(this),24*power());
                    sound(SoundEvents.ANVIL_LAND,2F,.5F);sound(SoundEvents.GENERIC_EXPLODE.value(),1.15F,.7F);
                    l.sendParticles(ParticleTypes.POOF,getX(),getY()+.25,getZ(),70,1.3,.2,1.3,.05);
                }
                if(f>=36&&f<=48&&f%2==0){
                    double radius=1+(f-36)*.42;
                    for(int n=0;n<40;n++){double a=n*Math.PI/20;double x=getX()+Math.cos(a)*radius,z=getZ()+Math.sin(a)*radius;
                        l.sendParticles(ParticleTypes.CLOUD,x,getY()+.18,z,2,.08,.07,.08,.015);
                        l.sendParticles(ParticleTypes.ELECTRIC_SPARK,x,getY()+.3,z,1,0,.03,0,.025);}
                }
                if(f>=60){state(hasSpear()?IDLE:SHIELD_ONLY);cooldown=recovery(30);}
            }
'''+t[j:]
# A normal spear strike has greater reach; sword has shorter, stronger swings.
t=t.replace("if(distanceTo(p)<5.0&&doHurtTarget(p))","if(distanceTo(p)<(hasSpear()?6.0:4.7)&&doHurtTarget(p))")
# Only start close attacks at their usable reach, so he will still move toward a distant player.
t=t.replace("if(dist<=6.5||next==VOLLEY&&dist<=18)","if(dist<=(next==STRIKE?(hasSpear()?5.7:4.5):next==COMBO?5.3:6.0)||next==VOLLEY&&dist<=18)")
p.write_text(t)

# Boss-only armored geometry. The original skeleton and animation hierarchy
# remain, but the visible surfaces use a new dedicated atlas.
p=c/"SpartanModel.java";t=p.read_text()
t=swap(t,"private final ModelPart root,body,head,ra,la,rf,lf,rl,ll,rk,lk,cape,spear,shield,bow;","private final ModelPart root,body,head,ra,la,rf,lf,rl,ll,rk,lk,cape,spear,shield,bow,sword;")
t=swap(t,'bow=lf.getChild("bow");','bow=lf.getChild("bow");sword=rf.getChild("sword");')
mark="        return LayerDefinition.create(mesh,256,128);"
t=swap(t,mark,'''        // A sword sits on the same right-hand joint as the spear.
        rf.addOrReplaceChild("sword",CubeListBuilder.create().texOffs(0,222).addBox(-.65F,-2F,-.65F,1.3F,5F,1.3F)
            .texOffs(8,222).addBox(-2.2F,-2.8F,-.8F,4.4F,1F,1.6F)
            .texOffs(24,222).addBox(-1.25F,-15F,-.55F,2.5F,12.5F,1.1F)
            .texOffs(36,222).addBox(-.7F,-17F,-.5F,1.4F,2F,1F),PartPose.offset(-1.2F,5.2F,0));
        if(general){
            // Closed dark-steel helm, broad faceplate and narrow cyan visor.
            head.addOrReplaceChild("helmet",CubeListBuilder.create().texOffs(0,128).addBox(-4.65F,-8.4F,-4.65F,9.3F,8.5F,9.3F),PartPose.ZERO);
            head.addOrReplaceChild("crest",CubeListBuilder.create(),PartPose.ZERO);
            head.addOrReplaceChild("brow",CubeListBuilder.create().texOffs(40,128).addBox(-4.4F,-5.7F,-5.0F,8.8F,1.0F,.9F),PartPose.ZERO);
            body.addOrReplaceChild("cuirass",CubeListBuilder.create().texOffs(0,150).addBox(-4.8F,-10F,-3.15F,9.6F,9F,6.3F)
                .texOffs(42,150).addBox(-4.25F,-9.6F,-3.65F,8.5F,4.8F,.65F),PartPose.ZERO);
            body.addOrReplaceChild("medallion",CubeListBuilder.create().texOffs(68,150).addBox(-1.2F,-7.7F,-4F,2.4F,2.4F,.5F),PartPose.ZERO);
            body.addOrReplaceChild("chest_trim",CubeListBuilder.create().texOffs(80,150).addBox(-4.2F,-4.4F,-3.55F,8.4F,.7F,.6F),PartPose.ZERO);
            for(PartDefinition arm:new PartDefinition[]{ra,la}){
                arm.addOrReplaceChild("pauldron",CubeListBuilder.create().texOffs(0,170).addBox(-2.9F,-2.8F,-3F,5.8F,3F,6F)
                    .texOffs(28,170).addBox(-3.1F,-.5F,-3.15F,6.2F,1.4F,6.3F),PartPose.ZERO);
                arm.addOrReplaceChild("upper_plate",CubeListBuilder.create().texOffs(56,170).addBox(-1.9F,.3F,-1.9F,3.8F,4.9F,3.8F),PartPose.ZERO);
            }
            for(PartDefinition arm:new PartDefinition[]{rf,lf}){
                arm.addOrReplaceChild("bracer",CubeListBuilder.create().texOffs(80,170).addBox(-2.1F,0,-2.1F,4.2F,4.5F,4.2F)
                    .texOffs(104,170).addBox(-2.2F,4F,-2.2F,4.4F,1.7F,4.4F),PartPose.ZERO);
            }
            for(PartDefinition leg:new PartDefinition[]{rl,ll}){
                leg.addOrReplaceChild("thigh_plate",CubeListBuilder.create().texOffs(0,190).addBox(-2.1F,0,-2.1F,4.2F,5.5F,4.2F),PartPose.ZERO);
            }
            for(PartDefinition shin:new PartDefinition[]{rk,lk}){
                shin.addOrReplaceChild("greave_plate",CubeListBuilder.create().texOffs(24,190).addBox(-2F,-.2F,-2.5F,4F,5.6F,4.5F),PartPose.ZERO);
            }
            // Wider, layered steel shield with a recessed central blue stud.
            lf.addOrReplaceChild("shield",CubeListBuilder.create().texOffs(72,190).addBox(-5.3F,-6.5F,-1.5F,10.6F,13F,1.6F)
                .texOffs(104,190).addBox(-6.3F,-4.6F,-1.6F,12.6F,9.2F,1.8F)
                .texOffs(140,190).addBox(-1.8F,-1.8F,-2.2F,3.6F,3.6F,1.2F),PartPose.offset(0,4.5F,-1.9F));
        }
        return LayerDefinition.create(mesh,256,general?256:128);''')
# The sword belongs only to Atreyos, never to the civilian model.
t=swap(t,"spear.visible=armed&&!archer;shield.visible=armed&&!archer;bow.visible=archer;","spear.visible=armed&&!archer;shield.visible=armed&&!archer;bow.visible=archer;sword.visible=false;")
t=swap(t,"if(e instanceof IronGeneral g){spear.visible=false;float f=g.frame();switch(g.state()){","""if(e instanceof IronGeneral g){
            spear.visible=false;sword.visible=!g.hasSpear()&&g.state()!=IronGeneral.RELEASE&&g.state()!=IronGeneral.LAND;
            body.xRot=.10F+amount*.11F;ra.xRot=-.35F+walk*.16F;ra.zRot=.28F;rf.xRot=-.55F;
            la.xRot=-.55F+walk*.1F;lf.xRot=-.55F;
            spear.xRot=-ra.xRot-rf.xRot+.08F;spear.zRot=-.18F;sword.xRot=-ra.xRot-rf.xRot+.12F;
            float f=g.frame();switch(g.state()){""")
t=swap(t,"else{la.xRot=-.65F-1.3F*s;lf.xRot=-.5F;shield.xRot=.35F;ra.xRot=-.4F*s;}","else{ra.xRot=-.3F-1.85F*s;ra.zRot=.4F+.65F*s;rf.xRot=-.5F+.55F*s;sword.xRot=.22F;la.xRot=-.65F;lf.xRot=-.6F;}")
i=t.index("            case IronGeneral.SLAM ->");j=t.index("            case IronGeneral.",i+25)
t=t[:i]+'''            case IronGeneral.SLAM -> {
                float lift=Mth.clamp(f/28F,0F,1F),drop=Mth.clamp((f-28F)/8F,0F,1F),recover=1F-Mth.clamp((f-36F)/24F,0F,1F);
                body.xRot=(-.22F*lift+1.02F*drop)*recover;body.y+=2.1F*drop*recover;
                la.xRot=(-2.65F*lift+3.45F*drop)*recover;lf.xRot=(-.65F*lift+.5F*drop)*recover;
                shield.xRot=.4F+1.2F*drop*recover;ra.xRot=-.35F-.8F*lift+.5F*drop;
                rl.xRot=-.65F*drop*recover;ll.xRot=-.65F*drop*recover;rk.xRot=1.1F*drop*recover;lk.xRot=1.1F*drop*recover;
                cape.xRot=.2F+.75F*drop*recover;
            }
'''+t[j:]
t=t.replace("(f-15)/40F","(f-15)/29F")
# The shield-only state is now sword-and-shield stance.
t=t.replace("case IronGeneral.SHIELD_ONLY -> {la.xRot=-.7F;lf.xRot=-.65F;ra.xRot=-.3F;}","case IronGeneral.SHIELD_ONLY -> {la.xRot=-.7F;lf.xRot=-.65F;ra.xRot=-.38F;ra.zRot=.27F;rf.xRot=-.6F;sword.xRot=.8F;}")
t=t.replace("        }}\n    }\n}","        }\n        if(sword.visible&&g.state()!=IronGeneral.STRIKE)sword.xRot=spear.xRot;\n        }\n    }\n}")
p.write_text(t)
# Make the general's spear appreciably larger while leaving player-sized ones alone.
p=c/"GeneralTridentLayer.java";t=p.read_text()
t=swap(t,"pose.translate(0,-15F/16F,0);","pose.scale(1.42F,1.42F,1.42F);pose.translate(0,-15F/16F,0);")
p.write_text(t)

# Author the boss's dedicated dark-steel atlas and an emissive eye mask.
old=Image.open(a/"textures/entity/iron_general.png").convert("RGBA")
im=Image.new("RGBA",(256,256));im.paste(old,(0,0));d=ImageDraw.Draw(im)
def box(u,v,w,h,z,col):
 for x,y,ww,hh,shade in [(u+z,v,w,z,21),(u+z+w,v,w,z,-8),(u,v+z,z,h,-18),(u+z,v+z,w,h,4),(u+z+w,v+z,z,h,-12),(u+2*z+w,v+z,w,h,-15)]:
  for yy in range(y,y+hh):
   for xx in range(x,x+ww):
    d.point((xx,yy),fill=tuple(max(0,min(255,k+shade+(7 if yy==y else 0)+(3 if (xx+yy)%3==0 else -2))) for k in col)+(255,))
steel=(66,76,86);edge=(120,138,147);deep=(38,45,54);gold=(117,102,71)
for u,v,w,h,z,col in [(0,128,9,8,9,steel),(40,128,9,1,1,edge),(0,150,10,9,6,steel),(42,150,9,5,1,edge),(68,150,3,3,1,gold),(80,150,9,1,1,deep),(0,170,6,3,6,steel),(28,170,6,2,6,edge),(56,170,4,5,4,deep),(80,170,4,5,4,steel),(104,170,4,2,4,edge),(0,190,4,6,4,steel),(24,190,4,6,5,edge),(72,190,11,13,2,steel),(104,190,13,9,2,deep),(140,190,4,4,1,(39,146,170)),(0,222,2,5,2,(59,45,37)),(8,222,5,1,2,deep),(24,222,3,13,1,steel),(36,222,2,2,1,edge)]:box(u,v,w,h,z,col)
# Explicitly paint the recessed faceplate and narrow pair of glowing cyan eyes.
d.rectangle((9,139,17,144),fill=(19,24,31,255))
d.line((9,138,17,138),fill=(109,124,134,255))
d.line((9,145,17,145),fill=(45,55,64,255))
eyes=[(10,140),(11,140),(15,140),(16,140)]
for xy in eyes:d.point(xy,fill=(73,226,255,255))
d.point((11,140),fill=(175,248,255,255));d.point((16,140),fill=(175,248,255,255))
d.line((50,153,57,153),fill=(152,167,174,255));d.line((50,156,57,156),fill=(40,48,57,255))
# Darken the boss's retained steel, cape and leather parts.
px=im.load()
for y in range(128):
 for x in range(192):
  r,g,b,al=px[x,y]
  if al and max(r,g,b)-min(r,g,b)<37:
   v=round((r+g+b)/3*.60);px[x,y]=(max(15,v-5),v,min(255,v+9),al)
im.save(a/"textures/entity/iron_general.png")
glow=Image.new("RGBA",(256,256));gd=ImageDraw.Draw(glow)
for xy in eyes:gd.point(xy,fill=(70,218,255,255))
glow.save(a/"textures/entity/iron_general_eyes.png")
(c/"GeneralEyesLayer.java").write_text("""package com.glar.ironhold.client;
import com.glar.ironhold.IronGeneral;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
public final class GeneralEyesLayer<T extends Mob> extends RenderLayer<T,SpartanModel<T>>{
    private static final ResourceLocation EYES=ResourceLocation.fromNamespaceAndPath("glar","textures/entity/iron_general_eyes.png");
    GeneralEyesLayer(RenderLayerParent<T,SpartanModel<T>> p){super(p);}
    @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,T e,float limb,float amount,float partial,float age,float yaw,float pitch){
        if(e instanceof IronGeneral&&!e.isInvisible())getParentModel().renderToBuffer(pose,buffers.getBuffer(RenderType.eyes(EYES)),15728880,OverlayTexture.NO_OVERLAY);
    }
}
""")
p=c/"IronholdClient.java";t=p.read_text()
t=swap(t,"if(general)addLayer(new GeneralTridentLayer<T>(this));","if(general){addLayer(new GeneralTridentLayer<T>(this));addLayer(new GeneralEyesLayer<T>(this));}")
p.write_text(t)
# Keep fitted player geometry, darken metal to match the general and remove the
# last raised crest entirely. Preserve all registry IDs and item bonuses.
p=c/"GladiatorArmorClient.java";t=p.read_text()
t=swap(t,'.addBox(-4,-8,-4,8,8,8,new CubeDeformation(.5F))\n                .texOffs(0,36).addBox(-.5F,-9.5F,-3.5F,1F,1F,7F);','.addBox(-4,-8,-4,8,8,8,new CubeDeformation(.5F));')
p.write_text(t)
for p in list((a/"textures/models/armor").glob("gladiator*layer_*.png"))+list((a/"textures/item").glob("gladiator_*.png")):
 im=Image.open(p).convert("RGBA");px=im.load()
 for y in range(im.height):
  for x in range(im.width):
   r,g,b,al=px[x,y]
   if al and max(r,g,b)-min(r,g,b)<36:
    v=max(25,round((r+g+b)/3*.68));px[x,y]=(max(0,v-4),v,min(255,v+8),al)
 im.save(p)
p=a/"lang/en_us.json";lang=json.loads(p.read_text())
for k,v in list(lang.items()):
 if "Gladiator" in v:lang[k]=v.replace("Gladiator","Reinforced Steel")
p.write_text(json.dumps(lang,indent=2,ensure_ascii=False)+"\n")

# Five persistent trade ranks, additional offers at each threshold. Existing
# traders migrate once to the new catalog, then preserve offer uses and XP.
p=s/"SpartanCitizen.java";t=p.read_text()
i=t.index("    @Override protected void updateTrades(){");j=t.index("    private void trade(",i)
t=t[:i]+'''    private int tradeXP=0,stockRank=0;
    private static final int[] RANK_XP={0,10,35,80,150};
    private boolean ironholdTrader(){return !gatekeeper()&&!(this instanceof ImperialMerchant);}
    private int tradeRank(){int rank=1;while(rank<5&&tradeXP>=RANK_XP[rank])rank++;return rank;}
    @Override public int getVillagerXp(){return tradeXP;}
    @Override protected void updateTrades(){unlockTrades();}
    private void unlockTrades(){
        if(!ironholdTrader())return;
        while(stockRank<tradeRank()){
            int r=++stockRank;
            if(getType()==Ironhold.SMITH){
                switch(r){
                    case 1 -> {trade(Items.EMERALD,4,Items.IRON_INGOT,6);trade(Items.COAL,12,Items.EMERALD,1);trade(Items.EMERALD,5,Items.SHIELD,1);}
                    case 2 -> {trade(Items.EMERALD,6,Items.IRON_SWORD,1);trade(Items.RAW_IRON,10,Items.EMERALD,1);}
                    case 3 -> {trade(Items.EMERALD,7,Items.IRON_PICKAXE,1);trade(Items.EMERALD,8,Items.CHAINMAIL_CHESTPLATE,1);}
                    case 4 -> {trade(Items.EMERALD,12,Items.DIAMOND_PICKAXE,1);trade(Items.EMERALD,9,Items.IRON_BLOCK,2);}
                    case 5 -> {trade(Items.EMERALD,18,Items.DIAMOND_CHESTPLATE,1);trade(Items.EMERALD,16,Items.ANVIL,1);}
                }
            }else if(getType()==Ironhold.FARMER){
                switch(r){
                    case 1 -> {trade(Items.WHEAT,12,Items.EMERALD,1);trade(Items.EMERALD,1,Items.BREAD,5);trade(Items.CARROT,16,Items.EMERALD,1);}
                    case 2 -> {trade(Items.POTATO,16,Items.EMERALD,1);trade(Items.EMERALD,2,Items.COOKED_BEEF,4);}
                    case 3 -> {trade(Items.EMERALD,2,Items.PUMPKIN_PIE,5);trade(Items.EMERALD,3,Items.GOLDEN_CARROT,4);}
                    case 4 -> {trade(Items.EMERALD,4,Items.COOKED_BEEF,12);trade(Items.EMERALD,3,Items.HONEY_BOTTLE,3);}
                    case 5 -> {trade(Items.EMERALD,7,Items.GOLDEN_APPLE,1);trade(Items.EMERALD,6,Items.GOLDEN_CARROT,12);}
                }
            }else if(getType()==Ironhold.CITIZEN){
                switch(r){
                    case 1 -> {trade(Items.STRING,16,Items.EMERALD,1);trade(Items.EMERALD,1,Items.TORCH,12);}
                    case 2 -> {trade(Items.EMERALD,2,Items.CANDLE,4);trade(Items.PAPER,20,Items.EMERALD,1);}
                    case 3 -> {trade(Items.EMERALD,3,Items.BOOKSHELF,2);trade(Items.EMERALD,2,Items.LANTERN,3);}
                    case 4 -> {trade(Items.EMERALD,5,Items.BOOK,6);trade(Items.EMERALD,4,Items.GLOWSTONE,4);}
                    case 5 -> {trade(Items.EMERALD,8,Items.NAME_TAG,1);trade(Items.EMERALD,7,Items.EXPERIENCE_BOTTLE,5);}
                }
            }else{
                switch(r){
                    case 1 -> {trade(Items.IRON_INGOT,6,Items.EMERALD,1);trade(Items.EMERALD,3,Items.LANTERN,3);trade(Items.EMERALD,4,Items.LEAD,2);}
                    case 2 -> {trade(Items.EMERALD,3,Items.GOLDEN_CARROT,4);trade(Items.EMERALD,4,Items.EXPERIENCE_BOTTLE,3);}
                    case 3 -> {trade(Items.EMERALD,8,Items.ENDER_PEARL,2);trade(Items.EMERALD,5,Items.OBSIDIAN,2);}
                    case 4 -> {trade(Items.EMERALD,6,Items.GOLDEN_APPLE,1);trade(Items.EMERALD,6,Items.QUARTZ_BLOCK,12);}
                    case 5 -> {trade(Items.EMERALD,18,Items.DIAMOND,2);trade(Items.EMERALD,15,Items.ENDER_PEARL,5);}
                }
            }
        }
    }
'''+t[j:]
t=swap(t,"@Override protected void rewardTradeXp(MerchantOffer offer){}","""@Override protected void rewardTradeXp(MerchantOffer offer){
        if(!ironholdTrader())return;
        int previous=tradeRank();tradeXP=Math.min(10000,tradeXP+Math.max(1,offer.getXp()));
        if(tradeRank()>previous&&getTradingPlayer()!=null)getTradingPlayer().displayClientMessage(Component.literal("Ironhold: New trade rank unlocked. Reopen trading to see the new stock."),false);
    }""")
t=swap(t,"setTradingPlayer(p);openTradingScreen(p,getDisplayName(),1);","unlockTrades();setTradingPlayer(p);openTradingScreen(p,getDisplayName(),tradeRank());")
t=swap(t,"super.tick();\n        if(level() instanceof ServerLevel l&&gatekeeper())","super.tick();\n        if(!level().isClientSide&&ironholdTrader()&&getTradingPlayer()==null&&tickCount%1200==0){unlockTrades();for(MerchantOffer o:getOffers())o.resetUses();}\n        if(level() instanceof ServerLevel l&&gatekeeper())")
t=swap(t,'n.putInt("GateTicks",gateTicks);','n.putInt("GateTicks",gateTicks);n.putInt("IronholdTradeXP",tradeXP);n.putInt("IronholdStockRank",stockRank);')
t=swap(t,'gateTicks=n.getInt("GateTicks");','gateTicks=n.getInt("GateTicks");tradeXP=n.getInt("IronholdTradeXP");stockRank=n.getInt("IronholdStockRank");if(ironholdTrader()&&!n.contains("IronholdStockRank")){offers=new MerchantOffers();stockRank=0;unlockTrades();}')
p.write_text(t)
# Properly distinctive guard/archer equipment. Their base skeleton and movement
# animations stay vanilla; guards already receive their equipment on tick.
p=s/"SpartanGuard.java";t=p.read_text()
t=t.replace("if(Ironhold.GLADIATOR.size()==4){","if(archer()){setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.LEATHER_HELMET));setItemSlot(EquipmentSlot.CHEST,new ItemStack(Items.CHAINMAIL_CHESTPLATE));setItemSlot(EquipmentSlot.LEGS,new ItemStack(Items.LEATHER_LEGGINGS));setItemSlot(EquipmentSlot.FEET,new ItemStack(Items.IRON_BOOTS));for(EquipmentSlot slot:new EquipmentSlot[]{EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET})setDropChance(slot,0F);}\n                else if(Ironhold.GLADIATOR.size()==4){")
p.write_text(t)
# Widen the two narrow cross-alleys and the arena side approaches.
p=root/"tools/generate_ironhold.py";t=p.read_text()
for old,new in [("(14,9,9,12,'red_terracotta','home')","(14,8,9,9,'red_terracotta','home')"),("(42,10,9,11,'terracotta','home')","(42,9,9,9,'terracotta','home')"),("(13,40,9,11,'terracotta','home')","(13,40,7,11,'terracotta','home')"),("(43,39,9,10,'red_terracotta','home')","(46,39,7,10,'red_terracotta','home')")]:
 t=swap(t,old,new)
t=t.replace("fill(24,2,40,41,2,58,'smooth_stone')","fill(24,2,40,41,2,58,'smooth_stone')\nfor x in range(26,40):\n for z in range(42,57):\n  if x in (26,39) or z in (42,56):b(x,2,z,'polished_andesite')")
# Keep structure-spawned guards at their intended full health.
t=t.replace("48.0 if name in ('spartan_guard','spartan_archer') else 24.0","80.0 if name=='spartan_guard' else 50.0 if name=='spartan_archer' else 24.0")
p.write_text(t);subprocess.run([sys.executable,str(p)],check=True)
print("Atreyos 700 HP, three escalating phases, dark steel armor, giant spear and sword, cyan emissive eyes, stronger slam, Reinforced Steel gear, persistent trade ranks and wider alleys.")

# Newly generated chunks can receive leaves from trees in adjacent chunks.
# Limit cleanup to naturally decaying leaves within Ironhold, never player
# placed persistent leaves. Use a queue so generation itself is not blocked.
(s/"IronholdFoliage.java").write_text("""package com.glar.ironhold;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
@EventBusSubscriber(modid="glar")
public final class IronholdFoliage {
    private static final Map<ServerLevel,ArrayDeque<ChunkPos>> pending=new WeakHashMap<>();
    @SubscribeEvent public static void load(ChunkEvent.Load e){
        if(e.isNewChunk()&&e.getLevel() instanceof ServerLevel l)
            pending.computeIfAbsent(l,k->new ArrayDeque<>()).add(e.getChunk().getPos());
    }
    @SubscribeEvent public static void tick(LevelTickEvent.Post e){
        if(!(e.getLevel() instanceof ServerLevel l))return;
        var q=pending.get(l);if(q==null||q.isEmpty())return;
        ChunkPos cp=q.poll();
        if(!l.hasChunk(cp.x,cp.z))return;
        var structure=l.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).get(Ironhold.id("ironhold"));
        if(structure==null)return;
        for(var start:l.structureManager().startsForStructure(cp,x->x==structure)){
            if(!start.isValid())continue;
            BoundingBox b=start.getPieces().getFirst().getBoundingBox();
            int x0=Math.max(cp.getMinBlockX(),b.minX()),x1=Math.min(cp.getMaxBlockX(),b.maxX());
            int z0=Math.max(cp.getMinBlockZ(),b.minZ()),z1=Math.min(cp.getMaxBlockZ(),b.maxZ());
            int y0=Math.max(l.getMinBuildHeight(),b.minY()+3),y1=Math.min(l.getMaxBuildHeight()-1,b.maxY());
            BlockPos.MutableBlockPos pos=new BlockPos.MutableBlockPos();
            for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)for(int y=y0;y<=y1;y++){
                pos.set(x,y,z);var st=l.getBlockState(pos);
                if(st.is(BlockTags.LEAVES)&&st.hasProperty(LeavesBlock.PERSISTENT)&&!st.getValue(LeavesBlock.PERSISTENT))
                    l.setBlock(pos,Blocks.AIR.defaultBlockState(),3);
            }
        }
    }
}
""")

# Reinforced Steel smithing template: an original 16px engraved tablet in
# the Silence-trim visual style, with stepped dark-steel edges and cyan inlay.
# Keep the existing item ID, recipe and model texture reference.
template=Image.new("RGBA",(16,16));draw=ImageDraw.Draw(template)
rows=[
"................",
"....OOOOOOOO....",
"...OhhhhhhhhO...",
"..OhMMMMMMMMdO..",
"..OhMddAAddMdO..",
".OhMMdAMMAdMMdO.",
".OhMdAMddMAdMdO.",
".OhMAMdMMdMAMdO.",
".OhMdAMddMAdMdO.",
".OhMMdAMMAdMMdO.",
"..OhMddAAddMdO..",
"..OhMMMMMMMMdO..",
"...OddddddddO...",
"....OOOOOOOO....",
"................",
"................"
]
palette={"O":(28,36,43,255),"h":(137,151,160,255),"M":(75,88,98,255),"d":(43,54,64,255),"A":(58,178,202,255)}
assert len(rows)==16 and all(len(row)==16 for row in rows)
for yy,row in enumerate(rows):
 for xx,key in enumerate(row):
  if key!=".":draw.point((xx,yy),fill=palette[key])
draw.point((7,4),fill=(116,218,231,255));draw.point((6,6),fill=(101,209,224,255))
template.save(a/"textures/item/gladiator_upgrade_template.png")
# Verify that the template remains a normal 16x16 transparent item sprite.
assert Image.open(a/"textures/item/gladiator_upgrade_template.png").size==(16,16)
print("Reinforced Steel upgrade template: dark steel, engraved symmetric pattern and restrained cyan inlay.")
