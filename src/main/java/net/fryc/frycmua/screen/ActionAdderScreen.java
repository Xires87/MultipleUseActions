package net.fryc.frycmua.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fryc.frycmua.MultipleUseActions;
import net.fryc.frycmua.action.client.ActionPriority;
import net.fryc.frycmua.action.client.PriorityManager;
import net.fryc.frycmua.action.registry.UseActionRegistries;
import net.fryc.frycmua.screen.widget.AutoDrawOnTopGridWidget;
import net.fryc.frycmua.screen.widget.UseActionEntryWidget;
import net.fryc.frycmua.util.client.ActionSetupHelper;
import net.fryc.frycmua.util.client.UseActionHelperClient;
import net.fryc.frycmua.util.client.screen.SharedConstants;
import net.fryc.frycmua.util.mixin_interfaces.widget.UpdatableWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.*;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Environment(EnvType.CLIENT)
public class ActionAdderScreen extends ChildScreen implements UseActionEntryWidgetHolder {

    private static final Text TITLE_TEXT = Text.translatable("text.frycmua.add_use_actions");
    private static final Text CANCEL_TEXT = Text.translatable("gui.cancel");
    private static final Text ADD_MISSING_ACTIONS_TEXT = Text.translatable("text.frycmua.add_missing_actions");
    private static final Text ADD_SELECTED_ACTIONS_TEXT = Text.translatable("text.frycmua.add_selected_actions");
    private static final Text MUST_BE_MIXED_OR_SWITCHABLE_TEXT = Text.translatable("text.frycmua.must_be_mixed_or_switchable");
    private static final Text HIDE_DUPLICATES_TEXT = Text.translatable("text.frycmua.hide_duplicates");
    private static final Text HIDE_UNSELECTED_TEXT = Text.translatable("text.frycmua.hide_unselected");
    private static final String SEARCH_BY_ID_TRANSLATION_KEY = "text.frycmua.search_by_id";

    private static final Text FILTER_BUTTON = Text.translatable("button.frycmua.filter");

    private static final Identifier ICON_FILTER = Identifier.of(MultipleUseActions.MOD_ID, "icon/filter");

    private final ThreePartsLayoutWidget layout = new ThreePartsLayoutWidget(this, 61, 33);
    private DirectionalLayoutWidget body;
    private DirectionalLayoutWidget footer;
    private final ArrayList<UseActionEntryWidget.UseActionEntry> shownEntries = new ArrayList<>();
    private final ArrayList<UseActionEntryWidget.UseActionEntry> hiddenEntries = new ArrayList<>();

    private String searchOption = "";
    private boolean hideDuplicates = false;
    private boolean hideUnselected = false;

    private UseActionEntryWidget widget;
    private TextFieldWidget searchBar;
    private final AutoDrawOnTopGridWidget filterOptions = new AutoDrawOnTopGridWidget();
    private final PriorityManager priorityManager;

    protected ActionAdderScreen(Screen parent, PriorityManager manager) {
        super(TITLE_TEXT, parent);
        this.priorityManager = manager;
    }

    @Override
    protected void init() {
        this.createHeader();
        this.createBody();
        this.createFooter();
        this.createFilterOptions();
        this.layout.forEachChild(this::addDrawableChild);
        this.initTabNavigation();
    }

    private void createHeader() {
        this.layout.addHeader(DirectionalLayoutWidget.vertical().spacing(8))
                .add(new TextWidget(TITLE_TEXT, this.textRenderer), Positioner::alignHorizontalCenter);
    }

