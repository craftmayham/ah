package com.craftmayham.ah.network;

import com.craftmayham.ah.util.AhModProperties;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ShadowSelfPacket {

    private final Long shadowPos;

    public ShadowSelfPacket(Long shadowPos) {
        this.shadowPos = shadowPos;
    }

    public static void encode(ShadowSelfPacket packet, FriendlyByteBuf buf) {
        buf.writeLong(packet.shadowPos);
    }

    public static ShadowSelfPacket decode(FriendlyByteBuf buf) {
        return new ShadowSelfPacket(buf.readLong());
    }

    public static void handle(
            ShadowSelfPacket packet,
            Supplier<NetworkEvent.Context> ctx
    ) {
        NetworkEvent.Context context = ctx.get();


            ServerPlayer player = context.getSender();

            if (player == null) return;

            AhModProperties.SHADOWSELF.set(
                    player,
                    packet.shadowPos
            );
        context.setPacketHandled(true);
    }
}
