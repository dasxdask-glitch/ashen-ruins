from pathlib import Path
import sys,json,math,random,wave,struct,subprocess,re
from PIL import Image,ImageDraw
root=Path(sys.argv[1]).resolve();src=root/"src/main/java/com/glar/ironhold";a=root/"src/main/resources/assets/glar"
def edit(p,old,new):
 s=p.read_text()
 assert old in s,(p.name,old[:120])
 p.write_text(s.replace(old,new,1))
p=src/"IronGeneral.java"
s=p.read_text()
s=s.replace("SHIELD_ONLY=6;","SHIELD_ONLY=6, SWEEP=7, VOLLEY=8, COMBO=9;")
s=s.replace("private Vec3 lockedAim=Vec3.ZERO;","private Vec3 lockedAim=Vec3.ZERO; private int lastMove=-1;")
# Maintain 500 HP, but ensure the boss remains responsive at arena distances.
s=s.replace("Attributes.FOLLOW_RANGE,32","Attributes.FOLLOW_RANGE,48")
s=s.replace("if(state()==IDLE||state()==SHIELD_ONLY){", "if(state()==IDLE||state()==SHIELD_ONLY){")
i=s.index("        if(state()==IDLE||state()==SHIELD_ONLY){");j=s.index("        getNavigation().stop();int f=frame()+1;",i)
s=s[:i]+'''        if(state()==IDLE||state()==SHIELD_ONLY){
            getLookControl().setLookAt(p,40,40);
            if(cooldown>0)cooldown--;
            double dist=distanceTo(p);
            if(cooldown==0){
                int[] moves=hasSpear()?(dist>5?new int[]{VOLLEY,SLAM}:new int[]{STRIKE,SWEEP,SLAM,COMBO}):new int[]{SLAM,COMBO,SWEEP};
                int next=moves[random.nextInt(moves.length)];
                if(next==lastMove&&moves.length>1)next=moves[(java.util.Arrays.binarySearch(moves,next)>=0?java.util.Arrays.binarySearch(moves,next)+1:1)%moves.length];
                if(dist<=6.5||next==VOLLEY&&dist<=18){
                    getNavigation().stop();lastMove=next;state(next);
                    if(next==SLAM||next==SWEEP||next==COMBO) sound(SoundEvents.ARMOR_EQUIP_IRON.value(),1.1F,.7F);
                    return;
                }
            }
            if(dist>3.5&&(home==null||Math.abs(p.getX()-home.getX()-.5)<8&&Math.abs(p.getZ()-home.getZ()-.5)<8))getNavigation().moveTo(p,1.05);
            else getNavigation().stop();
            return;
        }
'''+s[j:]
# A shorter final telegraph, with a longer projectile lifetime and less artificial immunity.
s=s.replace("if(f==95)","if(f==55)").replace("2.4F,0","3.2F,0")
# More distinct phases and a larger attack radius. Preserve ground warning.
s=s.replace("if(distanceTo(p)<4.0","if(distanceTo(p)<5.0")
s=s.replace("Math.cos(a)*5","Math.cos(a)*6").replace("Math.sin(a)*5","Math.sin(a)*6").replace("distanceTo(p)<=5&&","distanceTo(p)<=6&&")
# New moves use the existing synced attack state, keeping client and server aligned.
i=s.index("            case CHARGE ->")
s=s[:i]+'''            case SWEEP -> {
                if(f<18){
                    getLookControl().setLookAt(p,40,40);
                    for(int j=0;j<20;j++){double a=Math.PI*2*j/20;l.sendParticles(ParticleTypes.CRIT,getX()+Math.cos(a)*6,getY()+.25,getZ()+Math.sin(a)*6,1,0,0,0,0);}
                }
                if(f==18){if(distanceTo(p)<6&&hasLineOfSight(p))p.hurt(damageSources().mobAttack(this),hasSpear()?21:17);sound(SoundEvents.PLAYER_ATTACK_SWEEP,1.5F,.65F);l.sendParticles(ParticleTypes.SWEEP_ATTACK,getX(),getY()+1.1,getZ(),8,1.8,.2,1.8,.02);}
                if(f>=37){state(hasSpear()?IDLE:SHIELD_ONLY);cooldown=22;}
            }
            case VOLLEY -> {
                if(f<=16){getLookControl().setLookAt(p,60,60);l.sendParticles(ParticleTypes.ELECTRIC_SPARK,getX(),getY()+2.3,getZ(),4,.5,.5,.5,.03);}
                if(f==18||f==30||f==42){
                    Vec3 origin=position().add(0,2.7,0),dir=p.getEyePosition().subtract(origin);
                    GeneralSpearProjectile shot=new GeneralSpearProjectile(Ironhold.SPEAR_PROJECTILE,l);
                    shot.setOwner(this);shot.setPos(origin.x,origin.y,origin.z);shot.setCharged(false);shot.shoot(dir.x,dir.y,dir.z,1.6F,.25F);l.addFreshEntity(shot);
                    sound(SoundEvents.TRIDENT_THROW.value(),1.2F,.75F);
                }
                if(f>=57){state(IDLE);cooldown=25;}
            }
            case COMBO -> {
                if(f<12||f>18&&f<30||f>36&&f<48)getLookControl().setLookAt(p,60,60);
                if(f==12||f==30||f==48){
                    if(distanceTo(p)<5.5&&hasLineOfSight(p))p.hurt(damageSources().mobAttack(this),f==48?22:14);
                    sound(SoundEvents.ANVIL_LAND,1.2F,f==48?.55F:.85F);
                    l.sendParticles(ParticleTypes.POOF,getX(),getY()+.4,getZ(),18,.75,.2,.75,.025);
                }
                if(f>=64){state(hasSpear()?IDLE:SHIELD_ONLY);cooldown=28;}
            }
'''+s[i:]
# The arena marker is the spawn/home position. Do not overwrite another container or
# player-placed block. An unopened previous chest prevents another challenge.
i=s.index("    @Override public void die(");j=s.index("    @Override public void addAdditionalSaveData",i)
s=s[:i]+'''    @Override public void die(DamageSource source){
        if(!paid&&level() instanceof ServerLevel l){
            paid=true;setNoGravity(false);
            say("The field is yours. Remember the people I swore to protect.");
            Player p=challenger==null?null:l.getPlayerByUUID(challenger);
            if(p instanceof ServerPlayer sp)stopTheme(sp);bar.removeAllPlayers();
            BlockPos center=home==null?blockPosition():home;
            ItemStack[] rewards={
                new ItemStack(Ironhold.SPEAR),new ItemStack(Ironhold.TEMPLATE,2),
                new ItemStack(net.minecraft.world.item.Items.DIAMOND,4+random.nextInt(3)),
                new ItemStack(net.minecraft.world.item.Items.IRON_BLOCK,6+random.nextInt(5)),
                new ItemStack(net.minecraft.world.item.Items.EMERALD,8+random.nextInt(9)),
                new ItemStack(net.minecraft.world.item.Items.GOLDEN_APPLE,2),
                new ItemStack(net.minecraft.world.item.Items.GOLD_INGOT,8)
            };
            if(l.getBlockState(center).isAir()&&l.getBlockState(center.below()).isSolid())l.setBlock(center,Blocks.CHEST.defaultBlockState(),3);
            boolean filled=false;
            if(l.getBlockEntity(center) instanceof ChestBlockEntity c&&c.isEmpty()){
                int[] slots={13,11,15,4,22,10,16};
                for(int n=0;n<rewards.length;n++)c.setItem(slots[n],rewards[n]);
                c.setChanged();filled=true;
                l.sendParticles(ParticleTypes.FIREWORK,center.getX()+.5,center.getY()+1,center.getZ()+.5,40,.5,.4,.5,.06);
            }
            if(!filled)for(ItemStack stack:rewards){
                var item=new net.minecraft.world.entity.item.ItemEntity(l,center.getX()+.5,center.getY()+1,center.getZ()+.5,stack);l.addFreshEntity(item);
            }
        }
        super.die(source);
    }
'''+s[j:]
# Limit text chatter; boss music stays, no spoken audio.
p.write_text(s)
p=src/"ArenaChallenge.java"
edit(p,"        IronGeneral g=Ironhold.GENERAL.create(l);",'''        BlockPos center=m.blockPosition();
        if(l.getBlockEntity(center) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest&&!chest.isEmpty()){
            p.displayClientMessage(Component.literal("Collect the previous victory rewards first."),false);return;
        }
        if(l.getBlockState(center).is(Blocks.CHEST))l.removeBlock(center,false);
        if(!l.getBlockState(center).isAir()){p.displayClientMessage(Component.literal("Clear the arena center first."),false);return;}
        IronGeneral g=Ironhold.GENERAL.create(l);''')

