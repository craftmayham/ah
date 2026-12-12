package com.craftmayham.ah.saveddata;

import com.craftmayham.ah.network.ModMessages;
import com.craftmayham.ah.network.MoonTypePacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.network.PacketDistributor;

public class MoonTypeData extends SavedData {
    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("moonExploded", moonExploded);
        return tag;
    }

    private boolean moonExploded = false;

    public boolean hasMoonExploded() {
        return moonExploded;
    }

    public void setMoonExploded(boolean value) {
        moonExploded = value;
        setDirty();
        ModMessages.INSTANCE.send(
                PacketDistributor.ALL.noArg(),
                new MoonTypePacket(value)
        );
    }

    public static MoonTypeData load(CompoundTag tag) {
        MoonTypeData data = new MoonTypeData();
        data.moonExploded = tag.getBoolean("moonExploded");
        return data;
    }

    public static MoonTypeData get(net.minecraft.server.level.ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                MoonTypeData::load,
                MoonTypeData::new,
                "ah_moon_data"
        );
    }
}
