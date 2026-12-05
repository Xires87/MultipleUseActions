package net.fryc.frycmua.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fryc.frycmua.action.client.PriorityManager;
import net.fryc.frycmua.screen.widget.UseActionEntryWidget;

@Environment(EnvType.CLIENT)
public interface UseActionEntryWidgetHolder {

    PriorityManager getSelectedPriorityManager();

    void reorderAllEntries();

    void onEntryClick(UseActionEntryWidget.UseActionEntry entry);
}
