package dev.silently.event.world;

import dev.silently.event.AmbientEvent;
import dev.silently.event.TriggerResult;
import dev.silently.world.PlaceSense;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class LeavesVanishEvent implements AmbientEvent {
    public static final String ID = "leaves_vanish";
    public static final int RADIUS = 48;
    private static final int MIN_DISTANCE = 10;
    private static final int SPAN = 5;
    private static final int UP = 2;
    private static final int DOWN = 9;
    private static final int TREE_LIMIT = 700;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public int ambientWeight() {
        return 3;
    }

    @Override
    public int ambientCooldownTicks() {
        return 20 * 60 * 20;
    }

    @Override
    public boolean canAmbient(ServerPlayer player) {
        return player.level().dimension() == Level.OVERWORLD && PlaceSense.highAndBright(player);
    }

    @Override
    public TriggerResult trigger(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        List<BlockPos> candidates = topLeaves(level, player);
        if (candidates.isEmpty()) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.leaves_vanish.failure", RADIUS));
        }
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        List<BlockPos> hidden = new ArrayList<>();
        for (BlockPos pos : candidates) {
            if (Vec3.atCenterOf(pos).subtract(eye).normalize().dot(look) < 0.3) {
                hidden.add(pos);
            }
        }
        List<BlockPos> pool = hidden.isEmpty() ? candidates : hidden;

        int wanted = 2 + player.getRandom().nextInt(5);
        Set<BlockPos> removed = new HashSet<>();
        int trees = 0;
        for (int attempt = 0; attempt < wanted * 3 && trees < wanted; attempt++) {
            BlockPos seed = pool.get(player.getRandom().nextInt(pool.size()));
            if (removed.contains(seed)) {
                continue;
            }
            Set<BlockPos> tree = collectTree(level, seed, removed);
            if (tree.isEmpty()) {
                continue;
            }
            removed.addAll(tree);
            trees++;
        }
        if (removed.isEmpty()) {
            return TriggerResult.fail(Component.translatable("commands.silently.event.leaves_vanish.failure", RADIUS));
        }
        for (BlockPos pos : removed) {
            BlockState state = level.getBlockState(pos);
            level.setBlock(pos, state.getFluidState().createLegacyBlock(), Block.UPDATE_ALL);
        }
        return TriggerResult.ok(Component.translatable(
                "commands.silently.event.leaves_vanish.success",
                trees,
                removed.size()
        ));
    }

    private static List<BlockPos> topLeaves(ServerLevel level, ServerPlayer player) {
        List<BlockPos> result = new ArrayList<>();
        BlockPos origin = player.blockPosition();
        int radiusSqr = RADIUS * RADIUS;
        int minSqr = MIN_DISTANCE * MIN_DISTANCE;
        for (int dx = -RADIUS; dx <= RADIUS; dx += 2) {
            for (int dz = -RADIUS; dz <= RADIUS; dz += 2) {
                int distance = dx * dx + dz * dz;
                if (distance > radiusSqr || distance < minSqr) {
                    continue;
                }
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                if (level.getChunkSource().getChunkNow(x >> 4, z >> 4) == null) {
                    continue;
                }
                BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1, z);
                if (isNaturalLeaves(level.getBlockState(pos))) {
                    result.add(pos);
                }
            }
        }
        return result;
    }

    private static Set<BlockPos> collectTree(ServerLevel level, BlockPos seed, Set<BlockPos> taken) {
        Set<BlockPos> tree = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        tree.add(seed);
        queue.add(seed);
        while (!queue.isEmpty() && tree.size() < TREE_LIMIT) {
            BlockPos current = queue.poll();
            for (Direction direction : Direction.values()) {
                BlockPos next = current.relative(direction);
                int dy = next.getY() - seed.getY();
                if (Math.abs(next.getX() - seed.getX()) > SPAN
                        || Math.abs(next.getZ() - seed.getZ()) > SPAN
                        || dy > UP
                        || dy < -DOWN
                        || tree.contains(next)
                        || taken.contains(next)
                        || level.getChunkSource().getChunkNow(next.getX() >> 4, next.getZ() >> 4) == null
                        || !isNaturalLeaves(level.getBlockState(next))) {
                    continue;
                }
                tree.add(next);
                queue.add(next);
            }
        }
        return tree;
    }

    private static boolean isNaturalLeaves(BlockState state) {
        return state.is(BlockTags.LEAVES)
                && state.hasProperty(LeavesBlock.PERSISTENT)
                && !state.getValue(LeavesBlock.PERSISTENT);
    }
}
