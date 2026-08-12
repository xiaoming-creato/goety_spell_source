package com.mc_xiaoming.GoetySpellSource.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import com.mc_xiaoming.GoetySpellSource.goety_spell_source;

public class SpellSourceNetwork {

    private static final String PROTOCOL_VERSION = "1.0";
    private static int id = 0;

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(goety_spell_source.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static void register() {
        CHANNEL.registerMessage(
                id++,
                CSelectSpellSourcePacket.class,
                CSelectSpellSourcePacket::encode,
                CSelectSpellSourcePacket::decode,
                CSelectSpellSourcePacket::handle
        );

        goety_spell_source.LOGGER.info("SpellSourceNetwork registered {} packets", id);
    }

    public static int nextId() {
        return id++;
    }
}
