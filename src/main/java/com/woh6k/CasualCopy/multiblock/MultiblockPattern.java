package com.woh6k.CasualCopy.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public interface MultiblockPattern {
    boolean isComplete(Level level, BlockPos corePos);
}
