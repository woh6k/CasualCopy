package com.woh6k.CasualCopy.network;

import com.woh6k.CasualCopy.blockentity.CasualSynthesizerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ToggleSlotLockPacket {
    private final BlockPos pos;
    private final int slot;

    public ToggleSlotLockPacket(BlockPos pos, int slot) {
        this.pos = pos;
        this.slot = slot;
    }

    public static void encode(ToggleSlotLockPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(packet.pos);
        buffer.writeVarInt(packet.slot);
    }

    public static ToggleSlotLockPacket decode(FriendlyByteBuf buffer) {
        return new ToggleSlotLockPacket(buffer.readBlockPos(), buffer.readVarInt());
    }

    public static void handle(ToggleSlotLockPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || player.distanceToSqr(packet.pos.getX() + 0.5D, packet.pos.getY() + 0.5D, packet.pos.getZ() + 0.5D) > 64.0D) {
                return;
            }

            BlockEntity blockEntity = player.level().getBlockEntity(packet.pos);
            if (blockEntity instanceof CasualSynthesizerBlockEntity synthesizer) {
                synthesizer.toggleSlotLock(packet.slot);
            }
        });
        context.setPacketHandled(true);
    }
}
