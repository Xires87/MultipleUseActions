package net.fryc.frycmua.util.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fryc.frycmua.action.client.PriorityManager;
import net.fryc.frycmua.keybind.ModKeybinds;
import net.fryc.frycmua.util.mixin_interfaces.item.HoldsUseActions;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Environment(EnvType.CLIENT)
public class UseActionHelperClient {

    public static Set<Identifier> getAllUseActionsForItems(ItemStack mainStack, ItemStack offStack) {
        HashSet<Identifier> set = new HashSet<>();
        set.addAll(((HoldsUseActions) mainStack.getItem()).getAllUseActionIds(mainStack));
        set.addAll(((HoldsUseActions) offStack.getItem()).getAllUseActionIds(offStack));
        set.addAll(((HoldsUseActions) mainStack.getItem()).getAllUseOnEntityActionIds(mainStack));
        set.addAll(((HoldsUseActions) offStack.getItem()).getAllUseOnEntityActionIds(offStack));
        set.addAll(((HoldsUseActions) mainStack.getItem()).getAllUseOnBlockActionIds(mainStack));
        set.addAll(((HoldsUseActions) offStack.getItem()).getAllUseOnBlockActionIds(offStack));

        return Set.copyOf(set);
    }

    public static PriorityManager getPriorityManager(KeyBinding keyBinding) {
        return Optional.ofNullable(ModKeybinds.MUA_ADDITIONAL_USE_KEYS.get(keyBinding)).orElse(PriorityManager.DEFAULT_PRIORITY_MANAGER);
    }

    public static KeyBinding getKeybind(PriorityManager manager) {
        return ModKeybinds.MUA_ADDITIONAL_USE_KEYS.entrySet().stream().filter(entry -> {
            return entry.getValue().equals(manager);
        }).findFirst().map(Map.Entry::getKey).orElse(MinecraftClient.getInstance().options.useKey);
    }
}
