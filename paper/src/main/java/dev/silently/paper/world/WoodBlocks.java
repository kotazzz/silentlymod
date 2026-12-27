package dev.silently.paper.world;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Door;

public final class WoodBlocks {
    private WoodBlocks() {
    }

    public static boolean isWoodenPassage(BlockData data) {
        Material type = data.getMaterial();
        String name = type.name();
        if (!name.contains("DOOR") && !name.contains("TRAPDOOR")) {
            return false;
        }
        return isWoodMaterial(type);
    }

    public static boolean isWoodenDoor(BlockData data) {
        Material type = data.getMaterial();
        String name = type.name();
        return name.endsWith("_DOOR") && !name.contains("TRAPDOOR") && isWoodMaterial(type);
    }

    public static void setWoodenDoorOpen(Block block, boolean open) {
        if (!(block.getBlockData() instanceof Door door) || !isWoodenDoor(door)) {
            return;
        }
        Block lower = door.getHalf() == Bisected.Half.BOTTOM ? block : block.getRelative(0, -1, 0);
        Block upper = lower.getRelative(0, 1, 0);
        setDoorHalf(lower, open);
        if (upper.getBlockData() instanceof Door && upper.getType() == lower.getType()) {
            setDoorHalf(upper, open);
        }
    }

    private static void setDoorHalf(Block block, boolean open) {
        if (!(block.getBlockData() instanceof Door door)) {
            return;
        }
        Door updated = (Door) door.clone();
        updated.setOpen(open);
        block.setBlockData(updated);
    }

    public static boolean isButton(BlockData data) {
        return data.getMaterial().name().endsWith("_BUTTON");
    }

    public static boolean isLever(BlockData data) {
        return data.getMaterial() == Material.LEVER;
    }

    public static Sound door(Material block, boolean open) {
        if (isCherry(block)) {
            return open ? Sound.BLOCK_CHERRY_WOOD_DOOR_OPEN : Sound.BLOCK_CHERRY_WOOD_DOOR_CLOSE;
        }
        if (isBamboo(block)) {
            return open ? Sound.BLOCK_BAMBOO_WOOD_DOOR_OPEN : Sound.BLOCK_BAMBOO_WOOD_DOOR_CLOSE;
        }
        if (isNether(block)) {
            return open ? Sound.BLOCK_NETHER_WOOD_DOOR_OPEN : Sound.BLOCK_NETHER_WOOD_DOOR_CLOSE;
        }
        return open ? Sound.BLOCK_WOODEN_DOOR_OPEN : Sound.BLOCK_WOODEN_DOOR_CLOSE;
    }

    public static Sound trapdoor(Material block, boolean open) {
        if (isCherry(block)) {
            return open ? Sound.BLOCK_CHERRY_WOOD_TRAPDOOR_OPEN : Sound.BLOCK_CHERRY_WOOD_TRAPDOOR_CLOSE;
        }
        if (isBamboo(block)) {
            return open ? Sound.BLOCK_BAMBOO_WOOD_TRAPDOOR_OPEN : Sound.BLOCK_BAMBOO_WOOD_TRAPDOOR_CLOSE;
        }
        if (isNether(block)) {
            return open ? Sound.BLOCK_NETHER_WOOD_TRAPDOOR_OPEN : Sound.BLOCK_NETHER_WOOD_TRAPDOOR_CLOSE;
        }
        return open ? Sound.BLOCK_WOODEN_TRAPDOOR_OPEN : Sound.BLOCK_WOODEN_TRAPDOOR_CLOSE;
    }

    public static Sound buttonClick(Material block) {
        if (block == Material.STONE_BUTTON || block == Material.POLISHED_BLACKSTONE_BUTTON) {
            return Sound.BLOCK_STONE_BUTTON_CLICK_ON;
        }
        if (isCherry(block)) {
            return Sound.BLOCK_CHERRY_WOOD_BUTTON_CLICK_ON;
        }
        if (isBamboo(block)) {
            return Sound.BLOCK_BAMBOO_WOOD_BUTTON_CLICK_ON;
        }
        if (isNether(block)) {
            return Sound.BLOCK_NETHER_WOOD_BUTTON_CLICK_ON;
        }
        return Sound.BLOCK_WOODEN_BUTTON_CLICK_ON;
    }

    private static boolean isWoodMaterial(Material block) {
        String name = block.name();
        if (name.contains("IRON") || name.contains("COPPER")) {
            return false;
        }
        return name.endsWith("_DOOR") || name.endsWith("_TRAPDOOR");
    }

    private static boolean isCherry(Material block) {
        String name = block.name();
        return name.contains("CHERRY");
    }

    private static boolean isBamboo(Material block) {
        String name = block.name();
        return name.contains("BAMBOO");
    }

    private static boolean isNether(Material block) {
        String name = block.name();
        return name.contains("CRIMSON") || name.contains("WARPED");
    }
}