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
@EventBusSubscriber(modid=AshenRuins.ID,bus=EventBusSubscriber.Bus.GAME,value=Dist.CLIENT)
public final class SovereignMusic {
    private static Theme current;
    private static int check,stage;
    private static ResourceLocation currentTrack;
    @SubscribeEvent public static void onTick(ClientTickEvent.Post event){
        Minecraft mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null||mc.player.isSpectator()||!mc.player.isAlive()){stop(mc);return;}
        if(++check%5!=0)return;
        Sovereign boss=mc.level.getEntitiesOfClass(Sovereign.class,mc.player.getBoundingBox().inflate(48,24,48),b->b.isAlive()&&b.distanceToSqr(mc.player)<=48*48).stream().min(java.util.Comparator.comparingDouble(b->b.distanceToSqr(mc.player))).orElse(null);
        int desired=boss==null?0:boss.musicStage();
        if(desired==0||mc.options.getSoundSourceVolume(SoundSource.MUSIC)<=0F){stop(mc);return;}
        String file=desired==1?"imperial_trial":"sovereign_theme";
        boolean available=mc.getResourceManager().getResource(ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"sounds/music/"+file+".ogg")).isPresent();
        // Vanilla licensed-in-game music is a temporary fallback, not the requested custom track.
        ResourceLocation track=available?ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,file):ResourceLocation.withDefaultNamespace(desired==1?"music.nether.nether_wastes":"music.dragon");
        mc.getMusicManager().stopPlaying();
        if(current==null||stage!=desired||!track.equals(currentTrack)||current.isStopped()||!mc.getSoundManager().isActive(current)){
            stop(mc);
            stage=desired;currentTrack=track;
            current=new Theme(track);
            mc.getSoundManager().play(current);
        }
        current.duck=boss.speechTicks()>0;
    }
    private static void stop(Minecraft mc){if(current!=null){mc.getSoundManager().stop(current);current=null;}stage=0;currentTrack=null;}
    private static final class Theme extends AbstractTickableSoundInstance{
        Theme(ResourceLocation name){super(SoundEvent.createVariableRangeEvent(name),SoundSource.MUSIC,SoundInstance.createUnseededRandom());relative=true;attenuation=SoundInstance.Attenuation.NONE;looping=true;delay=0;volume=.8F;pitch=1F;}
        boolean duck;
        @Override public void tick(){float target=duck?.12F:.8F;volume+=(target-volume)*.18F;}
    }
}
