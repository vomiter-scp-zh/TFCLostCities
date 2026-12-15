package com.vomiter.tfclc.worldgen.remapper.wood;

import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class LostCitiesWoodRemapper {
    private static final Map<Block, Supplier<? extends Block>> REMAPS = new IdentityHashMap<>();

    static {
        register(Wood.OAK, Blocks.OAK_SAPLING, Blocks.OAK_DOOR,
                Blocks.OAK_FENCE, Blocks.OAK_PRESSURE_PLATE);
        register(Wood.HICKORY, Blocks.SPRUCE_SAPLING, Blocks.SPRUCE_DOOR,
                Blocks.SPRUCE_FENCE, Blocks.SPRUCE_PRESSURE_PLATE);
        register(Wood.DOUGLAS_FIR, Blocks.BIRCH_SAPLING, Blocks.BIRCH_DOOR,
                Blocks.BIRCH_FENCE, Blocks.BIRCH_PRESSURE_PLATE);
        register(Wood.MAPLE, Blocks.JUNGLE_SAPLING, Blocks.JUNGLE_DOOR,
                Blocks.JUNGLE_FENCE, Blocks.JUNGLE_PRESSURE_PLATE);
        register(Wood.ACACIA, Blocks.ACACIA_SAPLING, Blocks.ACACIA_DOOR,
                Blocks.ACACIA_FENCE, Blocks.ACACIA_PRESSURE_PLATE);
        register(Wood.BLACKWOOD, Blocks.DARK_OAK_SAPLING, Blocks.DARK_OAK_DOOR,
                Blocks.DARK_OAK_FENCE, Blocks.DARK_OAK_PRESSURE_PLATE);
        register(Wood.KAPOK, Blocks.CHERRY_SAPLING, Blocks.CHERRY_DOOR,
                Blocks.CHERRY_FENCE, Blocks.CHERRY_PRESSURE_PLATE);
        register(Wood.MANGROVE, Blocks.MANGROVE_PROPAGULE, Blocks.MANGROVE_DOOR,
                Blocks.MANGROVE_FENCE, Blocks.MANGROVE_PRESSURE_PLATE);
    }

    private LostCitiesWoodRemapper() {}

    private static void register(Wood wood, Block sapling, Block door, Block fence, Block plate) {
        var blocks = TFCBlocks.WOODS.get(wood);
        REMAPS.put(sapling, blocks.get(Wood.BlockType.SAPLING));
        REMAPS.put(door, blocks.get(Wood.BlockType.DOOR));
        REMAPS.put(fence, blocks.get(Wood.BlockType.FENCE));
        REMAPS.put(plate, blocks.get(Wood.BlockType.PRESSURE_PLATE));
    }

    @Nullable
    public static Block mapVanillaWood(Block vanilla) {
        var target = REMAPS.get(vanilla);
        return target == null ? null : target.get();
    }

    @Nullable
    public static BlockState remapVanillaWood(BlockState original) {
        Block target = mapVanillaWood(original.getBlock());
        return target == null ? null : target.withPropertiesOf(original);
    }
}