    private void createBody() {
        this.body = this.layout.addBody(DirectionalLayoutWidget.vertical().spacing(2));

        DirectionalLayoutWidget filterOptionsWidget = DirectionalLayoutWidget.horizontal().spacing(0);
        TextIconButtonWidget filterButton = TextIconButtonWidget.builder(FILTER_BUTTON, btn -> {
            this.updateFilterOptionsVisibility();
        }, true).width(this.getFilterButtonWidth()).texture(ICON_FILTER, 16, 16).build();
        this.searchBar = new TextFieldWidget(this.textRenderer, this.width / 2, this.getSearchBarHeight(), Text.empty());

        this.searchBar.setPlaceholder(Text.translatable(SEARCH_BY_ID_TRANSLATION_KEY).formatted(Formatting.GRAY));
        this.searchBar.setChangedListener((value) -> {
            this.searchOption = value;
            this.reorderAllEntries();
        });

        this.widget = new UseActionEntryWidget(
                this.client,
                this,
                this.width / 2,
                this.layout.getContentHeight() - this.getSearchBarHeight(),
                6
        );

        this.shownEntries.clear();
        this.hiddenEntries.clear();
        UseActionRegistries.getRegisteredUseOnEntityActions().keySet().forEach(id -> {
            this.shownEntries.add(new UseActionEntryWidget.UseActionAdderEntry(this.client, this.widget, new PriorityManager.Entry(id)));
        });
        UseActionRegistries.getRegisteredUseOnBlockActions().keySet().forEach(id -> {
            this.shownEntries.add(new UseActionEntryWidget.UseActionAdderEntry(this.client, this.widget, new PriorityManager.Entry(id)));
        });
        UseActionRegistries.getRegisteredUseActions().keySet().forEach(id -> {
            this.shownEntries.add(new UseActionEntryWidget.UseActionAdderEntry(this.client, this.widget, new PriorityManager.Entry(id)));
        });

        filterOptionsWidget.add(filterButton);
        filterOptionsWidget.add(this.searchBar);
        this.body.add(filterOptionsWidget);
        this.body.add(this.widget);
    }

    private void createFooter() {
        CyclingButtonWidget<Boolean> confirmButton = CyclingButtonWidget.onOffBuilder(ADD_SELECTED_ACTIONS_TEXT, ADD_MISSING_ACTIONS_TEXT)
                .initially(false)
                .omitKeyText()
                .build(Text.empty(), (btn, value) -> {
            List<UseActionEntryWidget.UseActionEntry> list = this.widget.children().stream().filter(UseActionEntryWidget.UseActionEntry::isHighlighted).toList();
            if(list.isEmpty()) {
                this.priorityManager.addOtherUseActions();
            }
            else {
                list.forEach(entry -> this.priorityManager.addUseAction(entry.getAction()));
            }

            this.close();
        });
        ((UpdatableWidget) confirmButton).setUpdateFunction(() -> {
            boolean value = this.widget.children().stream().anyMatch(UseActionEntryWidget.UseActionEntry::isHighlighted);
            confirmButton.setValue(value);

            if(!value && this.priorityManager.getActionPriority().equals(ActionPriority.DEFAULT) && !this.priorityManager.isSwitchable()) {
                confirmButton.active = false;
                confirmButton.setTooltip(Tooltip.of(MUST_BE_MIXED_OR_SWITCHABLE_TEXT));
            }
            else {
                confirmButton.active = true;
                confirmButton.setTooltip(null);
            }
        });
        ((UpdatableWidget) confirmButton).update();

        ButtonWidget quickSetupBtn = ButtonWidget.builder(SharedConstants.BUTTON_QUICK_SETUP, (btn) -> {
            List<Identifier> list = this.widget.children().stream().filter(UseActionEntryWidget.UseActionEntry::isHighlighted).map(entry -> {
                return entry.getAction().getActionId();
            }).toList();
            if(!list.isEmpty()) {
                ActionSetupHelper.ACTIONS_TO_SETUP.addAll(list);
                this.client.setScreen(new QuickSetupScreen(this.parent, list, UseActionHelperClient.getKeybind(this.priorityManager)));
            }
        }).build();
        ((UpdatableWidget) quickSetupBtn).setUpdateFunction(() -> {
            quickSetupBtn.active = this.widget.children().stream().anyMatch(UseActionEntryWidget.UseActionEntry::isHighlighted);
        });
        ((UpdatableWidget) quickSetupBtn).update();

        this.footer = this.layout.addFooter(DirectionalLayoutWidget.horizontal().spacing(12));
        this.footer.add(ButtonWidget.builder(CANCEL_TEXT, (btn) -> this.close()).build());
        this.footer.add(quickSetupBtn);
        this.footer.add(confirmButton);
    }

