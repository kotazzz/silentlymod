package dev.silently.paper.event.world;

import dev.silently.paper.PluginLang;
import dev.silently.paper.event.AmbientEvent;
import dev.silently.paper.event.TriggerResult;
import dev.silently.paper.world.PlaceSense;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Levelled;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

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
    public boolean canAmbient(Player player) {
        return player.getWorld().getEnvironment() == World.Environment.NORMAL && PlaceSense.highAndBright(player);
    }

    @Override
    public TriggerResult trigger(Player player) {
        World world = player.getWorld();
        List<Location> candidates = topLeaves(world, player);
        if (candidates.isEmpty()) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.leaves_vanish.failure", RADIUS));
        }
        Vector eye = player.getEyeLocation().toVector();
        Vector look = player.getEyeLocation().getDirection().normalize();
        List<Location> hidden = new ArrayList<>();
        for (Location pos : candidates) {
            Vector toward = pos.toVector().add(new Vector(0.5, 0.5, 0.5)).subtract(eye).normalize();
            if (toward.dot(look) < 0.3) {
                hidden.add(pos);
            }
        }
        List<Location> pool = hidden.isEmpty() ? candidates : hidden;

        int wanted = 2 + ThreadLocalRandom.current().nextInt(5);
        Set<BlockKey> removed = new HashSet<>();
        int trees = 0;
        for (int attempt = 0; attempt < wanted * 3 && trees < wanted; attempt++) {
            Location seed = pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
            BlockKey seedKey = BlockKey.of(seed);
            if (removed.contains(seedKey)) {
                continue;
            }
            Set<BlockKey> tree = collectTree(world, seed, removed);
            if (tree.isEmpty()) {
                continue;
            }
            removed.addAll(tree);
            trees++;
        }
        if (removed.isEmpty()) {
            return TriggerResult.fail(PluginLang.translatableArgs("commands.silently.event.leaves_vanish.failure", RADIUS));
        }
        for (BlockKey key : removed) {
            Block block = world.getBlockAt(key.x(), key.y(), key.z());
            replaceWithFluidOrAir(block);
        }
        return TriggerResult.ok(PluginLang.translatableArgs(
                "commands.silently.event.leaves_vanish.success",
                trees,
                removed.size()
        ));
    }

    private static List<Location> topLeaves(World world, Player player) {
        List<Location> result = new ArrayList<>();
        Location origin = player.getLocation();
        int radiusSqr = RADIUS * RADIUS;
        int minSqr = MIN_DISTANCE * MIN_DISTANCE;
        int ox = origin.getBlockX();
        int oz = origin.getBlockZ();
        for (int dx = -RADIUS; dx <= RADIUS; dx += 2) {
            for (int dz = -RADIUS; dz <= RADIUS; dz += 2) {
                int distance = dx * dx + dz * dz;
                if (distance > radiusSqr || distance < minSqr) {
                    continue;
                }
                int x = ox + dx;
                int z = oz + dz;
                if (!world.isChunkLoaded(x >> 4, z >> 4)) {
                    continue;
                }
                int y = world.getHighestBlockYAt(x, z) - 1;
                Block block = world.getBlockAt(x, y, z);
                if (isNaturalLeaves(block)) {
                    result.add(block.getLocation());
                }
            }
        }
        return result;
    }

    private static Set<BlockKey> collectTree(World world, Location seed, Set<BlockKey> taken) {
        Set<BlockKey> tree = new HashSet<>();
        ArrayDeque<BlockKey> queue = new ArrayDeque<>();
        BlockKey seedKey = BlockKey.of(seed);
        tree.add(seedKey);
        queue.add(seedKey);
        while (!queue.isEmpty() && tree.size() < TREE_LIMIT) {
            BlockKey current = queue.poll();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        BlockKey next = new BlockKey(current.x() + dx, current.y() + dy, current.z() + dz);
                        int deltaY = next.y() - seedKey.y();
                        if (Math.abs(next.x() - seedKey.x()) > SPAN
                                || Math.abs(next.z() - seedKey.z()) > SPAN
                                || deltaY > UP
                                || deltaY < -DOWN
                                || tree.contains(next)
                                || taken.contains(next)
                                || !world.isChunkLoaded(next.x() >> 4, next.z() >> 4)
                                || !isNaturalLeaves(world.getBlockAt(next.x(), next.y(), next.z()))) {
                            continue;
                        }
                        tree.add(next);
                        queue.add(next);
                    }
                }
            }
        }
        return tree;
    }

    private static boolean isNaturalLeaves(Block block) {
        if (!Tag.LEAVES.isTagged(block.getType())) {
            return false;
        }
        BlockData data = block.getBlockData();
        return data instanceof Leaves leaves && !leaves.isPersistent();
    }

    private static void replaceWithFluidOrAir(Block block) {
        BlockData data = block.getBlockData();
        if (data instanceof Waterlogged waterlogged && waterlogged.isWaterlogged()) {
            block.setBlockData(Material.WATER.createBlockData());
            if (block.getBlockData() instanceof Levelled levelled) {
                levelled.setLevel(8);
                block.setBlockData(levelled);
            }
            return;
        }
        block.setType(Material.AIR);
    }

    private record BlockKey(int x, int y, int z) {
        private static BlockKey of(Location location) {
            return new BlockKey(location.getBlockX(), location.getBlockY(), location.getBlockZ());
        }
    }
}