package com.mc_xiaoming.GoetySpellSource.network;

import com.mc_xiaoming.GoetySpellSource.api.SpellSourceManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CSelectSpellSourcePacket {

    private final String sourceIdentifier;
    private final String focusItemKey;

    public CSelectSpellSourcePacket(String sourceIdentifier, Item focusItem) {
        this.sourceIdentifier = sourceIdentifier;
        this.focusItemKey = BuiltInRegistries.ITEM.getKey(focusItem).toString();
    }

    public CSelectSpellSourcePacket(String sourceIdentifier, String focusItemKey) {
        this.sourceIdentifier = sourceIdentifier;
        this.focusItemKey = focusItemKey;
    }

    public static void encode(CSelectSpellSourcePacket packet, FriendlyByteBuf buffer) {
        buffer.writeUtf(packet.sourceIdentifier, 32767);
        buffer.writeUtf(packet.focusItemKey, 32767);
    }

    public static CSelectSpellSourcePacket decode(FriendlyByteBuf buffer) {
        return new CSelectSpellSourcePacket(
                buffer.readUtf(32767),
                buffer.readUtf(32767)
        );
    }

    public static void handle(CSelectSpellSourcePacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            Item focusItem = BuiltInRegistries.ITEM
                    .getOptional(new ResourceLocation(packet.focusItemKey))
                    .orElse(null);

            if (focusItem != null) {
                SpellSourceManager.selectSpellSource(player, packet.sourceIdentifier, focusItem);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
