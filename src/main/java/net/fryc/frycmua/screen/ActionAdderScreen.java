package net.fryc.frycmua.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fryc.frycmua.action.client.PriorityManager;
import net.fryc.frycmua.screen.widget.UseActionEntryWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.Positioner;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class ActionAdderScreen extends ChildScreen implements UseActionEntryWidgetHolder {

    private static final Text TITLE_TEXT = Text.translatable("text.frycmua.add_use_actions");

    private final ThreePartsLayoutWidget layout = new ThreePartsLayoutWidget(this, 61, 33);

    protected ActionAdderScreen(Screen parent) {
        super(TITLE_TEXT, parent);
        // TODO
    }

    @Override
    protected void init() {
        DirectionalLayoutWidget directionalLayoutWidget = this.layout.addHeader(DirectionalLayoutWidget.vertical().spacing(8));
        directionalLayoutWidget.add(new TextWidget(TITLE_TEXT, this.textRenderer), Positioner::alignHorizontalCenter);

        UseActionEntryWidget widget = new UseActionEntryWidget(
                this.client, this,
                this.width / 2, this.layout.getContentHeight(),
                this.layout.getHeaderHeight(), this.width / 4, 6
        );

        this.layout.addBody(widget);
        //this.layout.addFooter();
        this.layout.forEachChild(this::addDrawableChild);
        this.initTabNavigation();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    protected void initTabNavigation() {
        this.layout.refreshPositions();
    }

    @Override
    public PriorityManager getSelectedPriorityManager() {
        return PriorityManager.DEFAULT_PRIORITY_MANAGER;
    }

    @Override
    public void reorderAllEntries() {

    }
}
