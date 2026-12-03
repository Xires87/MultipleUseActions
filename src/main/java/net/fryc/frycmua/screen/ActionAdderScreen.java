package net.fryc.frycmua.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fryc.frycmua.action.client.PriorityManager;
import net.fryc.frycmua.action.registry.UseActionRegistries;
import net.fryc.frycmua.screen.widget.UseActionEntryWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.*;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Environment(EnvType.CLIENT)
public class ActionAdderScreen extends ChildScreen implements UseActionEntryWidgetHolder {

    private static final Text TITLE_TEXT = Text.translatable("text.frycmua.add_use_actions");
    private static final String SEARCH_BY_ID_TRANSLATION_KEY = "text.frycmua.search_by_id";

    private final ThreePartsLayoutWidget layout = new ThreePartsLayoutWidget(this, 61, 33);
    private final ArrayList<UseActionEntryWidget.UseActionEntry> shownEntries = new ArrayList<>();
    private final ArrayList<UseActionEntryWidget.UseActionEntry> hiddenEntries = new ArrayList<>();

    private String searchOption = "";
    private boolean hideDuplicates = false;
    private boolean hideUnselected = false;// TODO inne opcje filtrowania

    private UseActionEntryWidget widget;
    private final PriorityManager priorityManager;

    protected ActionAdderScreen(Screen parent, PriorityManager manager) {
        super(TITLE_TEXT, parent);
        this.priorityManager = manager;
    }

    @Override
    protected void init() {
        DirectionalLayoutWidget directionalLayoutWidget = this.layout.addHeader(DirectionalLayoutWidget.vertical().spacing(8));
        directionalLayoutWidget.add(new TextWidget(TITLE_TEXT, this.textRenderer), Positioner::alignHorizontalCenter);

        DirectionalLayoutWidget body = this.layout.addBody(DirectionalLayoutWidget.vertical().spacing(2));

        TextFieldWidget textFieldWidget = new TextFieldWidget(this.textRenderer, this.width / 2, this.getSearchBarHeight(), Text.empty());

        textFieldWidget.setPlaceholder(Text.translatable(SEARCH_BY_ID_TRANSLATION_KEY).formatted(Formatting.GRAY));
        textFieldWidget.setChangedListener((value) -> {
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

        body.add(textFieldWidget);
        body.add(this.widget);
        //this.layout.addFooter(); TODO footer
        this.layout.forEachChild(this::addDrawableChild);
        this.initTabNavigation();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    protected void initTabNavigation() {
        this.reorderAllEntries();
        this.layout.refreshPositions();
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

    public void addAllEntries() {
        this.shownEntries.forEach(this.widget.children()::add);
    }

    public int getSearchBarHeight() {
        return 20;
    }
}
