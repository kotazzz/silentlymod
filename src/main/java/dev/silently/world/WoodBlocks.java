package dev.silently.world;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class WoodBlocks {
    private WoodBlocks() {
    }

    public static boolean isWoodenDoor(BlockState state) {
        return state.getBlock() instanceof DoorBlock && isWood(state.getBlock());
    }

    public static void setWoodenDoorOpen(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, BlockState state, boolean open) {
        if (!(state.getBlock() instanceof DoorBlock)) {
            return;
        }
        net.minecraft.core.BlockPos lower = state.getValue(DoorBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER
                ? pos
                : pos.below();
        BlockState lowerState = level.getBlockState(lower);
        if (lowerState.getBlock() == state.getBlock()) {
            level.setBlock(lower, lowerState.setValue(DoorBlock.OPEN, open), Block.UPDATE_ALL);
        }
        net.minecraft.core.BlockPos upper = lower.above();
        BlockState upperState = level.getBlockState(upper);
        if (upperState.getBlock() == state.getBlock()) {
            level.setBlock(upper, upperState.setValue(DoorBlock.OPEN, open), Block.UPDATE_ALL);
        }
    }

    public static boolean isWoodenTrapdoor(BlockState state) {
        return state.getBlock() instanceof TrapDoorBlock && isWood(state.getBlock());
    }

    public static boolean isWoodenPassage(BlockState state) {
        return isWoodenDoor(state) || isWoodenTrapdoor(state);
    }

    public static boolean isButton(BlockState state) {
        return state.getBlock() instanceof ButtonBlock;
    }

    public static boolean isLever(BlockState state) {
        return state.getBlock() instanceof LeverBlock;
    }

    public static SoundEvent door(Block block, boolean open) {
        if (isCherry(block)) {
            return open ? SoundEvents.CHERRY_WOOD_DOOR_OPEN : SoundEvents.CHERRY_WOOD_DOOR_CLOSE;
        }
        if (isBamboo(block)) {
            return open ? SoundEvents.BAMBOO_WOOD_DOOR_OPEN : SoundEvents.BAMBOO_WOOD_DOOR_CLOSE;
        }
        if (isNether(block)) {
            return open ? SoundEvents.NETHER_WOOD_DOOR_OPEN : SoundEvents.NETHER_WOOD_DOOR_CLOSE;
        }
        return open ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.WOODEN_DOOR_CLOSE;
    }

    public static SoundEvent trapdoor(Block block, boolean open) {
        if (isCherry(block)) {
            return open ? SoundEvents.CHERRY_WOOD_TRAPDOOR_OPEN : SoundEvents.CHERRY_WOOD_TRAPDOOR_CLOSE;
        }
        if (isBamboo(block)) {
            return open ? SoundEvents.BAMBOO_WOOD_TRAPDOOR_OPEN : SoundEvents.BAMBOO_WOOD_TRAPDOOR_CLOSE;
        }
        if (isNether(block)) {
            return open ? SoundEvents.NETHER_WOOD_TRAPDOOR_OPEN : SoundEvents.NETHER_WOOD_TRAPDOOR_CLOSE;
        }
        return open ? SoundEvents.WOODEN_TRAPDOOR_OPEN : SoundEvents.WOODEN_TRAPDOOR_CLOSE;
    }

    public static SoundEvent buttonClick(Block block) {
        if (block == Blocks.STONE_BUTTON || block == Blocks.POLISHED_BLACKSTONE_BUTTON) {
            return SoundEvents.STONE_BUTTON_CLICK_ON;
        }
        if (isCherry(block)) {
            return SoundEvents.CHERRY_WOOD_BUTTON_CLICK_ON;
        }
        if (isBamboo(block)) {
            return SoundEvents.BAMBOO_WOOD_BUTTON_CLICK_ON;
        }
        if (isNether(block)) {
            return SoundEvents.NETHER_WOOD_BUTTON_CLICK_ON;
        }
        return SoundEvents.WOODEN_BUTTON_CLICK_ON;
    }

    private static boolean isWood(Block block) {
        return block == Blocks.OAK_DOOR
                || block == Blocks.SPRUCE_DOOR
                || block == Blocks.BIRCH_DOOR
                || block == Blocks.JUNGLE_DOOR
                || block == Blocks.ACACIA_DOOR
                || block == Blocks.DARK_OAK_DOOR
                || block == Blocks.MANGROVE_DOOR
                || block == Blocks.CHERRY_DOOR
                || block == Blocks.BAMBOO_DOOR
                || block == Blocks.CRIMSON_DOOR
                || block == Blocks.WARPED_DOOR
                || block == Blocks.OAK_TRAPDOOR
                || block == Blocks.SPRUCE_TRAPDOOR
                || block == Blocks.BIRCH_TRAPDOOR
                || block == Blocks.JUNGLE_TRAPDOOR
                || block == Blocks.ACACIA_TRAPDOOR
                || block == Blocks.DARK_OAK_TRAPDOOR
                || block == Blocks.MANGROVE_TRAPDOOR
                || block == Blocks.CHERRY_TRAPDOOR
                || block == Blocks.BAMBOO_TRAPDOOR
                || block == Blocks.CRIMSON_TRAPDOOR
                || block == Blocks.WARPED_TRAPDOOR;
    }

    private static boolean isCherry(Block block) {
        return block == Blocks.CHERRY_DOOR || block == Blocks.CHERRY_TRAPDOOR || block == Blocks.CHERRY_BUTTON;
    }

    private static boolean isBamboo(Block block) {
        return block == Blocks.BAMBOO_DOOR || block == Blocks.BAMBOO_TRAPDOOR || block == Blocks.BAMBOO_BUTTON;
    }

    private static boolean isNether(Block block) {
        return block == Blocks.CRIMSON_DOOR
                || block == Blocks.WARPED_DOOR
                || block == Blocks.CRIMSON_TRAPDOOR
                || block == Blocks.WARPED_TRAPDOOR
                || block == Blocks.CRIMSON_BUTTON
                || block == Blocks.WARPED_BUTTON;
    }
}
