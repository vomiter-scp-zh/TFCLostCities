package com.vomiter.tfclc.worldgen.remapper;

import com.vomiter.tfclc.worldgen.postprocess.LostCitiesPostProcessTracker;
import com.vomiter.tfclc.worldgen.postprocess.PendingBlockEntityKind;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.ChestBlock;
import net.dries007.tfc.common.blocks.devices.BarrelBlock;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class LostCitiesContainerRemapper {
    private LostCitiesContainerRemapper() {}

    public static BlockState remap(BlockState state, BlockPos pos, LevelAccessor region) {
        if (state.is(Blocks.CHEST) || state.is(Blocks.BARREL)) {
            LostCitiesPostProcessTracker.add(pos, PendingBlockEntityKind.LOOT_CONTAINER);
            long seed = region instanceof WorldGenLevel world ? world.getSeed() : 0L;
            if (pos != null && RandomSource.create(seed ^ pos.asLong() ^ 0x58F1D3A91CL).nextBoolean()) {
                BlockState chest = TFCBlocks.WOODS.get(Wood.OAK).get(Wood.BlockType.CHEST).get().defaultBlockState();
                return state.hasProperty(ChestBlock.FACING) ? chest.setValue(ChestBlock.FACING, state.getValue(ChestBlock.FACING)) : chest;
            }
            return TFCBlocks.LARGE_VESSEL.get().defaultBlockState();
        }

        if (state.is(Blocks.FURNACE)) {
            long seed = region instanceof WorldGenLevel world ? world.getSeed() : 0L;
            if (pos != null && RandomSource.create(seed ^ pos.asLong() ^ 0x61C24A9BL).nextInt(3) == 0) {
                LostCitiesPostProcessTracker.add(pos, PendingBlockEntityKind.LOOT_CONTAINER);
                return TFCBlocks.WOODS.get(Wood.OAK).get(Wood.BlockType.BARREL).get().defaultBlockState()
                        .setValue(BarrelBlock.FACING, Direction.UP);
            }
            return TFCBlocks.CRUCIBLE.get().defaultBlockState();
        }

        return state;
    }
}
