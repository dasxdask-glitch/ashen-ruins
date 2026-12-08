package com.ashenruins;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Batches only this boss's particles. The epoch changes at each move boundary. */
public record SovereignFx(int entityId,int epoch,int attack,List<Puff> puffs) implements CustomPacketPayload {
    public static final Type<SovereignFx> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"sovereign_fx"));
    private static final ParticleOptions[] TYPES={ParticleTypes.FLAME,ParticleTypes.SOUL_FIRE_FLAME,ParticleTypes.SMOKE,ParticleTypes.CLOUD,ParticleTypes.LAVA,ParticleTypes.SWEEP_ATTACK,ParticleTypes.CRIT};
    public static int kind(ParticleOptions type) {
        for(int i=0;i<TYPES.length;i++) if(TYPES[i]==type) return i;
        return -1;
    }
    public static ParticleOptions particle(int kind) {return TYPES[kind];}
    public record Puff(int kind,double x,double y,double z,int count,float sx,float sy,float sz,float speed){}
    public static final StreamCodec<RegistryFriendlyByteBuf,SovereignFx> CODEC=StreamCodec.of(
        (buf,data)-> {
            buf.writeVarInt(data.entityId());buf.writeVarInt(data.epoch());buf.writeVarInt(data.attack());
            buf.writeVarInt(data.puffs().size());
            for(Puff p:data.puffs()) {
                buf.writeByte(p.kind());buf.writeDouble(p.x());buf.writeDouble(p.y());buf.writeDouble(p.z());
                buf.writeByte(p.count());buf.writeFloat(p.sx());buf.writeFloat(p.sy());buf.writeFloat(p.sz());buf.writeFloat(p.speed());
            }
        },
        buf-> {
            int id=buf.readVarInt(),epoch=buf.readVarInt(),attack=buf.readVarInt(),n=buf.readVarInt();
            if(n<0||n>900) throw new IllegalArgumentException("Invalid Sovereign effects batch");
            List<Puff> puffs=new ArrayList<>(n);
            for(int i=0;i<n;i++) {
                int kind=buf.readUnsignedByte();double x=buf.readDouble(),y=buf.readDouble(),z=buf.readDouble();
                int count=buf.readUnsignedByte();float sx=buf.readFloat(),sy=buf.readFloat(),sz=buf.readFloat(),speed=buf.readFloat();
                if(kind>=TYPES.length||count>64) throw new IllegalArgumentException("Invalid Sovereign particle");
                puffs.add(new Puff(kind,x,y,z,count,sx,sy,sz,speed));
            }
            return new SovereignFx(id,epoch,attack,puffs);
        });
    @Override public Type<SovereignFx> type(){return TYPE;}
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE,CODEC,(data,context)->com.ashenruins.client.SovereignFxClient.receive(data));
    }
}
