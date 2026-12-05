package net.fryc.frycmua.util.client.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fryc.frycmua.MultipleUseActions;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class SharedConstants {

    public static final Text BUTTON_QUICK_SETUP = Text.translatable("button.frycmua.quick_setup");

    public static final String NAVIGATE_LEFT_TRANSLATION_KEY = "button.frycmua.navigate_left";
    public static final String NAVIGATE_RIGHT_TRANSLATION_KEY = "button.frycmua.navigate_right";

    public static final Identifier ICON_ADD = Identifier.of(MultipleUseActions.MOD_ID, "icon/add");
    public static final Identifier ICON_REMOVE = Identifier.of(MultipleUseActions.MOD_ID, "icon/delete");
}