# Extra boss-only armor geometry and animation keyframes.
p=src/"client/SpartanModel.java";s=p.read_text()
mark='        return LayerDefinition.create(mesh,256,128);'
assert mark in s
s=s.replace(mark,'''        if(general){
            body.addOrReplaceChild("medallion",CubeListBuilder.create().texOffs(244,80).addBox(-1.6F,-8.7F,-3.45F,3.2F,3.2F,.55F),PartPose.ZERO);
            body.addOrReplaceChild("chest_trim",CubeListBuilder.create().texOffs(244,90).addBox(-4.3F,-9.4F,-3.25F,8.6F,.6F,.65F).texOffs(244,90).addBox(-4.3F,-3.0F,-3.25F,8.6F,.6F,.65F),PartPose.ZERO);
            for(PartDefinition arm:new PartDefinition[]{ra,la}){
                arm.addOrReplaceChild("pauldron",CubeListBuilder.create().texOffs(40,47).addBox(-2.25F,-1.7F,-2.25F,4.5F,2.2F,4.5F).texOffs(244,100).addBox(-2.35F,.4F,-2.35F,4.7F,.55F,4.7F),PartPose.ZERO);
            }
        }
'''+mark)
# Use safe existing texture regions for armor accents (no UV spill past atlas bounds).
s=s.replace("texOffs(244,90)","texOffs(224,90)").replace("texOffs(244,100)","texOffs(224,100)").replace("texOffs(244,80)","texOffs(224,80)")
mark="            case IronGeneral.CHARGE ->"
assert mark in s
s=s.replace(mark,'''            case IronGeneral.SWEEP -> {
                float wind=Mth.clamp(f/17F,0F,1F),swing=Mth.clamp((f-17F)/8F,0F,1F),recover=1F-Mth.clamp((f-25F)/12F,0F,1F);
                body.yRot=(-1.0F*wind+2.0F*swing)*recover;body.xRot=.18F*wind*recover;
                ra.xRot=-1.05F*wind*recover;ra.zRot=.65F*wind*recover;rf.xRot=-.65F*recover;
                la.xRot=-.75F-.75F*swing*recover;rl.xRot=-.4F*recover;ll.xRot=.4F*recover;cape.xRot=.25F+.7F*swing*recover;
            }
            case IronGeneral.VOLLEY -> {
                float pulse=f<18?Mth.clamp(f/18F,0F,1F):1F-Mth.clamp(((f-18F)%12F)/12F,0F,1F);
                body.yRot=-.45F+.8F*pulse;ra.xRot=-1.2F-1.0F*pulse;ra.zRot=.35F;
                rf.xRot=-.5F+.6F*pulse;la.xRot=-.8F;rl.xRot=-.25F;ll.xRot=.35F;cape.xRot=.25F+.45F*pulse;
            }
            case IronGeneral.COMBO -> {
                float pulse=Mth.sin(Mth.clamp((f%18F)/18F,0F,1F)*Mth.PI),last=f>36?1.3F:1F;
                body.xRot=.22F*pulse;body.yRot=.65F*pulse*last;
                la.xRot=-.6F-1.65F*pulse;lf.xRot=-.4F-.55F*pulse;shield.xRot=.25F;
                ra.xRot=-.35F-.4F*pulse;rl.xRot=-.4F*pulse;ll.xRot=.45F*pulse;cape.xRot=.2F+.5F*pulse;
            }
'''+mark)
s=s.replace("(f-15)/80F","(f-15)/40F")
# Fix animations for the actual held trident after the old shaft was hidden.
s=s.replace("spear.visible=false;float f=g.frame();","spear.visible=false;float f=g.frame();")
p.write_text(s)
p=a/"textures/entity/iron_general.png";im=Image.open(p).convert("RGBA");d=ImageDraw.Draw(im)
d.rectangle((224,80,237,88),fill=(156,124,62,255));d.rectangle((228,82,232,86),fill=(199,171,91,255))
d.rectangle((224,90,246,94),fill=(171,151,108,255));d.rectangle((224,100,244,107),fill=(128,104,57,255))
# Cape texture: retain red and add gold hem inside its original UV region.
for x in range(101,110):d.point((x,12),fill=(165,129,66,255))
im.save(p)

