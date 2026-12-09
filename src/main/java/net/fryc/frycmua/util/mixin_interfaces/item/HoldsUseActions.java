package net.fryc.frycmua.util.mixin_interfaces.item;

import net.fryc.frycmua.action.UseInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

// for Item
public interface HoldsUseActions {

    UseInstance getUseInstance(Identifier id);


    Set<Identifier> getAllUseActionIds(@Nullable ItemStack stack);

    Set<Identifier> getAllUseOnBlockActionIds(@Nullable ItemStack stack);

    Set<Identifier> getAllUseOnEntityActionIds(@Nullable ItemStack stack);

}
