package com.woh6k.CasualCopy.network;

import com.woh6k.CasualCopy.blockentity.VoidCopyMatrixBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CycleVoidCopyControlModePacket {
    private final BlockPos pos;

    public CycleVoidCopyControlModePacket(BlockPos pos) {
        this.pos = pos;
    }

    public static void encode(CycleVoidCopyControlModePacket packet, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(packet.pos);
    }

    public static CycleVoidCopyControlModePacket decode(FriendlyByteBuf buffer) {
        return new CycleVoidCopyControlModePacket(buffer.readBlockPos());
    }

    public static void handle(CycleVoidCopyControlModePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || player.distanceToSqr(packet.pos.getX() + 0.5D, packet.pos.getY() + 0.5D, packet.pos.getZ() + 0.5D) > 64.0D) {
                return;
            }

            BlockEntity blockEntity = player.level().getBlockEntity(packet.pos);
            if (blockEntity instanceof VoidCopyMatrixBlockEntity matrix) {
                matrix.cycleControlMode();
            }
        });
        context.setPacketHandled(true);
    }
}