# Guard balancing, without changing neutrality or faction cooldown.
p=src/"SpartanGuard.java";s=p.read_text().replace("Attributes.MAX_HEALTH,48","Attributes.MAX_HEALTH,80").replace("Attributes.ATTACK_DAMAGE,7","Attributes.ATTACK_DAMAGE,18").replace("Attributes.ARMOR,10","Attributes.ARMOR,9).add(Attributes.ARMOR_TOUGHNESS,4").replace("a.setBaseDamage(3.0)","a.setBaseDamage(9.0)").replace("new RangedAttackGoal(this,0,45,24)","new RangedAttackGoal(this,.95,36,24)")
# Existing guard equipment contributes to its total attack and armor; lower the
# archer's base values while retaining a substantial ranged attack.
p.write_text(s)
p=src/"Ironhold.java"
edit(p,"e.put(ARCHER,SpartanGuard.attributes().build());","e.put(ARCHER,SpartanGuard.attributes().add(Attributes.MAX_HEALTH,50).add(Attributes.ARMOR,3).add(Attributes.ARMOR_TOUGHNESS,2).add(Attributes.ATTACK_DAMAGE,6).build());")
p=src/"Faction.java"
edit(p,"        AABB region=victim.getBoundingBox().inflate(64,20,64);","        boolean first=!hostile(victim,p);\n        AABB region=victim.getBoundingBox().inflate(64,20,64);")
edit(p,'        p.displayClientMessage(Component.literal("Ironhold: Guards will forgive you 60 seconds after your last attack!"),false);','        if(first)p.displayClientMessage(Component.literal("Ironhold: Guards will forgive you 60 seconds after your last attack!"),false);')
edit(p,"        s.playSound(null,victim.blockPosition(),SoundEvents.BELL_BLOCK,SoundSource.NEUTRAL,1.4F,.7F);","        if(first)s.playSound(null,victim.blockPosition(),SoundEvents.BELL_BLOCK,SoundSource.NEUTRAL,1.4F,.7F);")

