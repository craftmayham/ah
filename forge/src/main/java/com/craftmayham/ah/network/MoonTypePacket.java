package com.craftmayham.ah.network;

import com.craftmayham.ah.client.particle.MoonExplosion;
import com.craftmayham.ah.util.AhModProperties;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class MoonTypePacket {

    private final boolean hasMoonExploded;

    public MoonTypePacket(boolean moonExploded) {
        this.hasMoonExploded = moonExploded;
    }

    public static void encode(MoonTypePacket packet, FriendlyByteBuf buf) {
        buf.writeBoolean(packet.hasMoonExploded);
    }

    public static MoonTypePacket decode(FriendlyByteBuf buf) {
        return new MoonTypePacket(buf.readBoolean());
    }

    public static void handle(
            MoonTypePacket packet,
            Supplier<NetworkEvent.Context> ctx
    ) {
        NetworkEvent.Context context = ctx.get();


        MoonExplosion.hasExploded = packet.hasMoonExploded;
        context.setPacketHandled(true);
    }
}
