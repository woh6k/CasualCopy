package com.woh6k.CasualCopy.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class CasualSynthesizerPattern implements MultiblockPattern {
    public static final CasualSynthesizerPattern INSTANCE = new CasualSynthesizerPattern();
    private static final List<Direction> HORIZONTAL_DIRECTIONS = List.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST);

    @Override
    public boolean isComplete(Level level, BlockPos corePos) {
        for (Direction direction : HORIZONTAL_DIRECTIONS) {
            BlockPos goldPos = corePos.relative(direction);
            if (!level.getBlockState(goldPos).is(Blocks.GOLD_BLOCK)) {
                return false;
            }

            BlockState rodState = level.getBlockState(goldPos.above());
            if (!rodState.is(Blocks.LIGHTNING_ROD) || rodState.getValue(LightningRodBlock.FACING) != Direction.UP) {
                return false;
            }
        }

        return true;
    }

    public List<BlockPos> getLightningRodPositions(BlockPos corePos) {
        return HORIZONTAL_DIRECTIONS.stream()
                .map(direction -> corePos.relative(direction).above())
                .toList();
    }
}