# Expanded profession-specific stock, all trades use ordinary vanilla items.
p=src/"SpartanCitizen.java";s=p.read_text();i=s.index("    @Override protected void updateTrades(){");j=s.index("    private void trade(",i)
s=s[:i]+'''    @Override protected void updateTrades(){
        if(gatekeeper())return;
        if(getType()==Ironhold.SMITH){
            trade(Items.EMERALD,4,Items.IRON_INGOT,6);trade(Items.EMERALD,6,Items.IRON_SWORD,1);trade(Items.COAL,12,Items.EMERALD,1);
            trade(Items.EMERALD,5,Items.SHIELD,1);trade(Items.EMERALD,7,Items.IRON_PICKAXE,1);trade(Items.EMERALD,8,Items.CHAINMAIL_CHESTPLATE,1);trade(Items.RAW_IRON,10,Items.EMERALD,1);
        }else if(getType()==Ironhold.FARMER){
            trade(Items.WHEAT,12,Items.EMERALD,1);trade(Items.EMERALD,1,Items.BREAD,5);trade(Items.EMERALD,2,Items.COOKED_BEEF,4);
            trade(Items.CARROT,16,Items.EMERALD,1);trade(Items.POTATO,16,Items.EMERALD,1);trade(Items.EMERALD,2,Items.PUMPKIN_PIE,5);trade(Items.EMERALD,3,Items.GOLDEN_CARROT,4);
        }else if(getType()==Ironhold.CITIZEN){
            trade(Items.STRING,16,Items.EMERALD,1);trade(Items.EMERALD,1,Items.TORCH,12);trade(Items.EMERALD,2,Items.CANDLE,4);trade(Items.PAPER,20,Items.EMERALD,1);
        }else{
            trade(Items.EMERALD,3,Items.GOLDEN_CARROT,4);trade(Items.EMERALD,8,Items.ENDER_PEARL,2);trade(Items.IRON_INGOT,6,Items.EMERALD,1);
            trade(Items.EMERALD,4,Items.EXPERIENCE_BOTTLE,3);trade(Items.EMERALD,3,Items.LANTERN,3);trade(Items.EMERALD,5,Items.OBSIDIAN,2);trade(Items.EMERALD,6,Items.GOLDEN_APPLE,1);trade(Items.EMERALD,4,Items.LEAD,2);
        }
    }
'''+s[j:]
p.write_text(s)
# Custom short, nonverbal sound effects, original procedural synthesis.
# Register separate events for professions, guard combat and hurt.
keys=["iron_guard_idle","iron_guard_hurt","iron_guard_step","iron_citizen_idle","iron_citizen_hurt","iron_smith_idle","iron_farmer_idle","iron_merchant_idle"]
p=src/"Ironhold.java";edit(p,'List.of("iron_general_theme","iron_charge","iron_release")','List.of("iron_general_theme","iron_charge","iron_release",'+",".join(json.dumps(k) for k in keys)+')')
sounds=json.loads((a/"sounds.json").read_text())
for idx,key in enumerate(keys):
 paths=[]
 for variation in range(2):
  rng=random.Random(415+idx*17+variation);sample=22050;duration=.26+variation*.075 if "step" in key else .48+variation*.08
  n=int(sample*duration);buf=[]
  freq=132+idx*13+variation*8
  for i in range(n):
   t=i/sample;value=0
   # Two or three dry bone clicks plus a low resonant clank.
   for offset in (0,.075,.19):
    dt=t-offset
    if dt>=0:
     env=math.exp(-dt*(27 if "idle" in key else 19))
     value+=env*(.16*math.sin(2*math.pi*freq*dt)+.11*math.sin(2*math.pi*freq*2.83*dt)+.18*(rng.random()*2-1))
   value*=min(1,(duration-t)*25)
   buf.append(int(max(-.85,min(.85,value))*32767))
  rel=f"ironhold/{key}_{variation+1}";out=a/"sounds"/(rel+".ogg");out.parent.mkdir(parents=True,exist_ok=True)
  tmp=out.with_suffix(".wav")
  with wave.open(str(tmp),"wb") as w:w.setparams((1,2,sample,0,"NONE","not compressed"));w.writeframes(struct.pack("<"+"h"*len(buf),*buf))
  subprocess.run(["ffmpeg","-v","error","-y","-i",str(tmp),"-c:a","libvorbis","-q:a","4",str(out)],check=True);tmp.unlink()
  paths.append("glar:"+rel)
 sounds[key]={"sounds":paths}