    private void createFilterOptions() {
        this.filterOptions.setPosition(this.searchBar.getX() - this.getFilterButtonWidth(), this.searchBar.getY() + this.getSearchBarHeight());
        GridWidget.Adder adder = this.filterOptions.createAdder(1);

        CheckboxWidget hideDuplicates = CheckboxWidget.builder(HIDE_DUPLICATES_TEXT, this.textRenderer).checked(this.hideDuplicates).callback((checkbox, checked) -> {
            this.hideDuplicates = checked;
            this.reorderAllEntries();
        }).build();

        CheckboxWidget hideUnselected = CheckboxWidget.builder(HIDE_UNSELECTED_TEXT, this.textRenderer).checked(this.hideUnselected).callback((checkbox, checked) -> {
            this.hideUnselected = checked;
            this.reorderAllEntries();
        }).build();

        adder.add(hideDuplicates);
        adder.add(hideUnselected);
        this.addDrawable(this.filterOptions);
        this.filterOptions.forEachChild(this::addSelectableChild);
        this.updateFilterOptionsVisibility();
    }

    private void updateFilterOptionsVisibility() {
        this.filterOptions.visible = !this.filterOptions.visible;
        this.filterOptions.forEachChild(child -> child.visible = this.filterOptions.visible);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    protected void initTabNavigation() {
        this.layout.refreshPositions();
        this.widget.setWidth(this.width / 2);
        this.widget.setHeight(this.layout.getContentHeight() - this.getSearchBarHeight() - this.layout.getFooterHeight());
        this.searchBar.setWidth(this.width / 2 - this.getFilterButtonWidth());
        this.body.setPosition(this.width / 4, this.layout.getHeaderHeight());
        this.filterOptions.setPosition(this.searchBar.getX() - this.getFilterButtonWidth(), this.searchBar.getY() + this.getSearchBarHeight());
        this.filterOptions.getMainPositioner().margin(4).alignLeft();
        this.filterOptions.refreshPositions();
        this.reorderAllEntries();
    }

    @Override
    public PriorityManager getSelectedPriorityManager() {
        return this.priorityManager;
    }

    @Override
    public void reorderAllEntries() {
        List<UseActionEntryWidget.UseActionEntry> list = Stream.concat(this.shownEntries.stream(), this.hiddenEntries.stream()).toList();
        this.shownEntries.clear();
        this.hiddenEntries.clear();
        list.forEach(this::filterEntry);
        this.widget.children().clear();
        this.addAllEntries();
    }

    @Override
    public void onEntryClick(UseActionEntryWidget.UseActionEntry entry) {
        this.footer.forEachChild(child -> {
            ((UpdatableWidget) child).update();
        });
    }

    private void addAllEntries() {
        this.shownEntries.forEach(this.widget.children()::add);
    }

    private void filterEntry(UseActionEntryWidget.UseActionEntry entry) {
        boolean duplicateHidden = this.hideDuplicates && this.priorityManager.getEntryById(entry.getAction().getActionId()) != null;
        boolean unselectedHidden = this.hideUnselected && !entry.isHighlighted();
        boolean idMatches = this.searchOption.isEmpty() || entry.getAction().getActionId().toString().contains(this.searchOption);

        if(duplicateHidden || unselectedHidden || !idMatches) {
            this.hiddenEntries.add(entry);
        }
        else {
            this.shownEntries.add(entry);
        }
    }

    private int getSearchBarHeight() {
        return 20;
    }

    private int getFilterButtonWidth() {
        return 20;
    }
}
