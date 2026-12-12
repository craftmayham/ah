package com.craftmayham.ah.network;

import com.craftmayham.ah.AhMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModMessages {

    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel INSTANCE =
            NetworkRegistry.newSimpleChannel(
                    new ResourceLocation(AhMod.MODID, "messages"),
                    () -> PROTOCOL_VERSION,
                    PROTOCOL_VERSION::equals,
                    PROTOCOL_VERSION::equals
            );

    private static int packetId = 0;

    public static void register() {

        INSTANCE.registerMessage(
                packetId++,
                ShadowSelfPacket.class,
                ShadowSelfPacket::encode,
                ShadowSelfPacket::decode,
                ShadowSelfPacket::handle
        );

        INSTANCE.registerMessage(
                packetId++,
                MoonTypePacket.class,
                MoonTypePacket::encode,
                MoonTypePacket::decode,
                MoonTypePacket::handle
        );

    }
}