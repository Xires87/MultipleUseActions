package net.fryc.frycmua.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fryc.frycmua.MultipleUseActions;
import net.fryc.frycmua.action.DefaultUseActions;
import net.fryc.frycmua.action.client.ActionPriority;
import net.fryc.frycmua.action.client.PriorityManager;
import net.fryc.frycmua.keybind.ModKeybinds;
import net.fryc.frycmua.screen.widget.HorizontalLineWidget;
import net.fryc.frycmua.screen.widget.UpdatableIconWidget;
import net.fryc.frycmua.util.client.ActionSetupHelper;
import net.fryc.frycmua.util.client.UseActionHelperClient;
import net.fryc.frycmua.util.mixin_interfaces.widget.CheckboxWidgetCheckSetter;
import net.fryc.frycmua.util.mixin_interfaces.widget.UpdatableWidget;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.*;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;

@Environment(EnvType.CLIENT)
public class QuickSetupScreen extends ChildScreen {

    private static final int MARGIN_X = 0;
    private static final int MARGIN_BOTTOM_DIVISOR = 52;
    private static final int H_LINE_WIDTH_REDUCTION = 64;

    private static final Identifier NULL_ID = Identifier.of(MultipleUseActions.MOD_ID, "null");

    private static final Text TITLE_TEXT = Text.translatable("text.frycmua.quick_setup");
    private static final Text NOTHING_TO_SHOW_TEXT = Text.translatable("text.frycmua.nothing_to_show");
    private static final Text OPTION_PRIORITY_HIGH = Text.translatable("text.frycmua.high_priority");
    private static final Text OPTION_PRIORITY_LOW = Text.translatable("text.frycmua.low_priority");
    private static final Text OPTION_PRIORITY_SWITCH = Text.translatable("text.frycmua.switch");
    private static final Text OPTION_PRIORITY_SWITCH_STRICT = Text.translatable("text.frycmua.switch_strict");
    private static final Text NAVIGATE_LEFT_TRANSLATION_KEY = Text.translatable("button.frycmua.navigate_left");
    private static final Text NAVIGATE_RIGHT_TRANSLATION_KEY = Text.translatable("button.frycmua.navigate_right");
    private static final Text CONFIRM_BUTTON = Text.translatable("text.frycmua.confirm");
    private static final Text SKIP_BUTTON = Text.translatable("text.frycmua.skip");
    private static final Text HIGH_PRIORITY_TOOLTIP = Text.translatable("text.frycmua.tooltip.high_priority");
    private static final Text LOW_PRIORITY_TOOLTIP = Text.translatable("text.frycmua.tooltip.low_priority");
    private static final Text SWITCH_TOOLTIP = Text.translatable("text.frycmua.tooltip.switch");
    private static final Text SWITCH_STRICT_TOOLTIP = Text.translatable("text.frycmua.tooltip.switch_strict");

    private static final Identifier ICON_NAVIGATE_LEFT = Identifier.of(MultipleUseActions.MOD_ID, "icon/navigate_left");
    private static final Identifier ICON_NAVIGATE_RIGHT = Identifier.of(MultipleUseActions.MOD_ID, "icon/navigate_right");

    private static final List<KeyBinding> AVAILABLE_KEYBINDS = getAvailableKeybinds();

    private final ThreePartsLayoutWidget layout = new ThreePartsLayoutWidget(this, 61, 33);
    private final List<ClickableWidget> keybindChoiceWidgets = new ArrayList<>();
    private final List<ClickableWidget> switchActionKeybindChoiceWidgets = new ArrayList<>();
    private final List<ClickableWidget> actionInfoWidgets = new ArrayList<>();

    private SetupOption setupOption = SetupOption.HIGH;
    private KeyBinding chosenKeybind = AVAILABLE_KEYBINDS.getFirst();
    private Identifier chosenAction = NULL_ID;
    private KeyBinding currentlyModifiedKeybind = null;
    private ButtonWidget closeButton;
    private TextWidget titleText;
    private final GridWidget body = new GridWidget();

