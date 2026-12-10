package net.fryc.frycmua.action;

import net.fryc.frycmua.util.function.QuadPredicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

import java.util.function.Predicate;

public class ItemUseOnEntityInstance extends UseInstance {


    private final ItemUseOnEntity useOnEntity;
    private final QuadPredicate<PlayerEntity, Entity, EntityHitResult, Hand> available;

    public ItemUseOnEntityInstance(
            Class<?> classLevel,
            boolean allowSubclasses,
            ItemUseOnEntity useOnEntity,
            ItemTickUsage tickUsage,
            ItemOnStoppedUsing onStoppedUsing,
            ItemFinishUsing finishUsing,
            ItemMaxUseTime maxUseTime,
            ItemUseAction useAnim,
            ItemUseOnRelease useOnRelease,
            QuadPredicate<PlayerEntity, Entity, EntityHitResult, Hand> available,
            Predicate<ItemStack> shouldAppear
    ) {
        super(classLevel, allowSubclasses, tickUsage, onStoppedUsing, finishUsing, maxUseTime, useAnim, useOnRelease, shouldAppear);
        this.useOnEntity = useOnEntity;
        this.available = available;
    }

    public ItemUseOnEntityInstance(
            Class<?> classLevel,
            boolean allowSubclasses,
            ItemUseOnEntity useOnEntity,
            ItemTickUsage tickUsage,
            ItemOnStoppedUsing onStoppedUsing,
            ItemFinishUsing finishUsing,
            ItemMaxUseTime maxUseTime,
            ItemUseAction useAnim,
            ItemUseOnRelease useOnRelease,
            QuadPredicate<PlayerEntity, Entity, EntityHitResult, Hand> available
    ) {
        this(classLevel, allowSubclasses, useOnEntity, tickUsage, onStoppedUsing, finishUsing, maxUseTime, useAnim, useOnRelease, available, (stack) -> true);
    }


    public ItemUseOnEntity getUseOnEntity() {
        return this.useOnEntity;
    }


    /**
     * This method is meant to be used as a final client-sided check and preparation for the actual use attempt
     *
     * @param player player that is about to use this action
     * @param entity targeted entity
     * @param entityHitResult hit result
     * @param hand chosen hand
     * @return the result of 'available' QuadPredicate
     */
    public boolean isAvailable(PlayerEntity player, Entity entity, EntityHitResult entityHitResult, Hand hand) {
        return this.available.test(player, entity, entityHitResult, hand);
    }


    @FunctionalInterface
    public interface ItemUseOnEntity {
        /**
         * This function serves as a replacement for {@link Item#useOnEntity(ItemStack, PlayerEntity, LivingEntity, Hand)} and is called from {@link ItemStack#useOnEntity(PlayerEntity, LivingEntity, Hand)} via mixin.
         * <p></p>
         * If you want to call the default method inside this function, do not use {@link ItemStack#useOnEntity(PlayerEntity, LivingEntity, Hand)}. Use {@link Item#useOnEntity(ItemStack, PlayerEntity, LivingEntity, Hand)} instead.
         */
        ActionResult useItemOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand);
    }
}
