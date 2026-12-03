package net.fryc.frycmua.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fryc.frycmua.action.client.PriorityManager;

@Environment(EnvType.CLIENT)
public interface UseActionEntryWidgetHolder {

    PriorityManager getSelectedPriorityManager();

    void reorderAllEntries();
}
