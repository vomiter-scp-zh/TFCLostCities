package com.vomiter.tfclc.util.bookshelf;

import net.dries007.tfc.common.blocks.wood.BookshelfBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class BookshelfFacingResolver {
    private static final Direction[] HORIZONTAL = {
            Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
    };

    private BookshelfFacingResolver() {}

    // The caller supplies pending shelves from one chunk, before any state is updated.
    public static Map<BlockPos, Direction> resolve(BlockGetter level, Set<BlockPos> shelves) {
        Map<BlockPos, Direction> result = new HashMap<>();
        Set<BlockPos> remaining = new HashSet<>(shelves);
        for (BlockPos origin : shelves) {
            if (!remaining.remove(origin)) continue;
            Direction.Axis axis = axisOf(shelves, origin);
            List<BlockPos> group = new ArrayList<>();
            group.add(origin);
            for (int i = 0; i < group.size(); i++) {
                BlockPos member = group.get(i);
                for (Direction direction : Direction.values()) {
                    if (direction.getAxis() != Direction.Axis.Y && direction.getAxis() != axis) continue;
                    BlockPos next = member.relative(direction);
                    if (remaining.contains(next) && axisOf(shelves, next) == axis) {
                        remaining.remove(next);
                        group.add(next);
                    }
                }
            }
            Direction facing = chooseFacing(level, group, axis);
            for (BlockPos member : group) result.put(member, facing);
        }
        return result;
    }

    // Corners and isolated columns can stack vertically, but never join two walls.
    private static Direction.Axis axisOf(Set<BlockPos> shelves, BlockPos pos) {
        boolean x = shelves.contains(pos.west()) || shelves.contains(pos.east());
        boolean z = shelves.contains(pos.north()) || shelves.contains(pos.south());
        if (x == z) return Direction.Axis.Y;
        return x ? Direction.Axis.X : Direction.Axis.Z;
    }

    private static Direction chooseFacing(BlockGetter level, List<BlockPos> group, Direction.Axis axis) {
        BlockPos anchor = group.get(0);
        for (BlockPos member : group) {
            if (member.asLong() < anchor.asLong()) anchor = member;
        }
        int offset = Math.floorMod(Mth.getSeed(anchor), 4);
        Direction best = HORIZONTAL[offset];
        int bestScore = Integer.MIN_VALUE;
        for (int i = 0; i < 4; i++) {
            Direction facing = HORIZONTAL[(i + offset) % 4];
            if (facing.getAxis() == axis) continue;
            int score = 0;
            for (BlockPos member : group) score += scoreFacing(level, member, facing);
            if (score > bestScore) {
                bestScore = score;
                best = facing;
            }
        }
        return best;
    }

    private static int scoreFacing(BlockGetter level, BlockPos pos, Direction facing) {
        BlockPos front = pos.relative(facing);
        BlockPos back = pos.relative(facing.getOpposite());
        // Never request an adjacent generation chunk or interpret unavailable space as air.
        if (!inChunk(pos, front)) return -200;
        int score = clear(level, front) ? 40 : -1000;
        if (standingSpace(level, front) || standingSpace(level, front.below())) score += 300;
        if (inChunk(pos, back)) {
            BlockState backing = level.getBlockState(back);
            if (!(backing.getBlock() instanceof BookshelfBlock) && backing.isFaceSturdy(level, back, facing)) score += 100;
        }
        // Count usable floor space, not a long view through a window or a ruined exterior wall.
        for (int distance = 2; distance <= 4; distance++) {
            BlockPos next = pos.relative(facing, distance);
            if (!inChunk(pos, next) || !clear(level, next)) break;
            if (standingSpace(level, next) || standingSpace(level, next.below())) score += 15;
        }
        return score;
    }

    private static boolean standingSpace(BlockGetter level, BlockPos feet) {
        BlockPos floor = feet.below();
        return clear(level, feet) && clear(level, feet.above())
                && level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP);
    }

    private static boolean clear(BlockGetter level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos)) return false;
        BlockState state = level.getBlockState(pos);
        return state.getCollisionShape(level, pos).isEmpty() && state.getFluidState().isEmpty();
    }

    private static boolean inChunk(BlockPos origin, BlockPos pos) {
        return origin.getX() >> 4 == pos.getX() >> 4 && origin.getZ() >> 4 == pos.getZ() >> 4;
    }
}
