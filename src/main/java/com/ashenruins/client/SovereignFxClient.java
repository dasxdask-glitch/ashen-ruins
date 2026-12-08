package com.ashenruins.client;
import com.ashenruins.AshenRuins;
import com.ashenruins.Sovereign;
import com.ashenruins.SovereignFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.util.*;

/** Per-boss particle ownership; cleanup never clears the global particle engine. */
@EventBusSubscriber(modid=AshenRuins.ID,bus=EventBusSubscriber.Bus.GAME,value=Dist.CLIENT)
public final class SovereignFxClient {
    private static ClientLevel world;
    private static final Map<Integer,Group> GROUPS=new HashMap<>();
    private static final Random RANDOM=new Random();
    private static final int CAP=2600;
    private static final class Group {
        int epoch,attack;
        Sovereign owner;
        final ArrayDeque<Particle> particles=new ArrayDeque<>();
        void clear(){particles.forEach(Particle::remove);particles.clear();}
    }
    private static void syncWorld(Minecraft mc) {
        if(world!=mc.level) {
            GROUPS.values().forEach(Group::clear);GROUPS.clear();world=mc.level;
        }
    }
    public static void receive(SovereignFx data) {
        Minecraft mc=Minecraft.getInstance();syncWorld(mc);
        if(world==null||mc.player==null||!(world.getEntity(data.entityId()) instanceof Sovereign boss)) return;
        Group g=GROUPS.computeIfAbsent(data.entityId(),id->new Group());
        if(g.owner!=boss||g.epoch!=data.epoch()||g.attack!=data.attack()) {
            g.clear();g.owner=boss;g.epoch=data.epoch();g.attack=data.attack();
        }
        if(data.attack()==Sovereign.IDLE){g.clear();return;}
        g.particles.removeIf(p->!p.isAlive());
        int setting=mc.options.particles().get().getId();
        int budget=setting==0?950:setting==1?550:280;
        for(var puff:data.puffs()) {
            var type=SovereignFx.particle(puff.kind());
            int count=Math.max(1,puff.count()/(setting==0?1:2));
            for(int i=0;i<count&&budget>0;i++,budget--) {
                double x=puff.x()+RANDOM.nextGaussian()*puff.sx(),y=puff.y()+RANDOM.nextGaussian()*puff.sy(),z=puff.z()+RANDOM.nextGaussian()*puff.sz();
                Particle p=mc.particleEngine.createParticle(type,x,y,z,RANDOM.nextGaussian()*puff.speed(),RANDOM.nextGaussian()*puff.speed(),RANDOM.nextGaussian()*puff.speed());
                if(p!=null) {
                    int lifetime=type==ParticleTypes.SWEEP_ATTACK?4:type==ParticleTypes.SMOKE||type==ParticleTypes.CLOUD?8:10;
                    p.setLifetime(Math.max(1,Math.min(lifetime,p.getLifetime())));
                    if(g.particles.size()>=CAP)g.particles.removeFirst().remove();
                    g.particles.addLast(p);
                }
            }
            if(budget<=0) break;
        }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        Minecraft mc=Minecraft.getInstance();syncWorld(mc);
        if(world==null)return;
        GROUPS.entrySet().removeIf(entry->{
            Group g=entry.getValue();
            if(world.getEntity(entry.getKey())!=g.owner||g.owner.isRemoved()||g.owner.distanceToSqr(mc.player)>96*96) {g.clear();return true;}
            g.particles.removeIf(p->!p.isAlive());
            return false;
        });
    }
}