    private final Iterator<Identifier> actionsToSet;

    public QuickSetupScreen(Screen parent, List<Identifier> actionsToSet) {
        super(TITLE_TEXT, parent);
        this.actionsToSet = actionsToSet.iterator();
        if(this.actionsToSet.hasNext()) this.chosenAction = this.actionsToSet.next();
    }

    public QuickSetupScreen(Screen parent, List<Identifier> actionsToSet, KeyBinding chosenKeybind) {
        this(parent, actionsToSet);
        this.chosenKeybind = chosenKeybind;
    }

    @Override
    protected void init() {
        this.titleText = new TextWidget(TITLE_TEXT, this.textRenderer);

        DirectionalLayoutWidget directionalLayoutWidget = this.layout.addHeader(DirectionalLayoutWidget.vertical().spacing(8));
        directionalLayoutWidget.add(this.titleText, Positioner::alignHorizontalCenter);

        if(this.chosenAction != NULL_ID) {
            GridWidget.Adder adder = this.body.createAdder(4);

            int width = 112;

            this.createActionInfoRow(adder, width);
            this.createKeybindChoiceRow(adder, width);
            this.createSetupOptionRow(adder, width);
            this.createSwitchActionKeybindsRow(adder, width);
            this.createConfirmAndSkipButtons(adder, width);

            this.layout.addBody(this.body);
        }

        this.closeButton = ButtonWidget.builder(ScreenTexts.DONE, (button) -> this.close()).width(200).build();

        this.layout.addFooter(this.closeButton);
        this.layout.forEachChild(this::addDrawableChild);
        this.initTabNavigation();
    }


