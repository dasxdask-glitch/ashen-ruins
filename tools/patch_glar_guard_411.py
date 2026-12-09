from pathlib import Path
import sys
root=Path(sys.argv[1])
src=root/"src/main/java/com/glar/ironhold"
def edit(path,pairs):
    s=path.read_text()
    for old,new in pairs:
        assert s.count(old)==1,(str(path),old[:100],s.count(old))
        s=s.replace(old,new,1)
    path.write_text(s)

edit(src/"Faction.java",[
('    static boolean hostile(LivingEntity e,Player p){return e.getPersistentData().getBoolean(key(p));}', '''    static final long PEACE_DELAY=1200L;
    static boolean hostile(LivingEntity e,Player p){
        var d=e.getPersistentData();String k=key(p);long now=e.level().getGameTime(),until=d.getLong(k);
        if(until==1L){until=now+PEACE_DELAY;d.putLong(k,until);}
        if(until>now)return true;
        if(d.contains(k))d.remove(k);
        return false;
    }'''),
('if(!(victim.level() instanceof ServerLevel s))return;', 'if(!(victim.level() instanceof ServerLevel s)||p.isCreative()||p.isSpectator())return;long until=s.getGameTime()+PEACE_DELAY;'),
('guard.getPersistentData().putBoolean(key(p),true);','guard.getPersistentData().putLong(key(p),until);'),
('c.getPersistentData().putBoolean(key(p),true);','c.getPersistentData().putLong(key(p),until);'),
('Ironhold: The settlement is now hostile!','Ironhold: Guards will forgive you 60 seconds after your last attack!')
])
edit(src/"SpartanGuard.java",[
('import net.minecraft.world.damagesource.DamageSource;', 'import net.minecraft.world.damagesource.DamageSource;\nimport net.minecraft.network.syncher.*;'),
('public class SpartanGuard extends PathfinderMob implements RangedAttackMob {','''public class SpartanGuard extends PathfinderMob implements RangedAttackMob {
    private static final EntityDataAccessor<Integer> ATTACK=SynchedEntityData.defineId(SpartanGuard.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DRAW=SynchedEntityData.defineId(SpartanGuard.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> AIM=SynchedEntityData.defineId(SpartanGuard.class,EntityDataSerializers.BOOLEAN);
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){
        super.defineSynchedData(b);b.define(ATTACK,0);b.define(DRAW,0);b.define(AIM,false);
    }
    public int attackTicks(){return entityData.get(ATTACK);}
    public int drawTicks(){return entityData.get(DRAW);}
    public boolean aiming(){return entityData.get(AIM);}
    @Override public void tick(){
        if(!level().isClientSide){
            if(getTarget() instanceof Player p&&(!Faction.hostile(this,p)||p.isCreative()||p.isSpectator())){setTarget(null);getNavigation().stop();}
            if(attackTicks()>0)entityData.set(ATTACK,attackTicks()-1);
        }
        super.tick();
        if(!level().isClientSide){
            boolean aim=getTarget()!=null&&getTarget().isAlive();entityData.set(AIM,aim);
            if(archer())entityData.set(DRAW,aim&&attackTicks()==0?Math.min(32,drawTicks()+1):0);
        }
    }
    @Override public boolean doHurtTarget(Entity target){
        if(!level().isClientSide&&!archer())entityData.set(ATTACK,16);
        return super.doHurtTarget(target);
    }'''),
('if(!archer())return;Arrow a=', 'if(!archer())return;entityData.set(ATTACK,12);entityData.set(DRAW,0);Arrow a=')
])
edit(src/"Ironhold.java",[
('    @SubscribeEvent public static void creative(BuildCreativeModeTabContentsEvent e) {','''    @SubscribeEvent public static void creative(BuildCreativeModeTabContentsEvent e) {
        if(e.getTabKey().equals(ResourceKey.create(Registries.CREATIVE_MODE_TAB,id("main")))){
            e.accept(SPEAR);e.accept(TEMPLATE);for(Item a:GLADIATOR)e.accept(a);
        }''')
])
print("Guard animation synchronization, 60-second peace cooldown, and creative tab applied.")