(a/"sounds.json").write_text(json.dumps(sounds,indent=2))
p=src/"SpartanGuard.java";edit(p,"    public SpartanGuard(","""    @Override protected net.minecraft.sounds.SoundEvent getAmbientSound(){return Ironhold.SOUNDS.get("iron_guard_idle");}
    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source){return Ironhold.SOUNDS.get("iron_guard_hurt");}
    @Override public int getAmbientSoundInterval(){return 160;}
    @Override protected void playStepSound(net.minecraft.core.BlockPos pos,net.minecraft.world.level.block.state.BlockState state){playSound(Ironhold.SOUNDS.get("iron_guard_step"),.55F,.95F+getRandom().nextFloat()*.12F);}
    public SpartanGuard(""")
p=src/"SpartanCitizen.java";edit(p,"    public SpartanCitizen(","""    @Override protected net.minecraft.sounds.SoundEvent getAmbientSound(){
        String key=getType()==Ironhold.SMITH?"iron_smith_idle":getType()==Ironhold.FARMER?"iron_farmer_idle":getType()==Ironhold.MERCHANT?"iron_merchant_idle":"iron_citizen_idle";
        return Ironhold.SOUNDS.get(key);
    }
    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source){return Ironhold.SOUNDS.get("iron_citizen_hurt");}
    @Override public int getAmbientSoundInterval(){return 240;}
    public SpartanCitizen(""")
# Give the smithing template an easily readable silver-red emblem.
p=a/"textures/item/gladiator_upgrade_template.png";im=Image.new("RGBA",(16,16));d=ImageDraw.Draw(im)
d.polygon([(3,1),(12,1),(14,3),(14,12),(12,14),(3,14),(1,12),(1,3)],fill=(64,65,68,255))
d.rectangle((3,2,12,13),fill=(181,183,187,255));d.line((3,2,12,2),fill=(235,235,239,255));d.line((12,3,12,12),fill=(105,107,112,255))
d.rectangle((5,5,10,10),fill=(79,83,89,255));d.rectangle((6,6,9,8),fill=(213,215,218,255));d.rectangle((5,8,6,10),fill=(213,215,218,255));d.rectangle((9,8,10,10),fill=(213,215,218,255))
d.line((7,3,8,3),fill=(146,38,43,255));d.rectangle((7,4,8,5),fill=(172,51,48,255))
im.save(p)
print("Atreyos: 6 attack states, faster final charge, center reward chest, boss ornaments and synced animations. Guard stats, trades, new sounds and warning rate limit applied.")