    protected void initTabNavigation() {
        this.body.getMainPositioner().marginX(MARGIN_X).marginBottom(this.height / MARGIN_BOTTOM_DIVISOR).alignHorizontalCenter().alignVerticalCenter();
        this.layout.refreshPositions();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        if(this.chosenAction == NULL_ID) {
            context.drawText(this.textRenderer, NOTHING_TO_SHOW_TEXT, this.width / 2 - this.textRenderer.getWidth(NOTHING_TO_SHOW_TEXT) / 2, this.height / 3, 0xFFFFFFFF, true);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.currentlyModifiedKeybind != null && this.client != null) {
            this.client.options.setKeyCode(this.currentlyModifiedKeybind, InputUtil.Type.MOUSE.createFromCode(button));
            this.currentlyModifiedKeybind = null;
            this.updateKeybindChoiceRow();
            this.updateSwitchActionKeybindsRow();

            return true;
        } else {
            return super.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.currentlyModifiedKeybind != null && this.client != null) {
            if (keyCode == 256) {
                this.client.options.setKeyCode(this.currentlyModifiedKeybind, InputUtil.UNKNOWN_KEY);
            } else {
                this.client.options.setKeyCode(this.currentlyModifiedKeybind, InputUtil.fromKeyCode(keyCode, scanCode));
            }

            this.currentlyModifiedKeybind = null;
            this.updateKeybindChoiceRow();
            this.updateSwitchActionKeybindsRow();

            return true;
        } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    private void createSetupOptionRow(GridWidget.Adder adder, int width) {
        ArrayList<CheckboxWidget> prioritySelection = new ArrayList<>();
        adder.add(this.createSingleChoiceCheckbox(OPTION_PRIORITY_HIGH, prioritySelection, SetupOption.HIGH, HIGH_PRIORITY_TOOLTIP));
        adder.add(this.createSingleChoiceCheckbox(OPTION_PRIORITY_LOW, prioritySelection, SetupOption.LOW, LOW_PRIORITY_TOOLTIP));
        adder.add(this.createSingleChoiceCheckbox(OPTION_PRIORITY_SWITCH, prioritySelection, SetupOption.SWITCH, SWITCH_TOOLTIP));
        adder.add(this.createSingleChoiceCheckbox(OPTION_PRIORITY_SWITCH_STRICT, prioritySelection, SetupOption.SWITCH_STRICT, SWITCH_STRICT_TOOLTIP));
    }

    private void createActionInfoRow(GridWidget.Adder adder, int width) {
        UpdatableIconWidget icon = new UpdatableIconWidget(32, 32, this.chosenAction);
        ((UpdatableWidget) icon).setUpdateFunction(() -> {
            icon.texture = this.chosenAction;
        });

        TextWidget text = new TextWidget(width, 32, Text.of(this.chosenAction), this.textRenderer);
        ((UpdatableWidget) text).setUpdateFunction(() -> {
            text.setMessage(Text.of(this.chosenAction));
        });

        adder.add(icon, 2);
        adder.add(text, 2);

        adder.add(createHorizontalLine(width * 4 - H_LINE_WIDTH_REDUCTION), 4);

        this.actionInfoWidgets.add(icon);
        this.actionInfoWidgets.add(text);
    }

    private void updateActionInfoRow() {
        this.actionInfoWidgets.forEach(clickableWidget -> ((UpdatableWidget) clickableWidget).update());
    }

    private void createKeybindChoiceRow(GridWidget.Adder adder, int width) {
        TextIconButtonWidget navLeftButton = TextIconButtonWidget.builder(NAVIGATE_LEFT_TRANSLATION_KEY, btn -> {
            int i = AVAILABLE_KEYBINDS.indexOf(this.chosenKeybind);
            if(i > 0) {
                this.chosenKeybind = AVAILABLE_KEYBINDS.get(i - 1);
                this.updateKeybindChoiceRow();
            }
        }, true).width(20).texture(ICON_NAVIGATE_LEFT, 15, 15).build();
        ((UpdatableWidget) navLeftButton).setUpdateFunction(() -> {
            navLeftButton.active = AVAILABLE_KEYBINDS.indexOf(this.chosenKeybind) > 0;
        });

        TextIconButtonWidget navRightButton = TextIconButtonWidget.builder(NAVIGATE_RIGHT_TRANSLATION_KEY, btn -> {
            int i = AVAILABLE_KEYBINDS.indexOf(this.chosenKeybind);
            if(i < AVAILABLE_KEYBINDS.size() - 1) {
                this.chosenKeybind = AVAILABLE_KEYBINDS.get(i + 1);
                this.updateKeybindChoiceRow();
            }
        }, true).width(20).texture(ICON_NAVIGATE_RIGHT, 15, 15).build();
        ((UpdatableWidget) navRightButton).setUpdateFunction(() -> {
            navRightButton.active = AVAILABLE_KEYBINDS.indexOf(this.chosenKeybind) < AVAILABLE_KEYBINDS.size() - 1;
        });

        TextWidget keybindInfo = new TextWidget(width, 20, Text.translatable(this.chosenKeybind.getTranslationKey()), this.textRenderer);
        ((UpdatableWidget) keybindInfo).setUpdateFunction(() -> {
            keybindInfo.setMessage(Text.translatable(this.chosenKeybind.getTranslationKey()));
        });

        ButtonWidget changeBindingButton = createChangeBindingButton(() -> this.chosenKeybind);

        adder.add(navLeftButton);
        adder.add(keybindInfo);
        adder.add(changeBindingButton);
        adder.add(navRightButton);

        this.keybindChoiceWidgets.add(navLeftButton);
        this.keybindChoiceWidgets.add(navRightButton);
        this.keybindChoiceWidgets.add(keybindInfo);
        this.keybindChoiceWidgets.add(changeBindingButton);
        this.updateKeybindChoiceRow();
    }

    private void updateKeybindChoiceRow() {
        this.keybindChoiceWidgets.forEach(widget -> ((UpdatableWidget) widget).update());
    }

    private void createSwitchActionKeybindsRow(GridWidget.Adder adder, int width) {
        TextWidget firstKeybindInfo = new TextWidget(width, 20, Text.translatable(ModKeybinds.KEY_NEXT_USE_ACTION), this.textRenderer);
        TextWidget secondKeybindInfo = new TextWidget(width, 20, Text.translatable(ModKeybinds.KEY_PREVIOUS_USE_ACTION), this.textRenderer);
        ButtonWidget firstChangeBindingBtn = createChangeBindingButton(() -> ModKeybinds.nextUseActionKey);
        ButtonWidget secondChangeBindingBtn = createChangeBindingButton(() -> ModKeybinds.previousUseActionKey);

        this.switchActionKeybindChoiceWidgets.add(firstKeybindInfo);
        this.switchActionKeybindChoiceWidgets.add(firstChangeBindingBtn);
        this.switchActionKeybindChoiceWidgets.add(secondKeybindInfo);
        this.switchActionKeybindChoiceWidgets.add(secondChangeBindingBtn);
        
        adder.add(firstKeybindInfo);
        adder.add(firstChangeBindingBtn);
        adder.add(secondKeybindInfo);
        adder.add(secondChangeBindingBtn);
        this.updateSwitchActionKeybindsRow();
    }

    private void updateSwitchActionKeybindsRow() {
        this.switchActionKeybindChoiceWidgets.forEach(widget -> {
            ((UpdatableWidget) widget).update();
            widget.visible = this.setupOption == SetupOption.SWITCH || this.setupOption == SetupOption.SWITCH_STRICT;
        });
    }

    private CheckboxWidget createSingleChoiceCheckbox(Text text, List<CheckboxWidget> group, SetupOption option, @Nullable Text tooltip) {
        CheckboxWidget widget = CheckboxWidget.builder(text, this.textRenderer).checked(group.isEmpty()).callback((checkbox, checked) -> {
            group.stream().filter(box -> !box.equals(checkbox)).forEach(box -> {
                ((CheckboxWidgetCheckSetter) box).setChecked(false);
            });

            if(!checkbox.isChecked()) {
                ((CheckboxWidgetCheckSetter) checkbox).setChecked(true);
            }

            this.setupOption = option;
            this.updateSwitchActionKeybindsRow();
        }).build();
        if(tooltip != null) {
            widget.setTooltip(Tooltip.of(tooltip));
        }

        group.add(widget);

        return widget;
    }

    private void createConfirmAndSkipButtons(GridWidget.Adder adder, int width) {
        ButtonWidget confirm = ButtonWidget.builder(CONFIRM_BUTTON, button -> {
            PriorityManager manager = UseActionHelperClient.getPriorityManager(this.chosenKeybind);
            PriorityManager.Entry entry = new PriorityManager.Entry(
                    this.chosenAction,
                    this.setupOption == SetupOption.HIGH || this.setupOption == SetupOption.LOW,
                    this.setupOption == SetupOption.SWITCH_STRICT,
                    this.setupOption == SetupOption.SWITCH || this.setupOption == SetupOption.SWITCH_STRICT
            );

            this.setupOption.fixPriorityManager(manager);
            manager.addUseAction(entry);
            while(this.setupOption.move(manager, entry));

            this.updateChosenAction();
        }).build();

        ButtonWidget skip = ButtonWidget.builder(SKIP_BUTTON, button -> this.updateChosenAction()).build();

        adder.add(createHorizontalLine(width * 4 - H_LINE_WIDTH_REDUCTION), 4);

        adder.add(skip, 2);
        adder.add(confirm, 2);
    }

    private void updateChosenAction() {
        ActionSetupHelper.ACTIONS_TO_SETUP.remove(this.chosenAction);

        if(this.actionsToSet.hasNext()) {
            this.chosenAction = this.actionsToSet.next();
            this.updateActionInfoRow();
        }
        else {
            this.chosenAction = NULL_ID;
            this.layout.forEachChild(child -> {
                child.visible = false;
            });

            this.titleText.visible = true;
            this.closeButton.visible = true;
        }
    }

    private static List<KeyBinding> getAvailableKeybinds() {
        ArrayList<KeyBinding> list = new ArrayList<>(ModKeybinds.MUA_ADDITIONAL_USE_KEYS.keySet());
        list.add(MinecraftClient.getInstance().options.useKey);

        return List.copyOf(list);
    }
    
    private ButtonWidget createChangeBindingButton(Supplier<KeyBinding> keySupplier) {
        ButtonWidget btn = ButtonWidget.builder(keySupplier.get().getBoundKeyLocalizedText(), (button) -> {
            KeyBinding key = keySupplier.get();
            button.setMessage(Text.literal("> ").append(key.getBoundKeyLocalizedText().copy().formatted(Formatting.WHITE)).append(" <").formatted(Formatting.YELLOW));
            KeyBinding.updateKeysByCode();
            this.currentlyModifiedKeybind = key;
        }).dimensions(0, 0, 75, 20).build();
        ((UpdatableWidget) btn).setUpdateFunction(() -> {
            KeyBinding key = keySupplier.get();
            if (this.client != null) {
                if(key.isUnbound() || Arrays.stream(this.client.options.allKeys).noneMatch(key2 -> {
                    return key2 != key && key.equals(key2);
                })) {
                    btn.setMessage(key.getBoundKeyLocalizedText());
                }
                else {
                    btn.setMessage(Text.literal("[ ").append(key.getBoundKeyLocalizedText().copy().formatted(Formatting.WHITE)).append(" ]").formatted(Formatting.RED));
                }
            }
        });
        
        return btn;
    }

    private static HorizontalLineWidget createHorizontalLine(int width) {
        return new HorizontalLineWidget(width, 0xFFFFFFFF);
    }

    @Environment(EnvType.CLIENT)
    private enum SetupOption {
        HIGH {
            @Override
            public boolean move(PriorityManager manager, PriorityManager.Entry entry) {
                if(manager.canMoveUp(entry)){
                    manager.moveUp(entry);

                    return true;
                }

                return false;
            }

            @Override
            public void fixPriorityManager(PriorityManager manager) {
                if(manager.getActionPriority().equals(ActionPriority.DEFAULT)) {
                    manager.setActionPriority(ActionPriority.MIXED);
                    manager.addUseAction(new PriorityManager.Entry(DefaultUseActions.USE_DEFAULT, true));
                    manager.addUseAction(new PriorityManager.Entry(DefaultUseActions.USE_ON_BLOCK_DEFAULT, true));
                    manager.addUseAction(new PriorityManager.Entry(DefaultUseActions.USE_ON_ENTITY_DEFAULT, true));
                }
            }
        },
        LOW {
            @Override
            public boolean move(PriorityManager manager, PriorityManager.Entry entry) {
                if(manager.canMoveDown(entry)){
                    manager.moveDown(entry);

                    return true;
                }

                return false;
            }

            @Override
            public void fixPriorityManager(PriorityManager manager) {
                if(manager.getActionPriority().equals(ActionPriority.DEFAULT)) {
                    manager.setActionPriority(ActionPriority.MIXED);
                    manager.addUseAction(new PriorityManager.Entry(DefaultUseActions.USE_DEFAULT, true));
                    manager.addUseAction(new PriorityManager.Entry(DefaultUseActions.USE_ON_BLOCK_DEFAULT, true));
                    manager.addUseAction(new PriorityManager.Entry(DefaultUseActions.USE_ON_ENTITY_DEFAULT, true));
                }
            }
        },
        SWITCH {
            @Override
            public boolean move(PriorityManager manager, PriorityManager.Entry entry) {
                return false;
            }

            @Override
            public void fixPriorityManager(PriorityManager manager) {
                manager.setSwitchable(true);
                manager.setShowAction(PriorityManager.ShowAction.SWITCH);
            }
        },
        SWITCH_STRICT {
            @Override
            public boolean move(PriorityManager manager, PriorityManager.Entry entry) {
                return false;
            }

            @Override
            public void fixPriorityManager(PriorityManager manager) {
                manager.setSwitchable(true);
                manager.setShowAction(PriorityManager.ShowAction.SWITCH);
            }
        };

        public abstract boolean move(PriorityManager manager, PriorityManager.Entry entry);

        public abstract void fixPriorityManager(PriorityManager manager);
    }
}
