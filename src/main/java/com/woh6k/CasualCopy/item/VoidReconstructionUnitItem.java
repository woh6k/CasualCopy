package com.woh6k.CasualCopy.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class VoidReconstructionUnitItem extends Item {
    public VoidReconstructionUnitItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState clickedState = level.getBlockState(pos);
        if (!clickedState.is(Blocks.PURPUR_BLOCK) && !clickedState.is(Blocks.PURPUR_PILLAR)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            float roll = level.random.nextFloat();
            BlockState resultState;
            if (roll < 0.4F) {
                resultState = Blocks.IRON_BLOCK.defaultBlockState();
            } else if (roll < 0.8F) {
                resultState = Blocks.COAL_BLOCK.defaultBlockState();
            } else if (roll < 0.95F) {
                resultState = Blocks.GOLD_BLOCK.defaultBlockState();
            } else {
                resultState = Blocks.DIAMOND_BLOCK.defaultBlockState();
            }
            level.setBlock(pos, resultState, 3);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
