package com.ashenruins.client;

import com.ashenruins.AshenRuins;
import com.ashenruins.Sovereign;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Optional local soundtrack. No external streaming, downloads or copyrighted audio bundled. */
@EventBusSubscriber(modid=AshenRuins.ID,bus=EventBusSubscriber.Bus.GAME,value=Dist.CLIENT)
public final class SovereignMusic {
    private static final ResourceLocation FILE = ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"sounds/music/sovereign_theme.ogg");
    private static final SoundEvent THEME = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"sovereign_theme"));
    private static Theme current;
    private static int check;
    @SubscribeEvent public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc=Minecraft.getInstance();
        if(mc.level==null || mc.player==null || mc.player.isSpectator() || !mc.player.isAlive()) {
            stop(mc);
            return;
        }
        if(++check%10!=0) return;
        boolean nearby=!mc.level.getEntitiesOfClass(Sovereign.class,mc.player.getBoundingBox().inflate(48,24,48),
            boss->boss.isAlive() && boss.distanceToSqr(mc.player)<=48*48).isEmpty();
        boolean available=mc.getResourceManager().getResource(FILE).isPresent();
        if(!nearby || !available) { stop(mc); return; }
        if(mc.options.getSoundSourceVolume(SoundSource.MUSIC)<=0F) { stop(mc); return; }
        mc.getMusicManager().stopPlaying();
        if(current==null || current.isStopped() || !mc.getSoundManager().isActive(current)) {
            current=new Theme();
            mc.getSoundManager().play(current);
        }
    }
    private static void stop(Minecraft mc) {
        if(current!=null) {
            mc.getSoundManager().stop(current);
            current=null;
        }
    }
    private static final class Theme extends AbstractTickableSoundInstance {
        Theme() {
            super(THEME,SoundSource.MUSIC,SoundInstance.createUnseededRandom());
            relative=true;
            attenuation=SoundInstance.Attenuation.NONE;
            looping=true;
            delay=0;
            volume=.8F;
            pitch=1F;
        }
        @Override public void tick() {}
    }
}
