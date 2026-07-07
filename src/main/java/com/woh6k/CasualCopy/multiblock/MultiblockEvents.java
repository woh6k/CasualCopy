package com.woh6k.CasualCopy.multiblock;

import com.woh6k.CasualCopy.CasualCopy;
import com.woh6k.CasualCopy.blockentity.CasualSynthesizerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = CasualCopy.MODID)
public class MultiblockEvents {
    private static final List<Direction> HORIZONTAL_DIRECTIONS = List.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);

    private MultiblockEvents() {
    }

    @SubscribeEvent
    public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        notifyNearbyCores(event.getLevel(), event.getPos(), false);
    }

    @SubscribeEvent
    public static void onBlockBroken(BlockEvent.BreakEvent event) {
        notifyNearbyCores(event.getLevel(), event.getPos(), true);
    }

    private static void notifyNearbyCores(net.minecraft.world.level.LevelAccessor levelAccessor, BlockPos changedPos, boolean forceInvalid) {
        if (!(levelAccessor instanceof Level level) || level.isClientSide) {
            return;
        }

        notifyCore(level, changedPos, forceInvalid);
        for (Direction direction : HORIZONTAL_DIRECTIONS) {
            notifyCore(level, changedPos.relative(direction.getOpposite()), forceInvalid);
            notifyCore(level, changedPos.below().relative(direction.getOpposite()), forceInvalid);
        }
    }

    private static void notifyCore(Level level, BlockPos corePos, boolean forceInvalid) {
        BlockEntity blockEntity = level.getBlockEntity(corePos);
        if (blockEntity instanceof CasualSynthesizerBlockEntity synthesizer) {
            if (forceInvalid) {
                synthesizer.markStructureInvalid();
            } else {
                synthesizer.invalidateStructureCache();
            }
        }
    }
}
