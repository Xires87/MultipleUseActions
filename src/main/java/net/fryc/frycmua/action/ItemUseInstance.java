package net.fryc.frycmua.action;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.function.BiPredicate;
import java.util.function.Predicate;

public class ItemUseInstance extends UseInstance {


    private final ItemUse use;
    private final BiPredicate<PlayerEntity, Hand> isAvailable;

    public ItemUseInstance(
            Class<?> classLevel,
            boolean allowSubclasses,
            ItemUse use,
            ItemTickUsage tickUsage,
            ItemOnStoppedUsing onStoppedUsing,
            ItemFinishUsing finishUsing,
            ItemMaxUseTime maxUseTime,
            ItemUseAction useAction,
            ItemUseOnRelease useOnRelease,
            BiPredicate<PlayerEntity, Hand> isAvailable,
            Predicate<ItemStack> shouldAppear
    ){
        super(classLevel, allowSubclasses, tickUsage, onStoppedUsing, finishUsing, maxUseTime, useAction, useOnRelease, shouldAppear);
        this.use = use;
        this.isAvailable = isAvailable;
    }

    public ItemUseInstance(
            Class<?> classLevel,
            boolean allowSubclasses,
            ItemUse use,
            ItemTickUsage tickUsage,
            ItemOnStoppedUsing onStoppedUsing,
            ItemFinishUsing finishUsing,
            ItemMaxUseTime maxUseTime,
            ItemUseAction useAction,
            ItemUseOnRelease useOnRelease,
            BiPredicate<PlayerEntity, Hand> isAvailable
    ){
        this(classLevel, allowSubclasses, use, tickUsage, onStoppedUsing, finishUsing, maxUseTime, useAction, useOnRelease, isAvailable, (stack) -> true);
    }


    public ItemUse getUse() {
        return this.use;
    }

    /**
     * This method is meant to be used as a final client-sided check and preparation for the actual use attempt
     *
     * @param player player that is about to use this action
     * @param hand chosen hand
     * @return the result of 'isAvailable' BiPredicate
     */
    public boolean isAvailable(PlayerEntity player, Hand hand) {
        return this.isAvailable.test(player, hand);
    }


    @FunctionalInterface
    public interface ItemUse {
        /**
         * This function serves as a replacement for {@link Item#use(World, PlayerEntity, Hand)} and is called from {@link ItemStack#use(World, PlayerEntity, Hand)} via mixin.
         * <p></p>
         * If you want to call the default method inside this function, do not use {@link ItemStack#use(World, PlayerEntity, Hand)}. Use {@link Item#use(World, PlayerEntity, Hand)} instead.
         */
        TypedActionResult<ItemStack> useItem(Item item, World world, PlayerEntity user, Hand hand);
    }
}
