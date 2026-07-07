package com.woh6k.CasualCopy.network;

import com.woh6k.CasualCopy.CasualCopy;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetworking {
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(CasualCopy.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    private static int packetId;

    private ModNetworking() {
    }

    public static void register() {
        CHANNEL.messageBuilder(SyncCasualSynthesizerRecipesPacket.class, nextPacketId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncCasualSynthesizerRecipesPacket::encode)
                .decoder(SyncCasualSynthesizerRecipesPacket::decode)
                .consumerMainThread(SyncCasualSynthesizerRecipesPacket::handle)
                .add();
        CHANNEL.messageBuilder(ToggleSlotLockPacket.class, nextPacketId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(ToggleSlotLockPacket::encode)
                .decoder(ToggleSlotLockPacket::decode)
                .consumerMainThread(ToggleSlotLockPacket::handle)
                .add();
        CHANNEL.messageBuilder(CycleVoidCopyControlModePacket.class, nextPacketId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(CycleVoidCopyControlModePacket::encode)
                .decoder(CycleVoidCopyControlModePacket::decode)
                .consumerMainThread(CycleVoidCopyControlModePacket::handle)
                .add();
    }

    private static int nextPacketId() {
        return packetId++;
    }
}
