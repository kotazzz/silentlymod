package dev.silently.mixin;

import dev.silently.curse.CurseQueue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackDurabilityMixin {
    @ModifyVariable(
            method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private int silently$scale(int amount, int original, ServerLevel level, LivingEntity entity, Consumer<Item> onBreak) {
        if (amount <= 0 || !CurseQueue.scaleFragile(entity, (ItemStack) (Object) this)) {
            return amount;
        }
        return amount * 10;
    }
}
